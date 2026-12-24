package com.example.personalexpensetracker

import android.app.DatePickerDialog
import android.app.TimePickerDialog
import android.content.Intent
import android.content.res.ColorStateList
import android.graphics.Color
import android.graphics.Typeface
import android.net.Uri
import android.os.Bundle
import android.speech.RecognizerIntent
import android.text.InputType
import android.view.Gravity
import android.view.View
import android.widget.EditText
import android.widget.GridLayout
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import com.google.android.material.button.MaterialButton
import com.google.android.material.textfield.TextInputEditText
import com.google.android.material.textfield.TextInputLayout
import org.json.JSONArray
import org.json.JSONObject
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class AddExpenseActivity : AppCompatActivity() {

    private lateinit var dbHelper: DataHelper
    private lateinit var session: SessionManager

    private lateinit var tvEntryTitle: TextView
    private lateinit var toggleCashIn: TextView
    private lateinit var toggleCashOut: TextView
    private lateinit var tvEntryDate: TextView
    private lateinit var tvEntryTime: TextView
    private lateinit var tilAmount: TextInputLayout
    private lateinit var etAmount: TextInputEditText
    private lateinit var tilNotes: TextInputLayout
    private lateinit var etNotes: TextInputEditText
    private lateinit var layoutCategoryChips: LinearLayout
    private lateinit var tvAddBillsLabel: TextView
    private lateinit var tvAddItemsLabel: TextView
    private lateinit var tvAttachmentStatus: TextView

    private var userId: Int = -1
    private var accountId: Int = -1
    private var editingEntryId: Int = -1
    private var currentType: String = DataHelper.TYPE_OUT
    private var selectedCategory: String = "Food"
    private var currentCal: Calendar = Calendar.getInstance()
    private var billUriString: String = ""
    private val lineItems = mutableListOf<LineItem>()

    private val expenseCategories = listOf("Food", "Transport", "Bills", "Shopping", "Health", "Rent", "Other")
    private val incomeCategories = listOf("Salary", "Freelance", "Business", "Gift", "Refund", "Investment", "Other")

    private val isoDateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val displayDateFmt = SimpleDateFormat("dd-MMM-yyyy", Locale.US)
    private val displayTimeFmt = SimpleDateFormat("hh:mm a", Locale.US)
    private val amountFmt = DecimalFormat("0.##")

    private val voiceLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == RESULT_OK) {
            val matches = result.data?.getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS)
            val spoken = matches?.firstOrNull().orEmpty()
            if (spoken.isNotBlank()) {
                val existing = etNotes.text?.toString().orEmpty()
                etNotes.setText(if (existing.isBlank()) spoken else "$existing $spoken")
                etNotes.setSelection(etNotes.text?.length ?: 0)
            }
        }
    }

    private val billPickerLauncher = registerForActivityResult(
        ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            try {
                contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: Exception) {
                // Some providers don't support persistable grants
            }
            billUriString = uri.toString()
            updateAttachmentUI()
            Toast.makeText(this, "Receipt attached", Toast.LENGTH_SHORT).show()
        }
    }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_add_expense)

        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = true
        }

        val topBar = findViewById<View>(R.id.entryTopBar)
        val bottomBar = findViewById<View>(R.id.entryBottomBar)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { _, insets ->
            val sysBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            val ime = insets.getInsets(WindowInsetsCompat.Type.ime())
            topBar.setPadding(sysBars.left, sysBars.top, sysBars.right, 0)
            val bottomPad = maxOf(sysBars.bottom, ime.bottom)
            bottomBar.setPadding(
                sysBars.left + bottomBar.paddingLeft,
                bottomBar.paddingTop,
                sysBars.right + bottomBar.paddingRight,
                bottomPad + bottomBar.paddingTop
            )
            insets
        }

        dbHelper = DataHelper(this)
        session = SessionManager(this)

        userId = intent.getIntExtra("USER_ID", session.getUserId())
        accountId = intent.getIntExtra("ACCOUNT_ID", -1)
        if (accountId <= 0 && userId > 0) {
            accountId = dbHelper.ensureDefaultAccount(userId).id
        }
        editingEntryId = intent.getIntExtra("ENTRY_ID", -1)
        currentType = intent.getStringExtra("ENTRY_TYPE")?.uppercase(Locale.US) ?: DataHelper.TYPE_OUT
        if (currentType != DataHelper.TYPE_IN) currentType = DataHelper.TYPE_OUT

        selectedCategory = if (currentType == DataHelper.TYPE_IN) "Salary" else "Food"

        bindViews()
        setupListeners()

        if (editingEntryId > 0) {
            loadExistingEntry(editingEntryId)
        } else {
            updateDateTimeUI()
            applyTypeStyling()
            renderCategoryChips()
            etAmount.requestFocus()
        }
    }

    private fun bindViews() {
        tvEntryTitle = findViewById(R.id.tvEntryTitle)
        toggleCashIn = findViewById(R.id.toggleCashIn)
        toggleCashOut = findViewById(R.id.toggleCashOut)
        tvEntryDate = findViewById(R.id.tvEntryDate)
        tvEntryTime = findViewById(R.id.tvEntryTime)
        tilAmount = findViewById(R.id.tilAmount)
        etAmount = findViewById(R.id.etAmount)
        tilNotes = findViewById(R.id.tilNotes)
        etNotes = findViewById(R.id.etNotes)
        layoutCategoryChips = findViewById(R.id.layoutCategoryChips)
        tvAddBillsLabel = findViewById(R.id.tvAddBillsLabel)
        tvAddItemsLabel = findViewById(R.id.tvAddItemsLabel)
        tvAttachmentStatus = findViewById(R.id.tvAttachmentStatus)
    }

    private fun setupListeners() {
        findViewById<ImageButton>(R.id.btnBack).setOnClickListener { finish() }

        findViewById<ImageButton>(R.id.btnEntryMore).setOnClickListener { anchor ->
            val popup = PopupMenu(this, anchor)
            popup.menu.add(0, 1, 0, "Custom Category")
            popup.menu.add(0, 2, 1, "Clear Form")
            if (editingEntryId > 0) {
                popup.menu.add(0, 3, 2, "Move to Trash Bin")
            }
            popup.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    1 -> { promptCustomCategory(); true }
                    2 -> { clearFields(); true }
                    3 -> {
                        dbHelper.softDeleteEntry(editingEntryId)
                        Toast.makeText(this, "Moved to Trash Bin", Toast.LENGTH_SHORT).show()
                        finish()
                        true
                    }
                    else -> false
                }
            }
            popup.show()
        }

        toggleCashIn.setOnClickListener {
            currentType = DataHelper.TYPE_IN
            if (selectedCategory !in incomeCategories) selectedCategory = "Salary"
            applyTypeStyling()
            renderCategoryChips()
        }
        toggleCashOut.setOnClickListener {
            currentType = DataHelper.TYPE_OUT
            if (selectedCategory !in expenseCategories) selectedCategory = "Food"
            applyTypeStyling()
            renderCategoryChips()
        }

        findViewById<ImageButton>(R.id.btnPrevDay).setOnClickListener {
            currentCal.add(Calendar.DAY_OF_MONTH, -1)
            updateDateTimeUI()
        }
        findViewById<ImageButton>(R.id.btnNextDay).setOnClickListener {
            currentCal.add(Calendar.DAY_OF_MONTH, 1)
            updateDateTimeUI()
        }
        val openDatePicker = View.OnClickListener {
            DatePickerDialog(
                this,
                { _, year, month, day ->
                    currentCal.set(Calendar.YEAR, year)
                    currentCal.set(Calendar.MONTH, month)
                    currentCal.set(Calendar.DAY_OF_MONTH, day)
                    updateDateTimeUI()
                },
                currentCal.get(Calendar.YEAR),
                currentCal.get(Calendar.MONTH),
                currentCal.get(Calendar.DAY_OF_MONTH)
            ).show()
        }
        tvEntryDate.setOnClickListener(openDatePicker)
        findViewById<ImageButton>(R.id.btnPickDate).setOnClickListener(openDatePicker)

        findViewById<LinearLayout>(R.id.layoutPickTime).setOnClickListener {
            TimePickerDialog(
                this,
                { _, hourOfDay, minute ->
                    currentCal.set(Calendar.HOUR_OF_DAY, hourOfDay)
                    currentCal.set(Calendar.MINUTE, minute)
                    updateDateTimeUI()
                },
                currentCal.get(Calendar.HOUR_OF_DAY),
                currentCal.get(Calendar.MINUTE),
                false
            ).show()
        }

        tilAmount.setEndIconOnClickListener { showQuickCalculator() }
        tilNotes.setEndIconOnClickListener { launchVoiceInput() }

        findViewById<LinearLayout>(R.id.btnAddBills).setOnClickListener {
            if (billUriString.isBlank()) {
                billPickerLauncher.launch(arrayOf("image/*", "application/pdf"))
            } else {
                AlertDialog.Builder(this)
                    .setTitle("Receipt Attachment")
                    .setItems(arrayOf("Replace Receipt", "View Receipt", "Remove Receipt")) { _, which ->
                        when (which) {
                            0 -> billPickerLauncher.launch(arrayOf("image/*", "application/pdf"))
                            1 -> {
                                try {
                                    val viewIntent = Intent(Intent.ACTION_VIEW).apply {
                                        setDataAndType(Uri.parse(billUriString), "*/*")
                                        addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
                                    }
                                    startActivity(viewIntent)
                                } catch (_: Exception) {
                                    Toast.makeText(this, "No app available to open this file", Toast.LENGTH_SHORT).show()
                                }
                            }
                            2 -> {
                                billUriString = ""
                                updateAttachmentUI()
                            }
                        }
                    }
                    .show()
            }
        }

        findViewById<LinearLayout>(R.id.btnAddItems).setOnClickListener {
            showItemsDialog()
        }

        findViewById<MaterialButton>(R.id.btnSaveAndExit).setOnClickListener {
            saveEntry(exitAfter = true)
        }
        findViewById<MaterialButton>(R.id.btnSaveAndContinue).setOnClickListener {
            saveEntry(exitAfter = false)
        }
    }

    private fun renderCategoryChips() {
        layoutCategoryChips.removeAllViews()
        val list = if (currentType == DataHelper.TYPE_IN) incomeCategories else expenseCategories
        val items = if (selectedCategory.isNotBlank() && selectedCategory !in list) {
            listOf(selectedCategory) + list
        } else {
            list
        }
        val dp = resources.displayMetrics.density
        items.forEach { cat ->
            val chip = TextView(this).apply {
                text = cat
                textSize = 13f
                gravity = Gravity.CENTER
                val isSelected = cat.equals(selectedCategory, ignoreCase = true)
                setBackgroundResource(if (isSelected) R.drawable.bg_chip_selected else R.drawable.bg_chip_unselected)
                setTextColor(getColor(if (isSelected) R.color.white else R.color.cb_text_primary))
                setTypeface(null, if (isSelected) Typeface.BOLD else Typeface.NORMAL)
                setPadding((14 * dp).toInt(), (7 * dp).toInt(), (14 * dp).toInt(), (7 * dp).toInt())
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    marginEnd = (8 * dp).toInt()
                }
                setOnClickListener {
                    selectedCategory = cat
                    renderCategoryChips()
                }
            }
            layoutCategoryChips.addView(chip)
        }
    }

    private fun promptCustomCategory() {
        val input = EditText(this).apply {
            hint = "Category name"
            setPadding(48, 28, 48, 24)
        }
        AlertDialog.Builder(this)
            .setTitle("Custom Category")
            .setView(input)
            .setPositiveButton("Use") { _, _ ->
                val text = input.text.toString().trim()
                if (text.isNotEmpty()) {
                    selectedCategory = text
                    renderCategoryChips()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun loadExistingEntry(entryId: Int) {
        val entry = dbHelper.getEntryById(entryId) ?: return
        currentType = entry.type
        accountId = entry.accountId
        selectedCategory = entry.category.ifBlank {
            if (currentType == DataHelper.TYPE_IN) "Salary" else "Food"
        }
        etAmount.setText(amountFmt.format(entry.amount))
        etNotes.setText(entry.note.ifBlank { entry.title })
        billUriString = entry.billUri
        lineItems.clear()
        lineItems.addAll(parseItemsJson(entry.itemsJson))

        try {
            val d = isoDateFmt.parse(entry.date)
            if (d != null) currentCal.time = d
            if (entry.time.isNotBlank()) {
                val t = displayTimeFmt.parse(entry.time)
                if (t != null) {
                    val timeCal = Calendar.getInstance().apply { time = t }
                    currentCal.set(Calendar.HOUR_OF_DAY, timeCal.get(Calendar.HOUR_OF_DAY))
                    currentCal.set(Calendar.MINUTE, timeCal.get(Calendar.MINUTE))
                }
            }
        } catch (_: Exception) {}

        updateDateTimeUI()
        applyTypeStyling()
        renderCategoryChips()
        updateAttachmentUI()
    }

    private fun applyTypeStyling() {
        val isIncome = currentType == DataHelper.TYPE_IN
        val label = if (isIncome) "Income" else "Expense"
        tvEntryTitle.text = if (editingEntryId > 0) "Edit $label" else "New $label"
        tilAmount.hint = "$label Amount"

        val accentColor = getColor(if (isIncome) R.color.cb_green_dark else R.color.cb_red_dark)
        val activeBg = ColorStateList.valueOf(getColor(if (isIncome) R.color.cb_green else R.color.cb_red))
        val transparent = ColorStateList.valueOf(Color.TRANSPARENT)

        tilAmount.hintTextColor = ColorStateList.valueOf(accentColor)
        tilAmount.setBoxStrokeColorStateList(
            ColorStateList(
                arrayOf(intArrayOf(android.R.attr.state_focused), intArrayOf()),
                intArrayOf(getColor(R.color.primary), getColor(R.color.primary))
            )
        )

        if (isIncome) {
            toggleCashIn.backgroundTintList = activeBg
            toggleCashIn.setTextColor(getColor(R.color.white))
            toggleCashIn.setTypeface(null, Typeface.BOLD)
            toggleCashOut.backgroundTintList = transparent
            toggleCashOut.setTextColor(getColor(R.color.cb_text_primary))
            toggleCashOut.setTypeface(null, Typeface.NORMAL)
        } else {
            toggleCashOut.backgroundTintList = activeBg
            toggleCashOut.setTextColor(getColor(R.color.white))
            toggleCashOut.setTypeface(null, Typeface.BOLD)
            toggleCashIn.backgroundTintList = transparent
            toggleCashIn.setTextColor(getColor(R.color.cb_text_primary))
            toggleCashIn.setTypeface(null, Typeface.NORMAL)
        }
    }

    private fun updateDateTimeUI() {
        tvEntryDate.text = displayDateFmt.format(currentCal.time)
        tvEntryTime.text = displayTimeFmt.format(currentCal.time)
    }

    private fun updateAttachmentUI() {
        val parts = mutableListOf<String>()
        if (billUriString.isNotBlank()) {
            tvAddBillsLabel.text = "Receipt Added"
            tvAddBillsLabel.setTextColor(getColor(R.color.primary))
            parts.add("1 receipt attached")
        } else {
            tvAddBillsLabel.text = "Attach Receipt"
            tvAddBillsLabel.setTextColor(getColor(R.color.cb_text_secondary))
        }

        if (lineItems.isNotEmpty()) {
            tvAddItemsLabel.text = "${lineItems.size} Item(s)"
            tvAddItemsLabel.setTextColor(getColor(R.color.primary))
            parts.add("${lineItems.size} item(s) • ${CashBookDialogs.formatMoney(lineItems.sumOf { it.total }, session.getCurrencySymbol())}")
        } else {
            tvAddItemsLabel.text = "Itemize"
            tvAddItemsLabel.setTextColor(getColor(R.color.cb_text_secondary))
        }

        if (parts.isNotEmpty()) {
            tvAttachmentStatus.visibility = View.VISIBLE
            tvAttachmentStatus.text = parts.joinToString("  |  ")
        } else {
            tvAttachmentStatus.visibility = View.GONE
        }
    }

    private fun saveEntry(exitAfter: Boolean) {
        val amountStr = etAmount.text?.toString()?.trim().orEmpty()
        val amount = amountStr.toDoubleOrNull()
        if (amount == null || amount <= 0) {
            Toast.makeText(this, "Please enter a valid amount", Toast.LENGTH_SHORT).show()
            etAmount.requestFocus()
            return
        }

        val note = etNotes.text?.toString()?.trim().orEmpty()
        val dateIso = isoDateFmt.format(currentCal.time)
        val timeStr = displayTimeFmt.format(currentCal.time)
        val itemsJson = encodeItemsJson(lineItems)
        val category = selectedCategory.ifBlank { if (currentType == DataHelper.TYPE_IN) "Salary" else "Expense" }
        val title = note.ifBlank { category }

        val success = if (editingEntryId > 0) {
            dbHelper.updateEntry(
                entryId = editingEntryId,
                accountId = accountId,
                type = currentType,
                amount = amount,
                date = dateIso,
                time = timeStr,
                note = note,
                title = title,
                category = category,
                billUri = billUriString,
                itemsJson = itemsJson
            )
        } else {
            dbHelper.addEntry(
                userId = userId,
                accountId = accountId,
                type = currentType,
                amount = amount,
                date = dateIso,
                time = timeStr,
                note = note,
                title = title,
                category = category,
                billUri = billUriString,
                itemsJson = itemsJson
            ) != -1L
        }

        if (!success) {
            Toast.makeText(this, "Failed to save transaction", Toast.LENGTH_SHORT).show()
            return
        }

        if (exitAfter) {
            Toast.makeText(this, "Transaction saved", Toast.LENGTH_SHORT).show()
            finish()
        } else {
            Toast.makeText(this, "Saved! Add next transaction", Toast.LENGTH_SHORT).show()
            editingEntryId = -1
            clearFields()
            applyTypeStyling()
        }
    }

    private fun clearFields() {
        etAmount.setText("")
        etNotes.setText("")
        billUriString = ""
        lineItems.clear()
        updateAttachmentUI()
        etAmount.requestFocus()
    }

    private fun launchVoiceInput() {
        try {
            val intent = Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH).apply {
                putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM)
                putExtra(RecognizerIntent.EXTRA_PROMPT, "Speak note...")
            }
            voiceLauncher.launch(intent)
        } catch (_: Exception) {
            Toast.makeText(this, "Voice input is not available on this device", Toast.LENGTH_SHORT).show()
        }
    }

    private fun showItemsDialog() {
        val currency = session.getCurrencySymbol()
        val summary = if (lineItems.isEmpty()) {
            arrayOf("No items added yet")
        } else {
            lineItems.mapIndexed { idx, it ->
                "${idx + 1}. ${it.name} (${amountFmt.format(it.qty)} × $currency${amountFmt.format(it.price)}) = $currency${amountFmt.format(it.total)}"
            }.toTypedArray()
        }

        AlertDialog.Builder(this)
            .setTitle("Items (${CashBookDialogs.formatMoney(lineItems.sumOf { it.total }, currency)})")
            .setItems(summary) { _, which ->
                if (lineItems.isNotEmpty()) {
                    lineItems.removeAt(which)
                    syncAmountFromItems()
                    showItemsDialog()
                }
            }
            .setPositiveButton("+ Add Item") { _, _ ->
                showAddSingleItemDialog()
            }
            .setNeutralButton("Use Total") { _, _ ->
                syncAmountFromItems()
            }
            .setNegativeButton("Done", null)
            .show()
    }

    private fun showAddSingleItemDialog() {
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 8)
        }
        val etName = EditText(this).apply { hint = "Item name (e.g. Coffee)" }
        val etQty = EditText(this).apply {
            hint = "Quantity"
            setText("1")
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
        }
        val etPrice = EditText(this).apply {
            hint = "Unit price"
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
        }
        container.addView(etName)
        container.addView(etQty)
        container.addView(etPrice)

        AlertDialog.Builder(this)
            .setTitle("Add Item")
            .setView(container)
            .setPositiveButton("Add") { _, _ ->
                val name = etName.text.toString().trim().ifBlank { "Item" }
                val qty = etQty.text.toString().trim().toDoubleOrNull() ?: 1.0
                val price = etPrice.text.toString().trim().toDoubleOrNull()
                if (price == null || price <= 0) {
                    Toast.makeText(this, "Enter a valid price", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                lineItems.add(LineItem(name, qty, price))
                syncAmountFromItems()
                showItemsDialog()
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun syncAmountFromItems() {
        val total = lineItems.sumOf { it.total }
        if (total > 0) {
            etAmount.setText(amountFmt.format(total))
        }
        updateAttachmentUI()
    }

    private fun showQuickCalculator() {
        var expr = etAmount.text?.toString()?.trim().orEmpty()
        val container = LinearLayout(this).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(32, 20, 32, 8)
        }
        val tvDisplay = TextView(this).apply {
            text = expr.ifBlank { "0" }
            textSize = 24f
            gravity = Gravity.END
            setPadding(16, 16, 16, 20)
            setBackgroundResource(R.drawable.bg_entry_field)
        }
        container.addView(tvDisplay)

        val keys = listOf(
            "7", "8", "9", "/",
            "4", "5", "6", "*",
            "1", "2", "3", "-",
            "0", ".", "C", "+",
            "⌫", "=", "", ""
        )
        val grid = GridLayout(this).apply {
            columnCount = 4
            rowCount = 5
            setPadding(0, 12, 0, 0)
        }
        keys.forEach { key ->
            if (key.isEmpty()) {
                val spacer = View(this)
                spacer.layoutParams = GridLayout.LayoutParams().apply {
                    width = 0
                    height = 1
                    columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                }
                grid.addView(spacer)
            } else {
                val btn = MaterialButton(this).apply {
                    text = key
                    textSize = 18f
                    insetTop = 0
                    insetBottom = 0
                    layoutParams = GridLayout.LayoutParams().apply {
                        width = 0
                        height = 120
                        setMargins(6, 6, 6, 6)
                        columnSpec = GridLayout.spec(GridLayout.UNDEFINED, 1f)
                    }
                    setOnClickListener {
                        when (key) {
                            "C" -> expr = ""
                            "⌫" -> if (expr.isNotEmpty()) expr = expr.dropLast(1)
                            "=" -> {
                                val res = evaluateExpression(expr)
                                if (res != null) expr = amountFmt.format(res)
                            }
                            else -> expr += key
                        }
                        tvDisplay.text = expr.ifBlank { "0" }
                    }
                }
                grid.addView(btn)
            }
        }
        container.addView(grid)

        AlertDialog.Builder(this)
            .setTitle("Calculator")
            .setView(container)
            .setPositiveButton("Use Value") { _, _ ->
                val result = evaluateExpression(expr) ?: expr.toDoubleOrNull()
                if (result != null && result >= 0) {
                    etAmount.setText(amountFmt.format(result))
                    etAmount.setSelection(etAmount.text?.length ?: 0)
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    private fun evaluateExpression(raw: String): Double? {
        val s = raw.replace(" ", "")
        if (s.isEmpty()) return null
        return try {
            var pos = 0
            fun peek() = if (pos < s.length) s[pos] else '\u0000'
            fun parseNumber(): Double {
                val start = pos
                while (pos < s.length && (s[pos].isDigit() || s[pos] == '.')) pos++
                return s.substring(start, pos).toDouble()
            }
            fun parseFactor(): Double {
                return if (peek() == '-') {
                    pos++; -parseFactor()
                } else if (peek() == '+') {
                    pos++; parseFactor()
                } else {
                    parseNumber()
                }
            }
            fun parseTerm(): Double {
                var x = parseFactor()
                while (true) {
                    x = when (peek()) {
                        '*' -> { pos++; x * parseFactor() }
                        '/' -> { pos++; val d = parseFactor(); if (d == 0.0) return Double.NaN else x / d }
                        else -> return x
                    }
                }
            }
            var x = parseTerm()
            while (true) {
                x = when (peek()) {
                    '+' -> { pos++; x + parseTerm() }
                    '-' -> { pos++; x - parseTerm() }
                    else -> break
                }
            }
            if (x.isNaN() || x.isInfinite()) null else x
        } catch (_: Exception) {
            null
        }
    }

    private fun encodeItemsJson(items: List<LineItem>): String {
        val arr = JSONArray()
        items.forEach {
            arr.put(JSONObject().apply {
                put("name", it.name)
                put("qty", it.qty)
                put("price", it.price)
            })
        }
        return if (arr.length() == 0) "" else arr.toString()
    }

    private fun parseItemsJson(raw: String): List<LineItem> {
        if (raw.isBlank()) return emptyList()
        return try {
            val arr = JSONArray(raw)
            (0 until arr.length()).map { i ->
                val obj = arr.getJSONObject(i)
                LineItem(
                    name = obj.optString("name", "Item"),
                    qty = obj.optDouble("qty", 1.0),
                    price = obj.optDouble("price", 0.0)
                )
            }
        } catch (_: Exception) {
            emptyList()
        }
    }
}

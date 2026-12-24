package com.example.personalexpensetracker

import android.content.Intent
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.View
import android.widget.EditText
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.PopupMenu
import android.widget.ProgressBar
import android.widget.TextView
import android.widget.Toast
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.GravityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.drawerlayout.widget.DrawerLayout
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.button.MaterialButton
import com.google.android.material.navigation.NavigationView
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Locale

class DashboardActivity : AppCompatActivity() {

    enum class FilterMode { ALL, DAILY, WEEKLY, MONTHLY, YEARLY }

    private lateinit var dbHelper: DataHelper
    private lateinit var session: SessionManager
    private lateinit var drawerLayout: DrawerLayout
    private lateinit var navigationView: NavigationView
    private lateinit var tvAccountTitle: TextView
    private lateinit var tvPeriodBanner: TextView
    private lateinit var btnPrevPeriod: ImageButton
    private lateinit var btnNextPeriod: ImageButton
    private lateinit var tvTotalCashIn: TextView
    private lateinit var tvTotalCashOut: TextView
    private lateinit var tvBalance: TextView
    private lateinit var pbSpendingRatio: ProgressBar
    private lateinit var tvRatioHint: TextView
    private lateinit var tvEntryCount: TextView
    private lateinit var layoutSearch: LinearLayout
    private lateinit var etSearch: EditText
    private lateinit var layoutEmptyState: LinearLayout
    private lateinit var rvEntries: RecyclerView
    private lateinit var adapter: CashBookAdapter

    private lateinit var pillAll: TextView
    private lateinit var pillDaily: TextView
    private lateinit var pillWeekly: TextView
    private lateinit var pillMonthly: TextView
    private lateinit var pillYearly: TextView

    private var userId: Int = -1
    private var selectedAccountId: Int = -1 // -1 means default; 0 means ALL WALLETS
    private var filterMode: FilterMode = FilterMode.ALL
    private var anchorCal: Calendar = Calendar.getInstance()
    private var searchQuery: String = ""
    private var currentFilteredEntries: List<CashBookEntry> = emptyList()

    private val isoDateFmt = SimpleDateFormat("yyyy-MM-dd", Locale.US)
    private val displayDayFmt = SimpleDateFormat("dd-MMM-yyyy", Locale.US)
    private val displayMonthFmt = SimpleDateFormat("MMMM yyyy", Locale.US)
    private val displayYearFmt = SimpleDateFormat("yyyy", Locale.US)
    private val displayShortDayFmt = SimpleDateFormat("dd MMM", Locale.US)

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_dashboard)

        WindowCompat.getInsetsController(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = true
        }

        val topBar = findViewById<View>(R.id.topBarContainer)
        val bottomBar = findViewById<View>(R.id.bottomBarContainer)
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { _, insets ->
            val sysBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            topBar.setPadding(sysBars.left, sysBars.top, sysBars.right, topBar.paddingBottom)
            bottomBar.setPadding(sysBars.left + bottomBar.paddingLeft, bottomBar.paddingTop, sysBars.right + bottomBar.paddingRight, sysBars.bottom + bottomBar.paddingTop)
            insets
        }

        dbHelper = DataHelper(this)
        session = SessionManager(this)

        userId = intent.getIntExtra("USER_ID", -1)
        if (userId == -1) {
            userId = session.getUserId()
        }
        if (userId != -1) {
            val defaultAcc = dbHelper.ensureDefaultAccount(userId)
            val savedAcc = session.getSelectedAccountId()
            selectedAccountId = if (savedAcc == 0 || dbHelper.getAccounts(userId).any { it.id == savedAcc }) {
                savedAcc
            } else {
                defaultAcc.id
            }
        }

        bindViews()
        setupRecycler()
        setupToolbarActions()
        setupFilterPills()
        setupBottomActions()
    }

    private fun bindViews() {
        tvAccountTitle = findViewById(R.id.tvAccountTitle)
        tvPeriodBanner = findViewById(R.id.tvPeriodBanner)
        btnPrevPeriod = findViewById(R.id.btnPrevPeriod)
        btnNextPeriod = findViewById(R.id.btnNextPeriod)
        tvTotalCashIn = findViewById(R.id.tvTotalCashIn)
        tvTotalCashOut = findViewById(R.id.tvTotalCashOut)
        tvBalance = findViewById(R.id.tvBalance)
        pbSpendingRatio = findViewById(R.id.pbSpendingRatio)
        tvRatioHint = findViewById(R.id.tvRatioHint)
        tvEntryCount = findViewById(R.id.tvEntryCount)
        layoutSearch = findViewById(R.id.layoutSearch)
        etSearch = findViewById(R.id.etSearch)
        layoutEmptyState = findViewById(R.id.layoutEmptyState)
        rvEntries = findViewById(R.id.rvEntries)

        pillAll = findViewById(R.id.pillAll)
        pillDaily = findViewById(R.id.pillDaily)
        pillWeekly = findViewById(R.id.pillWeekly)
        pillMonthly = findViewById(R.id.pillMonthly)
        pillYearly = findViewById(R.id.pillYearly)
    }

    private fun setupRecycler() {
        adapter = CashBookAdapter(
            onItemClick = { entry -> openEntryEditor(entry) },
            onItemLongClick = { entry -> showEntryActions(entry) }
        )
        rvEntries.layoutManager = LinearLayoutManager(this)
        rvEntries.adapter = adapter
    }

    private fun setupToolbarActions() {
        findViewById<LinearLayout>(R.id.layoutAccountPicker).setOnClickListener {
            showAccountDropdown()
        }

        findViewById<ImageButton>(R.id.btnReport).setOnClickListener {
            CashBookDialogs.showSummaryDialog(
                this,
                "${tvAccountTitle.text} — ${tvPeriodBanner.text}",
                currentFilteredEntries,
                session.getCurrencySymbol()
            )
        }

        findViewById<ImageButton>(R.id.btnSearch).setOnClickListener {
            if (layoutSearch.visibility == View.VISIBLE) {
                layoutSearch.visibility = View.GONE
                etSearch.setText("")
            } else {
                layoutSearch.visibility = View.VISIBLE
                etSearch.requestFocus()
            }
        }

        findViewById<TextView>(R.id.btnClearSearch).setOnClickListener {
            etSearch.setText("")
            layoutSearch.visibility = View.GONE
        }

        etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
            override fun afterTextChanged(s: Editable?) {
                searchQuery = s?.toString()?.trim().orEmpty()
                refreshLedger()
            }
        })

        findViewById<ImageButton>(R.id.btnMore).setOnClickListener { anchor ->
            val currency = session.getCurrencySymbol()
            val popup = PopupMenu(this, anchor)
            popup.menu.add(0, 1, 0, "Wallet Balances")
            popup.menu.add(0, 2, 1, "Manage Wallets")
            popup.menu.add(0, 3, 2, "Transfer Funds")
            popup.menu.add(0, 4, 3, "Currency Settings")
            popup.menu.add(0, 5, 4, "Backup & Restore")
            popup.menu.add(0, 6, 5, "Trash Bin")
            popup.menu.add(0, 7, 6, "Sign Out")
            popup.setOnMenuItemClickListener { item ->
                when (item.itemId) {
                    1 -> {
                        CashBookDialogs.showAccountSummaryDialog(this, dbHelper, userId, currency)
                        true
                    }
                    2 -> {
                        CashBookDialogs.showAccountsManagerDialog(
                            context = this,
                            db = dbHelper,
                            userId = userId,
                            activeAccountId = selectedAccountId,
                            onAccountSelected = { newId ->
                                selectedAccountId = newId
                                session.setSelectedAccountId(newId)
                                refreshLedger()
                            },
                            onChanged = { refreshLedger() }
                        )
                        true
                    }
                    3 -> {
                        CashBookDialogs.showTransferDialog(this, dbHelper, userId) { refreshLedger() }
                        true
                    }
                    4 -> {
                        CashBookDialogs.showSettingsDialog(this, session) { refreshLedger() }
                        true
                    }
                    5 -> {
                        CashBookDialogs.showBackupRestoreDialog(this, dbHelper, userId) { refreshLedger() }
                        true
                    }
                    6 -> {
                        CashBookDialogs.showDeletedTransactionsDialog(this, dbHelper, userId, currency) { refreshLedger() }
                        true
                    }
                    7 -> { logout(); true }
                    else -> false
                }
            }
            popup.show()
        }
    }

    private fun setupFilterPills() {
        pillAll.setOnClickListener { setFilterMode(FilterMode.ALL) }
        pillDaily.setOnClickListener { setFilterMode(FilterMode.DAILY) }
        pillWeekly.setOnClickListener { setFilterMode(FilterMode.WEEKLY) }
        pillMonthly.setOnClickListener { setFilterMode(FilterMode.MONTHLY) }
        pillYearly.setOnClickListener { setFilterMode(FilterMode.YEARLY) }

        btnPrevPeriod.setOnClickListener { shiftPeriod(-1) }
        btnNextPeriod.setOnClickListener { shiftPeriod(1) }

        tvPeriodBanner.setOnClickListener {
            if (filterMode != FilterMode.ALL) {
                CashBookDialogs.showCalendarPicker(this, anchorCal) { picked ->
                    anchorCal = picked
                    refreshLedger()
                }
            }
        }
    }

    private fun setFilterMode(mode: FilterMode) {
        filterMode = mode
        val pills = listOf(
            FilterMode.ALL to pillAll,
            FilterMode.DAILY to pillDaily,
            FilterMode.WEEKLY to pillWeekly,
            FilterMode.MONTHLY to pillMonthly,
            FilterMode.YEARLY to pillYearly
        )
        pills.forEach { (m, view) ->
            if (m == mode) {
                view.setBackgroundResource(R.drawable.bg_filter_pill_selected)
                view.setTextColor(getColor(R.color.white))
                view.setTypeface(null, android.graphics.Typeface.BOLD)
            } else {
                view.setBackgroundResource(R.drawable.bg_filter_pill_unselected)
                view.setTextColor(getColor(R.color.cb_text_primary))
                view.setTypeface(null, android.graphics.Typeface.NORMAL)
            }
        }
        val showArrows = mode != FilterMode.ALL
        btnPrevPeriod.visibility = if (showArrows) View.VISIBLE else View.GONE
        btnNextPeriod.visibility = if (showArrows) View.VISIBLE else View.GONE
        refreshLedger()
    }

    private fun shiftPeriod(delta: Int) {
        when (filterMode) {
            FilterMode.DAILY -> anchorCal.add(Calendar.DAY_OF_MONTH, delta)
            FilterMode.WEEKLY -> anchorCal.add(Calendar.WEEK_OF_YEAR, delta)
            FilterMode.MONTHLY -> anchorCal.add(Calendar.MONTH, delta)
            FilterMode.YEARLY -> anchorCal.add(Calendar.YEAR, delta)
            FilterMode.ALL -> return
        }
        refreshLedger()
    }

    private fun setupBottomActions() {
        findViewById<MaterialButton>(R.id.btnCashIn).setOnClickListener {
            openAddEntry(DataHelper.TYPE_IN)
        }
        findViewById<MaterialButton>(R.id.btnCashOut).setOnClickListener {
            openAddEntry(DataHelper.TYPE_OUT)
        }
    }

    private fun showAccountDropdown() {
        val accounts = dbHelper.getAccounts(userId)
        val items = mutableListOf<String>()
        items.add("All Wallets")
        accounts.forEach { items.add(it.name) }
        items.add("+ Manage Wallets")

        AlertDialog.Builder(this)
            .setTitle("Select Wallet")
            .setItems(items.toTypedArray()) { _, which ->
                when (which) {
                    0 -> {
                        selectedAccountId = 0
                        session.setSelectedAccountId(0)
                        refreshLedger()
                    }
                    items.lastIndex -> {
                        CashBookDialogs.showAccountsManagerDialog(
                            context = this,
                            db = dbHelper,
                            userId = userId,
                            activeAccountId = selectedAccountId,
                            onAccountSelected = { newId ->
                                selectedAccountId = newId
                                session.setSelectedAccountId(newId)
                                refreshLedger()
                            },
                            onChanged = { refreshLedger() }
                        )
                    }
                    else -> {
                        val acc = accounts[which - 1]
                        selectedAccountId = acc.id
                        session.setSelectedAccountId(acc.id)
                        refreshLedger()
                    }
                }
            }
            .show()
    }

    private fun openAddEntry(type: String) {
        val accountIdForNew = if (selectedAccountId > 0) selectedAccountId else dbHelper.ensureDefaultAccount(userId).id
        val intent = Intent(this, AddExpenseActivity::class.java).apply {
            putExtra("USER_ID", userId)
            putExtra("ACCOUNT_ID", accountIdForNew)
            putExtra("ENTRY_TYPE", type)
        }
        startActivity(intent)
    }

    private fun openEntryEditor(entry: CashBookEntry) {
        val intent = Intent(this, AddExpenseActivity::class.java).apply {
            putExtra("USER_ID", userId)
            putExtra("ACCOUNT_ID", entry.accountId)
            putExtra("ENTRY_TYPE", entry.type)
            putExtra("ENTRY_ID", entry.id)
        }
        startActivity(intent)
    }

    private fun showEntryActions(entry: CashBookEntry) {
        val options = arrayOf("Edit Transaction", "Move to Trash Bin")
        AlertDialog.Builder(this)
            .setTitle(entry.note.ifBlank { entry.title })
            .setItems(options) { _, which ->
                when (which) {
                    0 -> openEntryEditor(entry)
                    1 -> {
                        if (dbHelper.softDeleteEntry(entry.id)) {
                            Toast.makeText(this, "Moved to Trash Bin", Toast.LENGTH_SHORT).show()
                            refreshLedger()
                        }
                    }
                }
            }
            .show()
    }

    private fun logout() {
        session.logoutUser()
        val intent = Intent(this, MainActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        startActivity(intent)
        finish()
    }

    override fun onResume() {
        super.onResume()
        refreshLedger()
    }

    private fun refreshLedger() {
        if (userId == -1) return

        val accounts = dbHelper.getAccounts(userId)
        val activeAccount = accounts.firstOrNull { it.id == selectedAccountId }
        val showingAll = selectedAccountId == 0

        tvAccountTitle.text = when {
            showingAll -> "All Wallets"
            activeAccount != null -> if (activeAccount.name == "Cash Book") "My Wallet" else activeAccount.name
            else -> "My Wallet"
        }

        val queryAccountId = if (showingAll) null else activeAccount?.id
        val allEntries = dbHelper.getEntries(userId = userId, accountId = queryAccountId, includeDeleted = false)

        val (bannerText, dateFiltered) = filterByPeriod(allEntries)
        tvPeriodBanner.text = bannerText

        val filtered = if (searchQuery.isBlank()) {
            dateFiltered
        } else {
            val q = searchQuery.lowercase(Locale.getDefault())
            dateFiltered.filter { e ->
                e.note.lowercase(Locale.getDefault()).contains(q) ||
                    e.title.lowercase(Locale.getDefault()).contains(q) ||
                    e.category.lowercase(Locale.getDefault()).contains(q) ||
                    e.date.lowercase(Locale.getDefault()).contains(q) ||
                    e.accountName.lowercase(Locale.getDefault()).contains(q) ||
                    e.amount.toString().contains(q)
            }
        }
        currentFilteredEntries = filtered

        val currency = session.getCurrencySymbol()
        adapter.submitList(filtered, currency, showingAll)
        layoutEmptyState.visibility = if (filtered.isEmpty()) View.VISIBLE else View.GONE
        tvEntryCount.text = if (filtered.size == 1) "1 entry" else "${filtered.size} entries"

        val totalIn = filtered.filter { it.type == DataHelper.TYPE_IN }.sumOf { it.amount }
        val totalOut = filtered.filter { it.type != DataHelper.TYPE_IN }.sumOf { it.amount }
        val balance = totalIn - totalOut

        tvTotalCashIn.text = CashBookDialogs.formatMoney(totalIn, currency)
        tvTotalCashOut.text = CashBookDialogs.formatMoney(totalOut, currency)
        tvBalance.text = if (balance < 0) {
            "−${CashBookDialogs.formatMoney(-balance, currency)}"
        } else {
            CashBookDialogs.formatMoney(balance, currency)
        }

        when {
            totalIn <= 0.0 && totalOut <= 0.0 -> {
                pbSpendingRatio.progress = 0
                tvRatioHint.text = "Add transactions to see your spending ratio"
            }
            totalIn <= 0.0 -> {
                pbSpendingRatio.progress = 100
                tvRatioHint.text = "No income recorded for this period"
            }
            else -> {
                val pct = ((totalOut / totalIn) * 100).toInt().coerceIn(0, 100)
                pbSpendingRatio.progress = pct
                val savedPct = (100 - pct).coerceAtLeast(0)
                tvRatioHint.text = "$pct% of income spent • $savedPct% saved"
            }
        }
    }

    private fun filterByPeriod(entries: List<CashBookEntry>): Pair<String, List<CashBookEntry>> {
        return when (filterMode) {
            FilterMode.ALL -> "All Time" to entries
            FilterMode.DAILY -> {
                val targetIso = isoDateFmt.format(anchorCal.time)
                val label = displayDayFmt.format(anchorCal.time)
                label to entries.filter { it.date == targetIso }
            }
            FilterMode.WEEKLY -> {
                val start = (anchorCal.clone() as Calendar).apply {
                    firstDayOfWeek = Calendar.MONDAY
                    set(Calendar.DAY_OF_WEEK, Calendar.MONDAY)
                }
                val end = (start.clone() as Calendar).apply {
                    add(Calendar.DAY_OF_MONTH, 6)
                }
                val startIso = isoDateFmt.format(start.time)
                val endIso = isoDateFmt.format(end.time)
                val label = "${displayShortDayFmt.format(start.time)} – ${displayDayFmt.format(end.time)}"
                label to entries.filter { it.date in startIso..endIso }
            }
            FilterMode.MONTHLY -> {
                val prefix = SimpleDateFormat("yyyy-MM", Locale.US).format(anchorCal.time)
                val label = displayMonthFmt.format(anchorCal.time)
                label to entries.filter { it.date.startsWith(prefix) }
            }
            FilterMode.YEARLY -> {
                val prefix = displayYearFmt.format(anchorCal.time)
                prefix to entries.filter { it.date.startsWith(prefix) }
            }
        }
    }
}

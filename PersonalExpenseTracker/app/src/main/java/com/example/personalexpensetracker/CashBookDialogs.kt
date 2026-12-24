package com.example.personalexpensetracker

import android.app.DatePickerDialog
import android.content.Context
import android.content.Intent
import android.text.Editable
import android.text.InputType
import android.text.TextWatcher
import android.view.Gravity
import android.widget.ArrayAdapter
import android.widget.EditText
import android.widget.LinearLayout
import android.widget.ScrollView
import android.widget.Spinner
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import java.io.File
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

object CashBookDialogs {

    private val amtFmt = DecimalFormat("#,##0.##")

    fun formatMoney(amount: Double, currency: String): String = "$currency${amtFmt.format(amount)}"

    fun showSummaryDialog(
        context: Context,
        title: String,
        entries: List<CashBookEntry>,
        currency: String
    ) {
        val totalIn = entries.filter { it.type == DataHelper.TYPE_IN }.sumOf { it.amount }
        val totalOut = entries.filter { it.type != DataHelper.TYPE_IN }.sumOf { it.amount }
        val balance = totalIn - totalOut

        val byCategory = entries
            .groupBy {
                val kind = if (it.type == DataHelper.TYPE_IN) "Income" else "Expense"
                "$kind • ${it.category.ifBlank { kind }}"
            }
            .mapValues { (_, list) -> list.sumOf { it.amount } }
            .entries.sortedByDescending { it.value }

        val sb = StringBuilder().apply {
            appendLine("Transactions: ${entries.size}")
            appendLine("Total Income:  ${formatMoney(totalIn, currency)}")
            appendLine("Total Expense: ${formatMoney(totalOut, currency)}")
            appendLine("Net Balance:   ${formatMoney(balance, currency)}")
            if (byCategory.isNotEmpty()) {
                appendLine()
                appendLine("Category Breakdown:")
                byCategory.forEach { (k, v) ->
                    appendLine("• $k — ${formatMoney(v, currency)}")
                }
            }
        }
        val reportText = sb.toString().trim()

        AlertDialog.Builder(context)
            .setTitle(title)
            .setMessage(reportText)
            .setPositiveButton("Close", null)
            .setNeutralButton("Share") { _, _ ->
                val share = Intent(Intent.ACTION_SEND).apply {
                    type = "text/plain"
                    putExtra(Intent.EXTRA_SUBJECT, title)
                    putExtra(Intent.EXTRA_TEXT, "$title\n\n$reportText")
                }
                context.startActivity(Intent.createChooser(share, "Share Report"))
            }
            .show()
    }

    fun showAccountSummaryDialog(
        context: Context,
        db: DataHelper,
        userId: Int,
        currency: String
    ) {
        val summaries = db.getAccountSummaries(userId)
        val sb = StringBuilder()
        var grandIn = 0.0
        var grandOut = 0.0
        summaries.forEach { s ->
            grandIn += s.totalIn
            grandOut += s.totalOut
            val name = if (s.account.name == "Cash Book") "My Wallet" else s.account.name
            sb.appendLine(name)
            sb.appendLine("  Income: ${formatMoney(s.totalIn, currency)}  |  Expense: ${formatMoney(s.totalOut, currency)}")
            sb.appendLine("  Balance: ${formatMoney(s.balance, currency)}")
            sb.appendLine()
        }
        sb.appendLine("----------------------")
        sb.appendLine("Combined Balance: ${formatMoney(grandIn - grandOut, currency)}")

        AlertDialog.Builder(context)
            .setTitle("Wallet Balances")
            .setMessage(sb.toString().trim())
            .setPositiveButton("Close", null)
            .show()
    }

    fun showAccountsManagerDialog(
        context: Context,
        db: DataHelper,
        userId: Int,
        activeAccountId: Int,
        onAccountSelected: (Int) -> Unit,
        onChanged: () -> Unit
    ) {
        val accounts = db.getAccounts(userId)
        val labels = accounts.map { acc ->
            val display = if (acc.name == "Cash Book") "My Wallet" else acc.name
            if (acc.id == activeAccountId) "$display (Active)" else display
        }.toTypedArray()

        AlertDialog.Builder(context)
            .setTitle("Manage Wallets")
            .setItems(labels) { _, which ->
                val chosen = accounts[which]
                val displayName = if (chosen.name == "Cash Book") "My Wallet" else chosen.name
                val actions = arrayOf("Switch to wallet", "Rename", "Delete")
                AlertDialog.Builder(context)
                    .setTitle(displayName)
                    .setItems(actions) { _, act ->
                        when (act) {
                            0 -> onAccountSelected(chosen.id)
                            1 -> promptTextDialog(context, "Rename Wallet", "Wallet name", displayName) { newName ->
                                if (db.renameAccount(chosen.id, newName)) {
                                    Toast.makeText(context, "Wallet renamed", Toast.LENGTH_SHORT).show()
                                    onChanged()
                                }
                            }
                            2 -> {
                                if (accounts.size <= 1) {
                                    Toast.makeText(context, "At least one wallet is required", Toast.LENGTH_SHORT).show()
                                } else {
                                    AlertDialog.Builder(context)
                                        .setTitle("Delete $displayName?")
                                        .setMessage("All transactions in this wallet will also be deleted.")
                                        .setPositiveButton("Delete") { _, _ ->
                                            if (db.deleteAccount(userId, chosen.id)) {
                                                val fallback = db.ensureDefaultAccount(userId).id
                                                onAccountSelected(fallback)
                                                onChanged()
                                            }
                                        }
                                        .setNegativeButton("Cancel", null)
                                        .show()
                                }
                            }
                        }
                    }
                    .show()
            }
            .setPositiveButton("+ New Wallet") { _, _ ->
                promptTextDialog(context, "New Wallet", "e.g. Bank, Savings, Travel", "") { name ->
                    val newId = db.addAccount(userId, name)
                    if (newId > 0) {
                        Toast.makeText(context, "Created $name", Toast.LENGTH_SHORT).show()
                        onAccountSelected(newId)
                        onChanged()
                    }
                }
            }
            .setNegativeButton("Close", null)
            .show()
    }

    fun showTransferDialog(
        context: Context,
        db: DataHelper,
        userId: Int,
        onTransferred: () -> Unit
    ) {
        val accounts = db.getAccounts(userId)
        if (accounts.size < 2) {
            AlertDialog.Builder(context)
                .setTitle("Transfer Funds")
                .setMessage("Create at least 2 wallets (from Manage Wallets) to transfer funds between them.")
                .setPositiveButton("OK", null)
                .show()
            return
        }

        val names = accounts.map { if (it.name == "Cash Book") "My Wallet" else it.name }
        val container = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 8)
        }
        val fromLabel = TextView(context).apply { text = "From Wallet" }
        val spFrom = Spinner(context).apply {
            adapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, names)
        }
        val toLabel = TextView(context).apply {
            text = "To Wallet"
            setPadding(0, 16, 0, 0)
        }
        val spTo = Spinner(context).apply {
            adapter = ArrayAdapter(context, android.R.layout.simple_spinner_dropdown_item, names)
            setSelection(1)
        }
        val etAmount = EditText(context).apply {
            hint = "Amount"
            inputType = InputType.TYPE_CLASS_NUMBER or InputType.TYPE_NUMBER_FLAG_DECIMAL
        }
        val etNote = EditText(context).apply {
            hint = "Note (optional)"
        }
        container.addView(fromLabel)
        container.addView(spFrom)
        container.addView(toLabel)
        container.addView(spTo)
        container.addView(etAmount)
        container.addView(etNote)

        AlertDialog.Builder(context)
            .setTitle("Transfer Funds")
            .setView(container)
            .setPositiveButton("Transfer") { _, _ ->
                val from = accounts[spFrom.selectedItemPosition]
                val to = accounts[spTo.selectedItemPosition]
                val amt = etAmount.text.toString().trim().toDoubleOrNull()
                if (from.id == to.id) {
                    Toast.makeText(context, "Select two different wallets", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                if (amt == null || amt <= 0) {
                    Toast.makeText(context, "Enter a valid amount", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                val now = Date()
                val dateStr = SimpleDateFormat("yyyy-MM-dd", Locale.US).format(now)
                val timeStr = SimpleDateFormat("hh:mm a", Locale.US).format(now)
                if (db.transferBetweenAccounts(userId, from, to, amt, dateStr, timeStr, etNote.text.toString().trim())) {
                    Toast.makeText(context, "Transfer recorded", Toast.LENGTH_SHORT).show()
                    onTransferred()
                }
            }
            .setNegativeButton("Cancel", null)
            .show()
    }

    fun showNotebookDialog(context: Context, db: DataHelper, userId: Int) {
        val notes = db.getNotes(userId)
        val labels = if (notes.isEmpty()) {
            arrayOf("No notes yet — tap + New Note")
        } else {
            notes.map { it.title.ifBlank { it.content.take(30) } }.toTypedArray()
        }

        AlertDialog.Builder(context)
            .setTitle("Finance Notes")
            .setItems(labels) { _, which ->
                if (notes.isNotEmpty()) {
                    showNoteEditorDialog(context, db, userId, notes[which])
                }
            }
            .setPositiveButton("+ New Note") { _, _ ->
                showNoteEditorDialog(context, db, userId, null)
            }
            .setNegativeButton("Close", null)
            .show()
    }

    private fun showNoteEditorDialog(context: Context, db: DataHelper, userId: Int, existing: NoteItem?) {
        val container = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 8)
        }
        val etTitle = EditText(context).apply {
            hint = "Title"
            setText(existing?.title ?: "")
        }
        val etContent = EditText(context).apply {
            hint = "Write your note..."
            minLines = 4
            gravity = Gravity.TOP or Gravity.START
            setText(existing?.content ?: "")
        }
        container.addView(etTitle)
        container.addView(etContent)

        val builder = AlertDialog.Builder(context)
            .setTitle(if (existing == null) "New Note" else "Edit Note")
            .setView(container)
            .setPositiveButton("Save") { _, _ ->
                val t = etTitle.text.toString().trim()
                val c = etContent.text.toString().trim()
                if (t.isNotEmpty() || c.isNotEmpty()) {
                    db.saveNote(userId, existing?.id, t.ifBlank { "Note" }, c)
                    Toast.makeText(context, "Note saved", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Cancel", null)

        if (existing != null) {
            builder.setNeutralButton("Delete") { _, _ ->
                db.deleteNote(existing.id)
                Toast.makeText(context, "Note deleted", Toast.LENGTH_SHORT).show()
            }
        }
        builder.show()
    }

    fun showCalendarPicker(context: Context, currentCal: Calendar, onDatePicked: (Calendar) -> Unit) {
        DatePickerDialog(
            context,
            { _, year, month, day ->
                val cal = Calendar.getInstance().apply {
                    set(Calendar.YEAR, year)
                    set(Calendar.MONTH, month)
                    set(Calendar.DAY_OF_MONTH, day)
                }
                onDatePicked(cal)
            },
            currentCal.get(Calendar.YEAR),
            currentCal.get(Calendar.MONTH),
            currentCal.get(Calendar.DAY_OF_MONTH)
        ).show()
    }

    fun showCashCalculatorDialog(context: Context, currency: String) {
        val denoms = listOf(2000, 500, 200, 100, 50, 20, 10, 5, 2, 1)
        val scroll = ScrollView(context)
        val root = LinearLayout(context).apply {
            orientation = LinearLayout.VERTICAL
            setPadding(48, 24, 48, 16)
        }
        val tvTotal = TextView(context).apply {
            text = "Total Cash: ${formatMoney(0.0, currency)}"
            textSize = 20f
            setTypeface(typeface, android.graphics.Typeface.BOLD)
            setTextColor(context.getColor(R.color.primary))
            setPadding(0, 0, 0, 16)
        }
        root.addView(tvTotal)

        val inputs = mutableListOf<Pair<Int, EditText>>()
        val subtotals = mutableListOf<TextView>()

        val recalc = {
            var grand = 0L
            inputs.forEachIndexed { idx, (denom, edit) ->
                val count = edit.text.toString().trim().toLongOrNull() ?: 0L
                val sub = denom * count
                grand += sub
                subtotals[idx].text = "= ${formatMoney(sub.toDouble(), currency)}"
            }
            tvTotal.text = "Total Cash: ${formatMoney(grand.toDouble(), currency)}"
        }

        denoms.forEach { d ->
            val row = LinearLayout(context).apply {
                orientation = LinearLayout.HORIZONTAL
                gravity = Gravity.CENTER_VERTICAL
                setPadding(0, 4, 0, 4)
            }
            val label = TextView(context).apply {
                text = "$currency$d  ×"
                textSize = 15f
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1f)
            }
            val input = EditText(context).apply {
                hint = "0"
                inputType = InputType.TYPE_CLASS_NUMBER
                gravity = Gravity.CENTER
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 0.9f)
            }
            val sub = TextView(context).apply {
                text = "= ${formatMoney(0.0, currency)}"
                textSize = 14f
                gravity = Gravity.END
                layoutParams = LinearLayout.LayoutParams(0, LinearLayout.LayoutParams.WRAP_CONTENT, 1.3f)
            }
            input.addTextChangedListener(object : TextWatcher {
                override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) {}
                override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {}
                override fun afterTextChanged(s: Editable?) { recalc() }
            })
            row.addView(label)
            row.addView(input)
            row.addView(sub)
            root.addView(row)
            inputs.add(d to input)
            subtotals.add(sub)
        }
        scroll.addView(root)

        AlertDialog.Builder(context)
            .setTitle("Note Counter")
            .setView(scroll)
            .setPositiveButton("Close", null)
            .show()
    }

    fun showBackupRestoreDialog(
        context: Context,
        db: DataHelper,
        userId: Int,
        onRestored: () -> Unit
    ) {
        val backupFile = File(context.getExternalFilesDir(null) ?: context.filesDir, "expensetracker_backup_u$userId.json")
        val options = arrayOf("Create Local Backup", "Restore Last Backup", "Share Backup JSON")
        AlertDialog.Builder(context)
            .setTitle("Backup & Restore")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> {
                        try {
                            val json = db.exportBackupJson(userId)
                            backupFile.writeText(json)
                            Toast.makeText(context, "Backup saved: ${backupFile.name}", Toast.LENGTH_LONG).show()
                        } catch (e: Exception) {
                            Toast.makeText(context, "Backup failed: ${e.message}", Toast.LENGTH_LONG).show()
                        }
                    }
                    1 -> {
                        if (!backupFile.exists()) {
                            Toast.makeText(context, "No local backup found yet", Toast.LENGTH_SHORT).show()
                            return@setItems
                        }
                        try {
                            val count = db.restoreBackupJson(userId, backupFile.readText())
                            Toast.makeText(context, "Restored $count entries", Toast.LENGTH_LONG).show()
                            onRestored()
                        } catch (e: Exception) {
                            Toast.makeText(context, "Restore failed: ${e.message}", Toast.LENGTH_LONG).show()
                        }
                    }
                    2 -> {
                        try {
                            val json = db.exportBackupJson(userId)
                            val share = Intent(Intent.ACTION_SEND).apply {
                                type = "text/plain"
                                putExtra(Intent.EXTRA_SUBJECT, "ExpenseTracker Backup")
                                putExtra(Intent.EXTRA_TEXT, json)
                            }
                            context.startActivity(Intent.createChooser(share, "Share Backup"))
                        } catch (e: Exception) {
                            Toast.makeText(context, "Export failed: ${e.message}", Toast.LENGTH_LONG).show()
                        }
                    }
                }
            }
            .setNegativeButton("Close", null)
            .show()
    }

    fun showSettingsDialog(context: Context, session: SessionManager, onChanged: () -> Unit) {
        val currencies = arrayOf("₹  (INR)", "$  (USD)", "€  (EUR)", "£  (GBP)", "¥  (JPY)")
        val symbols = arrayOf("₹", "$", "€", "£", "¥")
        val currentIdx = symbols.indexOf(session.getCurrencySymbol()).coerceAtLeast(0)

        AlertDialog.Builder(context)
            .setTitle("Currency Settings")
            .setSingleChoiceItems(currencies, currentIdx) { dialog, which ->
                session.setCurrencySymbol(symbols[which])
                Toast.makeText(context, "Currency set to ${symbols[which]}", Toast.LENGTH_SHORT).show()
                onChanged()
                dialog.dismiss()
            }
            .setNegativeButton("Close", null)
            .show()
    }

    fun showDeletedTransactionsDialog(
        context: Context,
        db: DataHelper,
        userId: Int,
        currency: String,
        onChanged: () -> Unit
    ) {
        val deleted = db.getEntries(userId = userId, accountId = null, onlyDeleted = true)
        if (deleted.isEmpty()) {
            AlertDialog.Builder(context)
                .setTitle("Trash Bin")
                .setMessage("No deleted transactions.")
                .setPositiveButton("OK", null)
                .show()
            return
        }

        val labels = deleted.map { e ->
            val sign = if (e.type == DataHelper.TYPE_IN) "+" else "−"
            "${e.date} • ${e.note.ifBlank { e.title }} ($sign${formatMoney(e.amount, currency)})"
        }.toTypedArray()

        AlertDialog.Builder(context)
            .setTitle("Trash Bin (${deleted.size})")
            .setItems(labels) { _, which ->
                val item = deleted[which]
                AlertDialog.Builder(context)
                    .setTitle(item.note.ifBlank { item.title })
                    .setMessage("Amount: ${formatMoney(item.amount, currency)}\nDate: ${item.date}")
                    .setPositiveButton("Restore") { _, _ ->
                        db.restoreEntry(item.id)
                        Toast.makeText(context, "Transaction restored", Toast.LENGTH_SHORT).show()
                        onChanged()
                    }
                    .setNegativeButton("Delete Forever") { _, _ ->
                        db.deleteEntryPermanently(item.id)
                        Toast.makeText(context, "Permanently deleted", Toast.LENGTH_SHORT).show()
                        onChanged()
                    }
                    .setNeutralButton("Cancel", null)
                    .show()
            }
            .setNegativeButton("Close", null)
            .show()
    }

    fun showHelpDialog(context: Context) {
        AlertDialog.Builder(context)
            .setTitle("ExpenseTracker Help")
            .setMessage(
                "• Tap + Income (emerald) or − Expense (rose) to record a transaction.\n" +
                    "• Use All, Daily, Weekly, Monthly, or Yearly chips to view specific periods.\n" +
                    "• Tap your wallet name (My Wallet ▾) to switch wallets or create new ones.\n" +
                    "• Tap any card to edit it, or long-press to move it to Trash Bin.\n" +
                    "• Open the menu (☰) for Period Overview, Wallet Balances, Transfers, Notes, Note Counter, and Backup."
            )
            .setPositiveButton("Got it", null)
            .show()
    }

    private fun promptTextDialog(
        context: Context,
        title: String,
        hint: String,
        prefill: String,
        onSave: (String) -> Unit
    ) {
        val input = EditText(context).apply {
            this.hint = hint
            setText(prefill)
            setPadding(48, 28, 48, 24)
        }
        AlertDialog.Builder(context)
            .setTitle(title)
            .setView(input)
            .setPositiveButton("Save") { _, _ ->
                val text = input.text.toString().trim()
                if (text.isNotEmpty()) onSave(text)
            }
            .setNegativeButton("Cancel", null)
            .show()
    }
}

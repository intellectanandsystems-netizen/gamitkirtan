package com.example.personalexpensetracker

import android.content.ContentValues
import android.content.Context
import android.database.Cursor
import android.database.sqlite.SQLiteDatabase
import android.database.sqlite.SQLiteOpenHelper
import org.json.JSONArray
import org.json.JSONObject
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class DataHelper(context: Context) : SQLiteOpenHelper(context, DATABASE_NAME, null, DATABASE_VERSION) {

    companion object {
        private const val DATABASE_NAME = "ExpenseTracker.db"
        private const val DATABASE_VERSION = 2

        const val TYPE_IN = "IN"
        const val TYPE_OUT = "OUT"

        // Users Table
        private const val TABLE_USERS = "users"
        private const val COLUMN_USER_ID = "id"
        private const val COLUMN_USERNAME = "username"
        private const val COLUMN_EMAIL = "email"
        private const val COLUMN_PASSWORD = "password"

        // Expenses / Cash Book Entries Table
        private const val TABLE_EXPENSES = "expenses"
        private const val COLUMN_EXPENSE_ID = "id"
        private const val COLUMN_EXPENSE_USER_ID = "user_id"
        private const val COLUMN_EXPENSE_TITLE = "title"
        private const val COLUMN_EXPENSE_AMOUNT = "amount"
        private const val COLUMN_EXPENSE_CATEGORY = "category"
        private const val COLUMN_EXPENSE_DATE = "date"
        private const val COLUMN_EXPENSE_NOTE = "note"
        private const val COLUMN_EXPENSE_TYPE = "type"
        private const val COLUMN_EXPENSE_TIME = "time"
        private const val COLUMN_EXPENSE_ACCOUNT_ID = "account_id"
        private const val COLUMN_EXPENSE_TIMESTAMP = "timestamp"
        private const val COLUMN_EXPENSE_BILL_URI = "bill_uri"
        private const val COLUMN_EXPENSE_ITEMS_JSON = "items_json"
        private const val COLUMN_EXPENSE_IS_DELETED = "is_deleted"

        // Accounts Table
        private const val TABLE_ACCOUNTS = "accounts"
        private const val COLUMN_ACCOUNT_ID = "id"
        private const val COLUMN_ACCOUNT_USER_ID = "user_id"
        private const val COLUMN_ACCOUNT_NAME = "name"
        private const val COLUMN_ACCOUNT_CREATED_AT = "created_at"

        // Notebook Table
        private const val TABLE_NOTES = "notes"
        private const val COLUMN_NOTE_ID = "id"
        private const val COLUMN_NOTE_USER_ID = "user_id"
        private const val COLUMN_NOTE_TITLE = "title"
        private const val COLUMN_NOTE_CONTENT = "content"
        private const val COLUMN_NOTE_UPDATED_AT = "updated_at"

        // Transaction Names (Quick Presets) Table
        private const val TABLE_TX_NAMES = "transaction_names"
        private const val COLUMN_TX_NAME_ID = "id"
        private const val COLUMN_TX_NAME_USER_ID = "user_id"
        private const val COLUMN_TX_NAME_LABEL = "name"
        private const val COLUMN_TX_NAME_TYPE = "type"
    }

    override fun onCreate(db: SQLiteDatabase?) {
        db?.execSQL(
            "CREATE TABLE IF NOT EXISTS $TABLE_USERS (" +
                "$COLUMN_USER_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$COLUMN_USERNAME TEXT, " +
                "$COLUMN_EMAIL TEXT UNIQUE, " +
                "$COLUMN_PASSWORD TEXT)"
        )

        db?.execSQL(
            "CREATE TABLE IF NOT EXISTS $TABLE_ACCOUNTS (" +
                "$COLUMN_ACCOUNT_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$COLUMN_ACCOUNT_USER_ID INTEGER, " +
                "$COLUMN_ACCOUNT_NAME TEXT, " +
                "$COLUMN_ACCOUNT_CREATED_AT INTEGER DEFAULT 0)"
        )

        db?.execSQL(
            "CREATE TABLE IF NOT EXISTS $TABLE_EXPENSES (" +
                "$COLUMN_EXPENSE_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$COLUMN_EXPENSE_USER_ID INTEGER, " +
                "$COLUMN_EXPENSE_TITLE TEXT, " +
                "$COLUMN_EXPENSE_AMOUNT REAL, " +
                "$COLUMN_EXPENSE_CATEGORY TEXT, " +
                "$COLUMN_EXPENSE_DATE TEXT, " +
                "$COLUMN_EXPENSE_NOTE TEXT, " +
                "$COLUMN_EXPENSE_TYPE TEXT DEFAULT 'OUT', " +
                "$COLUMN_EXPENSE_TIME TEXT DEFAULT '', " +
                "$COLUMN_EXPENSE_ACCOUNT_ID INTEGER DEFAULT 0, " +
                "$COLUMN_EXPENSE_TIMESTAMP INTEGER DEFAULT 0, " +
                "$COLUMN_EXPENSE_BILL_URI TEXT DEFAULT '', " +
                "$COLUMN_EXPENSE_ITEMS_JSON TEXT DEFAULT '', " +
                "$COLUMN_EXPENSE_IS_DELETED INTEGER DEFAULT 0)"
        )

        createAuxiliaryTables(db)
    }

    private fun createAuxiliaryTables(db: SQLiteDatabase?) {
        db?.execSQL(
            "CREATE TABLE IF NOT EXISTS $TABLE_ACCOUNTS (" +
                "$COLUMN_ACCOUNT_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$COLUMN_ACCOUNT_USER_ID INTEGER, " +
                "$COLUMN_ACCOUNT_NAME TEXT, " +
                "$COLUMN_ACCOUNT_CREATED_AT INTEGER DEFAULT 0)"
        )
        db?.execSQL(
            "CREATE TABLE IF NOT EXISTS $TABLE_NOTES (" +
                "$COLUMN_NOTE_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$COLUMN_NOTE_USER_ID INTEGER, " +
                "$COLUMN_NOTE_TITLE TEXT, " +
                "$COLUMN_NOTE_CONTENT TEXT, " +
                "$COLUMN_NOTE_UPDATED_AT INTEGER DEFAULT 0)"
        )
        db?.execSQL(
            "CREATE TABLE IF NOT EXISTS $TABLE_TX_NAMES (" +
                "$COLUMN_TX_NAME_ID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "$COLUMN_TX_NAME_USER_ID INTEGER, " +
                "$COLUMN_TX_NAME_LABEL TEXT, " +
                "$COLUMN_TX_NAME_TYPE TEXT DEFAULT 'OUT')"
        )
    }

    override fun onUpgrade(db: SQLiteDatabase?, oldVersion: Int, newVersion: Int) {
        if (db == null) return
        if (oldVersion < 2) {
            createAuxiliaryTables(db)
            addColumnIfMissing(db, TABLE_EXPENSES, COLUMN_EXPENSE_TYPE, "TEXT DEFAULT 'OUT'")
            addColumnIfMissing(db, TABLE_EXPENSES, COLUMN_EXPENSE_TIME, "TEXT DEFAULT ''")
            addColumnIfMissing(db, TABLE_EXPENSES, COLUMN_EXPENSE_ACCOUNT_ID, "INTEGER DEFAULT 0")
            addColumnIfMissing(db, TABLE_EXPENSES, COLUMN_EXPENSE_TIMESTAMP, "INTEGER DEFAULT 0")
            addColumnIfMissing(db, TABLE_EXPENSES, COLUMN_EXPENSE_BILL_URI, "TEXT DEFAULT ''")
            addColumnIfMissing(db, TABLE_EXPENSES, COLUMN_EXPENSE_ITEMS_JSON, "TEXT DEFAULT ''")
            addColumnIfMissing(db, TABLE_EXPENSES, COLUMN_EXPENSE_IS_DELETED, "INTEGER DEFAULT 0")
        }
    }

    private fun addColumnIfMissing(db: SQLiteDatabase, table: String, column: String, typeDef: String) {
        val cursor = db.rawQuery("PRAGMA table_info($table)", null)
        var exists = false
        while (cursor.moveToNext()) {
            if (cursor.getString(cursor.getColumnIndexOrThrow("name")) == column) {
                exists = true
                break
            }
        }
        cursor.close()
        if (!exists) {
            db.execSQL("ALTER TABLE $table ADD COLUMN $column $typeDef")
        }
    }

    // ---------------------------------------------------------
    // User Operations
    // ---------------------------------------------------------
    fun registerUser(username: String, email: String, pass: String): Boolean {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_USERNAME, username)
            put(COLUMN_EMAIL, email.trim())
            put(COLUMN_PASSWORD, pass.trim())
        }
        val result = db.insertWithOnConflict(TABLE_USERS, null, values, SQLiteDatabase.CONFLICT_IGNORE)
        if (result == -1L) {
            val updateValues = ContentValues().apply {
                put(COLUMN_USERNAME, username)
                put(COLUMN_PASSWORD, pass.trim())
            }
            val rowsUpdated = db.update(TABLE_USERS, updateValues, "$COLUMN_EMAIL = ?", arrayOf(email.trim()))
            return rowsUpdated > 0
        }
        return true
    }

    fun loginUser(email: String, pass: String): Boolean {
        val db = this.readableDatabase
        val cursor = db.query(
            TABLE_USERS,
            arrayOf(COLUMN_USER_ID),
            "$COLUMN_EMAIL = ? AND $COLUMN_PASSWORD = ?",
            arrayOf(email.trim(), pass.trim()),
            null, null, null
        )
        val isValid = cursor.count > 0
        cursor.close()
        return isValid
    }

    fun getUserId(email: String): Int {
        val db = this.readableDatabase
        var userId = -1
        val cursor = db.query(
            TABLE_USERS,
            arrayOf(COLUMN_USER_ID),
            "$COLUMN_EMAIL = ?",
            arrayOf(email.trim()),
            null, null, null
        )
        if (cursor.moveToFirst()) {
            userId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID))
        }
        cursor.close()
        return userId
    }

    // ---------------------------------------------------------
    // Account Operations
    // ---------------------------------------------------------
    fun ensureDefaultAccount(userId: Int): AccountItem {
        val existing = getAccounts(userId)
        if (existing.isNotEmpty()) {
            // Attach any legacy v1 rows with account_id = 0 to the first account
            val db = this.writableDatabase
            val cv = ContentValues().apply { put(COLUMN_EXPENSE_ACCOUNT_ID, existing.first().id) }
            db.update(
                TABLE_EXPENSES,
                cv,
                "$COLUMN_EXPENSE_USER_ID = ? AND ($COLUMN_EXPENSE_ACCOUNT_ID IS NULL OR $COLUMN_EXPENSE_ACCOUNT_ID = 0)",
                arrayOf(userId.toString())
            )
            return existing.first()
        }
        val id = addAccount(userId, "Cash Book")
        val db = this.writableDatabase
        val cv = ContentValues().apply { put(COLUMN_EXPENSE_ACCOUNT_ID, id) }
        db.update(
            TABLE_EXPENSES,
            cv,
            "$COLUMN_EXPENSE_USER_ID = ? AND ($COLUMN_EXPENSE_ACCOUNT_ID IS NULL OR $COLUMN_EXPENSE_ACCOUNT_ID = 0)",
            arrayOf(userId.toString())
        )
        return AccountItem(id, userId, "Cash Book", System.currentTimeMillis())
    }

    fun addAccount(userId: Int, name: String): Int {
        val db = this.writableDatabase
        val now = System.currentTimeMillis()
        val values = ContentValues().apply {
            put(COLUMN_ACCOUNT_USER_ID, userId)
            put(COLUMN_ACCOUNT_NAME, name.trim())
            put(COLUMN_ACCOUNT_CREATED_AT, now)
        }
        return db.insert(TABLE_ACCOUNTS, null, values).toInt()
    }

    fun renameAccount(accountId: Int, newName: String): Boolean {
        val db = this.writableDatabase
        val values = ContentValues().apply { put(COLUMN_ACCOUNT_NAME, newName.trim()) }
        return db.update(TABLE_ACCOUNTS, values, "$COLUMN_ACCOUNT_ID = ?", arrayOf(accountId.toString())) > 0
    }

    fun deleteAccount(userId: Int, accountId: Int): Boolean {
        val accounts = getAccounts(userId)
        if (accounts.size <= 1) return false
        val db = this.writableDatabase
        db.delete(TABLE_EXPENSES, "$COLUMN_EXPENSE_ACCOUNT_ID = ?", arrayOf(accountId.toString()))
        return db.delete(TABLE_ACCOUNTS, "$COLUMN_ACCOUNT_ID = ?", arrayOf(accountId.toString())) > 0
    }

    fun getAccounts(userId: Int): List<AccountItem> {
        val list = mutableListOf<AccountItem>()
        val db = this.readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_ACCOUNTS WHERE $COLUMN_ACCOUNT_USER_ID = ? ORDER BY $COLUMN_ACCOUNT_ID ASC",
            arrayOf(userId.toString())
        )
        while (cursor.moveToNext()) {
            list.add(
                AccountItem(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ACCOUNT_ID)),
                    userId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_ACCOUNT_USER_ID)),
                    name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_ACCOUNT_NAME)) ?: "Cash Book",
                    createdAt = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_ACCOUNT_CREATED_AT))
                )
            )
        }
        cursor.close()
        return list
    }

    fun getAccountSummaries(userId: Int): List<AccountSummary> {
        return getAccounts(userId).map { account ->
            val entries = getEntries(userId = userId, accountId = account.id, includeDeleted = false)
            val totalIn = entries.filter { it.type == TYPE_IN }.sumOf { it.amount }
            val totalOut = entries.filter { it.type != TYPE_IN }.sumOf { it.amount }
            AccountSummary(account, totalIn, totalOut)
        }
    }

    // ---------------------------------------------------------
    // Cash Book Entry Operations
    // ---------------------------------------------------------
    fun addEntry(
        userId: Int,
        accountId: Int,
        type: String,
        amount: Double,
        date: String,
        time: String,
        note: String,
        title: String = "",
        category: String = "",
        billUri: String = "",
        itemsJson: String = "",
        timestamp: Long = parseTimestamp(date, time)
    ): Long {
        val resolvedAccountId = if (accountId > 0) accountId else ensureDefaultAccount(userId).id
        val resolvedTitle = title.ifBlank { note.ifBlank { if (type == TYPE_IN) "Cash In" else "Cash Out" } }
        val resolvedCategory = category.ifBlank { if (type == TYPE_IN) "Income" else "Expense" }
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_EXPENSE_USER_ID, userId)
            put(COLUMN_EXPENSE_ACCOUNT_ID, resolvedAccountId)
            put(COLUMN_EXPENSE_TITLE, resolvedTitle)
            put(COLUMN_EXPENSE_AMOUNT, amount)
            put(COLUMN_EXPENSE_CATEGORY, resolvedCategory)
            put(COLUMN_EXPENSE_DATE, date)
            put(COLUMN_EXPENSE_TIME, time)
            put(COLUMN_EXPENSE_NOTE, note)
            put(COLUMN_EXPENSE_TYPE, type)
            put(COLUMN_EXPENSE_TIMESTAMP, timestamp)
            put(COLUMN_EXPENSE_BILL_URI, billUri)
            put(COLUMN_EXPENSE_ITEMS_JSON, itemsJson)
            put(COLUMN_EXPENSE_IS_DELETED, 0)
        }
        return db.insert(TABLE_EXPENSES, null, values)
    }

    fun updateEntry(
        entryId: Int,
        accountId: Int,
        type: String,
        amount: Double,
        date: String,
        time: String,
        note: String,
        title: String = "",
        category: String = "",
        billUri: String = "",
        itemsJson: String = ""
    ): Boolean {
        val resolvedTitle = title.ifBlank { note.ifBlank { if (type == TYPE_IN) "Cash In" else "Cash Out" } }
        val resolvedCategory = category.ifBlank { if (type == TYPE_IN) "Income" else "Expense" }
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_EXPENSE_ACCOUNT_ID, accountId)
            put(COLUMN_EXPENSE_TITLE, resolvedTitle)
            put(COLUMN_EXPENSE_AMOUNT, amount)
            put(COLUMN_EXPENSE_CATEGORY, resolvedCategory)
            put(COLUMN_EXPENSE_DATE, date)
            put(COLUMN_EXPENSE_TIME, time)
            put(COLUMN_EXPENSE_NOTE, note)
            put(COLUMN_EXPENSE_TYPE, type)
            put(COLUMN_EXPENSE_TIMESTAMP, parseTimestamp(date, time))
            put(COLUMN_EXPENSE_BILL_URI, billUri)
            put(COLUMN_EXPENSE_ITEMS_JSON, itemsJson)
        }
        return db.update(TABLE_EXPENSES, values, "$COLUMN_EXPENSE_ID = ?", arrayOf(entryId.toString())) > 0
    }

    fun getEntryById(entryId: Int): CashBookEntry? {
        val db = this.readableDatabase
        val cursor = db.rawQuery(
            "SELECT e.*, a.$COLUMN_ACCOUNT_NAME AS account_name FROM $TABLE_EXPENSES e " +
                "LEFT JOIN $TABLE_ACCOUNTS a ON e.$COLUMN_EXPENSE_ACCOUNT_ID = a.$COLUMN_ACCOUNT_ID " +
                "WHERE e.$COLUMN_EXPENSE_ID = ?",
            arrayOf(entryId.toString())
        )
        val entry = if (cursor.moveToFirst()) readEntryFromCursor(cursor) else null
        cursor.close()
        return entry
    }

    /**
     * @param accountId pass null to query across ALL accounts for this user.
     */
    fun getEntries(
        userId: Int,
        accountId: Int? = null,
        includeDeleted: Boolean = false,
        onlyDeleted: Boolean = false
    ): List<CashBookEntry> {
        val list = mutableListOf<CashBookEntry>()
        val db = this.readableDatabase
        val whereParts = mutableListOf("e.$COLUMN_EXPENSE_USER_ID = ?")
        val args = mutableListOf(userId.toString())

        if (accountId != null && accountId > 0) {
            whereParts.add("e.$COLUMN_EXPENSE_ACCOUNT_ID = ?")
            args.add(accountId.toString())
        }
        when {
            onlyDeleted -> whereParts.add("e.$COLUMN_EXPENSE_IS_DELETED = 1")
            !includeDeleted -> whereParts.add("(e.$COLUMN_EXPENSE_IS_DELETED IS NULL OR e.$COLUMN_EXPENSE_IS_DELETED = 0)")
        }

        val sql = "SELECT e.*, a.$COLUMN_ACCOUNT_NAME AS account_name FROM $TABLE_EXPENSES e " +
            "LEFT JOIN $TABLE_ACCOUNTS a ON e.$COLUMN_EXPENSE_ACCOUNT_ID = a.$COLUMN_ACCOUNT_ID " +
            "WHERE ${whereParts.joinToString(" AND ")} " +
            "ORDER BY e.$COLUMN_EXPENSE_DATE DESC, e.$COLUMN_EXPENSE_TIMESTAMP DESC, e.$COLUMN_EXPENSE_ID DESC"

        val cursor = db.rawQuery(sql, args.toTypedArray())
        while (cursor.moveToNext()) {
            list.add(readEntryFromCursor(cursor))
        }
        cursor.close()
        return list
    }

    private fun readEntryFromCursor(cursor: Cursor): CashBookEntry {
        val id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_ID))
        val userId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_USER_ID))
        val accountIdx = cursor.getColumnIndex(COLUMN_EXPENSE_ACCOUNT_ID)
        val accountId = if (accountIdx >= 0 && !cursor.isNull(accountIdx)) cursor.getInt(accountIdx) else 0
        val accountNameIdx = cursor.getColumnIndex("account_name")
        val accountName = if (accountNameIdx >= 0 && !cursor.isNull(accountNameIdx)) {
            cursor.getString(accountNameIdx) ?: "Cash Book"
        } else {
            "Cash Book"
        }
        val title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_TITLE)) ?: ""
        val amount = cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_AMOUNT))
        val category = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_CATEGORY)) ?: ""
        val date = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_DATE)) ?: ""
        val note = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EXPENSE_NOTE)) ?: ""

        val typeIdx = cursor.getColumnIndex(COLUMN_EXPENSE_TYPE)
        val type = if (typeIdx >= 0 && !cursor.isNull(typeIdx)) {
            cursor.getString(typeIdx)?.uppercase(Locale.US) ?: TYPE_OUT
        } else TYPE_OUT

        val timeIdx = cursor.getColumnIndex(COLUMN_EXPENSE_TIME)
        val time = if (timeIdx >= 0 && !cursor.isNull(timeIdx)) cursor.getString(timeIdx) ?: "" else ""

        val tsIdx = cursor.getColumnIndex(COLUMN_EXPENSE_TIMESTAMP)
        val timestamp = if (tsIdx >= 0 && !cursor.isNull(tsIdx)) cursor.getLong(tsIdx) else 0L

        val billIdx = cursor.getColumnIndex(COLUMN_EXPENSE_BILL_URI)
        val billUri = if (billIdx >= 0 && !cursor.isNull(billIdx)) cursor.getString(billIdx) ?: "" else ""

        val itemsIdx = cursor.getColumnIndex(COLUMN_EXPENSE_ITEMS_JSON)
        val itemsJson = if (itemsIdx >= 0 && !cursor.isNull(itemsIdx)) cursor.getString(itemsIdx) ?: "" else ""

        val delIdx = cursor.getColumnIndex(COLUMN_EXPENSE_IS_DELETED)
        val isDeleted = delIdx >= 0 && !cursor.isNull(delIdx) && cursor.getInt(delIdx) == 1

        return CashBookEntry(
            id = id,
            userId = userId,
            accountId = accountId,
            accountName = accountName,
            title = title,
            amount = amount,
            category = category,
            type = if (type == TYPE_IN) TYPE_IN else TYPE_OUT,
            date = date,
            time = time,
            note = note,
            timestamp = timestamp,
            billUri = billUri,
            itemsJson = itemsJson,
            isDeleted = isDeleted
        )
    }

    fun softDeleteEntry(entryId: Int): Boolean {
        val db = this.writableDatabase
        val values = ContentValues().apply { put(COLUMN_EXPENSE_IS_DELETED, 1) }
        return db.update(TABLE_EXPENSES, values, "$COLUMN_EXPENSE_ID = ?", arrayOf(entryId.toString())) > 0
    }

    fun restoreEntry(entryId: Int): Boolean {
        val db = this.writableDatabase
        val values = ContentValues().apply { put(COLUMN_EXPENSE_IS_DELETED, 0) }
        return db.update(TABLE_EXPENSES, values, "$COLUMN_EXPENSE_ID = ?", arrayOf(entryId.toString())) > 0
    }

    fun deleteEntryPermanently(entryId: Int): Boolean {
        val db = this.writableDatabase
        return db.delete(TABLE_EXPENSES, "$COLUMN_EXPENSE_ID = ?", arrayOf(entryId.toString())) > 0
    }

    fun transferBetweenAccounts(
        userId: Int,
        fromAccount: AccountItem,
        toAccount: AccountItem,
        amount: Double,
        date: String,
        time: String,
        note: String
    ): Boolean {
        val outNote = if (note.isBlank()) "Transfer to ${toAccount.name}" else "Transfer to ${toAccount.name} - $note"
        val inNote = if (note.isBlank()) "Transfer from ${fromAccount.name}" else "Transfer from ${fromAccount.name} - $note"
        val r1 = addEntry(userId, fromAccount.id, TYPE_OUT, amount, date, time, outNote, "Transfer", "Transfer")
        val r2 = addEntry(userId, toAccount.id, TYPE_IN, amount, date, time, inNote, "Transfer", "Transfer")
        return r1 != -1L && r2 != -1L
    }

    // Backward-compatible legacy methods
    fun addExpense(userId: Int, title: String, amount: Double, category: String, date: String, note: String): Boolean {
        val time = SimpleDateFormat("hh:mm a", Locale.getDefault()).format(Date())
        return addEntry(
            userId = userId,
            accountId = 0,
            type = TYPE_OUT,
            amount = amount,
            date = date,
            time = time,
            note = note.ifBlank { title },
            title = title,
            category = category
        ) != -1L
    }

    fun getAllExpenses(userId: Int): Cursor {
        val db = this.readableDatabase
        return db.rawQuery(
            "SELECT * FROM $TABLE_EXPENSES WHERE $COLUMN_EXPENSE_USER_ID = ? AND ($COLUMN_EXPENSE_IS_DELETED IS NULL OR $COLUMN_EXPENSE_IS_DELETED = 0) ORDER BY $COLUMN_EXPENSE_ID DESC",
            arrayOf(userId.toString())
        )
    }

    fun getTotalExpense(userId: Int): Double {
        val db = this.readableDatabase
        val cursor = db.rawQuery(
            "SELECT SUM($COLUMN_EXPENSE_AMOUNT) FROM $TABLE_EXPENSES WHERE $COLUMN_EXPENSE_USER_ID = ? AND ($COLUMN_EXPENSE_IS_DELETED IS NULL OR $COLUMN_EXPENSE_IS_DELETED = 0) AND ($COLUMN_EXPENSE_TYPE IS NULL OR $COLUMN_EXPENSE_TYPE != 'IN')",
            arrayOf(userId.toString())
        )
        val total = if (cursor.moveToFirst()) cursor.getDouble(0) else 0.0
        cursor.close()
        return total
    }

    fun getTransactionCount(userId: Int): Int {
        val db = this.readableDatabase
        val cursor = db.rawQuery(
            "SELECT COUNT(*) FROM $TABLE_EXPENSES WHERE $COLUMN_EXPENSE_USER_ID = ? AND ($COLUMN_EXPENSE_IS_DELETED IS NULL OR $COLUMN_EXPENSE_IS_DELETED = 0)",
            arrayOf(userId.toString())
        )
        val count = if (cursor.moveToFirst()) cursor.getInt(0) else 0
        cursor.close()
        return count
    }

    fun getHighestExpense(userId: Int): Double {
        val db = this.readableDatabase
        val cursor = db.rawQuery(
            "SELECT MAX($COLUMN_EXPENSE_AMOUNT) FROM $TABLE_EXPENSES WHERE $COLUMN_EXPENSE_USER_ID = ? AND ($COLUMN_EXPENSE_IS_DELETED IS NULL OR $COLUMN_EXPENSE_IS_DELETED = 0) AND ($COLUMN_EXPENSE_TYPE IS NULL OR $COLUMN_EXPENSE_TYPE != 'IN')",
            arrayOf(userId.toString())
        )
        val max = if (cursor.moveToFirst()) cursor.getDouble(0) else 0.0
        cursor.close()
        return max
    }

    fun deleteExpense(expenseId: Int): Boolean = softDeleteEntry(expenseId)

    // ---------------------------------------------------------
    // Notebook Operations
    // ---------------------------------------------------------
    fun getNotes(userId: Int): List<NoteItem> {
        val list = mutableListOf<NoteItem>()
        val db = this.readableDatabase
        val cursor = db.rawQuery(
            "SELECT * FROM $TABLE_NOTES WHERE $COLUMN_NOTE_USER_ID = ? ORDER BY $COLUMN_NOTE_UPDATED_AT DESC",
            arrayOf(userId.toString())
        )
        while (cursor.moveToNext()) {
            list.add(
                NoteItem(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_NOTE_ID)),
                    userId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_NOTE_USER_ID)),
                    title = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTE_TITLE)) ?: "",
                    content = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_NOTE_CONTENT)) ?: "",
                    updatedAt = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_NOTE_UPDATED_AT))
                )
            )
        }
        cursor.close()
        return list
    }

    fun saveNote(userId: Int, noteId: Int?, title: String, content: String): Boolean {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_NOTE_USER_ID, userId)
            put(COLUMN_NOTE_TITLE, title.trim())
            put(COLUMN_NOTE_CONTENT, content.trim())
            put(COLUMN_NOTE_UPDATED_AT, System.currentTimeMillis())
        }
        return if (noteId != null && noteId > 0) {
            db.update(TABLE_NOTES, values, "$COLUMN_NOTE_ID = ?", arrayOf(noteId.toString())) > 0
        } else {
            db.insert(TABLE_NOTES, null, values) != -1L
        }
    }

    fun deleteNote(noteId: Int): Boolean {
        val db = this.writableDatabase
        return db.delete(TABLE_NOTES, "$COLUMN_NOTE_ID = ?", arrayOf(noteId.toString())) > 0
    }

    // ---------------------------------------------------------
    // Transaction Names (Quick Presets)
    // ---------------------------------------------------------
    fun getTransactionNames(userId: Int, type: String? = null): List<TransactionNameItem> {
        val list = mutableListOf<TransactionNameItem>()
        val db = this.readableDatabase
        val sql = if (type != null) {
            "SELECT * FROM $TABLE_TX_NAMES WHERE $COLUMN_TX_NAME_USER_ID = ? AND $COLUMN_TX_NAME_TYPE = ? ORDER BY $COLUMN_TX_NAME_LABEL ASC"
        } else {
            "SELECT * FROM $TABLE_TX_NAMES WHERE $COLUMN_TX_NAME_USER_ID = ? ORDER BY $COLUMN_TX_NAME_LABEL ASC"
        }
        val args = if (type != null) arrayOf(userId.toString(), type) else arrayOf(userId.toString())
        val cursor = db.rawQuery(sql, args)
        while (cursor.moveToNext()) {
            list.add(
                TransactionNameItem(
                    id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_TX_NAME_ID)),
                    userId = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_TX_NAME_USER_ID)),
                    name = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TX_NAME_LABEL)) ?: "",
                    type = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TX_NAME_TYPE)) ?: TYPE_OUT
                )
            )
        }
        cursor.close()
        return list
    }

    fun addTransactionName(userId: Int, name: String, type: String): Boolean {
        val db = this.writableDatabase
        val values = ContentValues().apply {
            put(COLUMN_TX_NAME_USER_ID, userId)
            put(COLUMN_TX_NAME_LABEL, name.trim())
            put(COLUMN_TX_NAME_TYPE, type)
        }
        return db.insert(TABLE_TX_NAMES, null, values) != -1L
    }

    fun deleteTransactionName(id: Int): Boolean {
        val db = this.writableDatabase
        return db.delete(TABLE_TX_NAMES, "$COLUMN_TX_NAME_ID = ?", arrayOf(id.toString())) > 0
    }

    // ---------------------------------------------------------
    // JSON Backup & Restore
    // ---------------------------------------------------------
    fun exportBackupJson(userId: Int): String {
        val root = JSONObject()
        val accountsArr = JSONArray()
        getAccounts(userId).forEach { acc ->
            accountsArr.put(JSONObject().apply {
                put("id", acc.id)
                put("name", acc.name)
                put("createdAt", acc.createdAt)
            })
        }
        val entriesArr = JSONArray()
        getEntries(userId = userId, accountId = null, includeDeleted = true).forEach { e ->
            entriesArr.put(JSONObject().apply {
                put("accountName", e.accountName)
                put("title", e.title)
                put("amount", e.amount)
                put("category", e.category)
                put("type", e.type)
                put("date", e.date)
                put("time", e.time)
                put("note", e.note)
                put("timestamp", e.timestamp)
                put("billUri", e.billUri)
                put("itemsJson", e.itemsJson)
                put("isDeleted", e.isDeleted)
            })
        }
        val notesArr = JSONArray()
        getNotes(userId).forEach { n ->
            notesArr.put(JSONObject().apply {
                put("title", n.title)
                put("content", n.content)
                put("updatedAt", n.updatedAt)
            })
        }
        val namesArr = JSONArray()
        getTransactionNames(userId).forEach { t ->
            namesArr.put(JSONObject().apply {
                put("name", t.name)
                put("type", t.type)
            })
        }
        root.put("version", DATABASE_VERSION)
        root.put("exportedAt", System.currentTimeMillis())
        root.put("accounts", accountsArr)
        root.put("entries", entriesArr)
        root.put("notes", notesArr)
        root.put("transactionNames", namesArr)
        return root.toString(2)
    }

    fun restoreBackupJson(userId: Int, json: String): Int {
        val root = JSONObject(json)
        val accountMap = mutableMapOf<String, Int>()
        getAccounts(userId).forEach { accountMap[it.name] = it.id }

        val accountsArr = root.optJSONArray("accounts") ?: JSONArray()
        for (i in 0 until accountsArr.length()) {
            val obj = accountsArr.getJSONObject(i)
            val name = obj.optString("name", "Cash Book").trim()
            if (name.isNotEmpty() && !accountMap.containsKey(name)) {
                accountMap[name] = addAccount(userId, name)
            }
        }
        val defaultAccount = ensureDefaultAccount(userId)

        var restoredCount = 0
        val entriesArr = root.optJSONArray("entries") ?: JSONArray()
        for (i in 0 until entriesArr.length()) {
            val obj = entriesArr.getJSONObject(i)
            val accName = obj.optString("accountName", defaultAccount.name)
            val accId = accountMap[accName] ?: defaultAccount.id
            val id = addEntry(
                userId = userId,
                accountId = accId,
                type = obj.optString("type", TYPE_OUT),
                amount = obj.optDouble("amount", 0.0),
                date = obj.optString("date", ""),
                time = obj.optString("time", ""),
                note = obj.optString("note", ""),
                title = obj.optString("title", ""),
                category = obj.optString("category", ""),
                billUri = obj.optString("billUri", ""),
                itemsJson = obj.optString("itemsJson", ""),
                timestamp = obj.optLong("timestamp", System.currentTimeMillis())
            )
            if (id != -1L) {
                if (obj.optBoolean("isDeleted", false)) {
                    softDeleteEntry(id.toInt())
                }
                restoredCount++
            }
        }

        val notesArr = root.optJSONArray("notes") ?: JSONArray()
        for (i in 0 until notesArr.length()) {
            val obj = notesArr.getJSONObject(i)
            saveNote(userId, null, obj.optString("title", ""), obj.optString("content", ""))
        }

        val namesArr = root.optJSONArray("transactionNames") ?: JSONArray()
        for (i in 0 until namesArr.length()) {
            val obj = namesArr.getJSONObject(i)
            val name = obj.optString("name", "")
            if (name.isNotBlank()) {
                addTransactionName(userId, name, obj.optString("type", TYPE_OUT))
            }
        }
        return restoredCount
    }

    private fun parseTimestamp(date: String, time: String): Long {
        return try {
            val combined = "$date ${time.ifBlank { "12:00 PM" }}"
            SimpleDateFormat("yyyy-MM-dd hh:mm a", Locale.US).parse(combined)?.time ?: System.currentTimeMillis()
        } catch (_: Exception) {
            try {
                SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(date)?.time ?: System.currentTimeMillis()
            } catch (_: Exception) {
                System.currentTimeMillis()
            }
        }
    }
}

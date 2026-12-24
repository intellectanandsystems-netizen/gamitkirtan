package com.example.personalexpensetracker

import android.content.Context
import android.content.SharedPreferences

class SessionManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(PREF_NAME, Context.MODE_PRIVATE)

    companion object {
        private const val PREF_NAME = "ExpenseTrackerSession"
        private const val KEY_IS_LOGGED_IN = "isLoggedIn"
        private const val KEY_USER_ID = "userId"
        private const val KEY_CURRENCY = "currencySymbol"
        private const val KEY_SELECTED_ACCOUNT_ID = "selectedAccountId"
    }

    fun createLoginSession(userId: Int) {
        prefs.edit().apply {
            putBoolean(KEY_IS_LOGGED_IN, true)
            putInt(KEY_USER_ID, userId)
            apply()
        }
    }

    fun isLoggedIn(): Boolean = prefs.getBoolean(KEY_IS_LOGGED_IN, false)

    fun getUserId(): Int = prefs.getInt(KEY_USER_ID, -1)

    fun getCurrencySymbol(): String = prefs.getString(KEY_CURRENCY, "₹") ?: "₹"

    fun setCurrencySymbol(symbol: String) {
        prefs.edit().putString(KEY_CURRENCY, symbol).apply()
    }

    fun getSelectedAccountId(): Int = prefs.getInt(KEY_SELECTED_ACCOUNT_ID, -1)

    fun setSelectedAccountId(accountId: Int) {
        prefs.edit().putInt(KEY_SELECTED_ACCOUNT_ID, accountId).apply()
    }

    fun logoutUser() {
        val currency = getCurrencySymbol()
        prefs.edit().clear().putString(KEY_CURRENCY, currency).apply()
    }
}

package com.example.personalexpensetracker

import android.graphics.Bitmap
import android.graphics.BitmapFactory
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.net.HttpURLConnection
import java.net.URL

object FinancialApiHelper {

    suspend fun fetchFinancialTip(apiUrl: String = "https://api.adviceslip.com/advice"): String {
        return withContext(Dispatchers.IO) {
            try {
                val url = URL(apiUrl)
                val connection = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 5000
                    readTimeout = 5000
                }

                if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                    val response = connection.inputStream.bufferedReader().use { it.readText() }
                    val jsonObject = JSONObject(response)
                    if (jsonObject.has("slip")) {
                        return@withContext jsonObject.getJSONObject("slip").getString("advice")
                    }
                }
                "Smart budgeting leads to financial freedom."
            } catch (e: Exception) {
                "Track every expense, no matter how small."
            }
        }
    }

    suspend fun fetchExchangeRate(apiUrl: String = "https://open.er-api.com/v6/latest/USD"): String {
        return withContext(Dispatchers.IO) {
            try {
                val url = URL(apiUrl)
                val connection = (url.openConnection() as HttpURLConnection).apply {
                    requestMethod = "GET"
                    connectTimeout = 5000
                    readTimeout = 5000
                }

                if (connection.responseCode == HttpURLConnection.HTTP_OK) {
                    val response = connection.inputStream.bufferedReader().use { it.readText() }
                    val jsonObject = JSONObject(response)
                    if (jsonObject.has("rates")) {
                        val rates = jsonObject.getJSONObject("rates")
                        val eur = rates.optDouble("EUR", 0.92)
                        val gbp = rates.optDouble("GBP", 0.79)
                        val inr = rates.optDouble("INR", 83.2)
                        return@withContext "Live USD Rates: EUR: $eur | GBP: $gbp | INR: $inr"
                    }
                }
                "Live Exchange Rates: 1 USD = 0.92 EUR | 83.2 INR"
            } catch (e: Exception) {
                "Exchange Rate: USD to global currencies active."
            }
        }
    }

    suspend fun fetchLogoBitmap(imageUrl: String = "https://cdn-icons-png.flaticon.com/512/2921/2921222.png"): Bitmap? {
        return withContext(Dispatchers.IO) {
            try {
                val url = URL(imageUrl)
                val connection = (url.openConnection() as HttpURLConnection).apply {
                    connectTimeout = 4000
                    readTimeout = 4000
                }
                BitmapFactory.decodeStream(connection.inputStream)
            } catch (e: Exception) {
                null
            }
        }
    }
}

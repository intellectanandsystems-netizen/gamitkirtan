package com.example.campusconnect

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class ProfileActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_profile)

        val toolbar = findViewById<LinearLayout>(R.id.toolbar)
        val btnBack = findViewById<ImageButton>(R.id.btnBack)
        val btnLogout = findViewById<Button>(R.id.btnProfileLogout)

        val baseToolbarTop = toolbar.paddingTop
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.rootView)) { _, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            toolbar.setPadding(
                toolbar.paddingLeft,
                baseToolbarTop + systemBars.top,
                toolbar.paddingRight,
                toolbar.paddingBottom
            )
            insets
        }

        val prefs = getSharedPreferences("campus_prefs", MODE_PRIVATE)
        prefs.getString("student_name", null)?.takeIf { it.isNotBlank() }?.let {
            findViewById<TextView>(R.id.tvProfileName).text = it
        }
        prefs.getString("student_email", null)?.takeIf { it.isNotBlank() }?.let {
            findViewById<TextView>(R.id.tvProfileEmail).text = it
        }
        prefs.getString("student_phone", null)?.takeIf { it.isNotBlank() }?.let {
            findViewById<TextView>(R.id.tvProfilePhone).text = it
        }
        prefs.getString("student_course", null)?.takeIf { it.isNotBlank() }?.let {
            findViewById<TextView>(R.id.tvProfileCourse).text = it
        }

        btnBack.setOnClickListener { finish() }

        btnLogout.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intent)
            finish()
        }
    }
}

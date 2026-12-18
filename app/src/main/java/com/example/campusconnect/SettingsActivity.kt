package com.example.campusconnect

import android.content.Intent
import android.os.Bundle
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.Switch
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class SettingsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_settings)

        val toolbar = findViewById<LinearLayout>(R.id.toolbar)
        val btnBack = findViewById<ImageButton>(R.id.btnBack)

        val switchPushNotif = findViewById<Switch>(R.id.switchPushNotif)
        val switchDarkMode = findViewById<Switch>(R.id.switchDarkMode)
        val switchExamAlerts = findViewById<Switch>(R.id.switchExamAlerts)

        val itemAccount = findViewById<TextView>(R.id.itemAccount)
        val itemSecurity = findViewById<TextView>(R.id.itemSecurity)
        val itemHelp = findViewById<TextView>(R.id.itemHelp)
        val itemAbout = findViewById<TextView>(R.id.itemAbout)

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

        btnBack.setOnClickListener { finish() }

        switchPushNotif?.setOnCheckedChangeListener { _, isChecked ->
            val status = if (isChecked) "Enabled" else "Disabled"
            Toast.makeText(this, "Push Notifications $status", Toast.LENGTH_SHORT).show()
        }

        switchDarkMode?.setOnCheckedChangeListener { _, isChecked ->
            val mode = if (isChecked) "Dark Theme" else "Light Slate Theme"
            Toast.makeText(this, "Theme set to $mode", Toast.LENGTH_SHORT).show()
        }

        switchExamAlerts?.setOnCheckedChangeListener { _, isChecked ->
            val status = if (isChecked) "Enabled" else "Disabled"
            Toast.makeText(this, "Deadline Reminders $status", Toast.LENGTH_SHORT).show()
        }

        itemAccount?.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        itemSecurity?.setOnClickListener {
            Toast.makeText(this, "Opening Security & Password Settings...", Toast.LENGTH_SHORT).show()
        }

        itemHelp?.setOnClickListener {
            Toast.makeText(this, "Campus IT Support: support@campusconnect.edu", Toast.LENGTH_LONG).show()
        }

        itemAbout?.setOnClickListener {
            Toast.makeText(this, "CampusConnect v2.0 - Developed for University Portal", Toast.LENGTH_LONG).show()
        }
    }
}

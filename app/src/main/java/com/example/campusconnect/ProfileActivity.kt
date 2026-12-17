package com.example.campusconnect

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class ProfileActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_profile)

        val navHome = findViewById<TextView>(R.id.tvNavHome)
        val navAttendance = findViewById<TextView>(R.id.tvNavAttendance)
        val navLibrary = findViewById<TextView>(R.id.tvNavLibrary)
        val navProfile = findViewById<TextView>(R.id.tvNavProfile)

        navHome.setOnClickListener {
            startActivity(Intent(this, DashboardActivity::class.java))
            finish()
        }

        navAttendance.setOnClickListener {
            startActivity(Intent(this, AttendanceActivity::class.java))
            finish()
        }

        navLibrary.setOnClickListener {
            startActivity(Intent(this, LibraryActivity::class.java))
            finish()
        }

        navProfile.setOnClickListener {
            // Already here
        }
    }
}

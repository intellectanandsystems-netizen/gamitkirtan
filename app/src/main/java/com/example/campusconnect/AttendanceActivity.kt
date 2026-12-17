package com.example.campusconnect

import android.content.Intent
import android.os.Bundle
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity

class AttendanceActivity : AppCompatActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_attendance)

        val navHome = findViewById<TextView>(R.id.tvNavHome)
        val navAttendance = findViewById<TextView>(R.id.tvNavAttendance)
        val navLibrary = findViewById<TextView>(R.id.tvNavLibrary)
        val navProfile = findViewById<TextView>(R.id.tvNavProfile)

        navHome.setOnClickListener {
            startActivity(Intent(this, DashboardActivity::class.java))
            finish()
        }

        navAttendance.setOnClickListener {
            // Already here
        }

        navLibrary.setOnClickListener {
            startActivity(Intent(this, LibraryActivity::class.java))
            finish()
        }

        navProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
            finish()
        }
    }
}

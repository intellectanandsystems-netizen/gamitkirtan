
package com.example.campusconnect

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity

class DashboardActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_dashboard)

        val btnProfile = findViewById<Button>(R.id.btnProfile)
        val btnAttendance = findViewById<Button>(R.id.btnAttendance)
        val btnTimetable = findViewById<Button>(R.id.btnTimetable)
        val btnAssignment = findViewById<Button>(R.id.btnAssignment)
        val btnExam = findViewById<Button>(R.id.btnExam)
        val btnEvents = findViewById<Button>(R.id.btnEvents)
        val btnNotifications = findViewById<Button>(R.id.btnNotifications)
        val btnLibrary = findViewById<Button>(R.id.btnLibrary)
        val btnSettings = findViewById<Button>(R.id.btnSettings)
        val btnLogout = findViewById<Button>(R.id.btnLogout)

        val navHome = findViewById<TextView>(R.id.tvNavHome)
        val navAttendance = findViewById<TextView>(R.id.tvNavAttendance)
        val navLibrary = findViewById<TextView>(R.id.tvNavLibrary)
        val navProfile = findViewById<TextView>(R.id.tvNavProfile)

        btnProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }

        btnAttendance.setOnClickListener {
            startActivity(Intent(this, AttendanceActivity::class.java))
        }

        btnTimetable.setOnClickListener {
            startActivity(Intent(this, TimetableActivity::class.java))
        }

        btnAssignment.setOnClickListener {
            startActivity(Intent(this, AssignmentActivity::class.java))
        }

        btnExam.setOnClickListener {
            startActivity(Intent(this, ExamActivity::class.java))
        }

        btnEvents.setOnClickListener {
            startActivity(Intent(this, EventsActivity::class.java))
        }

        btnNotifications.setOnClickListener {
            startActivity(Intent(this, NotificationsActivity::class.java))
        }

        btnLibrary.setOnClickListener {
            startActivity(Intent(this, LibraryActivity::class.java))
        }

        btnSettings.setOnClickListener {
            startActivity(Intent(this, SettingsActivity::class.java))
        }

        btnLogout.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }

        navHome.setOnClickListener {
            // Already on home dashboard
        }

        navAttendance.setOnClickListener {
            startActivity(Intent(this, AttendanceActivity::class.java))
        }

        navLibrary.setOnClickListener {
            startActivity(Intent(this, LibraryActivity::class.java))
        }

        navProfile.setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
    }
}

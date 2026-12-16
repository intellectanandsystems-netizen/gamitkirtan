
package com.example.campusconnect

import android.content.Intent
import android.os.Bundle
import android.widget.Button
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

        btnProfile.setOnClickListener {
            showMessage("My Profile")
        }

        btnAttendance.setOnClickListener {
            showMessage("Attendance")
        }

        btnTimetable.setOnClickListener {
            showMessage("Class Timetable")
        }

        btnAssignment.setOnClickListener {
            showMessage("Assignments")
        }

        btnExam.setOnClickListener {
            showMessage("Examinations")
        }

        btnEvents.setOnClickListener {
            showMessage("Campus Events")
        }

        btnNotifications.setOnClickListener {
            showMessage("Notifications")
        }

        btnLibrary.setOnClickListener {
            showMessage("Library")
        }

        btnSettings.setOnClickListener {
            showMessage("Settings")
        }

        btnLogout.setOnClickListener {
            val intent = Intent(this, LoginActivity::class.java)
            startActivity(intent)
            finish()
        }
    }

    private fun showMessage(message: String) {
        Toast.makeText(this, "$message clicked!", Toast.LENGTH_SHORT).show()
    }
}

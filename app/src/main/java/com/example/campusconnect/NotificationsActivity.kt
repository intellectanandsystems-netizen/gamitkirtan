package com.example.campusconnect

import android.os.Bundle
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class NotificationsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_notifications)

        val toolbar = findViewById<LinearLayout>(R.id.toolbar)
        val btnBack = findViewById<ImageButton>(R.id.btnBack)
        val btnMarkAllRead = findViewById<TextView>(R.id.btnMarkAllRead)

        val cardNotif1 = findViewById<LinearLayout>(R.id.cardNotif1)
        val cardNotif2 = findViewById<LinearLayout>(R.id.cardNotif2)

        val badge1 = findViewById<TextView>(R.id.badge1)
        val badge2 = findViewById<TextView>(R.id.badge2)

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

        fun markBadgeRead(badge: TextView) {
            badge.text = "READ"
            badge.setTextColor(ContextCompat.getColor(this, R.color.status_submitted_text))
            badge.background = ContextCompat.getDrawable(this, R.drawable.bg_status_submitted)
        }

        cardNotif1?.setOnClickListener {
            markBadgeRead(badge1)
            Toast.makeText(this, "Notification marked as read", Toast.LENGTH_SHORT).show()
        }

        cardNotif2?.setOnClickListener {
            markBadgeRead(badge2)
            Toast.makeText(this, "Notification marked as read", Toast.LENGTH_SHORT).show()
        }

        btnMarkAllRead?.setOnClickListener {
            markBadgeRead(badge1)
            markBadgeRead(badge2)
            Toast.makeText(this, "All notifications marked as read", Toast.LENGTH_SHORT).show()
        }
    }
}

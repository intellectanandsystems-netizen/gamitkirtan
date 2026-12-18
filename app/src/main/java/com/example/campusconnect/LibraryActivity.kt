package com.example.campusconnect

import android.os.Bundle
import android.view.View
import android.widget.Button
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class LibraryActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_library)

        val toolbar = findViewById<LinearLayout>(R.id.toolbar)
        val btnBack = findViewById<ImageButton>(R.id.btnBack)
        val chipIssued = findViewById<TextView>(R.id.chipIssued)
        val chipCatalog = findViewById<TextView>(R.id.chipCatalog)
        val sectionIssued = findViewById<LinearLayout>(R.id.sectionIssued)
        val sectionCatalog = findViewById<LinearLayout>(R.id.sectionCatalog)

        val tvDue1 = findViewById<TextView>(R.id.tvDue1)
        val tvDue2 = findViewById<TextView>(R.id.tvDue2)
        val btnRenew1 = findViewById<Button>(R.id.btnRenew1)
        val btnRenew2 = findViewById<Button>(R.id.btnRenew2)
        val btnReserve1 = findViewById<Button>(R.id.btnReserve1)
        val btnReserve2 = findViewById<Button>(R.id.btnReserve2)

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

        chipIssued.setOnClickListener {
            chipIssued.background = ContextCompat.getDrawable(this, R.drawable.bg_chip_selected)
            chipIssued.setTextColor(ContextCompat.getColor(this, R.color.chip_selected_text))
            chipCatalog.background = ContextCompat.getDrawable(this, R.drawable.bg_chip_unselected)
            chipCatalog.setTextColor(ContextCompat.getColor(this, R.color.chip_unselected_text))
            sectionIssued.visibility = View.VISIBLE
            sectionCatalog.visibility = View.GONE
        }

        chipCatalog.setOnClickListener {
            chipCatalog.background = ContextCompat.getDrawable(this, R.drawable.bg_chip_selected)
            chipCatalog.setTextColor(ContextCompat.getColor(this, R.color.chip_selected_text))
            chipIssued.background = ContextCompat.getDrawable(this, R.drawable.bg_chip_unselected)
            chipIssued.setTextColor(ContextCompat.getColor(this, R.color.chip_unselected_text))
            sectionIssued.visibility = View.GONE
            sectionCatalog.visibility = View.VISIBLE
        }

        btnRenew1.setOnClickListener {
            tvDue1.text = "Due Date: Nov 12, 2026 (Renewed)"
            btnRenew1.isEnabled = false
            btnRenew1.text = "Renewed"
            Toast.makeText(this, "Book renewed for 7 more days!", Toast.LENGTH_SHORT).show()
        }

        btnRenew2.setOnClickListener {
            tvDue2.text = "Due Date: Nov 04, 2026 (Renewed)"
            tvDue2.setTextColor(ContextCompat.getColor(this, R.color.accent_emerald))
            btnRenew2.isEnabled = false
            btnRenew2.text = "Renewed"
            Toast.makeText(this, "Book renewed for 7 more days!", Toast.LENGTH_SHORT).show()
        }

        fun setupReserve(button: Button, title: String) {
            var reserved = false
            button.setOnClickListener {
                reserved = !reserved
                if (reserved) {
                    button.text = "Reserved (Pick up in 24h)"
                    button.background = ContextCompat.getDrawable(this, R.drawable.bg_status_submitted)
                    button.setTextColor(ContextCompat.getColor(this, R.color.status_submitted_text))
                    Toast.makeText(this, "$title reserved!", Toast.LENGTH_SHORT).show()
                } else {
                    button.text = "Reserve Book"
                    button.background = ContextCompat.getDrawable(this, R.drawable.bg_primary_button)
                    button.setTextColor(ContextCompat.getColor(this, R.color.white))
                }
            }
        }

        setupReserve(btnReserve1, "Designing Data-Intensive Applications")
        setupReserve(btnReserve2, "Operating System Concepts")
    }
}

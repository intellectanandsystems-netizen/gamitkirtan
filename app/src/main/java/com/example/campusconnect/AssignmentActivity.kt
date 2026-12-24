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

class AssignmentActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_assignment)

        val toolbar = findViewById<LinearLayout>(R.id.toolbar)
        val btnBack = findViewById<ImageButton>(R.id.btnBack)
        val chipAll = findViewById<TextView>(R.id.chipAll)
        val chipPending = findViewById<TextView>(R.id.chipPending)
        val chipSubmitted = findViewById<TextView>(R.id.chipSubmitted)

        val card1 = findViewById<LinearLayout>(R.id.cardAssignment1)
        val card2 = findViewById<LinearLayout>(R.id.cardAssignment2)
        val card3 = findViewById<LinearLayout>(R.id.cardAssignment3)

        val btnSubmit1 = findViewById<Button>(R.id.btnSubmit1)
        val btnSubmit3 = findViewById<Button>(R.id.btnSubmit3)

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

        fun updateChips(selectedChip: TextView) {
            val chips = listOf(chipAll, chipPending, chipSubmitted)
            chips.forEach { chip ->
                if (chip == selectedChip) {
                    chip.background = ContextCompat.getDrawable(this, R.drawable.bg_chip_selected)
                    chip.setTextColor(ContextCompat.getColor(this, R.color.chip_selected_text))
                } else {
                    chip.background = ContextCompat.getDrawable(this, R.drawable.bg_chip_unselected)
                    chip.setTextColor(ContextCompat.getColor(this, R.color.chip_unselected_text))
                }
            }
        }

        chipAll.setOnClickListener {
            updateChips(chipAll)
            card1.visibility = View.VISIBLE
            card2.visibility = View.VISIBLE
            card3.visibility = View.VISIBLE
        }

        chipPending.setOnClickListener {
            updateChips(chipPending)
            card1.visibility = View.VISIBLE
            card2.visibility = View.GONE
            card3.visibility = View.VISIBLE
        }

        chipSubmitted.setOnClickListener {
            updateChips(chipSubmitted)
            card1.visibility = View.GONE
            card2.visibility = View.VISIBLE
            card3.visibility = View.GONE
        }

        btnSubmit1?.setOnClickListener {
            Toast.makeText(this, "Assignment 1 Submitted Successfully!", Toast.LENGTH_SHORT).show()
            btnSubmit1.visibility = View.GONE
            val status1 = findViewById<TextView>(R.id.status1)
            status1.text = "Submitted"
            status1.setTextColor(ContextCompat.getColor(this, R.color.status_submitted_text))
            status1.background = ContextCompat.getDrawable(this, R.drawable.bg_status_submitted)
        }

        btnSubmit3?.setOnClickListener {
            Toast.makeText(this, "Assignment 3 Submitted Successfully!", Toast.LENGTH_SHORT).show()
            btnSubmit3.visibility = View.GONE
            val status3 = findViewById<TextView>(R.id.status3)
            status3.text = "Submitted"
            status3.setTextColor(ContextCompat.getColor(this, R.color.status_submitted_text))
            status3.background = ContextCompat.getDrawable(this, R.drawable.bg_status_submitted)
        }
    }
}

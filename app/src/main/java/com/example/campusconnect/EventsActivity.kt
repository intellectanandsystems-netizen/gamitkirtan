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

class EventsActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_events)

        val toolbar = findViewById<LinearLayout>(R.id.toolbar)
        val btnBack = findViewById<ImageButton>(R.id.btnBack)

        val chipAll = findViewById<TextView>(R.id.chipAllEvents)
        val chipTech = findViewById<TextView>(R.id.chipTech)
        val chipCultural = findViewById<TextView>(R.id.chipCultural)
        val chipSports = findViewById<TextView>(R.id.chipSports)

        val card1 = findViewById<LinearLayout>(R.id.cardEvent1)
        val card2 = findViewById<LinearLayout>(R.id.cardEvent2)
        val card3 = findViewById<LinearLayout>(R.id.cardEvent3)

        val btnRsvp1 = findViewById<Button>(R.id.btnRsvp1)
        val btnRsvp2 = findViewById<Button>(R.id.btnRsvp2)
        val btnRsvp3 = findViewById<Button>(R.id.btnRsvp3)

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
            val chips = listOf(chipAll, chipTech, chipCultural, chipSports)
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

        chipTech.setOnClickListener {
            updateChips(chipTech)
            card1.visibility = View.VISIBLE
            card2.visibility = View.GONE
            card3.visibility = View.GONE
        }

        chipCultural.setOnClickListener {
            updateChips(chipCultural)
            card1.visibility = View.GONE
            card2.visibility = View.VISIBLE
            card3.visibility = View.GONE
        }

        chipSports.setOnClickListener {
            updateChips(chipSports)
            card1.visibility = View.GONE
            card2.visibility = View.GONE
            card3.visibility = View.VISIBLE
        }

        fun setupRsvpToggle(button: Button, eventName: String) {
            var isRegistered = false
            button.setOnClickListener {
                isRegistered = !isRegistered
                if (isRegistered) {
                    button.text = "Registered (Cancel RSVP)"
                    button.background = ContextCompat.getDrawable(this, R.drawable.bg_status_submitted)
                    button.setTextColor(ContextCompat.getColor(this, R.color.status_submitted_text))
                    Toast.makeText(this, "RSVP Confirmed for $eventName!", Toast.LENGTH_SHORT).show()
                } else {
                    button.text = "Register / RSVP Now"
                    button.background = ContextCompat.getDrawable(this, R.drawable.bg_primary_button)
                    button.setTextColor(ContextCompat.getColor(this, R.color.white))
                    Toast.makeText(this, "RSVP Cancelled for $eventName", Toast.LENGTH_SHORT).show()
                }
            }
        }

        setupRsvpToggle(btnRsvp1, "Tech Symposium")
        setupRsvpToggle(btnRsvp2, "Cultural Fest")
        setupRsvpToggle(btnRsvp3, "Sports Championship")
    }
}

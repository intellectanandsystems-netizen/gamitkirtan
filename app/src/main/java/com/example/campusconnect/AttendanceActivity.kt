package com.example.campusconnect

import android.os.Bundle
import android.view.View
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class AttendanceActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_attendance)

        val toolbar = findViewById<LinearLayout>(R.id.toolbar)
        val btnBack = findViewById<ImageButton>(R.id.btnBack)

        val chipAll = findViewById<TextView>(R.id.chipAllSubjects)
        val chipAbove90 = findViewById<TextView>(R.id.chipAbove90)
        val chipNeedsFocus = findViewById<TextView>(R.id.chipNeedsFocus)

        val cardSub1 = findViewById<LinearLayout>(R.id.cardSub1)
        val cardSub2 = findViewById<LinearLayout>(R.id.cardSub2)
        val cardSub3 = findViewById<LinearLayout>(R.id.cardSub3)
        val cardSub4 = findViewById<LinearLayout>(R.id.cardSub4)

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

        fun selectChip(selected: TextView) {
            listOf(chipAll, chipAbove90, chipNeedsFocus).forEach { chip ->
                if (chip == selected) {
                    chip.background = ContextCompat.getDrawable(this, R.drawable.bg_chip_selected)
                    chip.setTextColor(ContextCompat.getColor(this, R.color.chip_selected_text))
                } else {
                    chip.background = ContextCompat.getDrawable(this, R.drawable.bg_chip_unselected)
                    chip.setTextColor(ContextCompat.getColor(this, R.color.chip_unselected_text))
                }
            }
        }

        chipAll.setOnClickListener {
            selectChip(chipAll)
            cardSub1.visibility = View.VISIBLE
            cardSub2.visibility = View.VISIBLE
            cardSub3.visibility = View.VISIBLE
            cardSub4.visibility = View.VISIBLE
        }

        chipAbove90.setOnClickListener {
            selectChip(chipAbove90)
            cardSub1.visibility = View.VISIBLE
            cardSub2.visibility = View.GONE
            cardSub3.visibility = View.VISIBLE
            cardSub4.visibility = View.GONE
        }

        chipNeedsFocus.setOnClickListener {
            selectChip(chipNeedsFocus)
            cardSub1.visibility = View.GONE
            cardSub2.visibility = View.VISIBLE
            cardSub3.visibility = View.GONE
            cardSub4.visibility = View.VISIBLE
        }
    }
}

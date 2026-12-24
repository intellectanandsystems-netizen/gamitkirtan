package com.example.campusconnect

import android.os.Bundle
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.content.ContextCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class TimetableActivity : AppCompatActivity() {

    private data class LectureInfo(
        val time: String,
        val room: String,
        val subject: String,
        val professor: String
    )

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_timetable)

        val toolbar = findViewById<LinearLayout>(R.id.toolbar)
        val btnBack = findViewById<ImageButton>(R.id.btnBack)

        val chipMon = findViewById<TextView>(R.id.chipMon)
        val chipTue = findViewById<TextView>(R.id.chipTue)
        val chipWed = findViewById<TextView>(R.id.chipWed)
        val chipThu = findViewById<TextView>(R.id.chipThu)
        val chipFri = findViewById<TextView>(R.id.chipFri)

        val tvActiveDayTitle = findViewById<TextView>(R.id.tvActiveDayTitle)

        val tvTime1 = findViewById<TextView>(R.id.tvTime1)
        val tvRoom1 = findViewById<TextView>(R.id.tvRoom1)
        val tvSubject1 = findViewById<TextView>(R.id.tvSubject1)
        val tvProf1 = findViewById<TextView>(R.id.tvProf1)

        val tvTime2 = findViewById<TextView>(R.id.tvTime2)
        val tvRoom2 = findViewById<TextView>(R.id.tvRoom2)
        val tvSubject2 = findViewById<TextView>(R.id.tvSubject2)
        val tvProf2 = findViewById<TextView>(R.id.tvProf2)

        val tvTime3 = findViewById<TextView>(R.id.tvTime3)
        val tvRoom3 = findViewById<TextView>(R.id.tvRoom3)
        val tvSubject3 = findViewById<TextView>(R.id.tvSubject3)
        val tvProf3 = findViewById<TextView>(R.id.tvProf3)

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

        val scheduleMap = mapOf(
            chipMon to Triple(
                "Monday Schedule",
                listOf(
                    LectureInfo("09:00 AM - 10:30 AM", "Room 302", "Data Structures & Algorithms", "Instructor: Prof. Rajesh Sharma"),
                    LectureInfo("10:45 AM - 12:15 PM", "Lab 02", "DBMS Lab (SQL & Normalization)", "Instructor: Dr. Meena Verma"),
                    LectureInfo("01:30 PM - 03:00 PM", "Room 105", "Software Engineering", "Instructor: Prof. Amit Kumar")
                ),
                Unit
            ),
            chipTue to Triple(
                "Tuesday Schedule",
                listOf(
                    LectureInfo("09:00 AM - 10:30 AM", "Room 201", "Object-Oriented Programming", "Instructor: Prof. Sunita Rao"),
                    LectureInfo("10:45 AM - 12:15 PM", "Room 304", "Mathematics III (Discrete)", "Instructor: Dr. R.K. Gupta"),
                    LectureInfo("02:00 PM - 04:00 PM", "Lab 01", "DSA Coding Workshop", "Instructor: Prof. Rajesh Sharma")
                ),
                Unit
            ),
            chipWed to Triple(
                "Wednesday Schedule",
                listOf(
                    LectureInfo("09:00 AM - 10:30 AM", "Room 105", "Database Management Systems", "Instructor: Dr. Meena Verma"),
                    LectureInfo("10:45 AM - 12:15 PM", "Room 302", "Computer Networks", "Instructor: Prof. S.K. Joshi"),
                    LectureInfo("01:30 PM - 03:00 PM", "Auditorium", "Soft Skills & Communication", "Instructor: Prof. Anjali Sen")
                ),
                Unit
            ),
            chipThu to Triple(
                "Thursday Schedule",
                listOf(
                    LectureInfo("09:00 AM - 10:30 AM", "Lab 03", "Networks & Linux Lab", "Instructor: Prof. S.K. Joshi"),
                    LectureInfo("10:45 AM - 12:15 PM", "Room 201", "Software Engineering", "Instructor: Prof. Amit Kumar"),
                    LectureInfo("02:00 PM - 03:30 PM", "Room 304", "Mathematics III (Calculus)", "Instructor: Dr. R.K. Gupta")
                ),
                Unit
            ),
            chipFri to Triple(
                "Friday Schedule",
                listOf(
                    LectureInfo("09:00 AM - 10:30 AM", "Room 302", "Data Structures & Algorithms", "Instructor: Prof. Rajesh Sharma"),
                    LectureInfo("10:45 AM - 12:15 PM", "Room 105", "Object-Oriented Programming", "Instructor: Prof. Sunita Rao"),
                    LectureInfo("01:30 PM - 03:30 PM", "Seminar Hall", "Guest Lecture & Seminar", "Instructor: Department HOD")
                ),
                Unit
            )
        )

        fun selectDay(selectedChip: TextView) {
            val chips = listOf(chipMon, chipTue, chipWed, chipThu, chipFri)
            chips.forEach { chip ->
                if (chip == selectedChip) {
                    chip.background = ContextCompat.getDrawable(this, R.drawable.bg_chip_selected)
                    chip.setTextColor(ContextCompat.getColor(this, R.color.chip_selected_text))
                } else {
                    chip.background = ContextCompat.getDrawable(this, R.drawable.bg_chip_unselected)
                    chip.setTextColor(ContextCompat.getColor(this, R.color.chip_unselected_text))
                }
            }

            val data = scheduleMap[selectedChip] ?: return
            tvActiveDayTitle.text = data.first
            val lectures = data.second

            tvTime1.text = lectures[0].time
            tvRoom1.text = lectures[0].room
            tvSubject1.text = lectures[0].subject
            tvProf1.text = lectures[0].professor

            tvTime2.text = lectures[1].time
            tvRoom2.text = lectures[1].room
            tvSubject2.text = lectures[1].subject
            tvProf2.text = lectures[1].professor

            tvTime3.text = lectures[2].time
            tvRoom3.text = lectures[2].room
            tvSubject3.text = lectures[2].subject
            tvProf3.text = lectures[2].professor
        }

        chipMon.setOnClickListener { selectDay(chipMon) }
        chipTue.setOnClickListener { selectDay(chipTue) }
        chipWed.setOnClickListener { selectDay(chipWed) }
        chipThu.setOnClickListener { selectDay(chipThu) }
        chipFri.setOnClickListener { selectDay(chipFri) }
    }
}

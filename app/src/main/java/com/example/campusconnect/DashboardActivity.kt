package com.example.campusconnect

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.widget.AdapterView
import android.widget.ArrayAdapter
import android.widget.FrameLayout
import android.widget.ImageButton
import android.widget.LinearLayout
import android.widget.Spinner
import android.widget.TextView
import androidx.activity.OnBackPressedCallback
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.cardview.widget.CardView
import androidx.core.view.GravityCompat
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.core.view.updatePadding
import androidx.drawerlayout.widget.DrawerLayout
import androidx.recyclerview.widget.GridLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.android.material.navigation.NavigationView

class DashboardActivity : AppCompatActivity() {

    private lateinit var drawerLayout: DrawerLayout
    private lateinit var tvStudentId: TextView
    private lateinit var tvStatAttendance: TextView
    private lateinit var tvStatTasks: TextView
    private lateinit var tvStatGpa: TextView

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_dashboard)

        WindowInsetsControllerCompat(window, window.decorView).apply {
            isAppearanceLightStatusBars = false
            isAppearanceLightNavigationBars = true
        }

        drawerLayout = findViewById(R.id.drawerLayout)
        tvStudentId = findViewById(R.id.tvStudentId)
        tvStatAttendance = findViewById(R.id.tvStatAttendance)
        tvStatTasks = findViewById(R.id.tvStatTasks)
        tvStatGpa = findViewById(R.id.tvStatGpa)

        val headerContent = findViewById<LinearLayout>(R.id.headerContent)
        val rvDashboardMenu = findViewById<RecyclerView>(R.id.rvDashboardMenu)
        val navigationView = findViewById<NavigationView>(R.id.navigationView)

        val baseHeaderTop = headerContent.paddingTop
        val baseGridBottom = rvDashboardMenu.paddingBottom

        ViewCompat.setOnApplyWindowInsetsListener(drawerLayout) { _, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            headerContent.updatePadding(top = baseHeaderTop + systemBars.top)
            rvDashboardMenu.updatePadding(bottom = baseGridBottom + systemBars.bottom)
            navigationView.updatePadding(top = systemBars.top, bottom = systemBars.bottom)
            insets
        }

        applySavedUserProfile(navigationView)
        setupHeaderActions()
        setupDrawerNavigation(navigationView)
        setupFilters()
        setupMenuGrid(rvDashboardMenu)

        onBackPressedDispatcher.addCallback(this, object : OnBackPressedCallback(true) {
            override fun handleOnBackPressed() {
                if (drawerLayout.isDrawerOpen(GravityCompat.START)) {
                    drawerLayout.closeDrawer(GravityCompat.START)
                } else {
                    isEnabled = false
                    onBackPressedDispatcher.onBackPressed()
                }
            }
        })
    }

    private fun applySavedUserProfile(navigationView: NavigationView) {
        val prefs = getSharedPreferences("campus_prefs", MODE_PRIVATE)
        val savedName = prefs.getString("student_name", null)
        val savedCourse = prefs.getString("student_course", null)
        if (!savedName.isNullOrBlank()) {
            findViewById<TextView>(R.id.tvStudentName).text = savedName
            navigationView.getHeaderView(0)
                ?.findViewById<TextView>(R.id.tvDrawerName)?.text = savedName
        }
        if (!savedCourse.isNullOrBlank()) {
            findViewById<TextView>(R.id.tvProgramName).text = savedCourse
        }
    }

    private fun setupHeaderActions() {
        findViewById<ImageButton>(R.id.btnMenu).setOnClickListener {
            drawerLayout.openDrawer(GravityCompat.START)
        }

        findViewById<FrameLayout>(R.id.btnNotificationsContainer).setOnClickListener {
            startActivity(Intent(this, NotificationsActivity::class.java))
        }

        findViewById<CardView>(R.id.btnProfileAvatar).setOnClickListener {
            startActivity(Intent(this, ProfileActivity::class.java))
        }
    }

    private fun setupDrawerNavigation(navigationView: NavigationView) {
        navigationView.setNavigationItemSelectedListener { menuItem ->
            drawerLayout.closeDrawer(GravityCompat.START)
            when (menuItem.itemId) {
                R.id.nav_profile -> startActivity(Intent(this, ProfileActivity::class.java))
                R.id.nav_attendance -> startActivity(Intent(this, AttendanceActivity::class.java))
                R.id.nav_timetable -> startActivity(Intent(this, TimetableActivity::class.java))
                R.id.nav_assignments -> startActivity(Intent(this, AssignmentActivity::class.java))
                R.id.nav_exam -> startActivity(Intent(this, ExamActivity::class.java))
                R.id.nav_library -> startActivity(Intent(this, LibraryActivity::class.java))
                R.id.nav_events -> startActivity(Intent(this, EventsActivity::class.java))
                R.id.nav_notifications -> startActivity(Intent(this, NotificationsActivity::class.java))
                R.id.nav_settings -> startActivity(Intent(this, SettingsActivity::class.java))
                R.id.nav_logout -> {
                    startActivity(Intent(this, LoginActivity::class.java))
                    finish()
                }
            }
            true
        }
    }

    private fun setupFilters() {
        val spinnerSemester = findViewById<Spinner>(R.id.spinnerAcademicYear)
        val spinnerTrack = findViewById<Spinner>(R.id.spinnerExam)

        val semesters = listOf("Semester 5", "Semester 4", "Semester 3")
        val tracks = listOf(
            "B.Tech CSE (Core)",
            "AI & ML Specialization",
            "Cloud & DevOps Track"
        )

        spinnerSemester.adapter = ArrayAdapter(
            this,
            R.layout.item_dashboard_spinner,
            semesters
        ).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

        spinnerTrack.adapter = ArrayAdapter(
            this,
            R.layout.item_dashboard_spinner,
            tracks
        ).apply {
            setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        }

        spinnerSemester.onItemSelectedListener = object : AdapterView.OnItemSelectedListener {
            override fun onItemSelected(
                parent: AdapterView<*>?,
                view: View?,
                position: Int,
                id: Long,
            ) {
                when (position) {
                    0 -> {
                        tvStudentId.text = "Roll No: CC-2024-054  •  Sem 5"
                        tvStatAttendance.text = "91.2%"
                        tvStatTasks.text = "2 Due"
                        tvStatGpa.text = "8.74"
                    }
                    1 -> {
                        tvStudentId.text = "Roll No: CC-2024-054  •  Sem 4"
                        tvStatAttendance.text = "88.5%"
                        tvStatTasks.text = "Completed"
                        tvStatGpa.text = "8.52"
                    }
                    else -> {
                        tvStudentId.text = "Roll No: CC-2024-054  •  Sem 3"
                        tvStatAttendance.text = "93.0%"
                        tvStatTasks.text = "Completed"
                        tvStatGpa.text = "8.40"
                    }
                }
            }

            override fun onNothingSelected(parent: AdapterView<*>?) = Unit
        }
    }

    private fun setupMenuGrid(recyclerView: RecyclerView) {
        val items = listOf(
            DashboardMenuItem(
                id = "attendance",
                title = "Attendance",
                subtitle = "91.2% Safe",
                iconRes = R.drawable.ic_card_attendance,
                iconTintRes = R.color.accent_teal,
                circleBgTintRes = R.color.bg_tint_teal
            ),
            DashboardMenuItem(
                id = "timetable",
                title = "Timetable",
                subtitle = "3 Today",
                iconRes = R.drawable.ic_card_timetable,
                iconTintRes = R.color.primary_blue,
                circleBgTintRes = R.color.bg_tint_blue
            ),
            DashboardMenuItem(
                id = "assignments",
                title = "Assignments",
                subtitle = "2 Pending",
                iconRes = R.drawable.ic_card_courses,
                iconTintRes = R.color.accent_amber,
                circleBgTintRes = R.color.bg_tint_amber
            ),
            DashboardMenuItem(
                id = "exams",
                title = "Examinations",
                subtitle = "Hall Ticket",
                iconRes = R.drawable.ic_card_exam_form,
                iconTintRes = R.color.accent_purple,
                circleBgTintRes = R.color.bg_tint_purple
            ),
            DashboardMenuItem(
                id = "library",
                title = "Library",
                subtitle = "2 Issued",
                iconRes = R.drawable.ic_card_library,
                iconTintRes = R.color.accent_emerald,
                circleBgTintRes = R.color.bg_tint_emerald
            ),
            DashboardMenuItem(
                id = "events",
                title = "Events",
                subtitle = "3 Upcoming",
                iconRes = R.drawable.ic_card_events,
                iconTintRes = R.color.accent_rose,
                circleBgTintRes = R.color.bg_tint_rose
            ),
            DashboardMenuItem(
                id = "notices",
                title = "Notices",
                subtitle = "2 Unread",
                iconRes = R.drawable.ic_card_notices,
                iconTintRes = R.color.badge_red,
                circleBgTintRes = R.color.bg_tint_rose
            ),
            DashboardMenuItem(
                id = "profile",
                title = "My Profile",
                subtitle = "Student ID",
                iconRes = R.drawable.ic_card_admission,
                iconTintRes = R.color.accent_sky,
                circleBgTintRes = R.color.bg_tint_sky
            ),
            DashboardMenuItem(
                id = "settings",
                title = "Settings",
                subtitle = "Preferences",
                iconRes = R.drawable.ic_card_settings,
                iconTintRes = R.color.accent_slate,
                circleBgTintRes = R.color.bg_tint_slate
            )
        )

        val spacingPx = (12 * resources.displayMetrics.density).toInt()
        recyclerView.layoutManager = GridLayoutManager(this, 3)
        recyclerView.addItemDecoration(GridSpacingItemDecoration(3, spacingPx))
        recyclerView.adapter = DashboardMenuAdapter(items) { item ->
            handleMenuClick(item)
        }
    }

    private fun handleMenuClick(item: DashboardMenuItem) {
        when (item.id) {
            "attendance" -> startActivity(Intent(this, AttendanceActivity::class.java))
            "timetable" -> startActivity(Intent(this, TimetableActivity::class.java))
            "assignments" -> startActivity(Intent(this, AssignmentActivity::class.java))
            "exams" -> startActivity(Intent(this, ExamActivity::class.java))
            "library" -> startActivity(Intent(this, LibraryActivity::class.java))
            "events" -> startActivity(Intent(this, EventsActivity::class.java))
            "notices" -> startActivity(Intent(this, NotificationsActivity::class.java))
            "profile" -> startActivity(Intent(this, ProfileActivity::class.java))
            "settings" -> startActivity(Intent(this, SettingsActivity::class.java))
        }
    }
}

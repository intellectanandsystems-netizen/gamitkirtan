
package com.example.campusconnect

import android.content.Intent
import android.os.Bundle
import android.widget.*
import androidx.appcompat.app.AppCompatActivity

class RegistrationActivity : AppCompatActivity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registration)

        val name = findViewById<EditText>(R.id.etName)
        val email = findViewById<EditText>(R.id.etEmail)
        val phone = findViewById<EditText>(R.id.etPhone)
        val course = findViewById<Spinner>(R.id.spCourse)
        val semester = findViewById<Spinner>(R.id.spSemester)
        val bloodGroup = findViewById<Spinner>(R.id.spBloodGroup)
        val password = findViewById<EditText>(R.id.etPassword)
        val confirmPassword = findViewById<EditText>(R.id.etConfirmPassword)
        val register = findViewById<Button>(R.id.btnRegister)

        val courses = arrayOf(
            "Select Course",
            "BCA",
            "BBA",
            "B.Com",
            "B.Tech"
        )

        val semesters = arrayOf(
            "Select Semester",
            "Semester 1",
            "Semester 2",
            "Semester 3",
            "Semester 4",
            "Semester 5",
            "Semester 6"
        )

        val bloodGroups = arrayOf(
            "Select Blood Group",
            "A+",
            "A-",
            "B+",
            "B-",
            "AB+",
            "AB-",
            "O+",
            "O-"
        )

        val courseAdapter = ArrayAdapter(
            this,
            R.layout.item_spinner,
            courses
        )
        courseAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        course.adapter = courseAdapter

        val semesterAdapter = ArrayAdapter(
            this,
            R.layout.item_spinner,
            semesters
        )
        semesterAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        semester.adapter = semesterAdapter

        val bloodGroupAdapter = ArrayAdapter(
            this,
            R.layout.item_spinner,
            bloodGroups
        )
        bloodGroupAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item)
        bloodGroup.adapter = bloodGroupAdapter

        register.setOnClickListener {
            val passStr = password.text.toString()
            val confirmPassStr = confirmPassword.text.toString()

            if (name.text.isEmpty() || email.text.isEmpty() || phone.text.isEmpty() || passStr.isEmpty() || confirmPassStr.isEmpty()) {
                Toast.makeText(this, "Please fill in all details", Toast.LENGTH_SHORT).show()
            } else if (passStr != confirmPassStr) {
                Toast.makeText(this, "Passwords do not match", Toast.LENGTH_SHORT).show()
            } else {
                val selectedCourse = course.selectedItem?.toString().orEmpty()
                getSharedPreferences("campus_prefs", MODE_PRIVATE).edit().apply {
                    putString("student_name", name.text.toString().trim())
                    putString("student_email", email.text.toString().trim())
                    putString("student_phone", phone.text.toString().trim())
                    if (selectedCourse.isNotBlank() && selectedCourse != "Select Course") {
                        putString("student_course", selectedCourse)
                    }
                    apply()
                }
                Toast.makeText(this, "Registration Successful!", Toast.LENGTH_SHORT).show()
                val intent = Intent(this, LoginActivity::class.java)
                startActivity(intent)
                finish()
            }
        }
    }
}

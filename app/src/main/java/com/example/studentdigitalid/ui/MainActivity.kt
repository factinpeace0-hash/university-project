package com.example.studentdigitalid.ui

import android.app.Activity
import android.app.AlertDialog
import android.content.Intent
import android.graphics.Color
import android.graphics.drawable.GradientDrawable
import android.os.Bundle
import android.view.GestureDetector
import android.view.MotionEvent
import android.view.animation.AlphaAnimation
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast
import com.example.studentdigitalid.R
import com.example.studentdigitalid.model.Student

class MainActivity : Activity() {

    private lateinit var student: Student
    private lateinit var card: LinearLayout

    private val cardColors = listOf("#123B35", "#642F3D", "#315844")
    private var currentColorIndex = 0

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)

        student = Student(
            "Faizan Raza", "Add your ID",
            "University of Central Punjab (UCP)", "Computer Science",
            "BS Computer Science", "3rd Semester", "2025–27"
        )

        card = findViewById(R.id.card)
        showStudent()
        setupCardGestures()

        findViewById<Button>(R.id.btnMenu).setOnClickListener { showMenu() }

        val fade = AlphaAnimation(0f, 1f).apply { duration = 450 }
        card.startAnimation(fade)
    }

    private fun setupCardGestures() {
        val detector = GestureDetector(this, object : GestureDetector.SimpleOnGestureListener() {
            override fun onDown(event: MotionEvent): Boolean = true

            override fun onDoubleTap(event: MotionEvent): Boolean {
                currentColorIndex = (currentColorIndex + 1) % cardColors.size
                val background = card.background.mutate() as GradientDrawable
                background.setColor(Color.parseColor(cardColors[currentColorIndex]))
                Toast.makeText(this@MainActivity, "Card colour changed", Toast.LENGTH_SHORT).show()
                return true
            }
        })
        card.setOnTouchListener { _, event -> detector.onTouchEvent(event) }
    }

    private fun showStudent() {
        findViewById<TextView>(R.id.tvName).text = student.name
        findViewById<TextView>(R.id.tvId).text = "Student ID: ${student.studentId}"
        findViewById<TextView>(R.id.tvUniversity).text = student.university
        findViewById<TextView>(R.id.tvDepartment).text = student.department
        findViewById<TextView>(R.id.tvProgram).text = student.program
        findViewById<TextView>(R.id.tvSemester).text = student.semester
        findViewById<TextView>(R.id.tvSession).text = student.session

        val initials = student.name.trim().split(" ")
            .filter { it.isNotEmpty() }.take(2).joinToString("") { it.first().uppercase() }
        findViewById<TextView>(R.id.tvInitials).text = initials.ifEmpty { "ST" }
    }

    private fun showMenu() {
        val options = arrayOf("Edit Student Details", "About App")
        AlertDialog.Builder(this)
            .setTitle("Student Portal")
            .setItems(options) { _, which ->
                if (which == 0) {
                    val intent = Intent(this, EditActivity::class.java).apply {
                        putExtra("name", student.name)
                        putExtra("id", student.studentId)
                        putExtra("university", student.university)
                        putExtra("department", student.department)
                        putExtra("program", student.program)
                        putExtra("semester", student.semester)
                        putExtra("session", student.session)
                    }
                    startActivityForResult(intent, 1)
                } else {
                    AlertDialog.Builder(this)
                        .setTitle("About")
                        .setMessage("Student Digital ID Card\nMade with Kotlin and XML.")
                        .setPositiveButton("OK", null)
                        .show()
                }
            }.show()
    }

    @Deprecated("Simple result flow for beginner lecture practice")
    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == 1 && resultCode == RESULT_OK && data != null) {
            student.name = data.getStringExtra("name") ?: student.name
            student.studentId = data.getStringExtra("id") ?: student.studentId
            student.university = data.getStringExtra("university") ?: student.university
            student.department = data.getStringExtra("department") ?: student.department
            student.program = data.getStringExtra("program") ?: student.program
            student.semester = data.getStringExtra("semester") ?: student.semester
            student.session = data.getStringExtra("session") ?: student.session
            showStudent()
            Toast.makeText(this, "Student Card Updated Successfully!", Toast.LENGTH_SHORT).show()
        }
    }
}

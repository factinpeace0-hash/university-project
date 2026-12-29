package com.example.studentdigitalid

import android.Manifest
import android.app.Activity
import android.app.AlertDialog
import android.app.NotificationChannel
import android.app.NotificationManager
import android.content.Intent
import android.content.pm.PackageManager
import android.graphics.Color
import android.net.Uri
import android.os.Build
import android.os.Bundle
import android.view.animation.AlphaAnimation
import android.widget.Button
import android.widget.LinearLayout
import android.widget.TextView
import android.widget.Toast

class MainActivity : Activity() {

    private lateinit var student: Student
    private lateinit var card: LinearLayout
    private val channelId = "student_card_channel"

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

        findViewById<Button>(R.id.btnMenu).setOnClickListener {
            showMenu()
        }

        // Lecture 2: list and loop concepts are used for simple theme choices.
        val themeButtons = listOf(
            findViewById<Button>(R.id.btnEmerald),
            findViewById<Button>(R.id.btnBurgundy),
            findViewById<Button>(R.id.btnForest)
        )
        val colors = listOf("#123B35", "#642F3D", "#315844")
        for (i in themeButtons.indices) {
            themeButtons[i].setOnClickListener {
                card.setBackgroundColor(Color.parseColor(colors[i]))
                Toast.makeText(this, "Card colour changed", Toast.LENGTH_SHORT).show()
            }
        }

        findViewById<Button>(R.id.btnNotify).setOnClickListener {
            showNotification()
        }
        findViewById<Button>(R.id.btnContact).setOnClickListener {
            showContactOptions()
        }

        // Lecture 9: a small fade animation when the card appears.
        val fade = AlphaAnimation(0f, 1f)
        fade.duration = 450
        card.startAnimation(fade)
    }

    private fun showStudent() {
        findViewById<TextView>(R.id.tvName).text = student.name
        findViewById<TextView>(R.id.tvId).text = "Student ID: ${student.studentId}"
        findViewById<TextView>(R.id.tvUniversity).text = student.university
        findViewById<TextView>(R.id.tvDepartment).text = student.department
        findViewById<TextView>(R.id.tvProgram).text = student.program
        findViewById<TextView>(R.id.tvSemester).text = student.semester
        findViewById<TextView>(R.id.tvSession).text = student.session

        val words = student.name.trim().split(" ")
        val initials = words.filter { it.isNotEmpty() }.take(2).joinToString("") {
            it.first().uppercase()
        }
        findViewById<TextView>(R.id.tvInitials).text = if (initials.isEmpty()) "ST" else initials
    }

    private fun showMenu() {
        val options = arrayOf("Edit Student Details", "About App")
        AlertDialog.Builder(this)
            .setTitle("Student Portal")
            .setItems(options) { _, which ->
                if (which == 0) {
                    val intent = Intent(this, EditActivity::class.java)
                    intent.putExtra("name", student.name)
                    intent.putExtra("id", student.studentId)
                    intent.putExtra("university", student.university)
                    intent.putExtra("department", student.department)
                    intent.putExtra("program", student.program)
                    intent.putExtra("semester", student.semester)
                    intent.putExtra("session", student.session)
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

    private fun showContactOptions() {
        val options = arrayOf("Open SMS", "Open Email", "Open Phone Dialer")
        AlertDialog.Builder(this).setTitle("Contact")
            .setItems(options) { _, which ->
                when (which) {
                    0 -> {
                        val sms = Intent(Intent.ACTION_SENDTO, Uri.parse("smsto:"))
                        startActivity(Intent.createChooser(sms, "Choose SMS app"))
                    }
                    1 -> {
                        val email = Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:"))
                        startActivity(Intent.createChooser(email, "Choose email app"))
                    }
                    2 -> {
                        val dial = Intent(Intent.ACTION_DIAL, Uri.parse("tel:"))
                        startActivity(dial)
                    }
                }
            }.show()
    }

    private fun showNotification() {
        if (Build.VERSION.SDK_INT >= 33 &&
            checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
            requestPermissions(arrayOf(Manifest.permission.POST_NOTIFICATIONS), 22)
            Toast.makeText(this, "Allow notifications to see the sample", Toast.LENGTH_SHORT).show()
            return
        }

        val manager = getSystemService(NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                channelId, "Student Card Updates", NotificationManager.IMPORTANCE_DEFAULT
            )
            manager.createNotificationChannel(channel)
        }

        val builder = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            android.app.Notification.Builder(this, channelId)
        } else {
            @Suppress("DEPRECATION")
            android.app.Notification.Builder(this)
        }

        val notification = builder
            .setSmallIcon(android.R.drawable.ic_dialog_info)
            .setContentTitle("Student Digital ID")
            .setContentText("Your student card is ready.")
            .setAutoCancel(true)
            .build()
        manager.notify(1, notification)
        Toast.makeText(this, "Notification sent", Toast.LENGTH_SHORT).show()
    }
}

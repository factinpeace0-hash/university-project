package com.example.studentdigitalid.ui

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import com.example.studentdigitalid.R

class EditActivity : Activity() {

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_edit)

        val etName = findViewById<EditText>(R.id.etName)
        val etId = findViewById<EditText>(R.id.etId)
        val etUniversity = findViewById<EditText>(R.id.etUniversity)
        val etDepartment = findViewById<EditText>(R.id.etDepartment)
        val etProgram = findViewById<EditText>(R.id.etProgram)
        val etSemester = findViewById<EditText>(R.id.etSemester)
        val etSession = findViewById<EditText>(R.id.etSession)

        etName.setText(intent.getStringExtra("name"))
        etId.setText(intent.getStringExtra("id"))
        etUniversity.setText(intent.getStringExtra("university"))
        etDepartment.setText(intent.getStringExtra("department"))
        etProgram.setText(intent.getStringExtra("program"))
        etSemester.setText(intent.getStringExtra("semester"))
        etSession.setText(intent.getStringExtra("session"))

        findViewById<Button>(R.id.btnSave).setOnClickListener {
            if (etName.text.toString().trim().isEmpty()) {
                etName.error = "Enter student name"
                Toast.makeText(this, "Name is required", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }

            val result = Intent()
            result.putExtra("name", etName.text.toString())
            result.putExtra("id", etId.text.toString())
            result.putExtra("university", etUniversity.text.toString())
            result.putExtra("department", etDepartment.text.toString())
            result.putExtra("program", etProgram.text.toString())
            result.putExtra("semester", etSemester.text.toString())
            result.putExtra("session", etSession.text.toString())
            setResult(RESULT_OK, result)
            finish()
        }
    }
}

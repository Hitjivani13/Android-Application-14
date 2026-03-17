package com.example.project;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.project.data.StudentEntity;
import com.example.project.viewmodel.StudentViewModel;
import com.google.android.material.appbar.MaterialToolbar;

public class StudentDetailActivity extends AppCompatActivity {

    private StudentViewModel studentViewModel;
    private StudentEntity currentStudent;
    private int studentId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_student_detail);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        studentId = getIntent().getIntExtra("STUDENT_ID", -1);
        studentViewModel = new ViewModelProvider(this).get(StudentViewModel.class);

        if (studentId != -1) {
            studentViewModel.getStudentById(studentId).observe(this, student -> {
                if (student != null) {
                    currentStudent = student;
                    populateViews(student);
                }
            });
        }

        studentViewModel.getToastMessage().observe(this, msg -> {
            if (msg != null && msg.contains("deleted")) {
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
                finish();
            }
        });

        findViewById(R.id.btn_edit).setOnClickListener(v -> {
            Intent intent = new Intent(this, EditStudentActivity.class);
            intent.putExtra("STUDENT_ID", studentId);
            startActivity(intent);
        });

        findViewById(R.id.btn_delete).setOnClickListener(v -> {
            new AlertDialog.Builder(this)
                    .setTitle("Delete Student")
                    .setMessage("Are you sure you want to delete " +
                            (currentStudent != null ? currentStudent.name : "this student") + "?")
                    .setPositiveButton("Delete", (d, w) -> {
                        if (currentStudent != null) studentViewModel.delete(currentStudent);
                    })
                    .setNegativeButton("Cancel", null)
                    .show();
        });
    }

    private void populateViews(StudentEntity s) {
        TextView tvAvatar = findViewById(R.id.tv_avatar);
        TextView tvName = findViewById(R.id.tv_name);
        TextView tvCourse = findViewById(R.id.tv_course);
        TextView tvRoll = findViewById(R.id.tv_roll);
        TextView tvEmail = findViewById(R.id.tv_email);
        TextView tvPhone = findViewById(R.id.tv_phone);
        TextView tvAddress = findViewById(R.id.tv_address);

        tvName.setText(s.name);
        tvCourse.setText(s.course);
        tvRoll.setText(s.rollNumber);
        tvEmail.setText(s.email);
        tvPhone.setText(s.phone);
        tvAddress.setText(s.address);

        // Avatar initials
        if (s.name != null && !s.name.isEmpty()) {
            String initials = String.valueOf(s.name.charAt(0)).toUpperCase();
            if (s.name.contains(" ")) {
                String[] parts = s.name.split(" ");
                if (parts.length > 1 && !parts[1].isEmpty()) {
                    initials += String.valueOf(parts[1].charAt(0)).toUpperCase();
                }
            }
            tvAvatar.setText(initials);
        }
    }
}

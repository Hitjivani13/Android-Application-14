package com.example.project;

import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.project.data.StudentEntity;
import com.example.project.viewmodel.StudentViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class EditStudentActivity extends AppCompatActivity {

    private TextInputLayout tilName, tilRoll, tilCourse, tilEmail, tilPhone, tilAddress;
    private TextInputEditText etName, etRoll, etCourse, etEmail, etPhone, etAddress;
    private ProgressBar progress;
    private StudentViewModel studentViewModel;
    private StudentEntity currentStudent;
    private int studentId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_student);

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(v -> finish());

        tilName = findViewById(R.id.til_name);
        tilRoll = findViewById(R.id.til_roll);
        tilCourse = findViewById(R.id.til_course);
        tilEmail = findViewById(R.id.til_email);
        tilPhone = findViewById(R.id.til_phone);
        tilAddress = findViewById(R.id.til_address);

        etName = findViewById(R.id.et_name);
        etRoll = findViewById(R.id.et_roll);
        etCourse = findViewById(R.id.et_course);
        etEmail = findViewById(R.id.et_email);
        etPhone = findViewById(R.id.et_phone);
        etAddress = findViewById(R.id.et_address);
        progress = findViewById(R.id.progress);

        studentId = getIntent().getIntExtra("STUDENT_ID", -1);
        studentViewModel = new ViewModelProvider(this).get(StudentViewModel.class);

        if (studentId != -1) {
            studentViewModel.getStudentById(studentId).observe(this, student -> {
                if (student != null && currentStudent == null) {
                    currentStudent = student;
                    populateFields(student);
                }
            });
        }

        studentViewModel.getToastMessage().observe(this, msg -> {
            if (msg != null && msg.contains("updated")) {
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
                finish();
            }
        });

        findViewById(R.id.btn_update).setOnClickListener(v -> updateStudent());
        findViewById(R.id.btn_cancel).setOnClickListener(v -> finish());
    }

    private void populateFields(StudentEntity s) {
        etName.setText(s.name);
        etRoll.setText(s.rollNumber);
        etCourse.setText(s.course);
        etEmail.setText(s.email);
        etPhone.setText(s.phone);
        etAddress.setText(s.address);
    }

    private void updateStudent() {
        if (currentStudent == null) return;

        String name = getText(etName);
        String roll = getText(etRoll);
        String course = getText(etCourse);
        String email = getText(etEmail);
        String phone = getText(etPhone);
        String address = getText(etAddress);

        boolean valid = true;

        if (TextUtils.isEmpty(name)) { tilName.setError(getString(R.string.field_required)); valid = false; }
        else { tilName.setError(null); }

        if (TextUtils.isEmpty(roll)) { tilRoll.setError(getString(R.string.field_required)); valid = false; }
        else { tilRoll.setError(null); }

        if (TextUtils.isEmpty(course)) { tilCourse.setError(getString(R.string.field_required)); valid = false; }
        else { tilCourse.setError(null); }

        if (!TextUtils.isEmpty(email) && !android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError(getString(R.string.invalid_email)); valid = false;
        } else { tilEmail.setError(null); }

        if (!valid) return;

        progress.setVisibility(View.VISIBLE);
        currentStudent.setName(name);
        currentStudent.setRollNumber(roll);
        currentStudent.setCourse(course);
        currentStudent.setEmail(email);
        currentStudent.setPhone(phone);
        currentStudent.setAddress(address);
        currentStudent.setSynced(false);
        studentViewModel.update(currentStudent);
    }

    private String getText(TextInputEditText et) {
        return et.getText() != null ? et.getText().toString().trim() : "";
    }
}

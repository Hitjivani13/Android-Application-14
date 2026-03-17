package com.example.project;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.RadioGroup;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.project.viewmodel.AuthViewModel;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class LoginActivity extends AppCompatActivity {

    private static final String ADMIN_EMAIL = "admin@gmail.com";
    private static final String ADMIN_PASSWORD = "12345678";
    private static final String PREFS_NAME = "app_prefs";
    private static final String KEY_ROLE = "user_role";
    private static final String KEY_LOGGED_IN = "logged_in";

    private TextInputLayout tilEmail, tilPassword;
    private TextInputEditText etEmail, etPassword;
    private ProgressBar progress;
    private RadioGroup rgLoginRole;
    private AuthViewModel authViewModel;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        tilEmail = findViewById(R.id.til_email);
        tilPassword = findViewById(R.id.til_password);
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        progress = findViewById(R.id.progress);
        rgLoginRole = findViewById(R.id.rg_login_role);

        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        // Observe student login via Firebase
        authViewModel.getCurrentUser().observe(this, firebaseUser -> {
            // Only handle Firebase login result when student radio is selected
            if (firebaseUser != null && isStudentSelected()) {
                saveSession("student");
                navigateToMain();
            }
        });

        authViewModel.getIsLoading().observe(this, loading -> {
            progress.setVisibility(loading ? View.VISIBLE : View.GONE);
            findViewById(R.id.btn_login).setEnabled(!loading);
        });

        authViewModel.getErrorMessage().observe(this, error -> {
            if (error != null && !error.isEmpty()) {
                Toast.makeText(this, error, Toast.LENGTH_LONG).show();
            }
        });

        findViewById(R.id.btn_login).setOnClickListener(v -> attemptLogin());
        findViewById(R.id.btn_go_register).setOnClickListener(v ->
                startActivity(new Intent(this, RegisterActivity.class)));
    }

    private boolean isStudentSelected() {
        return rgLoginRole.getCheckedRadioButtonId() == R.id.rb_login_student;
    }

    private void attemptLogin() {
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString() : "";

        boolean valid = true;
        if (TextUtils.isEmpty(email)) {
            tilEmail.setError(getString(R.string.field_required));
            valid = false;
        } else {
            tilEmail.setError(null);
        }

        if (TextUtils.isEmpty(password)) {
            tilPassword.setError(getString(R.string.field_required));
            valid = false;
        } else {
            tilPassword.setError(null);
        }

        if (!valid) return;

        if (isStudentSelected()) {
            // Student login via Firebase Auth
            if (password.length() < 6) {
                tilPassword.setError(getString(R.string.password_too_short));
                return;
            }
            authViewModel.login(email, password);
        } else {
            // Admin login — hardcoded credentials
            if (ADMIN_EMAIL.equals(email) && ADMIN_PASSWORD.equals(password)) {
                saveSession("admin");
                navigateToMain();
            } else {
                Toast.makeText(this, "Invalid admin credentials", Toast.LENGTH_SHORT).show();
            }
        }
    }

    private void saveSession(String role) {
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        prefs.edit()
                .putBoolean(KEY_LOGGED_IN, true)
                .putString(KEY_ROLE, role)
                .apply();
    }

    private void navigateToMain() {
        Intent intent = new Intent(this, MainActivity.class);
        startActivity(intent);
        finishAffinity();
    }
}

package com.example.project;

import android.content.Intent;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.project.viewmodel.AuthViewModel;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class RegisterActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "app_prefs";
    private static final String KEY_ROLE = "user_role";
    private static final String KEY_LOGGED_IN = "logged_in";

    private TextInputLayout tilName, tilEmail, tilPassword, tilConfirm;
    private TextInputEditText etName, etEmail, etPassword, etConfirm;
    private ProgressBar progress;
    private AuthViewModel authViewModel;
    private boolean registrationInitiated = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_register);

        tilName = findViewById(R.id.til_name);
        tilEmail = findViewById(R.id.til_email);
        tilPassword = findViewById(R.id.til_password);
        tilConfirm = findViewById(R.id.til_confirm_password);
        etName = findViewById(R.id.et_name);
        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        etConfirm = findViewById(R.id.et_confirm_password);
        progress = findViewById(R.id.progress);

        authViewModel = new ViewModelProvider(this).get(AuthViewModel.class);

        observeViewModel();

        findViewById(R.id.btn_register).setOnClickListener(v -> attemptRegister());
        findViewById(R.id.btn_go_login).setOnClickListener(v -> finish());
    }

    private void observeViewModel() {
        authViewModel.getCurrentUser().observe(this, firebaseUser -> {
            // Only navigate when we triggered a fresh registration, not on initial load
            if (firebaseUser != null && registrationInitiated) {
                registrationInitiated = false;
                saveSession("student");
                startActivity(new Intent(this, MainActivity.class));
                finishAffinity();
            }
        });

        authViewModel.getIsLoading().observe(this, loading -> {
            progress.setVisibility(loading ? View.VISIBLE : View.GONE);
            findViewById(R.id.btn_register).setEnabled(!loading);
        });

        authViewModel.getErrorMessage().observe(this, error -> {
            if (error != null && !error.isEmpty()) {
                Toast.makeText(this, error, Toast.LENGTH_LONG).show();
            }
        });
    }

    private void attemptRegister() {
        String name = etName.getText() != null ? etName.getText().toString().trim() : "";
        String email = etEmail.getText() != null ? etEmail.getText().toString().trim() : "";
        String password = etPassword.getText() != null ? etPassword.getText().toString() : "";
        String confirm = etConfirm.getText() != null ? etConfirm.getText().toString() : "";

        boolean valid = true;

        if (TextUtils.isEmpty(name)) {
            tilName.setError(getString(R.string.field_required));
            valid = false;
        } else { tilName.setError(null); }

        if (TextUtils.isEmpty(email)) {
            tilEmail.setError(getString(R.string.field_required));
            valid = false;
        } else if (!android.util.Patterns.EMAIL_ADDRESS.matcher(email).matches()) {
            tilEmail.setError(getString(R.string.invalid_email));
            valid = false;
        } else { tilEmail.setError(null); }

        if (TextUtils.isEmpty(password) || password.length() < 6) {
            tilPassword.setError(getString(R.string.password_too_short));
            valid = false;
        } else { tilPassword.setError(null); }

        if (!password.equals(confirm)) {
            tilConfirm.setError(getString(R.string.passwords_dont_match));
            valid = false;
        } else { tilConfirm.setError(null); }

        if (valid) {
            registrationInitiated = true;
            authViewModel.register(email, password, name, "student");
        }
    }

    private void saveSession(String role) {
        android.content.SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        prefs.edit()
                .putBoolean(KEY_LOGGED_IN, true)
                .putString(KEY_ROLE, role)
                .apply();
    }
}

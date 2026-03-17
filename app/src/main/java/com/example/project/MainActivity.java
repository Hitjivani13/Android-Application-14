package com.example.project;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.view.View;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;

import com.example.project.adapter.StudentAdapter;
import com.example.project.viewmodel.StudentViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.floatingactionbutton.ExtendedFloatingActionButton;
import com.google.android.material.snackbar.Snackbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.firebase.auth.FirebaseAuth;

public class MainActivity extends AppCompatActivity {

    private static final String PREFS_NAME = "app_prefs";
    private static final String KEY_ROLE = "user_role";

    private StudentViewModel studentViewModel;
    private StudentAdapter adapter;
    private RecyclerView recyclerView;
    private View emptyState;
    private SwipeRefreshLayout swipeRefresh;
    private String currentRole;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Get role from SharedPreferences
        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
        currentRole = prefs.getString(KEY_ROLE, "student");

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);

        recyclerView = findViewById(R.id.recycler_view);
        emptyState = findViewById(R.id.empty_state);
        swipeRefresh = findViewById(R.id.swipe_refresh);
        ExtendedFloatingActionButton fab = findViewById(R.id.fab_add);
        TextInputEditText etSearch = findViewById(R.id.et_search);

        // Setup ViewModel
        studentViewModel = new ViewModelProvider(this).get(StudentViewModel.class);

        // Setup RecyclerView
        adapter = new StudentAdapter();
        recyclerView.setLayoutManager(new LinearLayoutManager(this));
        recyclerView.setAdapter(adapter);

        // Configure UI based on role
        if ("admin".equals(currentRole)) {
            // ======= ADMIN DASHBOARD =======
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("Admin Dashboard");
            }
            fab.setText(R.string.all_records);
            fab.setVisibility(View.GONE); // Admin doesn't upload
        } else {
            // ======= STUDENT DASHBOARD =======
            if (getSupportActionBar() != null) {
                getSupportActionBar().setTitle("My Documents");
            }
            fab.setText(R.string.upload_document);
            fab.setVisibility(View.VISIBLE);
        }

        // File download click listener
        adapter.setOnDownloadClickListener(student -> {
            String url = student.getFileUrl();
            String name = student.getFileName();
            if (url != null && !url.isEmpty()) {
                downloadFile(url, name != null ? name : "document");
            } else {
                Toast.makeText(this, "No file available for download", Toast.LENGTH_SHORT).show();
            }
        });

        // Swipe-to-delete (only for students deleting their own, or admin)
        adapter.createSwipeHelper().attachToRecyclerView(recyclerView);

        adapter.setOnStudentDeleteListener(student -> {
            studentViewModel.delete(student);
            Snackbar.make(recyclerView, "Record deleted", Snackbar.LENGTH_LONG)
                    .setAction("UNDO", v -> studentViewModel.insert(student))
                    .show();
        });

        adapter.setOnStudentClickListener(student -> {
            Intent intent = new Intent(this, StudentDetailActivity.class);
            intent.putExtra("STUDENT_ID", student.getId());
            startActivity(intent);
        });

        // Observe student list
        studentViewModel.getStudents().observe(this, students -> {
            adapter.submitList(students);
            boolean isEmpty = (students == null || students.isEmpty());
            emptyState.setVisibility(isEmpty ? View.VISIBLE : View.GONE);
            recyclerView.setVisibility(isEmpty ? View.GONE : View.VISIBLE);
        });

        // Toast/Snackbar messages from ViewModel
        studentViewModel.getToastMessage().observe(this, msg -> {
            if (msg != null && !msg.isEmpty()) {
                Snackbar.make(recyclerView, msg, Snackbar.LENGTH_SHORT).show();
            }
        });

        // Search
        if (etSearch != null) {
            etSearch.addTextChangedListener(new TextWatcher() {
                @Override
                public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

                @Override
                public void onTextChanged(CharSequence s, int start, int before, int count) {
                    studentViewModel.setSearchQuery(s.toString());
                }

                @Override
                public void afterTextChanged(Editable s) {}
            });
        }

        // Pull-to-refresh
        swipeRefresh.setColorSchemeColors(getColor(R.color.primary));
        swipeRefresh.setOnRefreshListener(() -> {
            syncData();
            swipeRefresh.setRefreshing(false);
        });

        // FAB shrink on scroll
        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView rv, int dx, int dy) {
                super.onScrolled(rv, dx, dy);
                if (dy > 0) fab.shrink();
                else if (dy < 0) fab.extend();
            }
        });

        // FAB click — opens upload page (only for students)
        fab.setOnClickListener(v ->
                startActivity(new Intent(this, AddStudentActivity.class)));

        // Initial data sync
        syncData();
    }

    private void syncData() {
        if ("admin".equals(currentRole)) {
            // Admin sees ALL students' documents
            studentViewModel.syncFromFirebase("teacher", null);
        } else {
            // Student sees only their own documents
            String uid = null;
            if (FirebaseAuth.getInstance().getCurrentUser() != null) {
                uid = FirebaseAuth.getInstance().getCurrentUser().getUid();
            }
            studentViewModel.syncFromFirebase("student", uid);
        }
    }

    private void downloadFile(String filePathOrUrl, String fileName) {
        try {
            java.io.File localFile = new java.io.File(filePathOrUrl);
            if (localFile.exists()) {
                // Local file — open it with system viewer
                android.net.Uri contentUri = androidx.core.content.FileProvider.getUriForFile(
                        this,
                        getPackageName() + ".fileprovider",
                        localFile);
                Intent viewIntent = new Intent(Intent.ACTION_VIEW);
                viewIntent.setDataAndType(contentUri, getContentResolver().getType(contentUri));
                viewIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
                startActivity(Intent.createChooser(viewIntent, "Open " + fileName));
            } else {
                Toast.makeText(this, "File not found on this device", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Error opening file: " + e.getMessage(), Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.menu_main, menu);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(@NonNull MenuItem item) {
        if (item.getItemId() == R.id.action_logout) {
            new AlertDialog.Builder(this)
                    .setTitle("Logout")
                    .setMessage("Are you sure you want to logout?")
                    .setPositiveButton("Logout", (d, w) -> {
                        // Clear SharedPreferences session
                        SharedPreferences prefs = getSharedPreferences(PREFS_NAME, MODE_PRIVATE);
                        prefs.edit().clear().apply();

                        // Sign out Firebase (for students)
                        FirebaseAuth.getInstance().signOut();

                        startActivity(new Intent(this, LoginActivity.class));
                        finishAffinity();
                    })
                    .setNegativeButton("Cancel", null)
                    .show();

            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}
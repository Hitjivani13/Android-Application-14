package com.example.project;

import android.net.Uri;
import android.os.Bundle;
import android.text.TextUtils;
import android.view.View;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;
import androidx.lifecycle.ViewModelProvider;

import com.example.project.data.StudentEntity;
import com.example.project.viewmodel.StudentViewModel;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.textfield.TextInputEditText;
import com.google.android.material.textfield.TextInputLayout;

public class AddStudentActivity extends AppCompatActivity {

    private TextInputLayout tilName, tilRoll, tilCourse;
    private TextInputEditText etName, etRoll, etCourse;
    private ProgressBar progress;
    private StudentViewModel studentViewModel;
    private Uri selectedFileUri;

    private final ActivityResultLauncher<String> filePickerLauncher =
            registerForActivityResult(new ActivityResultContracts.GetContent(),
                    (Uri uri) -> {
                        if (uri != null) {
                            selectedFileUri = uri;
                            String fileName = getFileName(uri);
                            TextView tvFileName = findViewById(R.id.tv_file_name);
                            if (tvFileName != null) {
                                tvFileName.setText(fileName);
                                tvFileName.setTextColor(getColor(R.color.primary));
                            }
                        }
                    });

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_student);

        // Toolbar
        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        if (toolbar != null) {
            toolbar.setNavigationOnClickListener(v -> finish());
        }

        // Initialize views
        tilName = findViewById(R.id.til_name);
        tilRoll = findViewById(R.id.til_roll);
        tilCourse = findViewById(R.id.til_course);
        etName = findViewById(R.id.et_name);
        etRoll = findViewById(R.id.et_roll);
        etCourse = findViewById(R.id.et_course);
        progress = findViewById(R.id.progress);

        // ViewModel
        studentViewModel = new ViewModelProvider(this).get(StudentViewModel.class);

        // Observe messages
        studentViewModel.getToastMessage().observe(this, msg -> {
            if (msg != null && !msg.isEmpty()) {
                if (progress != null) progress.setVisibility(View.GONE);
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
                if (msg.toLowerCase().contains("success") || msg.toLowerCase().contains("saved")
                        || msg.toLowerCase().contains("added")) {
                    finish();
                }
            }
        });

        // Button clicks
        findViewById(R.id.btn_save).setOnClickListener(v -> saveDocument());
        findViewById(R.id.btn_cancel).setOnClickListener(v -> finish());
        findViewById(R.id.btn_pick_file).setOnClickListener(v -> pickFile());
    }

    private void pickFile() {
        // Accept all file types: PDF, images, videos, documents
        filePickerLauncher.launch("*/*");
    }

    private String getFileName(Uri uri) {
        String result = null;
        if (uri != null && "content".equals(uri.getScheme())) {
            try (android.database.Cursor cursor = getContentResolver().query(uri, null, null, null, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    int nameIndex = cursor.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME);
                    if (nameIndex != -1) {
                        result = cursor.getString(nameIndex);
                    }
                }
            } catch (Exception e) {
                android.util.Log.e("AddStudentActivity", "Error getting filename", e);
            }
        }
        if (result == null && uri != null) {
            result = uri.getPath();
            if (result != null) {
                int cut = result.lastIndexOf('/');
                if (cut != -1) {
                    result = result.substring(cut + 1);
                }
            }
        }
        return result != null ? result : "unknown_file";
    }

    private void saveDocument() {
        String name = getTextFromInput(etName);
        String roll = getTextFromInput(etRoll);
        String docTitle = getTextFromInput(etCourse);

        boolean isValid = true;
        if (TextUtils.isEmpty(name)) {
            tilName.setError("Your name is required");
            isValid = false;
        } else {
            tilName.setError(null);
        }
        if (TextUtils.isEmpty(roll)) {
            tilRoll.setError("Roll number is required");
            isValid = false;
        } else {
            tilRoll.setError(null);
        }
        if (TextUtils.isEmpty(docTitle)) {
            tilCourse.setError("Document title is required");
            isValid = false;
        } else {
            tilCourse.setError(null);
        }

        if (selectedFileUri == null) {
            Toast.makeText(this, "Please select a file to upload", Toast.LENGTH_SHORT).show();
            isValid = false;
        }

        if (!isValid) return;

        if (progress != null) progress.setVisibility(View.VISIBLE);

        // Save file locally instead of uploading to Firebase Storage
        String fileName = getFileName(selectedFileUri);
        String savedPath = saveFileLocally(selectedFileUri, fileName);

        if (savedPath != null) {
            // Create entity with local file path as fileUrl
            StudentEntity student = new StudentEntity(
                    name, roll, docTitle, "", "", "", savedPath, fileName);
            studentViewModel.insert(student);
            if (progress != null) progress.setVisibility(View.GONE);
        } else {
            if (progress != null) progress.setVisibility(View.GONE);
            Toast.makeText(this, "Failed to save file locally", Toast.LENGTH_LONG).show();
        }
    }

    /**
     * Copies the selected file from the content URI to the app's local storage directory.
     * Returns the absolute path of the saved file, or null on failure.
     */
    private String saveFileLocally(Uri uri, String fileName) {
        try {
            // Create a "student_files" directory inside app's files dir
            java.io.File dir = new java.io.File(getFilesDir(), "student_files");
            if (!dir.exists()) {
                dir.mkdirs();
            }

            // Add timestamp to avoid name collisions
            String uniqueName = System.currentTimeMillis() + "_" + fileName;
            java.io.File destFile = new java.io.File(dir, uniqueName);

            // Copy the file
            try (java.io.InputStream in = getContentResolver().openInputStream(uri);
                 java.io.OutputStream out = new java.io.FileOutputStream(destFile)) {
                if (in == null) return null;
                byte[] buffer = new byte[4096];
                int len;
                while ((len = in.read(buffer)) != -1) {
                    out.write(buffer, 0, len);
                }
            }

            android.util.Log.d("AddStudentActivity", "File saved to: " + destFile.getAbsolutePath());
            return destFile.getAbsolutePath();
        } catch (Exception e) {
            android.util.Log.e("AddStudentActivity", "Error saving file locally", e);
            return null;
        }
    }

    private String getTextFromInput(TextInputEditText et) {
        if (et != null && et.getText() != null) {
            return et.getText().toString().trim();
        }
        return "";
    }
}

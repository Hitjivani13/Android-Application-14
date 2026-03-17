package com.example.project.data;

import android.util.Log;

import androidx.annotation.NonNull;

import com.google.android.gms.tasks.OnCompleteListener;
import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.QueryDocumentSnapshot;
import com.google.firebase.storage.FirebaseStorage;
import com.google.firebase.storage.StorageReference;
import android.net.Uri;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class FirebaseHelper {

    private static final String TAG = "FirebaseHelper";
    private static final String COLLECTION_STUDENTS = "students";
    private static final String COLLECTION_USERS = "users";

    private final FirebaseAuth mAuth;
    private final FirebaseFirestore mFirestore;
    private final FirebaseStorage mStorage;

    public interface AuthCallback {
        void onSuccess(FirebaseUser user);
        void onFailure(String errorMessage);
    }

    public interface FileCallback {
        void onSuccess(String fileUrl);
        void onFailure(String errorMessage);
    }

    public interface StudentCallback {
        void onSuccess(String documentId);
        void onFailure(String errorMessage);
    }

    public interface StudentsLoadCallback {
        void onSuccess(List<StudentEntity> students);
        void onFailure(String errorMessage);
    }

    public FirebaseHelper() {
        super();
        mAuth = FirebaseAuth.getInstance();
        mFirestore = FirebaseFirestore.getInstance();
        mStorage = FirebaseStorage.getInstance();
    }

    // ---- Authentication ----

    public FirebaseUser getCurrentUser() {
        return mAuth.getCurrentUser();
    }

    public void loginUser(String email, String password, AuthCallback callback) {
        mAuth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        callback.onSuccess(mAuth.getCurrentUser());
                    } else {
                        String msg = task.getException() != null
                                ? task.getException().getMessage()
                                : "Login failed";
                        callback.onFailure(msg);
                    }
                });
    }

    public void registerUser(String email, String password, String name, String role, AuthCallback callback) {
        // Sign out any existing user first to avoid state conflicts
        mAuth.signOut();
        mAuth.createUserWithEmailAndPassword(email, password)
                .addOnCompleteListener(task -> {
                    if (task.isSuccessful()) {
                        FirebaseUser user = mAuth.getCurrentUser();
                        if (user != null) {
                            // Return success IMMEDIATELY — don't wait for Firestore
                            callback.onSuccess(user);

                            // Fire-and-forget: save user role in Firestore (best-effort)
                            Map<String, Object> userData = new HashMap<>();
                            userData.put("name", name);
                            userData.put("email", email);
                            userData.put("role", role);
                            userData.put("uid", user.getUid());

                            mFirestore.collection(COLLECTION_USERS).document(user.getUid())
                                    .set(userData)
                                    .addOnSuccessListener(aVoid ->
                                            Log.d(TAG, "User role saved for: " + user.getUid()))
                                    .addOnFailureListener(e ->
                                            Log.e(TAG, "Failed to save user role (non-blocking)", e));
                        } else {
                            callback.onFailure("Account created but user is null. Please try logging in.");
                        }
                    } else {
                        String msg = task.getException() != null
                                ? task.getException().getMessage()
                                : "Registration failed";
                        callback.onFailure(msg);
                    }
                });
    }

    public void getUserRole(String uid, OnCompleteListener<com.google.firebase.firestore.DocumentSnapshot> callback) {
        mFirestore.collection(COLLECTION_USERS).document(uid).get().addOnCompleteListener(callback);
    }

    public void uploadFile(Uri fileUri, String fileName, FileCallback callback) {
        String userId = getUserId();
        if (userId == null) {
            callback.onFailure("User not logged in. Please login first.");
            return;
        }
        // Sanitize fileName: replace spaces and special characters, collapse multiple dots
        String sanitizedName = fileName
                .replaceAll("[^a-zA-Z0-9.\\-]", "_")
                .replaceAll("\\.{2,}", ".");
        String path = "student_files/" + userId + "/" + System.currentTimeMillis() + "_" + sanitizedName;
        Log.d(TAG, "Uploading to path: " + path);

        StorageReference fileRef = mStorage.getReference().child(path);

        // Use putFile and get the download URL from the metadata reference of the task snapshot.
        // This avoids a separate getDownloadUrl() call that can be blocked by Storage Security Rules.
        fileRef.putFile(fileUri)
                .continueWithTask(task -> {
                    if (!task.isSuccessful() || task.getException() != null) {
                        throw task.getException();
                    }
                    Log.d(TAG, "File uploaded successfully. Fetching download URL...");
                    // Get the download URL using the same reference - this inherits the upload auth
                    return task.getResult().getMetadata().getReference().getDownloadUrl();
                })
                .addOnSuccessListener(uri -> {
                    Log.d(TAG, "Download URL: " + uri.toString());
                    callback.onSuccess(uri.toString());
                })
                .addOnFailureListener(e -> {
                    Log.e(TAG, "Upload/URL fetch failed: " + e.getMessage(), e);
                    callback.onFailure(e.getMessage());
                });
    }

    public void logout() {
        mAuth.signOut();
    }

    // ---- Firestore CRUD ----

    private String getUserId() {
        FirebaseUser user = mAuth.getCurrentUser();
        return user != null ? user.getUid() : null;
    }

    private String getStudentPath() {
        return "all_students"; // Change to a global collection so admins can see everything
    }

    public void addStudent(StudentEntity student, StudentCallback callback) {
        Map<String, Object> data = entityToMap(student);
        data.put("studentUid", getUserId()); // Track who uploaded it
        mFirestore.collection(getStudentPath())
                .add(data)
                .addOnSuccessListener(ref -> callback.onSuccess(ref.getId()))
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    public void deleteStudent(String firebaseId, StudentCallback callback) {
        if (firebaseId == null || firebaseId.isEmpty()) {
            callback.onFailure("No Firebase ID");
            return;
        }
        mFirestore.collection(getStudentPath()).document(firebaseId)
                .delete()
                .addOnSuccessListener(aVoid -> callback.onSuccess(firebaseId))
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    public void updateStudent(StudentEntity student, StudentCallback callback) {
        if (student.firebaseId == null || student.firebaseId.isEmpty()) {
            callback.onFailure("No Firebase ID");
            return;
        }
        Map<String, Object> data = entityToMap(student);
        mFirestore.collection(getStudentPath()).document(student.firebaseId)
                .set(data)
                .addOnSuccessListener(aVoid -> callback.onSuccess(student.firebaseId))
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    public void fetchStudentsByUid(String uid, StudentsLoadCallback callback) {
        mFirestore.collection(getStudentPath())
                .whereEqualTo("studentUid", uid)
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<StudentEntity> list = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : querySnapshot) {
                        list.add(mapToEntity(doc));
                    }
                    callback.onSuccess(list);
                })
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    public void fetchAllStudents(StudentsLoadCallback callback) {
        mFirestore.collection(getStudentPath())
                .get()
                .addOnSuccessListener(querySnapshot -> {
                    List<StudentEntity> list = new ArrayList<>();
                    for (QueryDocumentSnapshot doc : querySnapshot) {
                        list.add(mapToEntity(doc));
                    }
                    callback.onSuccess(list);
                })
                .addOnFailureListener(e -> callback.onFailure(e.getMessage()));
    }

    private Map<String, Object> entityToMap(StudentEntity s) {
        Map<String, Object> m = new HashMap<>();
        m.put("name", s.name);
        m.put("rollNumber", s.rollNumber);
        m.put("course", s.course);
        m.put("email", s.email);
        m.put("phone", s.phone);
        m.put("address", s.address);
        m.put("fileUrl", s.fileUrl);
        m.put("fileName", s.fileName);
        m.put("createdAt", s.createdAt);
        return m;
    }

    private StudentEntity mapToEntity(QueryDocumentSnapshot doc) {
        StudentEntity e = new StudentEntity();
        e.firebaseId = doc.getId();
        e.name = doc.getString("name");
        e.rollNumber = doc.getString("rollNumber");
        e.course = doc.getString("course");
        e.email = doc.getString("email");
        e.phone = doc.getString("phone");
        e.address = doc.getString("address");
        e.fileUrl = doc.getString("fileUrl");
        e.fileName = doc.getString("fileName");
        Long ts = doc.getLong("createdAt");
        e.createdAt = ts != null ? ts : System.currentTimeMillis();
        e.synced = true;
        return e;
    }
}

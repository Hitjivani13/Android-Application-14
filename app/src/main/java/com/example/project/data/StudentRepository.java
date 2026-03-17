package com.example.project.data;

import android.app.Application;
import android.os.AsyncTask;

import androidx.lifecycle.LiveData;

import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class StudentRepository {

    private final StudentDao studentDao;
    private final FirebaseHelper firebaseHelper;
    private final ExecutorService executor;
    private final LiveData<List<StudentEntity>> allStudents;

    public StudentRepository(Application application) {
        StudentDatabase db = StudentDatabase.getInstance(application);
        studentDao = db.studentDao();
        firebaseHelper = new FirebaseHelper();
        executor = Executors.newSingleThreadExecutor();
        allStudents = studentDao.getAllStudents();
    }

    public LiveData<List<StudentEntity>> getAllStudents() {
        return allStudents;
    }

    public LiveData<StudentEntity> getStudentById(int id) {
        return studentDao.getStudentById(id);
    }

    public LiveData<List<StudentEntity>> searchStudents(String query) {
        return studentDao.searchStudents("%" + query + "%");
    }

    public void insert(StudentEntity student) {
        executor.execute(() -> {
            long localId = studentDao.insertStudent(student);
            student.id = (int) localId;
            // Sync to Firebase
            firebaseHelper.addStudent(student, new FirebaseHelper.StudentCallback() {
                @Override
                public void onSuccess(String documentId) {
                    executor.execute(() ->
                            studentDao.markAsSynced(student.id, documentId));
                }
                @Override
                public void onFailure(String errorMessage) {
                    // Will be synced later when online
                }
            });
        });
    }

    public void update(StudentEntity student) {
        executor.execute(() -> {
            studentDao.updateStudent(student);
            if (student.firebaseId != null) {
                firebaseHelper.updateStudent(student, new FirebaseHelper.StudentCallback() {
                    @Override
                    public void onSuccess(String documentId) { }
                    @Override
                    public void onFailure(String errorMessage) { }
                });
            }
        });
    }

    public void delete(StudentEntity student) {
        executor.execute(() -> {
            studentDao.deleteStudent(student);
            if (student.firebaseId != null) {
                firebaseHelper.deleteStudent(student.firebaseId, new FirebaseHelper.StudentCallback() {
                    @Override
                    public void onSuccess(String documentId) { }
                    @Override
                    public void onFailure(String errorMessage) { }
                });
            }
        });
    }

    /**
     * Syncs records from Firestore to local Room database.
     * Call this on app launch when online.
     */
    public void syncFromFirebase(String role, String uid) {
        if ("student".equals(role) && uid != null) {
            // Students see only their own records
            firebaseHelper.fetchStudentsByUid(uid, new FirebaseHelper.StudentsLoadCallback() {
                @Override
                public void onSuccess(List<StudentEntity> students) {
                    executor.execute(() -> {
                        for (StudentEntity s : students) {
                            StudentEntity existing = studentDao.findByFirebaseId(s.firebaseId);
                            if (existing != null) s.id = existing.id;
                            studentDao.insertStudent(s);
                        }
                    });
                }
                @Override
                public void onFailure(String errorMessage) {}
            });
        } else {
            // Teachers (and default/null) see all records
            firebaseHelper.fetchAllStudents(new FirebaseHelper.StudentsLoadCallback() {
                @Override
                public void onSuccess(List<StudentEntity> students) {
                    executor.execute(() -> {
                        for (StudentEntity s : students) {
                            StudentEntity existing = studentDao.findByFirebaseId(s.firebaseId);
                            if (existing != null) s.id = existing.id;
                            studentDao.insertStudent(s);
                        }
                    });
                }
                @Override
                public void onFailure(String errorMessage) {}
            });
        }
    }

    public void syncUnsyncedToFirebase() {
        executor.execute(() -> {
            List<StudentEntity> unsynced = studentDao.getUnsyncedStudents();
            for (StudentEntity s : unsynced) {
                firebaseHelper.addStudent(s, new FirebaseHelper.StudentCallback() {
                    @Override
                    public void onSuccess(String documentId) {
                        executor.execute(() ->
                                studentDao.markAsSynced(s.id, documentId));
                    }
                    @Override
                    public void onFailure(String errorMessage) { }
                });
            }
        });
    }
}

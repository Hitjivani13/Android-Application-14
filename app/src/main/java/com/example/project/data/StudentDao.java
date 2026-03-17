package com.example.project.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface StudentDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insertStudent(StudentEntity student);

    @Update
    void updateStudent(StudentEntity student);

    @Delete
    void deleteStudent(StudentEntity student);

    @Query("DELETE FROM students WHERE id = :id")
    void deleteStudentById(int id);

    @Query("SELECT * FROM students ORDER BY name ASC")
    LiveData<List<StudentEntity>> getAllStudents();

    @Query("SELECT * FROM students WHERE id = :id LIMIT 1")
    LiveData<StudentEntity> getStudentById(int id);

    @Query("SELECT * FROM students WHERE name LIKE :query OR rollNumber LIKE :query ORDER BY name ASC")
    LiveData<List<StudentEntity>> searchStudents(String query);

    @Query("SELECT * FROM students WHERE synced = 0")
    List<StudentEntity> getUnsyncedStudents();

    @Query("SELECT * FROM students WHERE firebaseId = :firebaseId LIMIT 1")
    StudentEntity findByFirebaseId(String firebaseId);

    @Query("UPDATE students SET synced = 1, firebaseId = :firebaseId WHERE id = :localId")
    void markAsSynced(int localId, String firebaseId);
}

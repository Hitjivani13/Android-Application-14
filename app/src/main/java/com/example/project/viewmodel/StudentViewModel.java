package com.example.project.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MediatorLiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.project.data.StudentEntity;
import com.example.project.data.StudentRepository;

import java.util.List;

public class StudentViewModel extends AndroidViewModel {

    private final StudentRepository repository;
    private final MediatorLiveData<List<StudentEntity>> students = new MediatorLiveData<>();
    private LiveData<List<StudentEntity>> currentSource;
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);
    private final MutableLiveData<String> toastMessage = new MutableLiveData<>();

    public StudentViewModel(@NonNull Application application) {
        super(application);
        repository = new StudentRepository(application);
        // Default: show all students
        setSearchQuery(null);
    }

    public LiveData<List<StudentEntity>> getStudents() {
        return students;
    }

    public LiveData<StudentEntity> getStudentById(int id) {
        return repository.getStudentById(id);
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public LiveData<String> getToastMessage() {
        return toastMessage;
    }

    public void setSearchQuery(String query) {
        LiveData<List<StudentEntity>> newSource;
        if (query == null || query.trim().isEmpty()) {
            newSource = repository.getAllStudents();
        } else {
            newSource = repository.searchStudents(query.trim());
        }
        if (currentSource != null) {
            students.removeSource(currentSource);
        }
        currentSource = newSource;
        students.addSource(currentSource, students::setValue);
    }

    public void insert(StudentEntity student) {
        repository.insert(student);
        toastMessage.postValue("Student added successfully");
    }

    public void update(StudentEntity student) {
        repository.update(student);
        toastMessage.postValue("Student updated successfully");
    }

    public void delete(StudentEntity student) {
        repository.delete(student);
        toastMessage.postValue("Student deleted");
    }

    public void syncFromFirebase(String role, String uid) {
        repository.syncFromFirebase(role, uid);
    }

    public void syncFromFirebase() {
        repository.syncFromFirebase(null, null);
    }

    public void syncUnsyncedToFirebase() {
        repository.syncUnsyncedToFirebase();
    }
}

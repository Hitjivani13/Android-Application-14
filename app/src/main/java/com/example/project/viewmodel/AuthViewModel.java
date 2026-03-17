package com.example.project.viewmodel;

import android.app.Application;

import androidx.annotation.NonNull;
import androidx.lifecycle.AndroidViewModel;
import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;

import com.example.project.data.FirebaseHelper;
import com.google.firebase.auth.FirebaseUser;

public class AuthViewModel extends AndroidViewModel {

    private final FirebaseHelper firebaseHelper;
    private final MutableLiveData<FirebaseUser> currentUser = new MutableLiveData<>();
    private final MutableLiveData<String> userRole = new MutableLiveData<>();
    private final MutableLiveData<String> errorMessage = new MutableLiveData<>();
    private final MutableLiveData<Boolean> isLoading = new MutableLiveData<>(false);

    public AuthViewModel(@NonNull Application application) {
        super(application);
        firebaseHelper = new FirebaseHelper();
        FirebaseUser user = firebaseHelper.getCurrentUser();
        currentUser.setValue(user);
        if (user != null) {
            fetchUserRole(user.getUid());
        }
    }

    public LiveData<String> getUserRole() {
        return userRole;
    }

    public void fetchUserRole(String uid) {
        firebaseHelper.getUserRole(uid, task -> {
            if (task.isSuccessful() && task.getResult() != null) {
                userRole.postValue(task.getResult().getString("role"));
            }
        });
    }

    public LiveData<FirebaseUser> getCurrentUser() {
        return currentUser;
    }

    public LiveData<String> getErrorMessage() {
        return errorMessage;
    }

    public LiveData<Boolean> getIsLoading() {
        return isLoading;
    }

    public boolean isLoggedIn() {
        return firebaseHelper.getCurrentUser() != null;
    }

    public void login(String email, String password) {
        isLoading.setValue(true);
        firebaseHelper.loginUser(email, password, new FirebaseHelper.AuthCallback() {
            @Override
            public void onSuccess(FirebaseUser user) {
                isLoading.postValue(false);
                currentUser.postValue(user);
                if (user != null) fetchUserRole(user.getUid());
            }
            @Override
            public void onFailure(String errorMsg) {
                isLoading.postValue(false);
                errorMessage.postValue(errorMsg);
            }
        });
    }

    public void register(String email, String password, String name, String role) {
        isLoading.setValue(true);
        firebaseHelper.registerUser(email, password, name, role, new FirebaseHelper.AuthCallback() {
            @Override
            public void onSuccess(FirebaseUser user) {
                isLoading.postValue(false);
                currentUser.postValue(user);
                if (user != null) fetchUserRole(user.getUid());
            }
            @Override
            public void onFailure(String errorMsg) {
                isLoading.postValue(false);
                errorMessage.postValue(errorMsg);
            }
        });
    }

    public void logout() {
        firebaseHelper.logout();
        currentUser.setValue(null);
        // Clear session from SharedPreferences
        android.content.SharedPreferences prefs = getApplication().getSharedPreferences("app_prefs", android.content.Context.MODE_PRIVATE);
        prefs.edit().clear().apply();
    }
}

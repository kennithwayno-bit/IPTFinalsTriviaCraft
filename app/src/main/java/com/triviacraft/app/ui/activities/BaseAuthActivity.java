package com.triviacraft.app.ui.activities;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.appcompat.app.AppCompatActivity;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.triviacraft.app.data.repository.AuthRepository;
import com.triviacraft.app.data.repository.FirestoreRepository;
import com.triviacraft.app.utils.PixelToast;

public abstract class BaseAuthActivity extends AppCompatActivity {

    protected AuthRepository authRepository;
    protected FirestoreRepository firestoreRepository;

    @Override
    protected void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        authRepository = new AuthRepository();
        firestoreRepository = new FirestoreRepository();
    }

    protected boolean isProtectedActivity() {
        return true; // Override to false in StartActivity, LoginActivity, RegisterActivity, ForgotPasswordActivity, LogoActivity, ProjectDocsActivity, SettingsActivity
    }

    @Override
    protected void onStart() {
        super.onStart();
        if (isProtectedActivity()) {
            FirebaseUser currentUser = authRepository.getCurrentUser();
            if (currentUser == null) {
                redirectToLogin();
            }
        }
    }

    protected void redirectToLogin() {
        Intent intent = new Intent(this, LoginActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        startActivity(intent);
        finish();
    }

    protected void logoutUser() {
        authRepository.logout();
        redirectToLogin();
    }

    protected void showToast(String message) {
        PixelToast.show(this, message);
    }
}

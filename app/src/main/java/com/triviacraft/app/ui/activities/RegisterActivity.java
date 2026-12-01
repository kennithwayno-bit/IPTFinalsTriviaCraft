package com.triviacraft.app.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.text.method.PasswordTransformationMethod;
import android.view.View;

import com.google.firebase.auth.FirebaseUser;
import com.triviacraft.app.R;
import com.triviacraft.app.audio.PixelSoundEngine;
import com.triviacraft.app.data.repository.AuthRepository;
import com.triviacraft.app.data.repository.FirestoreRepository;
import com.triviacraft.app.databinding.ActivityRegisterBinding;
import com.triviacraft.app.utils.ValidationUtils;

public class RegisterActivity extends BaseAuthActivity {

    private ActivityRegisterBinding binding;
    private boolean isPasswordVisible = false;
    private boolean isConfirmPasswordVisible = false;

    @Override
    protected boolean isProtectedActivity() {
        return false;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityRegisterBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupTextWatchers();

        binding.btnTogglePassword.setOnClickListener(v -> {
            PixelSoundEngine.getInstance(this).playToggle();
            isPasswordVisible = !isPasswordVisible;
            int cursor = binding.etPassword.getSelectionStart();
            if (isPasswordVisible) {
                binding.etPassword.setTransformationMethod(null);
                binding.btnTogglePassword.setText("HIDE");
                binding.btnTogglePassword.setBackgroundResource(R.drawable.bg_btn_gold);
            } else {
                binding.etPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
                binding.btnTogglePassword.setText("SHOW");
                binding.btnTogglePassword.setBackgroundResource(R.drawable.bg_btn_gray);
            }
            binding.etPassword.setSelection(cursor);
        });

        binding.btnToggleConfirmPassword.setOnClickListener(v -> {
            PixelSoundEngine.getInstance(this).playToggle();
            isConfirmPasswordVisible = !isConfirmPasswordVisible;
            int cursor = binding.etConfirmPassword.getSelectionStart();
            if (isConfirmPasswordVisible) {
                binding.etConfirmPassword.setTransformationMethod(null);
                binding.btnToggleConfirmPassword.setText("HIDE");
                binding.btnToggleConfirmPassword.setBackgroundResource(R.drawable.bg_btn_gold);
            } else {
                binding.etConfirmPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
                binding.btnToggleConfirmPassword.setText("SHOW");
                binding.btnToggleConfirmPassword.setBackgroundResource(R.drawable.bg_btn_gray);
            }
            binding.etConfirmPassword.setSelection(cursor);
        });

        binding.btnRegister.setOnClickListener(v -> attemptRegister());

        binding.btnBack.setOnClickListener(v -> {
            PixelSoundEngine.getInstance(this).playBack();
            finish();
        });
    }

    private void setupTextWatchers() {
        TextWatcher watcher = new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                clearErrors();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        };

        binding.etName.addTextChangedListener(watcher);
        binding.etEmail.addTextChangedListener(watcher);
        binding.etPassword.addTextChangedListener(watcher);
        binding.etConfirmPassword.addTextChangedListener(watcher);
    }

    private void clearErrors() {
        binding.tvErrorInline.setVisibility(View.GONE);
        binding.etName.setBackgroundResource(R.drawable.bg_input_pixel);
        binding.etEmail.setBackgroundResource(R.drawable.bg_input_pixel);
        binding.etPassword.setBackgroundResource(R.drawable.bg_input_pixel);
        binding.etConfirmPassword.setBackgroundResource(R.drawable.bg_input_pixel);
    }

    private void attemptRegister() {
        String name = binding.etName.getText().toString().trim();
        String email = binding.etEmail.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();
        String confirmPassword = binding.etConfirmPassword.getText().toString().trim();

        if (name.isEmpty()) {
            showError("Please enter your player name", binding.etName);
            return;
        }

        if (!ValidationUtils.isValidEmail(email)) {
            showError("Invalid email address (must contain @ and domain)", binding.etEmail);
            return;
        }

        if (!ValidationUtils.isValidPassword(password)) {
            showError("Password must be at least 6 characters", binding.etPassword);
            return;
        }

        if (!ValidationUtils.doPasswordsMatch(password, confirmPassword)) {
            showError("Passwords do not match", binding.etConfirmPassword);
            return;
        }

        PixelSoundEngine.getInstance(this).playClick();
        binding.btnRegister.setEnabled(false);

        authRepository.registerUser(email, password, new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(FirebaseUser user) {
                String uid = user.getUid();
                firestoreRepository.initializeNewAccount(uid, name, email, new FirestoreRepository.ActionCallback() {
                    @Override
                    public void onSuccess() {
                        PixelSoundEngine.getInstance(RegisterActivity.this).playVictory();
                        Intent intent = new Intent(RegisterActivity.this, MyDecksActivity.class);
                        intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                        startActivity(intent);
                        finish();
                    }

                    @Override
                    public void onFailure(String message) {
                        binding.btnRegister.setEnabled(true);
                        showError("Failed to initialize account: " + message, binding.etEmail);
                    }
                });
            }

            @Override
            public void onFailure(String errorMessage) {
                binding.btnRegister.setEnabled(true);
                showError("Registration failed: " + errorMessage, binding.etEmail);
            }
        });
    }

    private void showError(String message, View errorView) {
        binding.tvErrorInline.setText(message);
        binding.tvErrorInline.setVisibility(View.VISIBLE);
        if (errorView != null) {
            errorView.setBackgroundResource(R.drawable.bg_input_error);
            ValidationUtils.shakeView(this, errorView);
        }
    }
}

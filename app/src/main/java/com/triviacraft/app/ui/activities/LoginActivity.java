package com.triviacraft.app.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.text.method.PasswordTransformationMethod;
import android.view.View;

import com.google.firebase.auth.FirebaseUser;
import com.triviacraft.app.R;
import com.triviacraft.app.audio.PixelSoundEngine;
import com.triviacraft.app.data.repository.AuthRepository;
import com.triviacraft.app.databinding.ActivityLoginBinding;
import com.triviacraft.app.utils.ValidationUtils;

public class LoginActivity extends BaseAuthActivity {

    private ActivityLoginBinding binding;
    private boolean isPasswordVisible = false;

    @Override
    protected boolean isProtectedActivity() {
        return false;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLoginBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.headerStrip.setTall(true);

        setupTextWatchers();

        binding.btnTogglePassword.setOnClickListener(v -> {
            PixelSoundEngine.getInstance(this).playToggle();
            isPasswordVisible = !isPasswordVisible;
            int cursorPosition = binding.etPassword.getSelectionStart();
            if (isPasswordVisible) {
                binding.etPassword.setTransformationMethod(null);
                binding.btnTogglePassword.setText("HIDE");
                binding.btnTogglePassword.setBackgroundResource(R.drawable.bg_btn_gold);
            } else {
                binding.etPassword.setTransformationMethod(PasswordTransformationMethod.getInstance());
                binding.btnTogglePassword.setText("SHOW");
                binding.btnTogglePassword.setBackgroundResource(R.drawable.bg_btn_gray);
            }
            binding.etPassword.setSelection(cursorPosition);
        });

        binding.btnLogin.setOnClickListener(v -> attemptLogin());

        binding.btnRegisterNav.setOnClickListener(v -> {
            PixelSoundEngine.getInstance(this).playClick();
            startActivity(new Intent(this, RegisterActivity.class));
        });

        binding.btnForgotPassword.setOnClickListener(v -> {
            PixelSoundEngine.getInstance(this).playClick();
            startActivity(new Intent(this, ForgotPasswordActivity.class));
        });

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

        binding.etEmail.addTextChangedListener(watcher);
        binding.etPassword.addTextChangedListener(watcher);
    }

    private void clearErrors() {
        binding.tvErrorInline.setVisibility(View.GONE);
        binding.etEmail.setBackgroundResource(R.drawable.bg_input_pixel);
        binding.etPassword.setBackgroundResource(R.drawable.bg_input_pixel);
    }

    private void attemptLogin() {
        String email = binding.etEmail.getText().toString().trim();
        String password = binding.etPassword.getText().toString().trim();

        if (!ValidationUtils.isValidEmail(email)) {
            showError("Invalid email address (must contain @ and domain)", binding.etEmail);
            return;
        }

        if (!ValidationUtils.isValidPassword(password)) {
            showError("Password must be at least 6 characters", binding.etPassword);
            return;
        }

        PixelSoundEngine.getInstance(this).playClick();
        binding.btnLogin.setEnabled(false);

        authRepository.loginUser(email, password, new AuthRepository.AuthCallback() {
            @Override
            public void onSuccess(FirebaseUser user) {
                PixelSoundEngine.getInstance(LoginActivity.this).playCorrect();
                Intent intent = new Intent(LoginActivity.this, MyDecksActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
                finish();
            }

            @Override
            public void onFailure(String errorMessage) {
                binding.btnLogin.setEnabled(true);
                showError("Login failed: " + errorMessage, binding.etPassword);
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

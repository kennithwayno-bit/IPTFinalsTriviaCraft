package com.triviacraft.app.ui.activities;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;

import com.triviacraft.app.R;
import com.triviacraft.app.audio.PixelSoundEngine;
import com.triviacraft.app.data.repository.AuthRepository;
import com.triviacraft.app.databinding.ActivityForgotPasswordBinding;
import com.triviacraft.app.utils.ValidationUtils;

public class ForgotPasswordActivity extends BaseAuthActivity {

    private ActivityForgotPasswordBinding binding;

    @Override
    protected boolean isProtectedActivity() {
        return false;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityForgotPasswordBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.etEmail.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                binding.tvErrorInline.setVisibility(View.GONE);
                binding.etEmail.setBackgroundResource(R.drawable.bg_input_pixel);
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        binding.btnResetPassword.setOnClickListener(v -> attemptReset());

        binding.btnBack.setOnClickListener(v -> {
            PixelSoundEngine.getInstance(this).playBack();
            finish();
        });
    }

    private void attemptReset() {
        String email = binding.etEmail.getText().toString().trim();

        if (!ValidationUtils.isValidEmail(email)) {
            showError("Invalid email address (must contain @ and domain)", binding.etEmail);
            return;
        }

        PixelSoundEngine.getInstance(this).playClick();
        binding.btnResetPassword.setEnabled(false);

        authRepository.sendPasswordResetEmail(email, new AuthRepository.ActionCallback() {
            @Override
            public void onSuccess() {
                PixelSoundEngine.getInstance(ForgotPasswordActivity.this).playCorrect();
                showToast("Password reset email sent! Check your inbox.");
                finish();
            }

            @Override
            public void onFailure(String errorMessage) {
                binding.btnResetPassword.setEnabled(true);
                showError("Reset failed: " + errorMessage, binding.etEmail);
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

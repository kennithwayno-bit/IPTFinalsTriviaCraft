package com.triviacraft.app.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import com.google.firebase.auth.FirebaseUser;
import com.triviacraft.app.R;
import com.triviacraft.app.audio.PixelSoundEngine;
import com.triviacraft.app.databinding.ActivitySettingsBinding;

public class SettingsActivity extends BaseAuthActivity {

    private ActivitySettingsBinding binding;
    private int timerSeconds = 15;
    private int questionsCount = 5;

    @Override
    protected boolean isProtectedActivity() {
        return false; // Can be opened when logged out!
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivitySettingsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        PixelSoundEngine soundEngine = PixelSoundEngine.getInstance(this);

        binding.toggleSfx.setChecked(soundEngine.isSfxEnabled());
        binding.toggleSfx.setOnCheckedChangeListener((toggle, isChecked) -> soundEngine.setSfxEnabled(isChecked));

        binding.btnTimer10.setOnClickListener(v -> setTimer(10, binding.btnTimer10));
        binding.btnTimer15.setOnClickListener(v -> setTimer(15, binding.btnTimer15));
        binding.btnTimer20.setOnClickListener(v -> setTimer(20, binding.btnTimer20));
        binding.btnTimer30.setOnClickListener(v -> setTimer(30, binding.btnTimer30));

        binding.btnQuestionsMinus.setOnClickListener(v -> {
            if (questionsCount > 3) {
                questionsCount--;
                binding.tvQuestionsCount.setText(String.valueOf(questionsCount));
                soundEngine.playToggle();
            }
        });

        binding.btnQuestionsPlus.setOnClickListener(v -> {
            if (questionsCount < 20) {
                questionsCount++;
                binding.tvQuestionsCount.setText(String.valueOf(questionsCount));
                soundEngine.playToggle();
            }
        });

        binding.btnProjectDocsNav.setOnClickListener(v -> {
            soundEngine.playClick();
            startActivity(new Intent(this, ProjectDocsActivity.class));
        });

        binding.btnViewProfileNav.setOnClickListener(v -> {
            soundEngine.playClick();
            startActivity(new Intent(this, ProfileActivity.class));
        });

        binding.btnLogoNav.setOnClickListener(v -> {
            soundEngine.playClick();
            startActivity(new Intent(this, LogoActivity.class));
        });

        binding.btnLogout.setOnClickListener(v -> {
            soundEngine.playClick();
            logoutUser();
        });

        binding.btnBack.setOnClickListener(v -> {
            PixelSoundEngine.getInstance(this).playBack();
            finish();
        });
    }

    private void setTimer(int seconds, View selectedBtn) {
        PixelSoundEngine.getInstance(this).playToggle();
        timerSeconds = seconds;

        binding.btnTimer10.setBackgroundResource(R.drawable.bg_btn_gray);
        binding.btnTimer15.setBackgroundResource(R.drawable.bg_btn_gray);
        binding.btnTimer20.setBackgroundResource(R.drawable.bg_btn_gray);
        binding.btnTimer30.setBackgroundResource(R.drawable.bg_btn_gray);

        selectedBtn.setBackgroundResource(R.drawable.bg_btn_green);
    }

    @Override
    protected void onStart() {
        super.onStart();
        FirebaseUser user = authRepository.getCurrentUser();
        if (user != null) {
            binding.cardAccountSection.setVisibility(View.VISIBLE);
            binding.tvAccountEmail.setText(user.getEmail());
        } else {
            binding.cardAccountSection.setVisibility(View.GONE);
        }
    }
}

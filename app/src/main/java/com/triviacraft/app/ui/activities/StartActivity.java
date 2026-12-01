package com.triviacraft.app.ui.activities;

import android.content.Intent;
import android.os.Bundle;

import com.triviacraft.app.audio.PixelSoundEngine;
import com.triviacraft.app.databinding.ActivityStartBinding;

public class StartActivity extends BaseAuthActivity {

    private ActivityStartBinding binding;

    @Override
    protected boolean isProtectedActivity() {
        return false;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityStartBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.logoTile.setOnClickListener(v -> {
            PixelSoundEngine.getInstance(this).playCoin();
            binding.particleOverlay.triggerBurst(v.getX() + v.getWidth() / 2f, v.getY() + v.getHeight() / 2f);
            startActivity(new Intent(this, LogoActivity.class));
        });

        binding.btnStart.setOnClickListener(v -> {
            PixelSoundEngine.getInstance(this).playClick();
            if (authRepository.isLoggedIn()) {
                startActivity(new Intent(this, MyDecksActivity.class));
            } else {
                startActivity(new Intent(this, LoginActivity.class));
            }
        });

        binding.btnSettings.setOnClickListener(v -> {
            PixelSoundEngine.getInstance(this).playClick();
            startActivity(new Intent(this, SettingsActivity.class));
        });
    }
}

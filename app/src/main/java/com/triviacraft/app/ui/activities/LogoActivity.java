package com.triviacraft.app.ui.activities;

import android.os.Bundle;
import android.view.View;

import com.triviacraft.app.audio.PixelSoundEngine;
import com.triviacraft.app.databinding.ActivityLogoBinding;

public class LogoActivity extends BaseAuthActivity {

    private ActivityLogoBinding binding;

    @Override
    protected boolean isProtectedActivity() {
        return false;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityLogoBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        View.OnClickListener logoClickListener = v -> PixelSoundEngine.getInstance(this).playCoin();

        binding.logoLarge.setOnClickListener(logoClickListener);
        binding.logoMedium.setOnClickListener(logoClickListener);
        binding.logoSmall.setOnClickListener(logoClickListener);

        binding.btnBack.setOnClickListener(v -> {
            PixelSoundEngine.getInstance(this).playBack();
            finish();
        });
    }
}

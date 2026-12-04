package com.triviacraft.app.ui.activities;

import android.content.Intent;
import android.os.Bundle;

import com.triviacraft.app.R;
import com.triviacraft.app.audio.PixelSoundEngine;
import com.triviacraft.app.data.model.Deck;
import com.triviacraft.app.databinding.ActivityChooseModeBinding;

public class ChooseModeActivity extends BaseAuthActivity {

    private ActivityChooseModeBinding binding;
    private Deck deck;
    private String selectedMode = "NORMAL";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityChooseModeBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        if (getIntent().hasExtra("EXTRA_DECK")) {
            deck = (Deck) getIntent().getSerializableExtra("EXTRA_DECK");
        }

        if (deck != null) {
            binding.tvDeckSubtitle.setText(deck.getTitle() + " (" + deck.getQuestionCount() + " Questions)");
        }

        binding.cardModeNormal.setOnClickListener(v -> selectMode("NORMAL"));
        binding.cardModeMedium.setOnClickListener(v -> selectMode("MEDIUM"));
        binding.cardModeHard.setOnClickListener(v -> selectMode("HARD"));

        binding.btnPlaySelectedMode.setOnClickListener(v -> {
            PixelSoundEngine.getInstance(this).playClick();
            Intent intent = new Intent(this, QuizActivity.class);
            intent.putExtra("EXTRA_DECK", deck);
            intent.putExtra("EXTRA_MODE", selectedMode);
            intent.putExtra("DIFFICULTY_MODE", selectedMode);
            startActivity(intent);
            finish();
        });

        binding.btnBack.setOnClickListener(v -> {
            PixelSoundEngine.getInstance(this).playBack();
            finish();
        });
    }

    private void selectMode(String mode) {
        PixelSoundEngine.getInstance(this).playToggle();
        selectedMode = mode;

        binding.cardModeNormal.setBackgroundResource(R.drawable.bg_card_green);
        binding.cardModeMedium.setBackgroundResource(R.drawable.bg_card_green);
        binding.cardModeHard.setBackgroundResource(R.drawable.bg_card_green);

        if ("NORMAL".equals(mode)) {
            binding.cardModeNormal.setBackgroundResource(R.drawable.bg_mode_selected);
            binding.btnPlaySelectedMode.setText("PLAY NORMAL");
        } else if ("MEDIUM".equals(mode)) {
            binding.cardModeMedium.setBackgroundResource(R.drawable.bg_mode_selected);
            binding.btnPlaySelectedMode.setText("PLAY MEDIUM");
        } else if ("HARD".equals(mode)) {
            binding.cardModeHard.setBackgroundResource(R.drawable.bg_mode_selected);
            binding.btnPlaySelectedMode.setText("PLAY HARD");
        }
    }
}

package com.triviacraft.app.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import com.google.firebase.auth.FirebaseUser;
import com.triviacraft.app.audio.PixelSoundEngine;
import com.triviacraft.app.data.model.Deck;
import com.triviacraft.app.data.model.PlayHistoryItem;
import com.triviacraft.app.data.model.UserProfile;
import com.triviacraft.app.data.repository.FirestoreRepository;
import com.triviacraft.app.databinding.ActivityResultsBinding;

public class ResultsActivity extends BaseAuthActivity {

    private ActivityResultsBinding binding;
    private Deck deck;
    private int score = 0;
    private int totalQuestions = 5;
    private String modeName = "NORMAL";
    private int bestStreak = 0;
    private boolean hasPlayedSound = false;
    private boolean hasSavedResult = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        PixelSoundEngine.stopAll();

        binding = ActivityResultsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        if (getIntent().hasExtra("EXTRA_DECK")) {
            deck = (Deck) getIntent().getSerializableExtra("EXTRA_DECK");
        }
        score = getIntent().getIntExtra("EXTRA_SCORE", 0);
        totalQuestions = getIntent().getIntExtra("EXTRA_TOTAL", 5);
        modeName = getIntent().getStringExtra("EXTRA_MODE");
        bestStreak = getIntent().getIntExtra("EXTRA_STREAK", 0);

        int xpEarned = score * 10;

        binding.tvFinalScore.setText(score + "/" + totalQuestions);
        binding.tvStatCorrect.setText(String.valueOf(score));
        binding.tvStatStreak.setText("x" + bestStreak);
        binding.tvStatXp.setText("+" + xpEarned);

        boolean isNewBest = false;
        if (deck != null && score > deck.getBestScore()) {
            isNewBest = true;
            deck.setBestScore(score);
            binding.tvNewHighScoreBadge.setVisibility(View.VISIBLE);
            binding.particleOverlay.triggerConfettiShower();
            if (!hasPlayedSound) {
                hasPlayedSound = true;
                PixelSoundEngine.getInstance(this).playVictory();
            }
        } else {
            if (!hasPlayedSound) {
                hasPlayedSound = true;
                PixelSoundEngine.getInstance(this).playCorrect();
            }
        }

        if (!hasSavedResult) {
            hasSavedResult = true;
            saveRoundToFirestore(xpEarned, isNewBest);
        }

        binding.btnPlayAgain.setOnClickListener(v -> {
            PixelSoundEngine.stopAll();
            PixelSoundEngine.getInstance(this).playClick();
            Intent intent = new Intent(this, QuizActivity.class);
            intent.putExtra("EXTRA_DECK", deck);
            intent.putExtra("EXTRA_MODE", modeName);
            intent.putExtra("DIFFICULTY_MODE", modeName);
            startActivity(intent);
            finish();
        });

        binding.btnMyDecksNav.setOnClickListener(v -> {
            PixelSoundEngine.stopAll();
            PixelSoundEngine.getInstance(this).playClick();
            Intent intent = new Intent(this, MyDecksActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
            startActivity(intent);
            finish();
        });
    }

    @Override
    protected void onPause() {
        super.onPause();
        PixelSoundEngine.stopAll();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        PixelSoundEngine.stopAll();
    }

    private void saveRoundToFirestore(int xpEarned, boolean isNewBest) {
        FirebaseUser currentUser = authRepository.getCurrentUser();
        if (currentUser == null) return;
        String uid = currentUser.getUid();

        // 1. Update Deck Best Score if improved
        if (isNewBest && deck != null) {
            firestoreRepository.saveDeck(uid, deck, null);
        }

        // 2. Save Play History
        PlayHistoryItem historyItem = new PlayHistoryItem(
                "hist_" + System.currentTimeMillis(),
                deck != null ? deck.getTitle() : "Trivia",
                score,
                totalQuestions,
                modeName,
                xpEarned
        );
        firestoreRepository.addPlayHistory(uid, historyItem, null);

        // 3. Update User Profile XP & Stats using single-value read to avoid infinite loop
        firestoreRepository.getUserProfileOnce(uid, new FirestoreRepository.UserProfileCallback() {
            @Override
            public void onProfileLoaded(UserProfile profile) {
                if (profile == null) profile = new UserProfile(uid, "Player", currentUser.getEmail());

                int newXp = profile.getXp() + xpEarned;
                int newLevel = (newXp / 100) + 1;

                profile.setXp(newXp);
                profile.setLevel(newLevel);
                profile.setTotalGames(profile.getTotalGames() + 1);
                profile.setCorrectAnswers(profile.getCorrectAnswers() + score);
                profile.setTotalQuestions(profile.getTotalQuestions() + totalQuestions);
                if (score > profile.getBestScore()) {
                    profile.setBestScore(score);
                }

                binding.tvResultsLevel.setText("LEVEL " + profile.getLevel());
                binding.resultsXpBar.setProgress(profile.getXp() % 100 / 10, 10);

                firestoreRepository.saveUserProfile(profile, null);
            }

            @Override
            public void onError(String message) {}
        });
    }
}

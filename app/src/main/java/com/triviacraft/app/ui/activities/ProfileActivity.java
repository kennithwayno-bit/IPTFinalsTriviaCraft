package com.triviacraft.app.ui.activities;

import android.app.AlertDialog;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;

import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.ListenerRegistration;
import com.triviacraft.app.audio.PixelSoundEngine;
import com.triviacraft.app.data.model.PlayHistoryItem;
import com.triviacraft.app.data.model.UserProfile;
import com.triviacraft.app.data.repository.AuthRepository;
import com.triviacraft.app.data.repository.FirestoreRepository;
import com.triviacraft.app.databinding.ActivityProfileBinding;
import com.triviacraft.app.ui.adapters.PlayHistoryAdapter;

import java.util.List;

public class ProfileActivity extends BaseAuthActivity implements PlayHistoryAdapter.OnHistoryDeleteListener {

    private ActivityProfileBinding binding;
    private PlayHistoryAdapter historyAdapter;

    private ListenerRegistration profileListener;
    private ListenerRegistration historyListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProfileBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupRecyclerView();

        binding.btnEditName.setOnClickListener(v -> {
            PixelSoundEngine.getInstance(this).playClick();
            binding.containerEditName.setVisibility(View.VISIBLE);
            binding.etProfileName.setText(binding.tvProfileName.getText());
        });

        binding.btnCancelName.setOnClickListener(v -> {
            PixelSoundEngine.getInstance(this).playClick();
            binding.containerEditName.setVisibility(View.GONE);
        });

        binding.btnSaveName.setOnClickListener(v -> saveNewName());

        binding.btnClearHistory.setOnClickListener(v -> {
            PixelSoundEngine.getInstance(this).playClick();
            showClearHistoryConfirmationDialog();
        });

        binding.btnSettingsNav.setOnClickListener(v -> {
            PixelSoundEngine.getInstance(this).playClick();
            startActivity(new Intent(this, SettingsActivity.class));
        });

        binding.btnLogout.setOnClickListener(v -> {
            PixelSoundEngine.getInstance(this).playClick();
            logoutUser();
        });

        binding.btnBack.setOnClickListener(v -> {
            PixelSoundEngine.getInstance(this).playBack();
            finish();
        });
    }

    private void setupRecyclerView() {
        historyAdapter = new PlayHistoryAdapter(this);
        binding.rvPlayHistory.setLayoutManager(new LinearLayoutManager(this));
        binding.rvPlayHistory.setAdapter(historyAdapter);
    }

    private void showClearHistoryConfirmationDialog() {
        new AlertDialog.Builder(this)
                .setTitle("Clear History & Stats")
                .setMessage("Are you sure you want to clear all play history and reset your stats and XP?")
                .setPositiveButton("Clear", (dialog, which) -> {
                    FirebaseUser user = authRepository.getCurrentUser();
                    if (user != null) {
                        String uid = user.getUid();
                        firestoreRepository.clearPlayHistory(uid, null);
                        firestoreRepository.listenToUserProfile(uid, new FirestoreRepository.UserProfileCallback() {
                            @Override
                            public void onProfileLoaded(UserProfile profile) {
                                if (profile != null) {
                                    profile.setLevel(1);
                                    profile.setXp(0);
                                    profile.setTotalGames(0);
                                    profile.setBestScore(0);
                                    profile.setCorrectAnswers(0);
                                    profile.setTotalQuestions(0);
                                    firestoreRepository.saveUserProfile(profile, null);
                                    showToast("History and stats reset!");
                                }
                            }

                            @Override
                            public void onError(String message) {}
                        });
                    }
                })
                .setNegativeButton("Cancel", null)
                .show();
    }

    @Override
    public void onDeleteHistoryItem(PlayHistoryItem item) {
        FirebaseUser user = authRepository.getCurrentUser();
        if (user != null && item.getHistoryId() != null) {
            firestoreRepository.deletePlayHistoryItem(user.getUid(), item.getHistoryId(), new FirestoreRepository.ActionCallback() {
                @Override
                public void onSuccess() {
                    showToast("History item deleted");
                }

                @Override
                public void onFailure(String message) {
                    showToast("Failed to delete: " + message);
                }
            });
        }
    }

    private void saveNewName() {
        String newName = binding.etProfileName.getText().toString().trim();
        if (newName.isEmpty()) {
            showToast("Player name cannot be empty");
            return;
        }

        FirebaseUser user = authRepository.getCurrentUser();
        if (user == null) return;

        PixelSoundEngine.getInstance(this).playClick();
        binding.btnSaveName.setEnabled(false);

        authRepository.updateDisplayName(newName, new AuthRepository.ActionCallback() {
            @Override
            public void onSuccess() {
                firestoreRepository.listenToUserProfile(user.getUid(), new FirestoreRepository.UserProfileCallback() {
                    @Override
                    public void onProfileLoaded(UserProfile profile) {
                        if (profile != null) {
                            profile.setDisplayName(newName);
                            firestoreRepository.saveUserProfile(profile, null);
                        }
                    }

                    @Override
                    public void onError(String message) {}
                });

                binding.btnSaveName.setEnabled(true);
                binding.containerEditName.setVisibility(View.GONE);
                binding.tvProfileName.setText(newName);
                showToast("Name updated!");
            }

            @Override
            public void onFailure(String errorMessage) {
                binding.btnSaveName.setEnabled(true);
                showToast("Failed to update name: " + errorMessage);
            }
        });
    }

    @Override
    protected void onStart() {
        super.onStart();
        FirebaseUser currentUser = authRepository.getCurrentUser();
        if (currentUser != null) {
            String uid = currentUser.getUid();
            listenToData(uid);
        }
    }

    @Override
    protected void onStop() {
        super.onStop();
        if (profileListener != null) profileListener.remove();
        if (historyListener != null) historyListener.remove();
    }

    private void listenToData(String uid) {
        profileListener = firestoreRepository.listenToUserProfile(uid, new FirestoreRepository.UserProfileCallback() {
            @Override
            public void onProfileLoaded(UserProfile profile) {
                if (profile != null) {
                    binding.tvProfileName.setText(profile.getDisplayName() != null ? profile.getDisplayName() : "Player");
                    binding.tvProfileEmail.setText(profile.getEmail());
                    binding.tvProfileLevel.setText("LEVEL " + profile.getLevel());
                    binding.profileXpBar.setProgress(profile.getXp() % 100 / 10, 10);

                    binding.tvStatGames.setText(String.valueOf(profile.getTotalGames()));
                    binding.tvStatBestScore.setText(String.valueOf(profile.getBestScore()));
                    binding.tvStatAccuracy.setText(profile.getAccuracyPercent() + "%");
                }
            }

            @Override
            public void onError(String message) {}
        });

        historyListener = firestoreRepository.listenToPlayHistory(uid, new FirestoreRepository.PlayHistoryCallback() {
            @Override
            public void onHistoryLoaded(List<PlayHistoryItem> historyItems) {
                if (historyItems != null && !historyItems.isEmpty()) {
                    historyAdapter.setHistoryItems(historyItems);
                    binding.rvPlayHistory.setVisibility(View.VISIBLE);
                    binding.tvEmptyHistory.setVisibility(View.GONE);
                } else {
                    binding.rvPlayHistory.setVisibility(View.GONE);
                    binding.tvEmptyHistory.setVisibility(View.VISIBLE);
                }
            }

            @Override
            public void onError(String message) {}
        });
    }
}

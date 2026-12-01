package com.triviacraft.app.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.View;

import androidx.core.view.GravityCompat;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.ListenerRegistration;
import com.triviacraft.app.R;
import com.triviacraft.app.audio.PixelSoundEngine;
import com.triviacraft.app.data.model.Deck;
import com.triviacraft.app.data.model.UserProfile;
import com.triviacraft.app.data.repository.FirestoreRepository;
import com.triviacraft.app.databinding.ActivityMyDecksBinding;
import com.triviacraft.app.ui.adapters.DeckAdapter;

import java.util.ArrayList;
import java.util.List;

public class MyDecksActivity extends BaseAuthActivity implements DeckAdapter.OnDeckClickListener {

    private ActivityMyDecksBinding binding;
    private DeckAdapter adapter;
    private final List<Deck> allDecks = new ArrayList<>();
    private String currentCategoryFilter = "ALL";

    private ListenerRegistration decksListener;
    private ListenerRegistration profileListener;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityMyDecksBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        setupRecyclerView();
        setupFilters();
        setupDrawer();

        binding.btnCreateDeck.setOnClickListener(v -> {
            PixelSoundEngine.getInstance(this).playClick();
            startActivity(new Intent(this, DeckEditorActivity.class));
        });

        binding.btnOpenProfileDrawer.setOnClickListener(v -> {
            PixelSoundEngine.getInstance(this).playClick();
            binding.drawerLayout.openDrawer(GravityCompat.END);
        });
    }

    private void setupRecyclerView() {
        adapter = new DeckAdapter(this);
        binding.rvDecks.setLayoutManager(new LinearLayoutManager(this));
        binding.rvDecks.setAdapter(adapter);
    }

    private void setupFilters() {
        binding.etSearchDeck.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                filterDecks();
            }

            @Override
            public void afterTextChanged(Editable s) {}
        });

        binding.chipAll.setOnClickListener(v -> setFilter("ALL", binding.chipAll));
        binding.chipProgramming.setOnClickListener(v -> setFilter("PROGRAMMING", binding.chipProgramming));
        binding.chipGeography.setOnClickListener(v -> setFilter("GEOGRAPHY", binding.chipGeography));
        binding.chipScience.setOnClickListener(v -> setFilter("SCIENCE", binding.chipScience));
    }

    private void setFilter(String category, View selectedChip) {
        PixelSoundEngine.getInstance(this).playClick();
        currentCategoryFilter = category;

        binding.chipAll.setBackgroundResource(R.drawable.bg_btn_neutral);
        binding.chipProgramming.setBackgroundResource(R.drawable.bg_btn_neutral);
        binding.chipGeography.setBackgroundResource(R.drawable.bg_btn_neutral);
        binding.chipScience.setBackgroundResource(R.drawable.bg_btn_neutral);

        selectedChip.setBackgroundResource(R.drawable.bg_btn_green);
        filterDecks();
    }

    private void filterDecks() {
        String searchQuery = binding.etSearchDeck.getText().toString().toLowerCase().trim();
        List<Deck> filtered = new ArrayList<>();

        for (Deck d : allDecks) {
            boolean matchesCategory = currentCategoryFilter.equalsIgnoreCase("ALL") ||
                    (d.getCategory() != null && d.getCategory().equalsIgnoreCase(currentCategoryFilter));
            boolean matchesSearch = searchQuery.isEmpty() ||
                    (d.getTitle() != null && d.getTitle().toLowerCase().contains(searchQuery));

            if (matchesCategory && matchesSearch) {
                filtered.add(d);
            }
        }

        adapter.setDecks(filtered);

        if (allDecks.isEmpty()) {
            binding.rvDecks.setVisibility(View.GONE);
            binding.containerEmptyDecks.setVisibility(View.VISIBLE);
        } else {
            binding.rvDecks.setVisibility(View.VISIBLE);
            binding.containerEmptyDecks.setVisibility(View.GONE);
        }
    }

    private void setupDrawer() {
        binding.btnDrawerProfile.setOnClickListener(v -> {
            PixelSoundEngine.getInstance(this).playClick();
            binding.drawerLayout.closeDrawer(GravityCompat.END);
            startActivity(new Intent(this, ProfileActivity.class));
        });

        binding.btnDrawerSettings.setOnClickListener(v -> {
            PixelSoundEngine.getInstance(this).playClick();
            binding.drawerLayout.closeDrawer(GravityCompat.END);
            startActivity(new Intent(this, SettingsActivity.class));
        });

        binding.btnDrawerDocs.setOnClickListener(v -> {
            PixelSoundEngine.getInstance(this).playClick();
            binding.drawerLayout.closeDrawer(GravityCompat.END);
            startActivity(new Intent(this, ProjectDocsActivity.class));
        });

        binding.btnDrawerLogout.setOnClickListener(v -> {
            PixelSoundEngine.getInstance(this).playClick();
            binding.drawerLayout.closeDrawer(GravityCompat.END);
            logoutUser();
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
        if (decksListener != null) decksListener.remove();
        if (profileListener != null) profileListener.remove();
    }

    private void listenToData(String uid) {
        decksListener = firestoreRepository.listenToDecks(uid, new FirestoreRepository.DecksCallback() {
            @Override
            public void onDecksLoaded(List<Deck> decks) {
                allDecks.clear();
                if (decks != null) allDecks.addAll(decks);
                filterDecks();
            }

            @Override
            public void onError(String message) {
                showToast("Error loading decks: " + message);
            }
        });

        profileListener = firestoreRepository.listenToUserProfile(uid, new FirestoreRepository.UserProfileCallback() {
            @Override
            public void onProfileLoaded(UserProfile profile) {
                if (profile != null) {
                    binding.tvDrawerName.setText(profile.getDisplayName() != null ? profile.getDisplayName() : "Player");
                    binding.tvDrawerEmail.setText(profile.getEmail());
                    binding.tvDrawerLevel.setText("LEVEL " + profile.getLevel());
                    binding.drawerXpBar.setProgress(profile.getXp() / 10, 10);
                    binding.tvDrawerXpText.setText(profile.getXp() + " / 100 XP");
                }
            }

            @Override
            public void onError(String message) {}
        });
    }

    // --- DECK CLICK LISTENERS ---
    @Override
    public void onPlayDeck(Deck deck) {
        PixelSoundEngine.getInstance(this).playClick();
        Intent intent = new Intent(this, ChooseModeActivity.class);
        intent.putExtra("EXTRA_DECK", deck);
        startActivity(intent);
    }

    @Override
    public void onEditDeck(Deck deck) {
        PixelSoundEngine.getInstance(this).playClick();
        Intent intent = new Intent(this, DeckEditorActivity.class);
        intent.putExtra("EXTRA_DECK", deck);
        startActivity(intent);
    }

    @Override
    public void onDeleteDeck(Deck deck) {
        PixelSoundEngine.getInstance(this).playDelete();
        DeleteDeckDialogFragment dialog = DeleteDeckDialogFragment.newInstance(deck);
        dialog.show(getSupportFragmentManager(), "DeleteDeckDialog");
    }
}

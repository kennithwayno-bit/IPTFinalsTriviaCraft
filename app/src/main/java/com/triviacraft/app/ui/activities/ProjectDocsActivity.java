package com.triviacraft.app.ui.activities;

import android.os.Bundle;
import android.view.View;

import com.triviacraft.app.R;
import com.triviacraft.app.audio.PixelSoundEngine;
import com.triviacraft.app.databinding.ActivityProjectDocsBinding;

public class ProjectDocsActivity extends BaseAuthActivity {

    private ActivityProjectDocsBinding binding;

    @Override
    protected boolean isProtectedActivity() {
        return false;
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityProjectDocsBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.tabStructure.setOnClickListener(v -> selectTab("STRUCTURE", binding.tabStructure));
        binding.tabFirestore.setOnClickListener(v -> selectTab("FIRESTORE", binding.tabFirestore));
        binding.tabFeatures.setOnClickListener(v -> selectTab("FEATURES", binding.tabFeatures));
        binding.tabLifecycle.setOnClickListener(v -> selectTab("LIFECYCLE", binding.tabLifecycle));
        binding.tabAuthFlow.setOnClickListener(v -> selectTab("AUTH FLOW", binding.tabAuthFlow));
        binding.tabDataFlow.setOnClickListener(v -> selectTab("DATA FLOW", binding.tabDataFlow));

        selectTab("STRUCTURE", binding.tabStructure);

        binding.btnBack.setOnClickListener(v -> {
            PixelSoundEngine.getInstance(this).playBack();
            finish();
        });
    }

    private void selectTab(String tab, View selectedBtn) {
        PixelSoundEngine.getInstance(this).playClick();

        binding.tabStructure.setBackgroundResource(R.drawable.bg_btn_neutral);
        binding.tabFirestore.setBackgroundResource(R.drawable.bg_btn_neutral);
        binding.tabFeatures.setBackgroundResource(R.drawable.bg_btn_neutral);
        binding.tabLifecycle.setBackgroundResource(R.drawable.bg_btn_neutral);
        binding.tabAuthFlow.setBackgroundResource(R.drawable.bg_btn_neutral);
        binding.tabDataFlow.setBackgroundResource(R.drawable.bg_btn_neutral);

        selectedBtn.setBackgroundResource(R.drawable.bg_btn_green);

        switch (tab) {
            case "STRUCTURE":
                binding.tvDocSectionTitle.setText("1. PROJECT STRUCTURE");
                binding.tvDocSectionBody.setText(
                        "Package: com.triviacraft.app\n\n" +
                        "• audio/ — PixelSoundEngine (AudioTrack 8-bit PCM SFX & BGM)\n" +
                        "• data/model/ — UserProfile, UserSettings, Deck, Question, PlayHistoryItem, StarterDecksFactory\n" +
                        "• data/repository/ — AuthRepository, FirestoreRepository\n" +
                        "• utils/ — ValidationUtils, PixelToast\n" +
                        "• ui/views/ — Custom Canvas Views (Header, Trophy, Avatar, Chest, Hills, SegmentBar, Toggle, Flyers, Particles)\n" +
                        "• ui/adapters/ — DeckAdapter, EditorQuestionAdapter, PlayHistoryAdapter\n" +
                        "• ui/activities/ — 17 Activity classes implementing ViewBinding & Auth Route Guard"
                );
                break;
            case "FIRESTORE":
                binding.tvDocSectionTitle.setText("2. DATA STRUCTURE & FIRESTORE");
                binding.tvDocSectionBody.setText(
                        "Strict Per-User Path Isolation:\n\n" +
                        "• users/{uid}/profile/main -> UserProfile document\n" +
                        "• users/{uid}/settings/main -> UserSettings document\n" +
                        "• users/{uid}/decks/{deckId} -> Deck documents (with nested questions array)\n" +
                        "• users/{uid}/history/{historyId} -> PlayHistoryItem documents\n\n" +
                        "Security Rules enforce request.auth != null && request.auth.uid == userId."
                );
                break;
            case "FEATURES":
                binding.tvDocSectionTitle.setText("3. IMPLEMENTED FEATURES");
                binding.tvDocSectionBody.setText(
                        "1. Firebase Email & Password Authentication\n" +
                        "2. Password SHOW/HIDE Toggle with cursor preservation\n" +
                        "3. Inline Red Validation with horizontal shake & error sound\n" +
                        "4. Multi-Account Isolation & 3 Starter Decks per new user\n" +
                        "5. Real-Time Cloud Firestore CRUD (Decks & Questions)\n" +
                        "6. Quiz Engine with 10-segment countdown timer & low-time pulse\n" +
                        "7. 8-Bit Synthesized PCM Audio Engine (Zero .mp3 files)\n" +
                        "8. Custom Canvas Views (Bees, Butterflies, Fireflies, Hills, Confetti)"
                );
                break;
            case "LIFECYCLE":
                binding.tvDocSectionTitle.setText("4. ANDROID LIFECYCLE MANAGEMENT");
                binding.tvDocSectionBody.setText(
                        "• onCreate(): ViewBinding inflate, click listeners, audio track init\n" +
                        "• onStart(): BaseAuthActivity checks currentUser & attaches real-time snapshot listeners\n" +
                        "• onResume(): Resumes quiz timer & BGM playback\n" +
                        "• onPause(): Pauses quiz countdown timer\n" +
                        "• onStop(): Detaches snapshot listeners & pauses BGM cleanly\n" +
                        "• onDestroy(): Releases AudioTrack resources & cancels timers"
                );
                break;
            case "AUTH FLOW":
                binding.tvDocSectionTitle.setText("5. AUTHENTICATION FLOW");
                binding.tvDocSectionBody.setText(
                        "Start -> Login / Register -> Auth Route Guard -> My Decks -> Logout\n\n" +
                        "• StartActivity: START checks auth state.\n" +
                        "• LoginActivity: Authenticates user via FirebaseAuth.\n" +
                        "• RegisterActivity: Creates Auth user + initializes clean profile.\n" +
                        "• Auth Route Guard: BaseAuthActivity redirects logged-out users away from protected screens.\n" +
                        "• Logout: FirebaseAuth.signOut() + redirects to LoginActivity."
                );
                break;
            case "DATA FLOW":
                binding.tvDocSectionTitle.setText("6. DATA FLOW ARCHITECTURE");
                binding.tvDocSectionBody.setText(
                        "UI Layer (Activity / Adapter / ViewBinding)\n" +
                        "    ↓ (Actions: saveDeck, addPlayHistory, updateProfile)\n" +
                        "Repository Layer (AuthRepository / FirestoreRepository)\n" +
                        "    ↓ (Firestore SDK / FirebaseAuth SDK)\n" +
                        "Firebase Cloud Backend (users/{uid} documents)\n" +
                        "    ↓ (Real-time SnapshotListeners)\n" +
                        "UI Updates (RecyclerView / Stats / Segment Bars)"
                );
                break;
        }
    }
}

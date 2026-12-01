package com.triviacraft.app.data.repository;

import com.google.firebase.firestore.DocumentReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.ListenerRegistration;
import com.google.firebase.firestore.Query;
import com.triviacraft.app.data.model.Deck;
import com.triviacraft.app.data.model.PlayHistoryItem;
import com.triviacraft.app.data.model.StarterDecksFactory;
import com.triviacraft.app.data.model.UserProfile;
import com.triviacraft.app.data.model.UserSettings;

import java.util.ArrayList;
import java.util.List;

public class FirestoreRepository {

    private final FirebaseFirestore db;

    public interface UserProfileCallback {
        void onProfileLoaded(UserProfile profile);
        void onError(String message);
    }

    public interface UserSettingsCallback {
        void onSettingsLoaded(UserSettings settings);
        void onError(String message);
    }

    public interface DecksCallback {
        void onDecksLoaded(List<Deck> decks);
        void onError(String message);
    }

    public interface PlayHistoryCallback {
        void onHistoryLoaded(List<PlayHistoryItem> historyItems);
        void onError(String message);
    }

    public interface ActionCallback {
        void onSuccess();
        void onFailure(String message);
    }

    public FirestoreRepository() {
        this.db = FirebaseFirestore.getInstance();
    }

    // --- USER PROFILE ---
    public ListenerRegistration listenToUserProfile(String uid, UserProfileCallback callback) {
        DocumentReference docRef = db.collection("users").document(uid).collection("profile").document("main");
        return docRef.addSnapshotListener((snapshot, error) -> {
            if (error != null) {
                callback.onError(error.getMessage());
                return;
            }
            if (snapshot != null && snapshot.exists()) {
                UserProfile profile = snapshot.toObject(UserProfile.class);
                callback.onProfileLoaded(profile);
            } else {
                callback.onProfileLoaded(null);
            }
        });
    }

    public void saveUserProfile(UserProfile profile, ActionCallback callback) {
        if (profile == null || profile.getUid() == null) {
            if (callback != null) callback.onFailure("Invalid profile");
            return;
        }
        db.collection("users").document(profile.getUid()).collection("profile").document("main")
                .set(profile)
                .addOnSuccessListener(aVoid -> { if (callback != null) callback.onSuccess(); })
                .addOnFailureListener(e -> { if (callback != null) callback.onFailure(e.getMessage()); });
    }

    // --- USER SETTINGS ---
    public ListenerRegistration listenToUserSettings(String uid, UserSettingsCallback callback) {
        DocumentReference docRef = db.collection("users").document(uid).collection("settings").document("main");
        return docRef.addSnapshotListener((snapshot, error) -> {
            if (error != null) {
                callback.onError(error.getMessage());
                return;
            }
            if (snapshot != null && snapshot.exists()) {
                UserSettings settings = snapshot.toObject(UserSettings.class);
                callback.onSettingsLoaded(settings);
            } else {
                callback.onSettingsLoaded(new UserSettings());
            }
        });
    }

    public void saveUserSettings(String uid, UserSettings settings, ActionCallback callback) {
        db.collection("users").document(uid).collection("settings").document("main")
                .set(settings)
                .addOnSuccessListener(aVoid -> { if (callback != null) callback.onSuccess(); })
                .addOnFailureListener(e -> { if (callback != null) callback.onFailure(e.getMessage()); });
    }

    // --- DECKS ---
    public ListenerRegistration listenToDecks(String uid, DecksCallback callback) {
        return db.collection("users").document(uid).collection("decks")
                .addSnapshotListener((snapshot, error) -> {
                    if (error != null) {
                        callback.onError(error.getMessage());
                        return;
                    }
                    List<Deck> decks = new ArrayList<>();
                    if (snapshot != null) {
                        snapshot.getDocuments().forEach(doc -> {
                            Deck deck = doc.toObject(Deck.class);
                            if (deck != null) {
                                decks.add(deck);
                            }
                        });
                    }

                    // Auto-seed starter decks if empty
                    if (decks.isEmpty()) {
                        seedStarterDecksIfNeeded(uid, callback);
                    } else {
                        callback.onDecksLoaded(decks);
                    }
                });
    }

    private void seedStarterDecksIfNeeded(String uid, DecksCallback callback) {
        List<Deck> starters = StarterDecksFactory.createStarterDecks();
        int[] pending = {starters.size()};
        for (Deck d : starters) {
            saveDeck(uid, d, new ActionCallback() {
                @Override
                public void onSuccess() {
                    pending[0]--;
                    if (pending[0] <= 0) {
                        callback.onDecksLoaded(starters);
                    }
                }

                @Override
                public void onFailure(String message) {
                    pending[0]--;
                    if (pending[0] <= 0) {
                        callback.onDecksLoaded(starters);
                    }
                }
            });
        }
    }

    public void saveDeck(String uid, Deck deck, ActionCallback callback) {
        if (deck.getId() == null || deck.getId().trim().isEmpty()) {
            deck.setId("deck_" + System.currentTimeMillis());
        }
        db.collection("users").document(uid).collection("decks").document(deck.getId())
                .set(deck)
                .addOnSuccessListener(aVoid -> { if (callback != null) callback.onSuccess(); })
                .addOnFailureListener(e -> { if (callback != null) callback.onFailure(e.getMessage()); });
    }

    public void deleteDeck(String uid, String deckId, ActionCallback callback) {
        db.collection("users").document(uid).collection("decks").document(deckId)
                .delete()
                .addOnSuccessListener(aVoid -> { if (callback != null) callback.onSuccess(); })
                .addOnFailureListener(e -> { if (callback != null) callback.onFailure(e.getMessage()); });
    }

    // --- PLAY HISTORY ---
    public ListenerRegistration listenToPlayHistory(String uid, PlayHistoryCallback callback) {
        return db.collection("users").document(uid).collection("history")
                .orderBy("timestamp", Query.Direction.DESCENDING)
                .addSnapshotListener((snapshot, error) -> {
                    if (error != null) {
                        callback.onError(error.getMessage());
                        return;
                    }
                    List<PlayHistoryItem> history = new ArrayList<>();
                    if (snapshot != null) {
                        snapshot.getDocuments().forEach(doc -> {
                            PlayHistoryItem item = doc.toObject(PlayHistoryItem.class);
                            if (item != null) {
                                history.add(item);
                            }
                        });
                    }
                    callback.onHistoryLoaded(history);
                });
    }

    public void addPlayHistory(String uid, PlayHistoryItem item, ActionCallback callback) {
        if (item.getHistoryId() == null || item.getHistoryId().isEmpty()) {
            item.setHistoryId("hist_" + System.currentTimeMillis());
        }
        db.collection("users").document(uid).collection("history").document(item.getHistoryId())
                .set(item)
                .addOnSuccessListener(aVoid -> { if (callback != null) callback.onSuccess(); })
                .addOnFailureListener(e -> { if (callback != null) callback.onFailure(e.getMessage()); });
    }

    // --- INITIALIZE CLEAN NEW ACCOUNT ---
    public void initializeNewAccount(String uid, String displayName, String email, ActionCallback callback) {
        UserProfile newProfile = new UserProfile(uid, displayName, email);
        UserSettings newSettings = new UserSettings();

        saveUserProfile(newProfile, new ActionCallback() {
            @Override
            public void onSuccess() {
                saveUserSettings(uid, newSettings, null);

                List<Deck> starters = StarterDecksFactory.createStarterDecks();
                int[] pending = {starters.size()};
                for (Deck d : starters) {
                    saveDeck(uid, d, new ActionCallback() {
                        @Override
                        public void onSuccess() {
                            pending[0]--;
                            if (pending[0] <= 0 && callback != null) {
                                callback.onSuccess();
                            }
                        }

                        @Override
                        public void onFailure(String message) {
                            pending[0]--;
                            if (pending[0] <= 0 && callback != null) {
                                callback.onSuccess();
                            }
                        }
                    });
                }
            }

            @Override
            public void onFailure(String message) {
                if (callback != null) callback.onFailure(message);
            }
        });
    }
}

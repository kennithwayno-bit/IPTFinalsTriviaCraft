package com.triviacraft.app.data.repository;

import androidx.annotation.NonNull;

import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;
import com.google.firebase.firestore.ListenerRegistration;
import com.triviacraft.app.data.model.Deck;
import com.triviacraft.app.data.model.PlayHistoryItem;
import com.triviacraft.app.data.model.StarterDecksFactory;
import com.triviacraft.app.data.model.UserProfile;
import com.triviacraft.app.data.model.UserSettings;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FirestoreRepository {

    private final DatabaseReference rtdbRef;

    public static class RealtimeListenerRegistration implements ListenerRegistration {
        private final DatabaseReference ref;
        private final ValueEventListener listener;

        public RealtimeListenerRegistration(DatabaseReference ref, ValueEventListener listener) {
            this.ref = ref;
            this.listener = listener;
        }

        @Override
        public void remove() {
            ref.removeEventListener(listener);
        }
    }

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
        this.rtdbRef = FirebaseDatabase.getInstance("https://iptfinalsproject-default-rtdb.firebaseio.com").getReference();
    }

    // --- USER PROFILE ---
    public ListenerRegistration listenToUserProfile(String uid, UserProfileCallback callback) {
        DatabaseReference profileRef = rtdbRef.child("users").child(uid).child("profile");
        ValueEventListener listener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    UserProfile profile = snapshot.getValue(UserProfile.class);
                    callback.onProfileLoaded(profile);
                } else {
                    callback.onProfileLoaded(null);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.onError(error.getMessage());
            }
        };
        profileRef.addValueEventListener(listener);
        return new RealtimeListenerRegistration(profileRef, listener);
    }

    public void getUserProfileOnce(String uid, UserProfileCallback callback) {
        DatabaseReference profileRef = rtdbRef.child("users").child(uid).child("profile");
        profileRef.addListenerForSingleValueEvent(new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    UserProfile profile = snapshot.getValue(UserProfile.class);
                    callback.onProfileLoaded(profile);
                } else {
                    callback.onProfileLoaded(null);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.onError(error.getMessage());
            }
        });
    }

    public void saveUserProfile(UserProfile profile, ActionCallback callback) {
        if (profile == null || profile.getUid() == null) {
            if (callback != null) callback.onFailure("Invalid profile");
            return;
        }
        rtdbRef.child("users").child(profile.getUid()).child("profile")
                .setValue(profile)
                .addOnSuccessListener(aVoid -> { if (callback != null) callback.onSuccess(); })
                .addOnFailureListener(e -> { if (callback != null) callback.onFailure(e.getMessage()); });
    }

    // --- USER SETTINGS ---
    public ListenerRegistration listenToUserSettings(String uid, UserSettingsCallback callback) {
        DatabaseReference settingsRef = rtdbRef.child("users").child(uid).child("settings");
        ValueEventListener listener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                if (snapshot.exists()) {
                    UserSettings settings = snapshot.getValue(UserSettings.class);
                    callback.onSettingsLoaded(settings);
                } else {
                    callback.onSettingsLoaded(new UserSettings());
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.onError(error.getMessage());
            }
        };
        settingsRef.addValueEventListener(listener);
        return new RealtimeListenerRegistration(settingsRef, listener);
    }

    public void saveUserSettings(String uid, UserSettings settings, ActionCallback callback) {
        rtdbRef.child("users").child(uid).child("settings")
                .setValue(settings)
                .addOnSuccessListener(aVoid -> { if (callback != null) callback.onSuccess(); })
                .addOnFailureListener(e -> { if (callback != null) callback.onFailure(e.getMessage()); });
    }

    // --- DECKS ---
    public ListenerRegistration listenToDecks(String uid, DecksCallback callback) {
        DatabaseReference decksRef = rtdbRef.child("users").child(uid).child("decks");
        ValueEventListener listener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<Deck> decks = new ArrayList<>();
                if (snapshot.exists()) {
                    for (DataSnapshot ds : snapshot.getChildren()) {
                        Deck deck = ds.getValue(Deck.class);
                        if (deck != null) {
                            decks.add(deck);
                        }
                    }
                }

                if (decks.isEmpty()) {
                    seedStarterDecksIfNeeded(uid, callback);
                } else {
                    callback.onDecksLoaded(decks);
                }
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.onError(error.getMessage());
            }
        };
        decksRef.addValueEventListener(listener);
        return new RealtimeListenerRegistration(decksRef, listener);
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
        rtdbRef.child("users").child(uid).child("decks").child(deck.getId())
                .setValue(deck)
                .addOnSuccessListener(aVoid -> { if (callback != null) callback.onSuccess(); })
                .addOnFailureListener(e -> { if (callback != null) callback.onFailure(e.getMessage()); });
    }

    public void deleteDeck(String uid, String deckId, ActionCallback callback) {
        rtdbRef.child("users").child(uid).child("decks").child(deckId)
                .removeValue()
                .addOnSuccessListener(aVoid -> { if (callback != null) callback.onSuccess(); })
                .addOnFailureListener(e -> { if (callback != null) callback.onFailure(e.getMessage()); });
    }

    // --- PLAY HISTORY ---
    public ListenerRegistration listenToPlayHistory(String uid, PlayHistoryCallback callback) {
        DatabaseReference historyRef = rtdbRef.child("users").child(uid).child("history");
        ValueEventListener listener = new ValueEventListener() {
            @Override
            public void onDataChange(@NonNull DataSnapshot snapshot) {
                List<PlayHistoryItem> history = new ArrayList<>();
                if (snapshot.exists()) {
                    for (DataSnapshot ds : snapshot.getChildren()) {
                        PlayHistoryItem item = ds.getValue(PlayHistoryItem.class);
                        if (item != null) {
                            history.add(item);
                        }
                    }
                }
                history.sort((h1, h2) -> Long.compare(h2.getTimestamp(), h1.getTimestamp()));
                callback.onHistoryLoaded(history);
            }

            @Override
            public void onCancelled(@NonNull DatabaseError error) {
                callback.onError(error.getMessage());
            }
        };
        historyRef.addValueEventListener(listener);
        return new RealtimeListenerRegistration(historyRef, listener);
    }

    public void addPlayHistory(String uid, PlayHistoryItem item, ActionCallback callback) {
        if (item.getHistoryId() == null || item.getHistoryId().isEmpty()) {
            item.setHistoryId("hist_" + System.currentTimeMillis());
        }
        rtdbRef.child("users").child(uid).child("history").child(item.getHistoryId())
                .setValue(item)
                .addOnSuccessListener(aVoid -> { if (callback != null) callback.onSuccess(); })
                .addOnFailureListener(e -> { if (callback != null) callback.onFailure(e.getMessage()); });
    }

    public void deletePlayHistoryItem(String uid, String historyId, ActionCallback callback) {
        rtdbRef.child("users").child(uid).child("history").child(historyId)
                .removeValue()
                .addOnSuccessListener(aVoid -> { if (callback != null) callback.onSuccess(); })
                .addOnFailureListener(e -> { if (callback != null) callback.onFailure(e.getMessage()); });
    }

    public void clearPlayHistory(String uid, ActionCallback callback) {
        rtdbRef.child("users").child(uid).child("history")
                .removeValue()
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

# TriviaCraft — Android Studio (Java + XML Views) Project Documentation

> **Group Android App Development Final Project (3–4 Members)**
> **Package:** `com.triviacraft.app`
> **Min SDK:** 26 | **Target SDK:** 35 | **Java Version:** 17

---

## 1. Project Structure (Full Directory Tree & Package Roles)

```text
TriviaCraft/
├── build.gradle                                (Top-level Gradle with Google Services plugin)
├── settings.gradle.kts                         (Repository & project configuration)
├── firestore.rules                             (Strict per-user Cloud Firestore Security Rules)
├── PROJECT_DOCUMENTATION.md                    (This complete documentation)
└── app/
    ├── google-services.json                    (Firebase Console configuration for com.triviacraft.app)
    ├── build.gradle.kts                        (App-level Gradle: ViewBinding, Firebase BoM, Auth, Firestore)
    └── src/main/
        ├── AndroidManifest.xml                 (INTERNET permission, portrait orientation, all 16 Activities)
        ├── res/
        │   ├── font/
        │   │   ├── press_start_2p.ttf          (Google Font: Press Start 2P)
        │   │   └── vt323.ttf                   (Google Font: VT323)
        │   ├── values/
        │   │   ├── colors.xml                  (All 20 exact Hex color tokens)
        │   │   ├── strings.xml                 (App strings)
        │   │   └── themes.xml                  (Dark #1E1E2A NoActionBar theme)
        │   ├── drawable/                       (Beveled button drawables, card accents, tile colors)
        │   └── layout/                         (XML layouts for all 17 screens + side drawer + modals)
        └── java/com/triviacraft/app/
            ├── TriviaCraftApp.java             (Application class initializing PixelSoundEngine)
            ├── audio/
            │   └── PixelSoundEngine.java       (AudioTrack PCM 8-bit SFX & chiptune BGM engine)
            ├── data/
            │   ├── model/                      (UserProfile, UserSettings, Deck, Question, PlayHistoryItem, StarterDecksFactory)
            │   └── repository/                 (AuthRepository, FirestoreRepository)
            ├── utils/                          (ValidationUtils, PixelToast)
            └── ui/
                ├── views/                      (Custom Canvas Views: Header, Trophy, Avatar, Chest, Hills, SegmentBar, Toggle, Flyers, Particles)
                ├── adapters/                   (DeckAdapter, EditorQuestionAdapter, PlayHistoryAdapter)
                └── activities/                 (BaseAuthActivity + all 16 Activities)
```

---

## 2. Data Structure (Cloud Firestore & Security Rules)

### Firestore Collections & Documents (`users/{uid}/...`)
- **Profile:** `users/{uid}/profile/main` -> `UserProfile` (`uid`, `displayName`, `email`, `level`, `xp`, `totalGames`, `bestScore`, `correctAnswers`, `totalQuestions`)
- **Settings:** `users/{uid}/settings/main` -> `UserSettings` (`sfxEnabled`, `musicEnabled`, `timerDurationSec`, `questionsPerRound`)
- **Decks:** `users/{uid}/decks/{deckId}` -> `Deck` (`id`, `title`, `category`, `color`, `bestScore`, `questions` list)
- **History:** `users/{uid}/history/{historyId}` -> `PlayHistoryItem` (`historyId`, `deckTitle`, `score`, `totalQuestions`, `modeName`, `timestamp`, `xpEarned`)

### Firestore Security Rules (`firestore.rules`)
```text
rules_version = '2';
service cloud.firestore {
  match /databases/{database}/documents {
    match /users/{userId}/{document=**} {
      allow read, write: if request.auth != null && request.auth.uid == userId;
    }
  }
}
```

---

## 3. Implemented Features

1. **Secure Authentication:** Complete integration with Firebase Auth (Sign Up, Login, Password Reset, Logout).
2. **Strict Auth Route Guard:** `BaseAuthActivity` automatically checks `FirebaseAuth.getInstance().getCurrentUser()` on `onStart()` and redirects unauthenticated users to `LoginActivity`.
3. **Strict Per-Account Isolation:** Every user has independent stats, XP, play history, and custom trivia decks. Newly registered accounts start fresh at Level 1 (0 XP) with 3 professional starter decks (`Web Dev Basics`, `World Capitals`, `Science Blitz`).
4. **Full CRUD Functionality:** Create, Read, Update, and Delete custom Trivia Decks and Questions with real-time Firestore synchronization (`addSnapshotListener`).
5. **Interactive Quiz Engine:** 10-segment live countdown timer with low-time pulse & tick sound, hints, A–D answer tiles, feedback banners, and particle bursts.
6. **Native 8-Bit Audio Engine:** Programmatic PCM sound effects (`AudioTrack`) for clicks, correct/wrong answers, timer ticks, coin jingles, and victory fanfares with zero external `.mp3` files needed.
7. **Custom Pixel Art UI:** Canvas-rendered flying bees, butterflies, fireflies, drifting clouds, treasure chests, rising hills, and particle confetti.

---

## 4. Android Activity Lifecycle Management

- **onCreate():** Initializes ViewBinding, click listeners, audio engine singletons, and adapters.
- **onStart():** `BaseAuthActivity` validates authentication state and attaches real-time Firestore `SnapshotListener` registrations.
- **onResume():** Resumes quiz countdown timer and background music playback.
- **onPause():** Pauses countdown timers during configuration or background state.
- **onStop():** Detaches all active Firestore snapshot listeners and pauses chiptune BGM cleanly to prevent memory leaks.
- **onDestroy():** Releases `AudioTrack` PCM buffers and clears handler callbacks.

---

## 5. Authentication Flow Diagram

```text
[StartActivity]
      │
      ├─► (Tap SETTINGS) ──────► [SettingsActivity]
      │
      └─► (Tap START)
            │
            ├─► [Already Logged In] ──► [MyDecksActivity] (Main Hub)
            │                             │
            │                             ├─► [Profile Side Drawer] ──► [ProfileActivity]
            │                             └─► [Deck Editor / Quiz]
            │
            └─► [Logged Out] ──────────► [LoginActivity]
                                          │
                                          ├─► (Forgot Password?) ──► [ForgotPasswordActivity]
                                          └─► (Create Account) ────► [RegisterActivity] (New Account Init)
```

---

## 6. Data Flow Architecture (Start to Finish)

1. **User Action (UI):** User taps `SAVE DECK` or completes a quiz round in `QuizActivity`.
2. **Repository Layer:** Activity delegates persistence to `FirestoreRepository` or `AuthRepository`.
3. **Firebase Cloud SDK:** Request executed against Cloud Firestore or Firebase Auth secure endpoints.
4. **Real-Time Listener:** `addSnapshotListener()` instantly detects database changes under `users/{uid}/...`.
5. **UI Update:** RecyclerView adapters (`DeckAdapter`, `PlayHistoryAdapter`) and segment bars update seamlessly in real time.

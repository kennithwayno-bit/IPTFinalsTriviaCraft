package com.triviacraft.app.audio;

import android.content.Context;

public class PixelSoundEngine {

    private static PixelSoundEngine instance;

    private PixelSoundEngine(Context context) {
        // Singleton initialization
    }

    public static synchronized PixelSoundEngine getInstance(Context context) {
        if (instance == null) {
            instance = new PixelSoundEngine(context.getApplicationContext());
        }
        return instance;
    }

    public void setSfxEnabled(boolean enabled) {
        // No-op
    }

    public boolean isSfxEnabled() {
        return false;
    }

    public static synchronized void stopAll() {
        // No-op
    }

    // --- Silent Sound Effects (No-op) ---

    public void playClick() {
        // Silent
    }

    public void playBack() {
        // Silent
    }

    public void playToggle() {
        // Silent
    }

    public void playCorrect() {
        // Silent
    }

    public void playWrong() {
        // Silent
    }

    public void playTick() {
        // Silent
    }

    public void playHint() {
        // Silent
    }

    public void playCoin() {
        // Silent
    }

    public void playChirp() {
        // Silent
    }

    public void playDelete() {
        // Silent
    }

    public void playVictory() {
        // Silent
    }

    public void playLevelUp() {
        // Silent
    }
}

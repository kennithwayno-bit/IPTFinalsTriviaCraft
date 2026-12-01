package com.triviacraft.app.data.model;

import com.google.firebase.firestore.IgnoreExtraProperties;

@IgnoreExtraProperties
public class UserSettings {
    private boolean sfxEnabled;
    private int timerDurationSec;
    private int questionsPerRound;

    public UserSettings() {
        this.sfxEnabled = true;
        this.timerDurationSec = 15;
        this.questionsPerRound = 5;
    }

    public boolean isSfxEnabled() { return sfxEnabled; }
    public void setSfxEnabled(boolean sfxEnabled) { this.sfxEnabled = sfxEnabled; }

    public int getTimerDurationSec() { return timerDurationSec; }
    public void setTimerDurationSec(int timerDurationSec) { this.timerDurationSec = timerDurationSec; }

    public int getQuestionsPerRound() { return questionsPerRound; }
    public void setQuestionsPerRound(int questionsPerRound) { this.questionsPerRound = questionsPerRound; }
}

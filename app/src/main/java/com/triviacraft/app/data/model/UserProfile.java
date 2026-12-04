package com.triviacraft.app.data.model;

import com.google.firebase.firestore.IgnoreExtraProperties;

@IgnoreExtraProperties
public class UserProfile {
    private String uid;
    private String displayName;
    private String email;
    private int level;
    private int xp;
    private int totalGames;
    private int bestScore;
    private int correctAnswers;
    private int totalQuestions;

    public UserProfile() {
        // Required empty constructor for Firebase
        this.level = 1;
        this.xp = 0;
        this.totalGames = 0;
        this.bestScore = 0;
        this.correctAnswers = 0;
        this.totalQuestions = 0;
    }

    public UserProfile(String uid, String displayName, String email) {
        this();
        this.uid = uid;
        this.displayName = displayName;
        this.email = email;
    }

    public String getUid() { return uid; }
    public void setUid(String uid) { this.uid = uid; }

    public String getDisplayName() { return displayName; }
    public void setDisplayName(String displayName) { this.displayName = displayName; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public int getLevel() {
        if (this.xp < 0 || this.xp > 50000) {
            this.xp = 0;
        }
        return (this.xp / 100) + 1;
    }
    public void setLevel(int level) { this.level = level; }

    public int getXp() {
        if (this.xp < 0 || this.xp > 50000) {
            this.xp = 0;
        }
        return xp;
    }
    public void setXp(int xp) {
        if (xp < 0 || xp > 50000) {
            this.xp = 0;
        } else {
            this.xp = xp;
        }
        this.level = (this.xp / 100) + 1;
    }

    public int getTotalGames() { return totalGames; }
    public void setTotalGames(int totalGames) { this.totalGames = totalGames; }

    public int getBestScore() { return bestScore; }
    public void setBestScore(int bestScore) { this.bestScore = bestScore; }

    public int getCorrectAnswers() { return correctAnswers; }
    public void setCorrectAnswers(int correctAnswers) { this.correctAnswers = correctAnswers; }

    public int getTotalQuestions() { return totalQuestions; }
    public void setTotalQuestions(int totalQuestions) { this.totalQuestions = totalQuestions; }

    public int getAccuracyPercent() {
        if (totalQuestions <= 0) return 0;
        int pct = (correctAnswers * 100) / totalQuestions;
        if (pct < 0) return 0;
        if (pct > 100) return 100;
        return pct;
    }
}

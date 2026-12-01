package com.triviacraft.app.data.model;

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
        // Required empty constructor for Firestore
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

    public int getLevel() { return level; }
    public void setLevel(int level) { this.level = level; }

    public int getXp() { return xp; }
    public void setXp(int xp) { this.xp = xp; }

    public int getTotalGames() { return totalGames; }
    public void setTotalGames(int totalGames) { this.totalGames = totalGames; }

    public int getBestScore() { return bestScore; }
    public void setBestScore(int bestScore) { this.bestScore = bestScore; }

    public int getCorrectAnswers() { return correctAnswers; }
    public void setCorrectAnswers(int correctAnswers) { this.correctAnswers = correctAnswers; }

    public int getTotalQuestions() { return totalQuestions; }
    public void setTotalQuestions(int totalQuestions) { this.totalQuestions = totalQuestions; }

    public int getAccuracyPercent() {
        if (totalQuestions == 0) return 0;
        return (int) Math.round(((double) correctAnswers / totalQuestions) * 100.0);
    }
}

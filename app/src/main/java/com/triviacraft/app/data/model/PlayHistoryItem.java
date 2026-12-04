package com.triviacraft.app.data.model;

import com.google.firebase.firestore.IgnoreExtraProperties;

@IgnoreExtraProperties
public class PlayHistoryItem {
    private String historyId;
    private String deckTitle;
    private int score;
    private int totalQuestions;
    private String modeName;
    private long timestamp;
    private int xpEarned;

    public PlayHistoryItem() {
        this.timestamp = System.currentTimeMillis();
    }

    public PlayHistoryItem(String historyId, String deckTitle, int score, int totalQuestions, String modeName, int xpEarned) {
        this();
        this.historyId = historyId;
        this.deckTitle = deckTitle;
        this.score = score;
        this.totalQuestions = totalQuestions;
        this.modeName = modeName;
        this.xpEarned = xpEarned;
    }

    public String getHistoryId() { return historyId; }
    public void setHistoryId(String historyId) { this.historyId = historyId; }

    public String getDeckTitle() { return deckTitle; }
    public void setDeckTitle(String deckTitle) { this.deckTitle = deckTitle; }

    public int getScore() { return score; }
    public void setScore(int score) { this.score = score; }

    public int getTotalQuestions() { return totalQuestions; }
    public void setTotalQuestions(int totalQuestions) { this.totalQuestions = totalQuestions; }

    public String getModeName() { return modeName; }
    public void setModeName(String modeName) { this.modeName = modeName; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public int getXpEarned() { return xpEarned; }
    public void setXpEarned(int xpEarned) { this.xpEarned = xpEarned; }
}

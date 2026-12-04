package com.triviacraft.app.data.model;

import com.google.firebase.firestore.IgnoreExtraProperties;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

@IgnoreExtraProperties
public class Deck implements Serializable {
    private String id;
    private String title;
    private String category;
    private String color; // "green", "blue", "purple", "orange"
    private int bestScore;
    private List<Question> questions;

    public Deck() {
        this.color = "green";
        this.bestScore = 0;
        this.questions = new ArrayList<>();
    }

    public Deck(String id, String title, String category, String color, List<Question> questions) {
        this();
        this.id = id;
        this.title = title;
        this.category = category;
        this.color = color;
        if (questions != null) {
            this.questions = questions;
        }
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getColor() { return color; }
    public void setColor(String color) { this.color = color; }

    public int getBestScore() { return bestScore; }
    public void setBestScore(int bestScore) { this.bestScore = bestScore; }

    public List<Question> getQuestions() { return questions; }
    public void setQuestions(List<Question> questions) { this.questions = questions; }

    public int getQuestionCount() {
        return questions != null ? questions.size() : 0;
    }
}

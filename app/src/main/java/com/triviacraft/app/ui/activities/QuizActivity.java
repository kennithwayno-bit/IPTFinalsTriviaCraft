package com.triviacraft.app.ui.activities;

import android.content.Intent;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.view.View;

import com.triviacraft.app.R;
import com.triviacraft.app.audio.PixelSoundEngine;
import com.triviacraft.app.data.model.Deck;
import com.triviacraft.app.data.model.Question;
import com.triviacraft.app.databinding.ActivityQuizBinding;

import java.util.List;

public class QuizActivity extends BaseAuthActivity {

    private ActivityQuizBinding binding;
    private Deck deck;
    private String modeName = "NORMAL";

    private List<Question> questions;
    private int currentQuestionIndex = 0;
    private int currentScore = 0; // 1 point per correct answer
    private int currentStreak = 0;
    private int bestStreak = 0;

    private CountDownTimer timer;
    private int timerSeconds = 60; // Default Normal = 60s
    private boolean isAnswered = false;
    private boolean hintShownThisQuestion = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityQuizBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        if (getIntent().hasExtra("EXTRA_DECK")) {
            deck = (Deck) getIntent().getSerializableExtra("EXTRA_DECK");
        }
        if (getIntent().hasExtra("DIFFICULTY_MODE")) {
            modeName = getIntent().getStringExtra("DIFFICULTY_MODE");
        } else if (getIntent().hasExtra("EXTRA_MODE")) {
            modeName = getIntent().getStringExtra("EXTRA_MODE");
        }
        if (modeName == null) modeName = "NORMAL";

        // Set countdown timer duration by difficulty mode: NORMAL=60s, MEDIUM=30s, HARD=20s
        if ("MEDIUM".equalsIgnoreCase(modeName)) {
            timerSeconds = 30;
        } else if ("HARD".equalsIgnoreCase(modeName)) {
            timerSeconds = 20;
        } else {
            timerSeconds = 60; // NORMAL
        }

        if (deck != null && deck.getQuestions() != null) {
            questions = deck.getQuestions();
        }

        setupOptionListeners();

        binding.btnNextQuestion.setOnClickListener(v -> {
            if (timer != null) timer.cancel();
            PixelSoundEngine.stopAll();
            PixelSoundEngine.getInstance(this).playClick();
            currentQuestionIndex++;
            if (currentQuestionIndex < questions.size()) {
                showQuestion();
            } else {
                finishQuiz();
            }
        });

        if (questions != null && !questions.isEmpty()) {
            showQuestion();
        } else {
            showToast("No questions available in this deck!");
            finish();
        }
    }

    private void showQuestion() {
        isAnswered = false;
        hintShownThisQuestion = false;
        Question q = questions.get(currentQuestionIndex);

        binding.tvQuestionProgress.setText("QUESTION " + (currentQuestionIndex + 1) + "/" + questions.size() + " (" + modeName.toUpperCase() + ")");
        binding.tvCurrentScore.setText("SCORE: " + currentScore);
        binding.tvQuestionText.setText(q.getQuestionText());

        binding.btnOptionA.setText(q.getOptionA());
        binding.btnOptionB.setText(q.getOptionB());
        binding.btnOptionC.setText(q.getOptionC());
        binding.btnOptionD.setText(q.getOptionD());

        resetOptionButtons();

        binding.hintCardContainer.setVisibility(View.GONE);
        binding.containerAnswerFeedback.setVisibility(View.GONE);

        // NORMAL mode shows hint immediately
        if ("NORMAL".equalsIgnoreCase(modeName) && qHasHint()) {
            binding.hintCardContainer.setVisibility(View.VISIBLE);
            binding.tvHintLabel.setText("HINT");
            binding.tvHintText.setText(q.getHintText());
            hintShownThisQuestion = true;
        }

        startTimer();
    }

    private void resetOptionButtons() {
        binding.layoutOptionA.setBackgroundResource(R.drawable.bg_btn_neutral);
        binding.layoutOptionB.setBackgroundResource(R.drawable.bg_btn_neutral);
        binding.layoutOptionC.setBackgroundResource(R.drawable.bg_btn_neutral);
        binding.layoutOptionD.setBackgroundResource(R.drawable.bg_btn_neutral);

        binding.btnOptionA.setEnabled(true);
        binding.btnOptionB.setEnabled(true);
        binding.btnOptionC.setEnabled(true);
        binding.btnOptionD.setEnabled(true);
    }

    private void startTimer() {
        if (timer != null) timer.cancel();

        timer = new CountDownTimer(timerSeconds * 1000L, 1000L) {
            @Override
            public void onTick(long millisUntilFinished) {
                int secondsLeft = (int) (millisUntilFinished / 1000L);
                int activeSegments = (int) Math.ceil((double) secondsLeft / timerSeconds * 10.0);
                binding.timerBar.setProgress(activeSegments, 10);

                // MEDIUM mode shows hint when <= 3 segments remaining
                if ("MEDIUM".equalsIgnoreCase(modeName) && activeSegments <= 3 && !hintShownThisQuestion && qHasHint()) {
                    binding.hintCardContainer.setVisibility(View.VISIBLE);
                    binding.tvHintLabel.setText("HINT: TIME LOW");
                    binding.tvHintText.setText(questions.get(currentQuestionIndex).getHintText());
                    PixelSoundEngine.getInstance(QuizActivity.this).playHint();
                    hintShownThisQuestion = true;
                }
            }

            @Override
            public void onFinish() {
                binding.timerBar.setProgress(0, 10);
                if (!isAnswered) {
                    onAnswerSelected("NONE");
                }
            }
        }.start();
    }

    private boolean qHasHint() {
        Question q = questions.get(currentQuestionIndex);
        return q.getHintText() != null && !q.getHintText().trim().isEmpty();
    }

    private void setupOptionListeners() {
        binding.btnOptionA.setOnClickListener(v -> onAnswerSelected("A"));
        binding.btnOptionB.setOnClickListener(v -> onAnswerSelected("B"));
        binding.btnOptionC.setOnClickListener(v -> onAnswerSelected("C"));
        binding.btnOptionD.setOnClickListener(v -> onAnswerSelected("D"));
    }

    private void onAnswerSelected(String selected) {
        if (isAnswered) return;
        isAnswered = true;
        if (timer != null) timer.cancel();

        disableOptionButtons();

        // Hide hint card when answering so feedback banner is clean
        binding.hintCardContainer.setVisibility(View.GONE);

        Question q = questions.get(currentQuestionIndex);
        boolean isCorrect = selected.equalsIgnoreCase(q.getCorrectAnswer());

        if (isCorrect) {
            currentScore += 1; // +1 point per correct answer
            currentStreak++;
            if (currentStreak > bestStreak) bestStreak = currentStreak;
            PixelSoundEngine.getInstance(this).playCorrect();
            binding.tvFeedbackBanner.setText("CORRECT! +1 PT");
            binding.tvFeedbackBanner.setTextColor(getColor(R.color.bright_green));
        } else {
            currentStreak = 0;
            PixelSoundEngine.getInstance(this).playWrong();
            if ("NONE".equalsIgnoreCase(selected)) {
                binding.tvFeedbackBanner.setText("TIME'S UP!");
            } else {
                binding.tvFeedbackBanner.setText("WRONG!");
            }
            binding.tvFeedbackBanner.setTextColor(getColor(R.color.red_alert));
        }

        highlightAnswers(q.getCorrectAnswer(), selected);

        binding.tvCurrentScore.setText("SCORE: " + currentScore);
        binding.containerAnswerFeedback.setVisibility(View.VISIBLE);

        if (currentQuestionIndex == questions.size() - 1) {
            binding.btnNextQuestion.setText("VIEW RESULTS >");
        } else {
            binding.btnNextQuestion.setText("NEXT QUESTION >");
        }
    }

    private void disableOptionButtons() {
        binding.btnOptionA.setEnabled(false);
        binding.btnOptionB.setEnabled(false);
        binding.btnOptionC.setEnabled(false);
        binding.btnOptionD.setEnabled(false);
    }

    private void highlightAnswers(String correct, String selected) {
        View layoutCorrect = getOptionLayout(correct);
        if (layoutCorrect != null) {
            layoutCorrect.setBackgroundResource(R.drawable.bg_btn_green);
        }

        if (!selected.equalsIgnoreCase(correct) && !"NONE".equalsIgnoreCase(selected)) {
            View layoutSelected = getOptionLayout(selected);
            if (layoutSelected != null) {
                layoutSelected.setBackgroundResource(R.drawable.bg_btn_red);
            }
        }
    }

    private View getOptionLayout(String option) {
        if ("A".equalsIgnoreCase(option)) return binding.layoutOptionA;
        if ("B".equalsIgnoreCase(option)) return binding.layoutOptionB;
        if ("C".equalsIgnoreCase(option)) return binding.layoutOptionC;
        if ("D".equalsIgnoreCase(option)) return binding.layoutOptionD;
        return null;
    }

    private void finishQuiz() {
        if (timer != null) timer.cancel();
        PixelSoundEngine.stopAll();
        Intent intent = new Intent(this, ResultsActivity.class);
        intent.putExtra("EXTRA_DECK", deck);
        intent.putExtra("EXTRA_SCORE", currentScore);
        intent.putExtra("EXTRA_TOTAL", questions.size());
        intent.putExtra("EXTRA_MODE", modeName);
        intent.putExtra("DIFFICULTY_MODE", modeName);
        intent.putExtra("EXTRA_STREAK", bestStreak);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onPause() {
        super.onPause();
        if (timer != null) timer.cancel();
        PixelSoundEngine.stopAll();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (timer != null) timer.cancel();
        PixelSoundEngine.stopAll();
    }
}

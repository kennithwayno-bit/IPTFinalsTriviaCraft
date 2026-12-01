package com.triviacraft.app.ui.activities;

import android.content.Intent;
import android.os.Bundle;

import com.triviacraft.app.R;
import com.triviacraft.app.audio.PixelSoundEngine;
import com.triviacraft.app.data.model.Question;
import com.triviacraft.app.databinding.ActivityQuestionEditorBinding;

public class QuestionEditorActivity extends BaseAuthActivity {

    private ActivityQuestionEditorBinding binding;
    private Question question;
    private String selectedAnswer = "A";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityQuestionEditorBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        if (getIntent().hasExtra("EXTRA_QUESTION")) {
            question = (Question) getIntent().getSerializableExtra("EXTRA_QUESTION");
        }

        if (question == null) {
            question = new Question();
            question.setId("q_" + System.currentTimeMillis());
            binding.tvQuestionEditorTitle.setText("ADD QUESTION");
        } else {
            binding.tvQuestionEditorTitle.setText("EDIT QUESTION");
            binding.etQuestionText.setText(question.getQuestionText());
            binding.etOptionA.setText(question.getOptionA());
            binding.etOptionB.setText(question.getOptionB());
            binding.etOptionC.setText(question.getOptionC());
            binding.etOptionD.setText(question.getOptionD());
            binding.etHintText.setText(question.getHintText());
            selectedAnswer = question.getCorrectAnswer() != null ? question.getCorrectAnswer() : "A";
        }

        updateAnswerSelector();

        binding.btnSelectA.setOnClickListener(v -> selectCorrectAnswer("A"));
        binding.btnSelectB.setOnClickListener(v -> selectCorrectAnswer("B"));
        binding.btnSelectC.setOnClickListener(v -> selectCorrectAnswer("C"));
        binding.btnSelectD.setOnClickListener(v -> selectCorrectAnswer("D"));

        binding.btnSaveQuestion.setOnClickListener(v -> saveQuestion());

        binding.btnBack.setOnClickListener(v -> {
            PixelSoundEngine.getInstance(this).playBack();
            finish();
        });
    }

    private void selectCorrectAnswer(String option) {
        PixelSoundEngine.getInstance(this).playToggle();
        selectedAnswer = option;
        updateAnswerSelector();
    }

    private void updateAnswerSelector() {
        binding.btnSelectA.setBackgroundResource("A".equals(selectedAnswer) ? R.drawable.bg_tile_a : R.drawable.bg_btn_neutral);
        binding.btnSelectB.setBackgroundResource("B".equals(selectedAnswer) ? R.drawable.bg_tile_b : R.drawable.bg_btn_neutral);
        binding.btnSelectC.setBackgroundResource("C".equals(selectedAnswer) ? R.drawable.bg_tile_c : R.drawable.bg_btn_neutral);
        binding.btnSelectD.setBackgroundResource("D".equals(selectedAnswer) ? R.drawable.bg_tile_d : R.drawable.bg_btn_neutral);
    }

    private void saveQuestion() {
        String text = binding.etQuestionText.getText().toString().trim();
        String a = binding.etOptionA.getText().toString().trim();
        String b = binding.etOptionB.getText().toString().trim();
        String c = binding.etOptionC.getText().toString().trim();
        String d = binding.etOptionD.getText().toString().trim();
        String hint = binding.etHintText.getText().toString().trim();

        if (text.isEmpty() || a.isEmpty() || b.isEmpty() || c.isEmpty() || d.isEmpty()) {
            showToast("Please fill in question text and all 4 options!");
            return;
        }

        question.setQuestionText(text);
        question.setOptionA(a);
        question.setOptionB(b);
        question.setOptionC(c);
        question.setOptionD(d);
        question.setCorrectAnswer(selectedAnswer);
        question.setHintText(hint);

        PixelSoundEngine.getInstance(this).playClick();
        Intent data = new Intent();
        data.putExtra("EXTRA_QUESTION", question);
        setResult(RESULT_OK, data);
        finish();
    }
}

package com.triviacraft.app.ui.activities;

import android.content.Intent;
import android.os.Bundle;

import androidx.annotation.Nullable;
import androidx.recyclerview.widget.LinearLayoutManager;

import com.google.firebase.auth.FirebaseUser;
import com.triviacraft.app.audio.PixelSoundEngine;
import com.triviacraft.app.data.model.Deck;
import com.triviacraft.app.data.model.Question;
import com.triviacraft.app.data.repository.FirestoreRepository;
import com.triviacraft.app.databinding.ActivityDeckEditorBinding;
import com.triviacraft.app.ui.adapters.EditorQuestionAdapter;

import java.util.ArrayList;
import java.util.List;

public class DeckEditorActivity extends BaseAuthActivity implements EditorQuestionAdapter.OnQuestionActionListener {

    private static final int REQ_ADD_QUESTION = 101;
    private static final int REQ_EDIT_QUESTION = 102;

    private ActivityDeckEditorBinding binding;
    private Deck deck;
    private List<Question> questions = new ArrayList<>();
    private EditorQuestionAdapter adapter;
    private int editingQuestionPosition = -1;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityDeckEditorBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        if (getIntent().hasExtra("EXTRA_DECK")) {
            deck = (Deck) getIntent().getSerializableExtra("EXTRA_DECK");
        }

        if (deck == null) {
            deck = new Deck();
            binding.tvEditorTitle.setText("CREATE DECK");
        } else {
            binding.tvEditorTitle.setText("EDIT DECK");
            binding.etDeckTitle.setText(deck.getTitle());
            binding.etDeckCategory.setText(deck.getCategory());
            if (deck.getQuestions() != null) {
                questions.addAll(deck.getQuestions());
            }
        }

        setupRecyclerView();

        binding.btnAddQuestion.setOnClickListener(v -> {
            PixelSoundEngine.getInstance(this).playClick();
            Intent intent = new Intent(this, QuestionEditorActivity.class);
            startActivityForResult(intent, REQ_ADD_QUESTION);
        });

        binding.btnSaveDeck.setOnClickListener(v -> saveDeck());

        binding.btnBack.setOnClickListener(v -> {
            PixelSoundEngine.getInstance(this).playBack();
            finish();
        });
    }

    private void setupRecyclerView() {
        adapter = new EditorQuestionAdapter(this);
        binding.rvEditorQuestions.setLayoutManager(new LinearLayoutManager(this));
        binding.rvEditorQuestions.setAdapter(adapter);
        updateQuestionsList();
    }

    private void updateQuestionsList() {
        adapter.setQuestions(questions);
        binding.tvQuestionsHeader.setText("QUESTIONS (" + questions.size() + ")");
    }

    private void saveDeck() {
        String title = binding.etDeckTitle.getText().toString().trim();
        String category = binding.etDeckCategory.getText().toString().trim();

        if (title.isEmpty()) {
            showToast("Please enter a deck title");
            return;
        }

        if (category.isEmpty()) {
            category = "GENERAL";
        }

        deck.setTitle(title);
        deck.setCategory(category.toUpperCase());
        deck.setQuestions(questions);

        FirebaseUser currentUser = authRepository.getCurrentUser();
        if (currentUser == null) return;

        PixelSoundEngine.getInstance(this).playClick();
        binding.btnSaveDeck.setEnabled(false);

        firestoreRepository.saveDeck(currentUser.getUid(), deck, new FirestoreRepository.ActionCallback() {
            @Override
            public void onSuccess() {
                PixelSoundEngine.getInstance(DeckEditorActivity.this).playCorrect();
                showToast("Deck saved successfully!");
                finish();
            }

            @Override
            public void onFailure(String message) {
                binding.btnSaveDeck.setEnabled(true);
                showToast("Failed to save deck: " + message);
            }
        });
    }

    @Override
    public void onEditQuestion(int position, Question question) {
        editingQuestionPosition = position;
        Intent intent = new Intent(this, QuestionEditorActivity.class);
        intent.putExtra("EXTRA_QUESTION", question);
        startActivityForResult(intent, REQ_EDIT_QUESTION);
    }

    @Override
    public void onDeleteQuestion(int position, Question question) {
        PixelSoundEngine.getInstance(this).playDelete();
        questions.remove(position);
        updateQuestionsList();
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, @Nullable Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode == RESULT_OK && data != null && data.hasExtra("EXTRA_QUESTION")) {
            Question q = (Question) data.getSerializableExtra("EXTRA_QUESTION");
            if (requestCode == REQ_ADD_QUESTION) {
                questions.add(q);
            } else if (requestCode == REQ_EDIT_QUESTION && editingQuestionPosition >= 0 && editingQuestionPosition < questions.size()) {
                questions.set(editingQuestionPosition, q);
            }
            updateQuestionsList();
        }
    }
}

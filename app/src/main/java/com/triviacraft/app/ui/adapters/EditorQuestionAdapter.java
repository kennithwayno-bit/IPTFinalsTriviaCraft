package com.triviacraft.app.ui.adapters;

import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.triviacraft.app.data.model.Question;
import com.triviacraft.app.databinding.ItemEditorQuestionBinding;

import java.util.ArrayList;
import java.util.List;

public class EditorQuestionAdapter extends RecyclerView.Adapter<EditorQuestionAdapter.QuestionViewHolder> {

    public interface OnQuestionActionListener {
        void onEditQuestion(int position, Question question);
        void onDeleteQuestion(int position, Question question);
    }

    private List<Question> questions = new ArrayList<>();
    private final OnQuestionActionListener listener;

    public EditorQuestionAdapter(OnQuestionActionListener listener) {
        this.listener = listener;
    }

    public void setQuestions(List<Question> questions) {
        this.questions = questions != null ? questions : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public QuestionViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemEditorQuestionBinding binding = ItemEditorQuestionBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new QuestionViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull QuestionViewHolder holder, int position) {
        holder.bind(position, questions.get(position));
    }

    @Override
    public int getItemCount() {
        return questions.size();
    }

    class QuestionViewHolder extends RecyclerView.ViewHolder {

        private final ItemEditorQuestionBinding binding;

        QuestionViewHolder(ItemEditorQuestionBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(int position, Question question) {
            binding.tvQuestionText.setText((position + 1) + ". " + question.getQuestionText());
            binding.tvCorrectAnswer.setText("CORRECT: " + question.getCorrectAnswer());

            binding.btnEditQuestion.setOnClickListener(v -> {
                if (listener != null) listener.onEditQuestion(position, question);
            });
            binding.btnDeleteQuestion.setOnClickListener(v -> {
                if (listener != null) listener.onDeleteQuestion(position, question);
            });
        }
    }
}

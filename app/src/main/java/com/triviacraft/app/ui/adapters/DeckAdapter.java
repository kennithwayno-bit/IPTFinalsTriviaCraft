package com.triviacraft.app.ui.adapters;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.triviacraft.app.data.model.Deck;
import com.triviacraft.app.databinding.ItemDeckCardBinding;

import java.util.ArrayList;
import java.util.List;

public class DeckAdapter extends RecyclerView.Adapter<DeckAdapter.DeckViewHolder> {

    public interface OnDeckClickListener {
        void onPlayDeck(Deck deck);
        void onEditDeck(Deck deck);
        void onDeleteDeck(Deck deck);
    }

    private List<Deck> decks = new ArrayList<>();
    private final OnDeckClickListener listener;

    public DeckAdapter(OnDeckClickListener listener) {
        this.listener = listener;
    }

    public void setDecks(List<Deck> decks) {
        this.decks = decks != null ? decks : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public DeckViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemDeckCardBinding binding = ItemDeckCardBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new DeckViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull DeckViewHolder holder, int position) {
        holder.bind(decks.get(position));
    }

    @Override
    public int getItemCount() {
        return decks.size();
    }

    class DeckViewHolder extends RecyclerView.ViewHolder {

        private final ItemDeckCardBinding binding;

        DeckViewHolder(ItemDeckCardBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(Deck deck) {
            binding.tvDeckTitle.setText(deck.getTitle());
            binding.tvCategory.setText(deck.getCategory() != null ? deck.getCategory().toUpperCase() : "GENERAL");
            binding.tvQuestionCount.setText(deck.getQuestionCount() + " Questions");
            binding.tvBestScore.setText("Best: " + deck.getBestScore() + "/" + deck.getQuestionCount());

            binding.btnPlayDeck.setOnClickListener(v -> {
                if (listener != null) listener.onPlayDeck(deck);
            });
            binding.btnEditDeck.setOnClickListener(v -> {
                if (listener != null) listener.onEditDeck(deck);
            });
            binding.btnDeleteDeck.setOnClickListener(v -> {
                if (listener != null) listener.onDeleteDeck(deck);
            });
        }
    }
}

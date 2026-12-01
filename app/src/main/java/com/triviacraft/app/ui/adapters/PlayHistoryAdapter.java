package com.triviacraft.app.ui.adapters;

import android.text.format.DateFormat;
import android.view.LayoutInflater;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.triviacraft.app.data.model.PlayHistoryItem;
import com.triviacraft.app.databinding.ItemPlayHistoryBinding;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class PlayHistoryAdapter extends RecyclerView.Adapter<PlayHistoryAdapter.HistoryViewHolder> {

    private List<PlayHistoryItem> historyItems = new ArrayList<>();

    public void setHistoryItems(List<PlayHistoryItem> items) {
        this.historyItems = items != null ? items : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public HistoryViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        ItemPlayHistoryBinding binding = ItemPlayHistoryBinding.inflate(
                LayoutInflater.from(parent.getContext()), parent, false);
        return new HistoryViewHolder(binding);
    }

    @Override
    public void onBindViewHolder(@NonNull HistoryViewHolder holder, int position) {
        holder.bind(historyItems.get(position));
    }

    @Override
    public int getItemCount() {
        return historyItems.size();
    }

    static class HistoryViewHolder extends RecyclerView.ViewHolder {

        private final ItemPlayHistoryBinding binding;

        HistoryViewHolder(ItemPlayHistoryBinding binding) {
            super(binding.getRoot());
            this.binding = binding;
        }

        void bind(PlayHistoryItem item) {
            binding.tvHistoryDeckTitle.setText(item.getDeckTitle());
            binding.tvHistoryMode.setText(item.getModeName() != null ? item.getModeName().toUpperCase() : "NORMAL");
            binding.tvHistoryScore.setText("Score: " + item.getScore() + "/" + item.getTotalQuestions());
            binding.tvHistoryXp.setText("+" + item.getXpEarned() + " XP");

            CharSequence timeStr = DateFormat.format("MMM dd, yyyy HH:mm", new Date(item.getTimestamp()));
            binding.tvHistoryDate.setText(timeStr);
        }
    }
}

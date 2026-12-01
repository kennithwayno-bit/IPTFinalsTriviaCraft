package com.triviacraft.app.ui.activities;

import android.app.Dialog;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.DialogFragment;

import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.triviacraft.app.audio.PixelSoundEngine;
import com.triviacraft.app.data.model.Deck;
import com.triviacraft.app.data.repository.FirestoreRepository;
import com.triviacraft.app.databinding.DialogDeleteDeckBinding;
import com.triviacraft.app.utils.PixelToast;

public class DeleteDeckDialogFragment extends DialogFragment {

    private DialogDeleteDeckBinding binding;
    private Deck deck;

    public static DeleteDeckDialogFragment newInstance(Deck deck) {
        DeleteDeckDialogFragment fragment = new DeleteDeckDialogFragment();
        Bundle args = new Bundle();
        args.putSerializable("EXTRA_DECK", deck);
        fragment.setArguments(args);
        return fragment;
    }

    @Override
    public void onCreate(@Nullable Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        if (getArguments() != null) {
            deck = (Deck) getArguments().getSerializable("EXTRA_DECK");
        }
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container, @Nullable Bundle savedInstanceState) {
        binding = DialogDeleteDeckBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);

        if (deck != null) {
            binding.tvDeleteDeckWarning.setText("Are you sure you want to delete '" + deck.getTitle() + "'? This action cannot be undone.");
        }

        binding.btnCancelDelete.setOnClickListener(v -> {
            PixelSoundEngine.getInstance(getContext()).playClick();
            dismiss();
        });

        binding.btnConfirmDelete.setOnClickListener(v -> deleteDeck());
    }

    private void deleteDeck() {
        FirebaseUser user = FirebaseAuth.getInstance().getCurrentUser();
        if (user == null || deck == null) {
            dismiss();
            return;
        }

        PixelSoundEngine.getInstance(getContext()).playDelete();
        binding.btnConfirmDelete.setEnabled(false);

        FirestoreRepository repository = new FirestoreRepository();
        repository.deleteDeck(user.getUid(), deck.getId(), new FirestoreRepository.ActionCallback() {
            @Override
            public void onSuccess() {
                PixelToast.show(getContext(), "Deck deleted!");
                dismiss();
            }

            @Override
            public void onFailure(String message) {
                if (getContext() != null) {
                    PixelToast.show(getContext(), "Failed to delete: " + message);
                }
                dismiss();
            }
        });
    }

    @NonNull
    @Override
    public Dialog onCreateDialog(@Nullable Bundle savedInstanceState) {
        Dialog dialog = super.onCreateDialog(savedInstanceState);
        if (dialog.getWindow() != null) {
            dialog.getWindow().setBackgroundDrawableResource(android.R.color.transparent);
        }
        return dialog;
    }
}

package com.example.hanlian.ui;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.hanlian.R;

// A sentence or a text to write. After the check it stands next to good answers.
public class TextFragment extends QuestionFragment implements TextWatcher {
    // Hanzi and the marks between them, like the squares of the answer paper
    private static final String NOT_COUNTED = "[^\\u4e00-\\u9fff，。、：；？！“”]";

    private TextView tvLength;
    private LinearLayout panelModels;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_text, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        tvLength = view.findViewById(R.id.tv_length);
        panelModels = view.findViewById(R.id.panel_models);
        showTask(view);
        EditText etText = view.findViewById(R.id.et_text);
        if (book.checked) {
            etText.setVisibility(View.GONE);
            tvLength.setVisibility(View.GONE);
            view.findViewById(R.id.scroll_compare).setVisibility(View.VISIBLE);
            showComparison(view);
        } else {
            etText.setText(answer);
            etText.setSelection(etText.length());
            etText.addTextChangedListener(this);
            showLength();
        }
    }

    private void showTask(View view) {
        if (question.word != null) {
            view.findViewById(R.id.panel_word).setVisibility(View.VISIBLE);
            TextView tvWord = view.findViewById(R.id.tv_word);
            tvWord.setText(question.word);
            showPicture((ImageView) view.findViewById(R.id.iv_picture), question.picture);
        }
        if (question.topic != null) {
            TextView tvTopic = view.findViewById(R.id.tv_topic);
            tvTopic.setVisibility(View.VISIBLE);
            tvTopic.setText(question.topic);
        }
        if (question.story != null) {
            LinearLayout panelStory = view.findViewById(R.id.panel_story);
            panelStory.setVisibility(View.VISIBLE);
            for (String name : question.story) {
                ImageView picture = new ImageView(getContext());
                showPicture(picture, name);
                panelStory.addView(picture, new LinearLayout.LayoutParams(0,
                        ViewGroup.LayoutParams.MATCH_PARENT, 1));
            }
        }
    }

    private int count(String text) {
        return text == null ? 0 : text.replaceAll(NOT_COUNTED, "").length();
    }

    private void showLength() {
        if (question.least == 0) {
            tvLength.setVisibility(View.GONE);
            return;
        }
        int length = count(answer);
        tvLength.setText(length < question.least
                ? getString(R.string.at_least, length, question.least)
                : getString(R.string.long_enough, length));
    }

    private void showComparison(View view) {
        TextView tvTitle = view.findViewById(R.id.tv_your_title);
        TextView tvText = view.findViewById(R.id.tv_your_text);
        tvTitle.setText(question.least == 0 ? getString(R.string.you_wrote)
                : getString(R.string.you_wrote_count, count(answer), question.least));
        boolean empty = answer == null || answer.trim().isEmpty();
        tvText.setText(empty ? getString(R.string.nothing_yet) : answer);
        for (int i = 0; i < question.models.length; i++) {
            final int number = i;
            TextView tab = (TextView) LayoutInflater.from(panelModels.getContext())
                    .inflate(R.layout.item_model, panelModels, false);
            tab.setText(String.valueOf(i + 1));
            tab.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    showModel(number);
                }
            });
            panelModels.addView(tab);
        }
        showModel(0);
    }

    private void showModel(int number) {
        TextView tvModel = requireView().findViewById(R.id.tv_model);
        TextView tvModelLength = requireView().findViewById(R.id.tv_model_length);
        for (int i = 0; i < panelModels.getChildCount(); i++) {
            panelModels.getChildAt(i).setActivated(i == number);
        }
        tvModel.setText(question.models[number]);
        tvModelLength.setText(getString(R.string.characters, count(question.models[number])));
        tvModelLength.setVisibility(question.least == 0 ? View.GONE : View.VISIBLE);
    }

    @Override
    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
    }

    @Override
    public void onTextChanged(CharSequence s, int start, int before, int count) {
    }

    @Override
    public void afterTextChanged(Editable s) {
        setAnswer(s.toString());
        showLength();
    }

    // Typing is saved when the user leaves the question or the app
    @Override
    public void onPause() {
        if (!book.checked) {
            activity.saveAnswer(position);
        }
        super.onPause();
    }
}

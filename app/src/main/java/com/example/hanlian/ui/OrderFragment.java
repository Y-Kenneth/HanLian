package com.example.hanlian.ui;

import android.os.Bundle;
import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.hanlian.R;

import java.util.ArrayList;
import java.util.List;

// Paragraphs to put in order. A tap gives the next number or takes it away.
public class OrderFragment extends QuestionFragment {
    private final List<String> chosen = new ArrayList<>();
    private LinearLayout panelParagraphs;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_order, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        panelParagraphs = view.findViewById(R.id.panel_paragraphs);
        chosen.clear();
        if (answer != null && !answer.isEmpty()) {
            for (String number : answer.split(",")) {
                chosen.add(number);
            }
        }
        showParagraphs();
    }

    private void showParagraphs() {
        panelParagraphs.removeAllViews();
        for (int i = 0; i < question.paragraphs.length; i++) {
            addParagraph(i);
        }
    }

    private void addParagraph(final int number) {
        final String key = String.valueOf(number);
        int place = chosen.indexOf(key);
        int rightPlace = 0;
        while (question.order[rightPlace] != number) {
            rightPlace++;
        }
        View view = LayoutInflater.from(new ContextThemeWrapper(getContext(),
                        themeOf(place, rightPlace)))
                .inflate(R.layout.item_paragraph, panelParagraphs, false);
        TextView tvBox = view.findViewById(R.id.item_box);
        TextView tvText = view.findViewById(R.id.item_text);
        TextView tvRight = view.findViewById(R.id.item_right);
        tvBox.setText(place < 0 ? "" : String.valueOf(place + 1));
        tvText.setText(question.paragraphs[number]);
        if (book.checked) {
            tvRight.setVisibility(place == rightPlace ? View.GONE : View.VISIBLE);
            tvRight.setText(getString(R.string.right_place, rightPlace + 1));
        } else {
            view.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    choose(key);
                }
            });
        }
        panelParagraphs.addView(view);
    }

    private int themeOf(int place, int rightPlace) {
        if (!book.checked) {
            return place < 0 ? R.style.ThemeOverlay_HanLian_Answer
                    : R.style.ThemeOverlay_HanLian_Answer_Chosen;
        }
        return place == rightPlace ? R.style.ThemeOverlay_HanLian_Answer_Right
                : R.style.ThemeOverlay_HanLian_Answer_Wrong;
    }

    private void choose(String key) {
        if (!chosen.remove(key)) {
            chosen.add(key);
        }
        setAnswer(String.join(",", chosen));
        activity.saveAnswer(position);
        showParagraphs();
    }
}

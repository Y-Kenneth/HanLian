package com.example.hanlian.ui;

import android.graphics.Color;
import android.os.Bundle;
import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.hanlian.R;
import com.example.hanlian.view.PartView;
import com.example.hanlian.view.PinyinText;

// A question with three or four answers
public class ChoiceFragment extends QuestionFragment {
    private static final String LETTERS = "ABCD";

    private LinearLayout panelChoices;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_choice, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        panelChoices = view.findViewById(R.id.panel_choices);
        showQuestion(view);
        showChoices();
    }

    protected void showQuestion(View view) {
        TextView tvText = view.findViewById(R.id.tv_text);
        TextView tvQuestion = view.findViewById(R.id.tv_question);
        int length = question.text == null ? 0
                : question.text.replaceAll("\\[.*?]", "").length();
        float size = length < 24 ? 29 : length < 60 ? 23 : 19;
        tvText.setTextSize(size);
        tvQuestion.setTextSize(Math.min(23, size));
        tvText.setVisibility(question.text == null ? View.GONE : View.VISIBLE);
        if (question.text != null) {
            tvText.setText(fillBlank());
        }
        if (question.question != null) {
            tvQuestion.setVisibility(View.VISIBLE);
            tvQuestion.setText(PinyinText.of(question.question));
        }
        if (question.missing != null) {
            PartView partView = view.findViewById(R.id.part_view);
            partView.setVisibility(View.VISIBLE);
            partView.showCharacter(question.character, question.missing, book.checked);
        }
    }

    // The blank shows the chosen answer, later the right one
    private CharSequence fillBlank() {
        int line = ContextCompat.getColor(requireContext(), R.color.primary);
        int fill = ContextCompat.getColor(requireContext(),
                book.checked ? R.color.primary : R.color.tint);
        if (question.missing != null) {
            String character = book.checked ? question.character : "";
            return PinyinText.of(question.text, character + "[" + question.pinyin + "]",
                    Color.TRANSPARENT, line);
        }
        String text = "";
        if (book.checked) {
            text = question.options == null ? "" : question.options[question.answer];
        } else if (answer != null && question.options != null) {
            text = question.options[Integer.parseInt(answer)];
        }
        return PinyinText.of(question.text, text.replaceAll("。$", ""), fill, line);
    }

    private void showChoices() {
        panelChoices.removeAllViews();
        boolean tiles = question.pictures != null || question.missing != null;
        panelChoices.setOrientation(tiles ? LinearLayout.HORIZONTAL : LinearLayout.VERTICAL);
        for (int i = 0; i < question.countChoices(); i++) {
            addChoice(i, tiles);
        }
    }

    private void addChoice(final int number, boolean tile) {
        boolean chosen = String.valueOf(number).equals(answer);
        boolean right = number == question.answer;
        View view = LayoutInflater.from(new ContextThemeWrapper(getContext(),
                        themeOf(chosen, right)))
                .inflate(tile ? R.layout.item_picture : R.layout.item_option, panelChoices, false);
        TextView tvBox = view.findViewById(R.id.item_box);
        TextView tvText = view.findViewById(R.id.item_text);
        String letter = LETTERS.substring(number, number + 1);
        if (question.pictures != null) {
            showPicture((ImageView) view.findViewById(R.id.item_picture),
                    question.pictures[number]);
            view.setContentDescription(getString(R.string.picture_answer, letter));
        } else {
            tvText.setVisibility(View.VISIBLE);
            tvText.setText(PinyinText.of(question.options[number]));
        }
        view.setSelected(chosen);
        if (book.checked && (chosen || right)) {
            ImageView ivSign = view.findViewById(R.id.item_sign);
            ivSign.setVisibility(View.VISIBLE);
            ivSign.setImageResource(right ? R.drawable.ic_check : R.drawable.ic_close);
        } else {
            tvBox.setText(letter);
        }
        if (!book.checked) {
            view.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    choose(number);
                }
            });
        }
        panelChoices.addView(view);
    }

    private int themeOf(boolean chosen, boolean right) {
        if (!book.checked) {
            return chosen ? R.style.ThemeOverlay_HanLian_Answer_Chosen
                    : R.style.ThemeOverlay_HanLian_Answer;
        }
        if (right) {
            return chosen ? R.style.ThemeOverlay_HanLian_Answer_Right_Chosen
                    : R.style.ThemeOverlay_HanLian_Answer_Right;
        }
        return chosen ? R.style.ThemeOverlay_HanLian_Answer_Wrong
                : R.style.ThemeOverlay_HanLian_Answer;
    }

    private void choose(int number) {
        setAnswer(String.valueOf(number));
        activity.saveAnswer(position);
        showQuestion(requireView());
        showChoices();
    }
}

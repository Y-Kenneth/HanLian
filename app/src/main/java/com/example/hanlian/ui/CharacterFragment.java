package com.example.hanlian.ui;

import android.graphics.Color;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.hanlian.R;
import com.example.hanlian.model.Book;
import com.example.hanlian.view.HandView;
import com.example.hanlian.view.PinyinText;
import com.example.hanlian.view.StrokeView;
import com.google.gson.Gson;

// A character to write with the finger. The strokes are checked with the whole workbook.
public class CharacterFragment extends QuestionFragment
        implements HandView.OnWriteListener, View.OnClickListener {
    private HandView handView;
    private View btnUndo;
    private View btnClear;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_character, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        TextView tvText = view.findViewById(R.id.tv_text);
        handView = view.findViewById(R.id.hand_view);
        btnUndo = view.findViewById(R.id.btn_undo);
        btnClear = view.findViewById(R.id.btn_clear);
        String character = book.checked ? question.character : "";
        tvText.setText(PinyinText.of(question.text, character + "[" + question.pinyin + "]",
                Color.TRANSPARENT, ContextCompat.getColor(requireContext(), R.color.primary)));
        float[][][] lines = {};
        if (answer != null && !answer.isEmpty()) {
            lines = new Gson().fromJson(answer, float[][][].class);
        }
        if (book.checked) {
            showComparison(view, lines);
            return;
        }
        handView.setLines(lines);
        handView.setOnWriteListener(this);
        btnUndo.setOnClickListener(this);
        btnClear.setOnClickListener(this);
        showTools();
    }

    private void showComparison(View view, float[][][] lines) {
        handView.setVisibility(View.GONE);
        view.findViewById(R.id.panel_tools).setVisibility(View.GONE);
        view.findViewById(R.id.panel_compare).setVisibility(View.VISIBLE);
        TextView tvWritten = view.findViewById(R.id.tv_written);
        HandView writtenView = view.findViewById(R.id.written_view);
        StrokeView rightView = view.findViewById(R.id.right_view);
        boolean right = book.states[position] == Book.RIGHT;
        tvWritten.setText(right ? R.string.you_wrote_right : R.string.you_wrote);
        writtenView.setLines(lines);
        rightView.setInk(ContextCompat.getColor(requireContext(), R.color.on_primary));
        rightView.showHanzi(question.character);
    }

    private void showTools() {
        boolean written = handView.getLines().length > 0;
        btnUndo.setEnabled(written);
        btnClear.setEnabled(written);
    }

    @Override
    public void onWrite() {
        float[][][] lines = handView.getLines();
        setAnswer(lines.length == 0 ? "" : new Gson().toJson(lines));
        activity.saveAnswer(position);
        showTools();
    }

    @Override
    public void onClick(View v) {
        if (v == btnUndo) {
            handView.undo();
        } else {
            handView.clear();
        }
    }
}

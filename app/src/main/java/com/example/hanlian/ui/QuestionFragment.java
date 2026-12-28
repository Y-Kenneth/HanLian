package com.example.hanlian.ui;

import android.os.Bundle;
import android.view.View;
import android.widget.ImageView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;

import com.example.hanlian.model.Book;
import com.example.hanlian.model.Paper;
import com.example.hanlian.model.Question;

// One question of the open workbook
public abstract class QuestionFragment extends Fragment {
    public static final String POSITION = "position";

    protected PaperActivity activity;
    protected Book book;
    protected Question question;
    protected String answer;
    protected int position;

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        activity = (PaperActivity) requireActivity();
        position = requireArguments().getInt(POSITION);
        Paper paper = activity.getPaper();
        book = paper.book;
        question = paper.questions[position];
        answer = paper.answers[position];
    }

    protected void setAnswer(String text) {
        answer = text;
        activity.setAnswer(position, text);
    }

    // The colours of a picture come from the theme of its view
    protected void showPicture(ImageView view, String name) {
        view.setImageResource(getResources().getIdentifier("pic_" + name, "drawable",
                requireContext().getPackageName()));
    }
}

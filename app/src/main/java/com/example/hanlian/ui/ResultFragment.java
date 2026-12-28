package com.example.hanlian.ui;

import android.animation.ValueAnimator;
import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.hanlian.R;
import com.example.hanlian.logic.Score;
import com.example.hanlian.model.Paper;

// The score of a checked workbook and the result of every question
public class ResultFragment extends Fragment implements SheetAdapter.OnItemClickListener {
    private static final int COLUMNS = 6;
    private static final int COUNT_TIME = 900;

    private ValueAnimator animator;

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_result, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        PaperActivity activity = (PaperActivity) requireActivity();
        Paper paper = activity.getPaper();
        Score score = new Score(paper.book);
        int grade = score.getGrade();
        setText(view, R.id.tv_book, getString(R.string.book_title,
                paper.book.level, paper.book.number));
        setText(view, R.id.tv_score, String.valueOf(score.total));
        setText(view, R.id.tv_max, getString(R.string.of_max, score.max));
        setText(view, R.id.tv_grade, getResources().getStringArray(R.array.grade_pinyin)[grade]);
        setText(view, R.id.tv_meaning,
                getResources().getStringArray(R.array.grade_meaning)[grade]);
        setText(view, R.id.tv_right, String.valueOf(score.right));
        setText(view, R.id.tv_wrong, String.valueOf(score.wrong));
        setText(view, R.id.tv_empty, String.valueOf(score.empty));
        PracticeFragment.showSeal(view, score);

        SheetAdapter adapter = new SheetAdapter(paper, this);
        GridLayoutManager layoutManager = new GridLayoutManager(getContext(), COLUMNS);
        layoutManager.setSpanSizeLookup(adapter.getSpanSizes(COLUMNS));
        RecyclerView recyclerView = view.findViewById(R.id.recycler_result);
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setAdapter(adapter);
        if (activity.takeFirstResult()) {
            countUp(view, score.total);
        }
    }

    private void setText(View view, int id, String text) {
        TextView textView = view.findViewById(id);
        textView.setText(text);
    }

    // The score counts up, then the seal is pressed on the paper
    private void countUp(View view, int total) {
        final TextView tvScore = view.findViewById(R.id.tv_score);
        animator = ValueAnimator.ofInt(0, total);
        animator.setDuration(COUNT_TIME);
        animator.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() {
            @Override
            public void onAnimationUpdate(@NonNull ValueAnimator animation) {
                tvScore.setText(String.valueOf(animation.getAnimatedValue()));
            }
        });
        animator.start();
        View seal = view.findViewById(R.id.panel_seal);
        seal.setAlpha(0);
        seal.setScaleX(1.8f);
        seal.setScaleY(1.8f);
        seal.animate().alpha(1).scaleX(1).scaleY(1).setStartDelay(COUNT_TIME).setDuration(220);
    }

    @Override
    public void onItemClick(int position) {
        ((PaperActivity) requireActivity()).showPage(position);
    }

    @Override
    public void onDestroyView() {
        if (animator != null) {
            animator.cancel();
        }
        super.onDestroyView();
    }
}

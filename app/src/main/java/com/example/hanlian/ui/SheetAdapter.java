package com.example.hanlian.ui;

import android.view.ContextThemeWrapper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.hanlian.R;
import com.example.hanlian.logic.Score;
import com.example.hanlian.model.Book;
import com.example.hanlian.model.Paper;
import com.example.hanlian.model.Question;

import java.util.ArrayList;
import java.util.List;

// All questions of a workbook. Before the check it shows the answers, after it the results.
public class SheetAdapter extends RecyclerView.Adapter<SheetAdapter.Holder> {
    public interface OnItemClickListener {
        void onItemClick(int position);
    }

    private static final String LETTERS = "ABCD";
    private static final int CELL = 10;
    private static final int TITLE = 11;

    private final Paper paper;
    private final Score score;
    private final OnItemClickListener listener;
    // The number of a question, or a section as -1, -2, -3
    private final List<Integer> items = new ArrayList<>();

    public SheetAdapter(Paper paper, OnItemClickListener listener) {
        this.paper = paper;
        this.score = new Score(paper.book);
        this.listener = listener;
        for (int i = 0; i < 3; i++) {
            if (paper.book.startOf(i) < paper.book.startOf(i + 1)) {
                items.add(-1 - i);
            }
            for (int j = paper.book.startOf(i); j < paper.book.startOf(i + 1); j++) {
                items.add(j);
            }
        }
    }

    public GridLayoutManager.SpanSizeLookup getSpanSizes(final int columns) {
        return new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                return items.get(position) < 0 ? columns : 1;
            }
        };
    }

    // A result has its own colours, so its state is the type of the view
    @Override
    public int getItemViewType(int position) {
        int item = items.get(position);
        if (item < 0) {
            return TITLE;
        }
        return paper.book.checked ? paper.book.states[item] : CELL;
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layout = R.layout.item_number;
        int theme = R.style.ThemeOverlay_HanLian_Answer;
        if (viewType == TITLE) {
            layout = R.layout.item_sheet_title;
        } else if (viewType == CELL) {
            layout = R.layout.item_sheet_cell;
        } else if (viewType == Book.RIGHT) {
            theme = R.style.ThemeOverlay_HanLian_Answer_Right;
        } else if (viewType == Book.WRONG) {
            theme = R.style.ThemeOverlay_HanLian_Answer_Wrong;
        }
        return new Holder(LayoutInflater.from(new ContextThemeWrapper(parent.getContext(), theme))
                .inflate(layout, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        int item = items.get(position);
        View view = holder.itemView;
        if (item < 0) {
            showTitle(view, -1 - item);
            return;
        }
        TextView tvNumber = view.findViewById(R.id.item_number);
        tvNumber.setText(String.valueOf(item + 1));
        view.setContentDescription(view.getResources()
                .getString(R.string.question_number, item + 1));
        if (!paper.book.checked) {
            showAnswer((LinearLayout) view.findViewById(R.id.panel_boxes), item);
        }
    }

    private void showTitle(View view, int section) {
        TextView tvSection = view.findViewById(R.id.item_section);
        TextView tvScore = view.findViewById(R.id.item_score);
        tvSection.setText(view.getResources().getStringArray(R.array.sections)[section]);
        if (!paper.book.checked) {
            tvScore.setText("");
        } else if (score.sections[section] == Score.NOT_SCORED) {
            tvScore.setText(R.string.not_scored);
        } else {
            tvScore.setText(view.getResources()
                    .getString(R.string.section_score, score.sections[section]));
        }
    }

    // Boxes like on the answer paper of the test, the chosen one is black
    private void showAnswer(LinearLayout panel, int item) {
        Question question = paper.questions[item];
        String answer = paper.answers[item];
        panel.removeViews(1, panel.getChildCount() - 1);
        for (int i = 0; i < question.countChoices(); i++) {
            addBox(panel, LETTERS.substring(i, i + 1), String.valueOf(i).equals(answer));
        }
        if (question.countChoices() > 0) {
            return;
        }
        if (!paper.isFilled(item)) {
            addBox(panel, panel.getResources().getString(R.string.empty), false);
        } else if (question.order != null) {
            StringBuilder text = new StringBuilder();
            for (String number : answer.split(",")) {
                text.append(LETTERS.charAt(Integer.parseInt(number))).append(' ');
            }
            addBox(panel, text.toString().trim(), true);
        } else {
            addBox(panel, panel.getResources().getString(R.string.written), true);
        }
    }

    private void addBox(LinearLayout panel, String text, boolean chosen) {
        TextView box = (TextView) LayoutInflater.from(panel.getContext())
                .inflate(R.layout.item_sheet_box, panel, false);
        box.setText(text);
        box.setActivated(chosen);
        panel.addView(box);
    }

    @Override
    public int getItemCount() {
        return items.size();
    }

    class Holder extends RecyclerView.ViewHolder {
        Holder(@NonNull View itemView) {
            super(itemView);
            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int position = getBindingAdapterPosition();
                    if (position != RecyclerView.NO_POSITION && items.get(position) >= 0) {
                        listener.onItemClick(items.get(position));
                    }
                }
            });
        }
    }
}

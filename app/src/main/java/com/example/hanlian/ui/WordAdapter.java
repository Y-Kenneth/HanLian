package com.example.hanlian.ui;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.hanlian.R;
import com.example.hanlian.model.Word;
import com.example.hanlian.model.WordRow;
import com.google.android.material.color.MaterialColors;

import java.util.ArrayList;
import java.util.List;

public class WordAdapter extends RecyclerView.Adapter<WordAdapter.Holder> {
    public interface OnItemClickListener {
        void onLetterClick(char letter);

        void onWordClick(Word word);
    }

    public static final int COLUMNS = 2;
    // A large word needs another layout than a small one
    private static final int LARGE_WORD = 3;
    // More rows than a screen has, so a change of the size can use them again
    private static final int KEPT_ROWS = 20;

    private final List<WordRow> rows = new ArrayList<>();
    private final OnItemClickListener listener;
    private boolean large;

    public WordAdapter(OnItemClickListener listener) {
        this.listener = listener;
    }

    public void submit(List<WordRow> data, boolean large) {
        this.large = large;
        rows.clear();
        rows.addAll(data);
        notifyDataSetChanged();
    }

    public void setLarge(boolean large) {
        this.large = large;
        notifyDataSetChanged();
    }

    // Two large words stand next to each other, all other rows are wide
    public GridLayoutManager.SpanSizeLookup getSpanSizes() {
        GridLayoutManager.SpanSizeLookup sizes = new GridLayoutManager.SpanSizeLookup() {
            @Override
            public int getSpanSize(int position) {
                return getItemViewType(position) == LARGE_WORD ? 1 : COLUMNS;
            }
        };
        sizes.setSpanIndexCacheEnabled(true);
        return sizes;
    }

    // The letter that this row belongs to, null in a list without letters
    public WordRow findLetter(int position) {
        for (int i = position; i >= 0; i--) {
            if (rows.get(i).type == WordRow.LETTER) {
                return rows.get(i);
            }
        }
        return null;
    }

    public int positionOf(char letter) {
        for (int i = 0; i < rows.size(); i++) {
            if (rows.get(i).type == WordRow.LETTER && rows.get(i).letter == letter) {
                return i;
            }
        }
        return RecyclerView.NO_POSITION;
    }

    // The letter that stays at the top of the list uses the same row
    static void showLetter(View view, WordRow row) {
        TextView letter = view.findViewById(R.id.item_letter);
        TextView preview = view.findViewById(R.id.item_preview);
        TextView count = view.findViewById(R.id.item_count);
        letter.setText(String.valueOf(row.letter));
        preview.setText(row.open ? "" : row.preview);
        count.setText(view.getResources().getQuantityString(R.plurals.words, row.count, row.count));
        view.findViewById(R.id.item_arrow).setRotation(row.open ? 180 : 0);
        view.findViewById(R.id.item_line).setBackgroundColor(MaterialColors.getColor(view,
                row.open ? com.google.android.material.R.attr.colorOnSurface
                        : com.google.android.material.R.attr.colorOutlineVariant));
    }

    @Override
    public int getItemViewType(int position) {
        int type = rows.get(position).type;
        return type == WordRow.WORD && large ? LARGE_WORD : type;
    }

    @Override
    public void onAttachedToRecyclerView(@NonNull RecyclerView recyclerView) {
        for (int type = WordRow.LETTER; type <= LARGE_WORD; type++) {
            recyclerView.getRecycledViewPool().setMaxRecycledViews(type, KEPT_ROWS);
        }
    }

    @NonNull
    @Override
    public Holder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        int layout;
        if (viewType == WordRow.LETTER) {
            layout = R.layout.item_letter;
        } else if (viewType == WordRow.LEVEL) {
            layout = R.layout.item_level;
        } else if (viewType == LARGE_WORD) {
            layout = R.layout.item_word_large;
        } else {
            layout = R.layout.item_word_small;
        }
        return new Holder(LayoutInflater.from(parent.getContext()).inflate(layout, parent, false));
    }

    @Override
    public void onBindViewHolder(@NonNull Holder holder, int position) {
        WordRow row = rows.get(position);
        View view = holder.itemView;
        if (row.type == WordRow.LETTER) {
            showLetter(view, row);
        } else if (row.type == WordRow.LEVEL) {
            TextView level = view.findViewById(R.id.item_level);
            TextView count = view.findViewById(R.id.item_count);
            level.setText(view.getResources().getString(R.string.hsk_level, row.level));
            count.setText(view.getResources()
                    .getQuantityString(R.plurals.words, row.count, row.count));
        } else {
            holder.hanzi.setText(row.word.hanzi);
            holder.pinyin.setText(row.word.pinyin);
            holder.meaning.setText(row.word.meaning);
        }
    }

    @Override
    public int getItemCount() {
        return rows.size();
    }

    class Holder extends RecyclerView.ViewHolder {
        final TextView hanzi;
        final TextView pinyin;
        final TextView meaning;

        Holder(@NonNull View itemView) {
            super(itemView);
            hanzi = itemView.findViewById(R.id.item_hanzi);
            pinyin = itemView.findViewById(R.id.item_pinyin);
            meaning = itemView.findViewById(R.id.item_meaning);
            itemView.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    int position = getBindingAdapterPosition();
                    if (position == RecyclerView.NO_POSITION) {
                        return;
                    }
                    WordRow row = rows.get(position);
                    if (row.type == WordRow.LETTER) {
                        listener.onLetterClick(row.letter);
                    } else if (row.type == WordRow.WORD) {
                        listener.onWordClick(row.word);
                    }
                }
            });
        }
    }
}

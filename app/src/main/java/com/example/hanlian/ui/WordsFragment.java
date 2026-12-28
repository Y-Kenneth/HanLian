package com.example.hanlian.ui;

import android.app.Activity;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.hanlian.R;
import com.example.hanlian.data.LevelStore;
import com.example.hanlian.data.SQLiteWordDao;
import com.example.hanlian.data.WordDao;
import com.example.hanlian.logic.WordList;
import com.example.hanlian.model.Word;
import com.example.hanlian.model.WordRow;
import com.example.hanlian.view.LetterIndexView;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

// The dictionary. Every letter opens and closes, a search shows its results at once.
public class WordsFragment extends LevelFragment implements View.OnClickListener, TextWatcher,
        LetterIndexView.OnLetterListener, WordAdapter.OnItemClickListener {
    private RecyclerView recyclerView;
    private GridLayoutManager layoutManager;
    private WordAdapter adapter;
    private LetterIndexView letterIndex;
    private View stickyLetter;
    private EditText etSearch;
    private View btnClear;
    private View btnAbout;
    private View btnCloseAll;
    private TextView tvFilter;
    private TextView tvCount;
    private TextView tvLetter;
    private TextView tvNothing;

    private List<Word> words = new ArrayList<>();
    private int shownLevel = -1;
    private final Set<Character> open = new HashSet<>();
    // The row that stays in its place when the size changes, until the user scrolls
    private int keptRow = RecyclerView.NO_POSITION;
    private int keptTop;

    @Override
    protected String getPageName() {
        return LevelStore.WORDS;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_words, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        tvFilter = view.findViewById(R.id.tv_filter);
        tvCount = view.findViewById(R.id.tv_count);
        tvLetter = view.findViewById(R.id.tv_letter);
        tvNothing = view.findViewById(R.id.tv_nothing);
        etSearch = view.findViewById(R.id.et_search);
        btnClear = view.findViewById(R.id.btn_clear);
        btnAbout = view.findViewById(R.id.btn_about);
        btnCloseAll = view.findViewById(R.id.btn_close_all);
        letterIndex = view.findViewById(R.id.letter_index);
        stickyLetter = view.findViewById(R.id.sticky_letter);
        recyclerView = view.findViewById(R.id.recycler_words);

        adapter = new WordAdapter(this);
        layoutManager = new GridLayoutManager(getContext(), WordAdapter.COLUMNS);
        layoutManager.setSpanSizeLookup(adapter.getSpanSizes());
        recyclerView.setLayoutManager(layoutManager);
        recyclerView.setAdapter(adapter);
        recyclerView.setItemAnimator(null);
        recyclerView.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(@NonNull RecyclerView recyclerView, int dx, int dy) {
                if (dy != 0) {
                    keptRow = RecyclerView.NO_POSITION;
                    showStickyLetter();
                }
            }
        });
        recyclerView.addOnLayoutChangeListener(new View.OnLayoutChangeListener() {
            @Override
            public void onLayoutChange(View v, int left, int top, int right, int bottom,
                                       int oldLeft, int oldTop, int oldRight, int oldBottom) {
                showStickyLetter();
            }
        });

        letterIndex.setOnLetterListener(this);
        etSearch.addTextChangedListener(this);
        btnClear.setOnClickListener(this);
        btnAbout.setOnClickListener(this);
        btnCloseAll.setOnClickListener(this);
        stickyLetter.setOnClickListener(this);
        prepareSizes(view);
    }

    private void prepareSizes(View view) {
        RadioGroup sizes = view.findViewById(R.id.size_group);
        sizes.check(store.isLarge() ? R.id.btn_large : R.id.btn_small);
        sizes.setOnCheckedChangeListener(new RadioGroup.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(RadioGroup group, int checkedId) {
                store.setLarge(checkedId == R.id.btn_large);
                changeSize();
            }
        });
    }

    private void changeSize() {
        recyclerView.stopScroll();
        if (keptRow == RecyclerView.NO_POSITION) {
            findKeptRow();
        }
        adapter.setLarge(store.isLarge());
        if (keptRow != RecyclerView.NO_POSITION) {
            layoutManager.scrollToPositionWithOffset(keptRow, keptTop);
        }
    }

    // The first row that is not behind the letter at the top
    private void findKeptRow() {
        int edge = stickyLetter.getVisibility() == View.VISIBLE ? stickyLetter.getHeight() : 0;
        for (int i = 0; i < recyclerView.getChildCount(); i++) {
            View row = recyclerView.getChildAt(i);
            if (row.getTop() >= edge) {
                keptRow = recyclerView.getChildAdapterPosition(row);
                keptTop = row.getTop();
                return;
            }
        }
    }

    @Override
    protected void loadLevel() {
        final Activity activity = requireActivity();
        final int loading = level;
        new Thread(new Runnable() {
            @Override
            public void run() {
                final List<Word> result = new SQLiteWordDao(activity).getWords(loading);
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (getView() != null && loading == level) {
                            showWords(result);
                        }
                    }
                });
            }
        }).start();
    }

    // The list keeps its place when the user comes back from a word
    private void showWords(List<Word> result) {
        words = result;
        if (level != shownLevel) {
            shownLevel = level;
            open.clear();
            recyclerView.scrollToPosition(0);
        }
        showRows();
    }

    private void showRows() {
        String text = etSearch.getText().toString().trim();
        boolean grouped = text.isEmpty() && level != WordDao.SAVED;
        List<Word> found = text.isEmpty() ? words : WordList.search(words, text);
        List<WordRow> rows;
        if (grouped) {
            rows = WordList.groupByLetter(words, open, level == WordDao.ALL);
        } else {
            rows = WordList.groupByLevel(
                    found.subList(0, Math.min(WordList.MOST_RESULTS, found.size())));
        }
        keptRow = RecyclerView.NO_POSITION;
        adapter.submit(rows, store.isLarge());
        letterIndex.setVisibility(grouped ? View.VISIBLE : View.GONE);
        btnCloseAll.setVisibility(grouped && !open.isEmpty() ? View.VISIBLE : View.GONE);
        tvNothing.setVisibility(found.isEmpty() ? View.VISIBLE : View.GONE);
        if (text.isEmpty()) {
            tvNothing.setText(R.string.nothing_saved);
        } else {
            tvNothing.setText(level == WordDao.ALL ? R.string.nothing_found
                    : R.string.nothing_here);
        }
        tvCount.setText(getResources()
                .getQuantityString(R.plurals.words, found.size(), found.size()));
        if (level == WordDao.ALL) {
            tvFilter.setText(R.string.all_levels);
        } else if (level == WordDao.SAVED) {
            tvFilter.setText(R.string.saved);
        } else {
            tvFilter.setText(getString(R.string.hsk_level, level));
        }
    }

    // The letter of an open group stays visible, so the group can be closed from everywhere
    private void showStickyLetter() {
        int position = layoutManager.findFirstVisibleItemPosition();
        WordRow row = position == RecyclerView.NO_POSITION || position >= adapter.getItemCount()
                ? null : adapter.findLetter(position);
        if (row != null) {
            letterIndex.setLetter(row.letter);
        }
        boolean shown = row != null && row.open;
        stickyLetter.setVisibility(shown ? View.VISIBLE : View.GONE);
        if (shown) {
            WordAdapter.showLetter(stickyLetter, row);
        }
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.btn_clear) {
            etSearch.setText("");
        } else if (id == R.id.btn_close_all) {
            open.clear();
            showRows();
            recyclerView.scrollToPosition(0);
        } else if (id == R.id.btn_about) {
            new MaterialAlertDialogBuilder(requireContext())
                    .setTitle(R.string.about)
                    .setMessage(R.string.about_text)
                    .setPositiveButton(R.string.close, null)
                    .show();
        } else {
            WordRow row = adapter.findLetter(layoutManager.findFirstVisibleItemPosition());
            if (row != null) {
                onLetterClick(row.letter);
            }
        }
    }

    @Override
    public void onLetterClick(char letter) {
        boolean closing = open.remove(letter);
        if (!closing) {
            open.add(letter);
        }
        showRows();
        if (closing) {
            layoutManager.scrollToPosition(adapter.positionOf(letter));
        }
    }

    @Override
    public void onWordClick(Word word) {
        WordDetailActivity.open(requireContext(), word.id);
    }

    @Override
    public void onLetter(char letter) {
        tvLetter.setText(String.valueOf(letter));
        tvLetter.setVisibility(View.VISIBLE);
    }

    // The letter opens when the finger leaves the alphabet
    @Override
    public void onRelease() {
        tvLetter.setVisibility(View.GONE);
        char letter = tvLetter.getText().charAt(0);
        if (adapter.positionOf(letter) != RecyclerView.NO_POSITION) {
            open.add(letter);
            showRows();
            recyclerView.stopScroll();
            layoutManager.scrollToPositionWithOffset(adapter.positionOf(letter), 0);
        }
    }

    @Override
    public void beforeTextChanged(CharSequence s, int start, int count, int after) {
    }

    @Override
    public void onTextChanged(CharSequence s, int start, int before, int count) {
    }

    @Override
    public void afterTextChanged(Editable s) {
        btnClear.setVisibility(s.length() > 0 ? View.VISIBLE : View.GONE);
        btnAbout.setVisibility(s.length() > 0 ? View.GONE : View.VISIBLE);
        if (isResumed()) {
            showRows();
            recyclerView.scrollToPosition(0);
        }
    }
}

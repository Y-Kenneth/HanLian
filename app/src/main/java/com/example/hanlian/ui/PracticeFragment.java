package com.example.hanlian.ui;

import android.app.Activity;
import android.content.DialogInterface;
import android.graphics.Color;
import android.os.Bundle;
import android.view.ContextThemeWrapper;
import android.view.GestureDetector;
import android.view.LayoutInflater;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import com.example.hanlian.R;
import com.example.hanlian.data.BookFiles;
import com.example.hanlian.data.LevelStore;
import com.example.hanlian.data.SQLiteBookDao;
import com.example.hanlian.logic.Score;
import com.example.hanlian.model.Book;
import com.example.hanlian.net.BookLoader;
import com.example.hanlian.view.StrokeView;
import com.example.hanlian.view.TicksView;
import com.google.android.material.color.MaterialColors;
import com.google.android.material.dialog.MaterialAlertDialogBuilder;

import java.util.ArrayList;
import java.util.List;

// The workbooks of one HSK level. A swipe or a tab changes the workbook.
public class PracticeFragment extends LevelFragment implements View.OnClickListener {
    private static final String LEVEL_NUMBERS = "一二三四五六";
    private static final int[] COVERS = {R.style.ThemeOverlay_HanLian_Cover1,
            R.style.ThemeOverlay_HanLian_Cover2, R.style.ThemeOverlay_HanLian_Cover3,
            R.style.ThemeOverlay_HanLian_Cover4};

    private HorizontalScrollView scrollBooks;
    private LinearLayout panelBooks;
    private ViewGroup panelCover;
    private LinearLayout panelSections;
    private Button btnLeft;
    private View btnStart;
    private TextView tvStart;
    private ProgressBar barLoad;

    private List<Book> books = new ArrayList<>();
    private Book book;
    private boolean loading;

    @Override
    protected String getPageName() {
        return LevelStore.PRACTICE;
    }

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_practice, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        scrollBooks = view.findViewById(R.id.scroll_books);
        panelBooks = view.findViewById(R.id.panel_books);
        panelCover = view.findViewById(R.id.panel_cover);
        panelSections = view.findViewById(R.id.panel_sections);
        btnLeft = view.findViewById(R.id.btn_left);
        btnStart = view.findViewById(R.id.btn_start);
        tvStart = view.findViewById(R.id.tv_start);
        barLoad = view.findViewById(R.id.bar_load);
        btnLeft.setOnClickListener(this);
        btnStart.setOnClickListener(this);
        prepareSwipe();
    }

    private void prepareSwipe() {
        final GestureDetector detector = new GestureDetector(getContext(),
                new GestureDetector.SimpleOnGestureListener() {
                    @Override
                    public boolean onDown(@NonNull MotionEvent e) {
                        return true;
                    }

                    @Override
                    public boolean onFling(@Nullable MotionEvent e1, @NonNull MotionEvent e2,
                                           float velocityX, float velocityY) {
                        if (Math.abs(velocityX) > Math.abs(velocityY)) {
                            showNeighbour(velocityX < 0 ? 1 : -1);
                        }
                        return true;
                    }
                });
        panelCover.setOnTouchListener(new View.OnTouchListener() {
            @Override
            public boolean onTouch(View v, MotionEvent event) {
                return detector.onTouchEvent(event);
            }
        });
    }

    private void showNeighbour(int step) {
        int index = books.indexOf(book) + step;
        if (index >= 0 && index < books.size()) {
            chooseBook(books.get(index));
        }
    }

    @Override
    protected void loadLevel() {
        final Activity activity = requireActivity();
        final int wanted = level;
        new Thread(new Runnable() {
            @Override
            public void run() {
                final List<Book> result = new SQLiteBookDao(activity).getBooks(wanted);
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (getView() != null && wanted == level && !result.isEmpty()) {
                            showBooks(result);
                        }
                    }
                });
            }
        }).start();
    }

    private void showBooks(List<Book> result) {
        books = result;
        book = books.get(0);
        for (Book other : books) {
            if (other.number == store.getBook(level)) {
                book = other;
            }
        }
        showBook();
    }

    private void chooseBook(Book chosen) {
        if (!loading) {
            book = chosen;
            store.setBook(level, book.number);
            showBook();
        }
    }

    private void showBook() {
        showTabs();
        showCover();
        panelSections.removeAllViews();
        for (int i = 0; i < 3; i++) {
            if (book.startOf(i) < book.startOf(i + 1)) {
                addSection(i);
            }
        }
        showButtons();
    }

    private LayoutInflater inflaterOf(Book of) {
        int theme = COVERS[(of.number - 1) % COVERS.length];
        return LayoutInflater.from(new ContextThemeWrapper(getContext(), theme));
    }

    private void showTabs() {
        panelBooks.removeAllViews();
        float density = getResources().getDisplayMetrics().density;
        for (final Book other : books) {
            TextView tab = (TextView) inflaterOf(other)
                    .inflate(R.layout.item_book_tab, panelBooks, false);
            tab.setText(getString(R.string.workbook, other.number));
            tab.setSelected(other == book);
            if (other == book) {
                tab.getLayoutParams().height = Math.round(48 * density);
                scrollTo(tab);
            }
            tab.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    chooseBook(other);
                }
            });
            panelBooks.addView(tab);
        }
    }

    private void scrollTo(final View tab) {
        scrollBooks.post(new Runnable() {
            @Override
            public void run() {
                int space = scrollBooks.getWidth() - tab.getWidth();
                scrollBooks.smoothScrollTo(tab.getLeft() - space / 2, 0);
            }
        });
    }

    private void showCover() {
        panelCover.removeAllViews();
        View cover = inflaterOf(book).inflate(R.layout.view_cover, panelCover, false);
        panelCover.addView(cover);
        TextView tvLevel = cover.findViewById(R.id.cover_level);
        TextView tvBook = cover.findViewById(R.id.cover_book);
        TextView tvEnglish = cover.findViewById(R.id.cover_english);
        TextView tvText = cover.findViewById(R.id.cover_text);
        TextView tvNote = cover.findViewById(R.id.cover_note);
        tvLevel.setText(getString(R.string.hsk_level, book.level));
        tvBook.setText(getString(R.string.workbook, book.number));
        tvEnglish.setText(getString(R.string.workbook_english, book.number));
        if (book.checked) {
            Score score = new Score(book);
            tvText.setText(getString(R.string.your_score, score.total, score.max));
            tvNote.setText(getString(R.string.your_answers,
                    score.right, score.wrong, score.empty));
            showSeal(cover, score);
        } else {
            tvText.setText(getResources().getStringArray(R.array.level_about)[book.level - 1]);
            tvNote.setText(getString(R.string.like_the_test, book.countQuestions(),
                    getResources().getIntArray(R.array.level_minutes)[book.level - 1]));
            StrokeView number = cover.findViewById(R.id.cover_number);
            number.setInk(MaterialColors.getColor(number,
                    com.google.android.material.R.attr.colorSecondary));
            number.setGhost(Color.TRANSPARENT);
            number.writeHanzi(LEVEL_NUMBERS.substring(book.level - 1, book.level));
        }
    }

    // The seal with the grade, also used by the result page
    static void showSeal(View view, Score score) {
        String grade = view.getResources().getStringArray(R.array.grades)[score.getGrade()];
        View panel = view.findViewById(R.id.panel_seal);
        StrokeView first = view.findViewById(R.id.seal_first);
        StrokeView second = view.findViewById(R.id.seal_second);
        int ink = MaterialColors.getColor(panel,
                com.google.android.material.R.attr.colorOnPrimary);
        first.setInk(ink);
        second.setInk(ink);
        first.showHanzi(grade.substring(0, 1));
        second.showHanzi(grade.substring(1));
        panel.setVisibility(View.VISIBLE);
    }

    private void addSection(final int section) {
        View row = getLayoutInflater().inflate(R.layout.item_section, panelSections, false);
        TextView tvSection = row.findViewById(R.id.item_section);
        TextView tvCount = row.findViewById(R.id.item_count);
        TicksView ticks = row.findViewById(R.id.item_ticks);
        tvSection.setText(getResources().getStringArray(R.array.sections)[section]);
        ticks.setStates(book.states, book.startOf(section), book.startOf(section + 1));
        tvCount.setText(countSection(section));
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                int end = book.startOf(section + 1);
                int empty = book.checked ? end : findEmpty(book.startOf(section), end);
                openBook(empty == end ? book.startOf(section) : empty);
            }
        });
        panelSections.addView(row);
    }

    private String countSection(int section) {
        int start = book.startOf(section);
        int end = book.startOf(section + 1);
        int filled = 0;
        int right = 0;
        int compared = 0;
        for (int i = start; i < end; i++) {
            if (book.states[i] != Book.EMPTY) {
                filled++;
            }
            if (book.states[i] == Book.RIGHT) {
                right++;
            }
            if (book.states[i] == Book.COMPARE) {
                compared++;
            }
        }
        if (!book.checked) {
            return getString(R.string.count_of, filled, end - start);
        }
        if (compared == end - start) {
            return getString(R.string.compare);
        }
        return getString(R.string.count_right, right, end - start - compared);
    }

    // The first question without an answer, or the end
    private int findEmpty(int start, int end) {
        for (int i = start; i < end; i++) {
            if (book.states[i] == Book.EMPTY) {
                return i;
            }
        }
        return end;
    }

    private boolean isStarted() {
        for (int state : book.states) {
            if (state != Book.EMPTY) {
                return true;
            }
        }
        return false;
    }

    private void showButtons() {
        btnLeft.setVisibility(book.checked || isStarted() ? View.VISIBLE : View.GONE);
        btnLeft.setText(book.checked ? R.string.do_it_again : R.string.answer_sheet);
        barLoad.setProgress(0);
        if (book.checked) {
            tvStart.setText(R.string.see_result);
        } else {
            tvStart.setText(isStarted() ? R.string.continue_paper : R.string.start);
        }
    }

    @Override
    public void onClick(View v) {
        if (book == null || loading) {
            return;
        }
        if (v == btnStart) {
            int empty = findEmpty(0, book.countQuestions());
            if (book.checked) {
                openBook(PaperActivity.RESULT);
            } else {
                openBook(empty == book.countQuestions() ? PaperActivity.SHEET : empty);
            }
        } else if (book.checked) {
            askAgain();
        } else {
            openBook(PaperActivity.SHEET);
        }
    }

    private void askAgain() {
        final Book old = book;
        new MaterialAlertDialogBuilder(requireContext())
                .setTitle(R.string.again_question)
                .setMessage(R.string.again_text)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.do_it_again, new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface dialog, int which) {
                        startAgain(old);
                    }
                })
                .show();
    }

    private void startAgain(final Book old) {
        final Activity activity = requireActivity();
        new Thread(new Runnable() {
            @Override
            public void run() {
                new SQLiteBookDao(activity).clear(old);
                activity.runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (getView() != null) {
                            loadLevel();
                        }
                    }
                });
            }
        }).start();
    }

    // The first time a workbook has to be put on the phone
    private void openBook(final int page) {
        final Book opened = book;
        if (loading) {
            return;
        }
        if (new BookFiles(requireContext()).isReady(opened)) {
            PaperActivity.open(requireContext(), opened, page);
            return;
        }
        loading = true;
        tvStart.setText(R.string.getting_paper);
        new BookLoader(requireContext().getApplicationContext()).load(opened,
                new BookLoader.OnLoadListener() {
                    @Override
                    public void onProgress(int percent) {
                        if (getView() != null) {
                            barLoad.setProgress(percent);
                        }
                    }

                    @Override
                    public void onFinish(boolean success) {
                        loading = false;
                        if (getView() == null) {
                            return;
                        }
                        showButtons();
                        if (!success) {
                            Toast.makeText(getContext(), R.string.book_failed,
                                    Toast.LENGTH_LONG).show();
                        } else if (isResumed() && opened == book) {
                            PaperActivity.open(requireContext(), opened, page);
                        }
                    }
                });
    }
}

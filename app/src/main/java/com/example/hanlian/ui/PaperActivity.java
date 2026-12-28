package com.example.hanlian.ui;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.OnBackPressedCallback;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.fragment.app.Fragment;

import com.example.hanlian.R;
import com.example.hanlian.data.BookDao;
import com.example.hanlian.data.BookFiles;
import com.example.hanlian.data.SQLiteBookDao;
import com.example.hanlian.data.StrokeFiles;
import com.example.hanlian.logic.AnswerChecker;
import com.example.hanlian.model.Book;
import com.example.hanlian.model.Paper;
import com.example.hanlian.model.Question;
import com.example.hanlian.view.TicksView;
import com.google.android.material.button.MaterialButton;

import java.io.IOException;

// An open workbook: the questions, the answer sheet and the result
public class PaperActivity extends AppCompatActivity implements View.OnClickListener {
    // A page is the number of a question or one of these
    public static final int SHEET = -1;
    public static final int RESULT = -2;

    private static final String EXTRA_LEVEL = "level";
    private static final String EXTRA_NUMBER = "number";
    private static final String EXTRA_PAGE = "page";

    private BookDao dao;
    private Paper paper;
    private int page;
    // The question to go back to from the answer sheet
    private int position;
    private boolean firstResult;

    private View panelTop;
    private View panelTitle;
    private TicksView ticksView;
    private TextView tvNumber;
    private TextView tvTitle;
    private TextView tvGuide;
    private MaterialButton btnLeft;
    private MaterialButton btnRight;

    public static void open(Context context, Book book, int page) {
        Intent intent = new Intent(context, PaperActivity.class);
        intent.putExtra(EXTRA_LEVEL, book.level);
        intent.putExtra(EXTRA_NUMBER, book.number);
        intent.putExtra(EXTRA_PAGE, page);
        context.startActivity(intent);
    }

    // The questions are read again after a restart, so the old fragments are not used
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(null);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_paper);
        SystemBars.fit(findViewById(R.id.main));

        page = getIntent().getIntExtra(EXTRA_PAGE, 0);
        if (savedInstanceState != null) {
            page = savedInstanceState.getInt(EXTRA_PAGE);
        }
        dao = new SQLiteBookDao(this);
        panelTop = findViewById(R.id.panel_top);
        panelTitle = findViewById(R.id.panel_title);
        ticksView = findViewById(R.id.ticks_view);
        tvNumber = findViewById(R.id.tv_number);
        tvTitle = findViewById(R.id.tv_title);
        tvGuide = findViewById(R.id.tv_guide);
        btnLeft = findViewById(R.id.btn_left);
        btnRight = findViewById(R.id.btn_right);
        ticksView.setOnClickListener(this);
        btnLeft.setOnClickListener(this);
        btnRight.setOnClickListener(this);
        findViewById(R.id.btn_close).setOnClickListener(this);
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                goBack();
            }
        });
        loadPaper(getIntent().getIntExtra(EXTRA_LEVEL, 1),
                getIntent().getIntExtra(EXTRA_NUMBER, 1));
    }

    private void loadPaper(final int level, final int number) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                final Paper result = new Paper();
                for (Book book : dao.getBooks(level)) {
                    if (book.number == number) {
                        result.book = book;
                    }
                }
                try {
                    BookFiles files = new BookFiles(PaperActivity.this);
                    files.prepare(result.book);
                    result.questions = files.readQuestions(result.book);
                    result.answers = dao.getAnswers(result.book);
                } catch (IOException e) {
                    result.questions = null;
                }
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (isDestroyed()) {
                            return;
                        }
                        if (result.questions == null) {
                            Toast.makeText(PaperActivity.this, R.string.book_failed,
                                    Toast.LENGTH_LONG).show();
                            finish();
                            return;
                        }
                        paper = result;
                        showPage(page);
                    }
                });
            }
        }).start();
    }

    // The score counts up only right after the check
    public boolean takeFirstResult() {
        boolean first = firstResult;
        firstResult = false;
        return first;
    }

    public Paper getPaper() {
        return paper;
    }

    public void showPage(int newPage) {
        page = newPage;
        WindowCompat.getInsetsController(getWindow(), ticksView)
                .hide(WindowInsetsCompat.Type.ime());
        panelTop.setVisibility(page == RESULT ? View.GONE : View.VISIBLE);
        panelTitle.setVisibility(page == RESULT ? View.GONE : View.VISIBLE);
        Fragment fragment;
        if (page == RESULT) {
            fragment = new ResultFragment();
        } else if (page == SHEET) {
            fragment = new SheetFragment();
            tvTitle.setText(R.string.answer_sheet);
            int empty = paper.countEmpty();
            tvGuide.setText(empty == 0 ? getString(R.string.all_filled)
                    : getResources().getQuantityString(R.plurals.still_empty, empty, empty));
        } else {
            position = page;
            Question question = paper.questions[page];
            fragment = createFragment(question);
            Bundle arguments = new Bundle();
            arguments.putInt(QuestionFragment.POSITION, page);
            fragment.setArguments(arguments);
            showTitle(question);
        }
        getSupportFragmentManager().beginTransaction()
                .replace(R.id.paper_page, fragment).commitNowAllowingStateLoss();
        showTop();
        showButtons();
    }

    private Fragment createFragment(Question question) {
        if (question.isListening()) {
            return new ListenFragment();
        }
        if (question.order != null) {
            return new OrderFragment();
        }
        if (question.isFree()) {
            return new TextFragment();
        }
        return question.countChoices() > 0 ? new ChoiceFragment() : new CharacterFragment();
    }

    private void showTitle(Question question) {
        int section = 0;
        while (page >= paper.book.startOf(section + 1)) {
            section++;
        }
        tvTitle.setText(getString(R.string.part_title,
                getResources().getStringArray(R.array.sections)[section], question.part));
        tvGuide.setText(question.guide);
        // The words of the speakers need this place
        boolean hidden = paper.book.checked && question.isListening();
        tvGuide.setVisibility(hidden ? View.GONE : View.VISIBLE);
    }

    private void showTop() {
        ticksView.setStates(paper.book.states, 0, paper.questions.length);
        ticksView.setCurrent(position);
        tvNumber.setText(page < 0 ? "" : getString(R.string.count_of, page + 1,
                paper.questions.length));
    }

    private void showButtons() {
        boolean checked = paper.book.checked;
        btnLeft.setEnabled(page != 0);
        if (page == SHEET) {
            showButton(btnLeft, R.string.back, R.drawable.ic_back);
            showButton(btnRight, R.string.check_answers, 0);
            btnRight.setActivated(true);
        } else if (page == RESULT) {
            showButton(btnLeft, R.string.close, 0);
            showButton(btnRight, findMistake() < 0 ? R.string.see_answers : R.string.see_mistakes,
                    R.drawable.ic_forward);
            btnRight.setActivated(true);
        } else {
            showButton(btnLeft, R.string.previous, R.drawable.ic_back);
            boolean filled = checked || paper.isFilled(page);
            int text = filled ? R.string.next : R.string.skip;
            if (page == paper.questions.length - 1) {
                text = checked ? R.string.result : R.string.finish;
            }
            showButton(btnRight, text, R.drawable.ic_forward);
            btnRight.setActivated(filled);
        }
    }

    private void showButton(MaterialButton button, int text, int icon) {
        button.setText(text);
        if (icon == 0) {
            button.setIcon(null);
        } else {
            button.setIconResource(icon);
        }
    }

    private int findMistake() {
        for (int i = 0; i < paper.book.states.length; i++) {
            if (paper.book.states[i] == Book.WRONG || paper.book.states[i] == Book.EMPTY) {
                return i;
            }
        }
        return -1;
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.btn_close) {
            finish();
        } else if (paper == null) {
            return;
        } else if (id == R.id.ticks_view) {
            showPage(paper.book.checked ? RESULT : SHEET);
        } else if (id == R.id.btn_left) {
            if (page > 0) {
                showPage(page - 1);
            } else {
                goBack();
            }
        } else if (page == SHEET) {
            checkAnswers();
        } else if (page == RESULT) {
            showPage(Math.max(0, findMistake()));
        } else if (page < paper.questions.length - 1) {
            showPage(page + 1);
        } else {
            showPage(paper.book.checked ? RESULT : SHEET);
        }
    }

    private void goBack() {
        if (paper != null && page == SHEET) {
            showPage(position);
        } else if (paper != null && page >= 0 && paper.book.checked) {
            showPage(RESULT);
        } else {
            finish();
        }
    }

    // The fragments call this with every change of an answer
    public void setAnswer(int number, String answer) {
        paper.answers[number] = answer;
        paper.book.states[number] = paper.isFilled(number) ? Book.FILLED : Book.EMPTY;
        showTop();
        showButtons();
    }

    public void saveAnswer(final int number) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                dao.saveAnswer(paper, number);
            }
        }).start();
    }

    private void checkAnswers() {
        btnRight.setEnabled(false);
        new Thread(new Runnable() {
            @Override
            public void run() {
                final int[] states = new int[paper.questions.length];
                for (int i = 0; i < states.length; i++) {
                    states[i] = checkAnswer(paper.questions[i], paper.answers[i]);
                }
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        paper.book.states = states;
                        paper.book.checked = true;
                        saveResult();
                        btnRight.setEnabled(true);
                        if (!isDestroyed()) {
                            firstResult = true;
                            showPage(RESULT);
                        }
                    }
                });
            }
        }).start();
    }

    private int checkAnswer(Question question, String answer) {
        float[][][] medians = null;
        if (question.character != null && question.missing == null) {
            try {
                medians = StrokeFiles.read(this, question.character).get(0).medians;
            } catch (IOException e) {
                throw new IllegalStateException(question.character + " has no stroke file", e);
            }
        }
        return AnswerChecker.check(question, answer, medians);
    }

    private void saveResult() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                dao.saveResult(paper.book);
            }
        }).start();
    }

    @Override
    protected void onSaveInstanceState(@NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        outState.putInt(EXTRA_PAGE, page);
    }
}

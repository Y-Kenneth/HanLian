package com.example.hanlian.ui;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.OnApplyWindowInsetsListener;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

import com.example.hanlian.R;
import com.example.hanlian.data.SQLiteWordDao;
import com.example.hanlian.media.WordPlayer;
import com.example.hanlian.model.Word;
import com.example.hanlian.view.StrokeView;
import com.example.hanlian.view.ToneCurveView;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.snackbar.Snackbar;

public class WordDetailActivity extends AppCompatActivity implements WordPlayer.OnFinishListener {
    private static final String EXTRA_ID = "word_id";

    private StrokeView strokeView;
    private View btnStrokes;
    private View btnWrite;
    private ImageButton btnSave;
    private MaterialToolbar toolbar;
    private WordPlayer player;
    private Word word;

    public static void open(Context context, int wordId) {
        Intent intent = new Intent(context, WordDetailActivity.class);
        intent.putExtra(EXTRA_ID, wordId);
        context.startActivity(intent);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_word_detail);
        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main),
                new OnApplyWindowInsetsListener() {
                    @NonNull
                    @Override
                    public WindowInsetsCompat onApplyWindowInsets(@NonNull View v,
                            @NonNull WindowInsetsCompat insets) {
                        Insets bars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
                        int buttons = insets.getInsets(
                                WindowInsetsCompat.Type.tappableElement()).bottom;
                        v.setPadding(bars.left, bars.top, bars.right, buttons);
                        // The black block reaches down behind the gesture line of the phone
                        View bottom = findViewById(R.id.bottom_bar);
                        bottom.getLayoutParams().height = bars.bottom - buttons
                                + getResources().getDimensionPixelSize(R.dimen.bar_height);
                        bottom.requestLayout();
                        return insets;
                    }
                });

        strokeView = findViewById(R.id.stroke_view);
        player = new WordPlayer(this, this);

        toolbar = findViewById(R.id.toolbar);
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        findViewById(R.id.btn_listen).setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (word != null) {
                    player.playWord(word);
                }
            }
        });
        btnStrokes = findViewById(R.id.btn_strokes);
        btnStrokes.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                strokeView.playAnimation();
            }
        });
        btnWrite = findViewById(R.id.btn_write);
        btnWrite.setActivated(true);
        btnWrite.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                WriteActivity.open(WordDetailActivity.this, word);
            }
        });
        btnSave = findViewById(R.id.btn_save);
        btnSave.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (word != null) {
                    changeSaved();
                }
            }
        });
        loadWord(getIntent().getIntExtra(EXTRA_ID, 0));
    }

    private void changeSaved() {
        word.saved = !word.saved;
        showSaved();
        final boolean saved = word.saved;
        new Thread(new Runnable() {
            @Override
            public void run() {
                new SQLiteWordDao(WordDetailActivity.this).setSaved(word.id, saved);
            }
        }).start();
    }

    private void showSaved() {
        btnSave.setImageResource(word.saved ? R.drawable.ic_star_full : R.drawable.ic_star);
        btnSave.setContentDescription(getString(
                word.saved ? R.string.remove_word : R.string.save_word));
    }

    private void loadWord(final int id) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                final Word result = new SQLiteWordDao(WordDetailActivity.this).getById(id);
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (isFinishing() || isDestroyed()) {
                            return;
                        }
                        if (result == null) {
                            showMessage(R.string.word_missing);
                            return;
                        }
                        showWord(result);
                    }
                });
            }
        }).start();
    }

    private void showWord(Word result) {
        word = result;
        ToneCurveView toneView = findViewById(R.id.tone_view);
        TextView tvPinyin = findViewById(R.id.tv_pinyin);
        TextView tvMeaning = findViewById(R.id.tv_meaning);
        TextView tvKind = findViewById(R.id.tv_kind);
        strokeView.showHanzi(word.hanzi);
        toolbar.setTitle(getString(R.string.hsk_level, word.level));
        tvPinyin.setText(word.pinyin);
        toneView.setSyllables(word.syllableList());
        tvMeaning.setText(word.meaning);
        tvKind.setText(word.kind);
        btnStrokes.setEnabled(true);
        btnWrite.setEnabled(true);
        showSaved();
    }

    @Override
    public void onFinish(boolean success) {
        if (!success) {
            showMessage(R.string.sound_failed);
        }
    }

    private void showMessage(int text) {
        View bottom = findViewById(R.id.bottom_bar);
        Snackbar.make(bottom, text, Snackbar.LENGTH_LONG).setAnchorView(bottom).show();
    }

    // Stop the sound when the user leaves the page
    @Override
    protected void onStop() {
        player.stop();
        super.onStop();
    }
}

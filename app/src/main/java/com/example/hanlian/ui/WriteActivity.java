package com.example.hanlian.ui;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;

import com.example.hanlian.R;
import com.example.hanlian.logic.StrokeChecker;
import com.example.hanlian.model.Word;
import com.example.hanlian.view.TraceView;
import com.google.android.material.appbar.MaterialToolbar;

// Writes one word, character by character. Every stroke is checked at once.
public class WriteActivity extends AppCompatActivity
        implements View.OnClickListener, TraceView.OnStrokeListener {
    private static final String EXTRA_HANZI = "hanzi";
    private static final String EXTRA_PINYIN = "pinyin";
    private static final String EXTRA_MEANING = "meaning";

    private TraceView traceView;
    private TextView tvWritten;
    private TextView tvStroke;
    private View panelResult;
    private Button btnHanzi;
    private Button btnNext;
    private View btnPrevious;
    private String hanzi;
    private int position;

    public static void open(Context context, Word word) {
        Intent intent = new Intent(context, WriteActivity.class);
        intent.putExtra(EXTRA_HANZI, word.hanzi);
        intent.putExtra(EXTRA_PINYIN, word.pinyin);
        intent.putExtra(EXTRA_MEANING, word.meaning);
        context.startActivity(intent);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_write);
        SystemBars.fit(findViewById(R.id.main));

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        toolbar.setTitle(R.string.write_it);
        toolbar.setNavigationOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        TextView tvPinyin = findViewById(R.id.tv_pinyin);
        TextView tvMeaning = findViewById(R.id.tv_meaning);
        tvPinyin.setText(getIntent().getStringExtra(EXTRA_PINYIN));
        tvMeaning.setText(getIntent().getStringExtra(EXTRA_MEANING));
        hanzi = getIntent().getStringExtra(EXTRA_HANZI);

        traceView = findViewById(R.id.trace_view);
        tvWritten = findViewById(R.id.tv_written);
        tvStroke = findViewById(R.id.tv_stroke);
        panelResult = findViewById(R.id.panel_result);
        btnHanzi = findViewById(R.id.btn_hanzi);
        btnPrevious = findViewById(R.id.btn_previous);
        btnNext = findViewById(R.id.btn_next);
        traceView.setOnStrokeListener(this);
        btnHanzi.setOnClickListener(this);
        btnPrevious.setOnClickListener(this);
        btnNext.setOnClickListener(this);
        findViewById(R.id.btn_strokes).setOnClickListener(this);
        findViewById(R.id.btn_again).setOnClickListener(this);
        showCharacter();
    }

    @Override
    public void onClick(View v) {
        int id = v.getId();
        if (id == R.id.btn_next && position == hanzi.length() - 1) {
            finish();
        } else if (id == R.id.btn_next) {
            position++;
            showCharacter();
        } else if (id == R.id.btn_previous) {
            position--;
            showCharacter();
        } else if (id == R.id.btn_again) {
            traceView.restart();
            showStart();
        } else if (id == R.id.btn_strokes) {
            traceView.playAnimation();
        } else {
            traceView.setGhostShown(!traceView.isGhostShown());
            showGhostButton();
        }
    }

    private void showCharacter() {
        traceView.showHanzi(hanzi.substring(position, position + 1));
        btnPrevious.setEnabled(position > 0);
        btnNext.setText(position < hanzi.length() - 1 ? R.string.next : R.string.done);
        showStart();
    }

    private void showStart() {
        panelResult.setVisibility(View.INVISIBLE);
        btnNext.setActivated(false);
        tvStroke.setText(R.string.write_start);
        showWritten(position);
        showGhostButton();
    }

    // The characters that are still missing stay hidden
    private void showWritten(int count) {
        StringBuilder text = new StringBuilder(hanzi.substring(0, count));
        while (text.length() < hanzi.length()) {
            text.append("□");
        }
        tvWritten.setText(text);
    }

    private void showGhostButton() {
        btnHanzi.setText(traceView.isGhostShown() ? R.string.hide_hanzi : R.string.show_hanzi);
    }

    @Override
    public void onStroke(int expected, int found) {
        int total = traceView.getStrokeCount();
        if (found == expected) {
            tvStroke.setText(getString(R.string.stroke_position, expected + 1, total));
            panelResult.setVisibility(View.INVISIBLE);
            if (expected + 1 == total) {
                finishCharacter();
            }
        } else if (found == StrokeChecker.UNCLEAR) {
            showPanel(false, R.string.unclear, getString(R.string.unclear_text, expected + 1));
        } else if (found == StrokeChecker.BACKWARDS) {
            tvStroke.setText(R.string.start_again);
            showPanel(false, R.string.wrong_direction,
                    getString(R.string.wrong_direction_text, expected + 1));
        } else {
            tvStroke.setText(R.string.start_again);
            showPanel(false, R.string.wrong_order,
                    getString(R.string.wrong_order_text, found + 1, expected + 1));
        }
    }

    private void finishCharacter() {
        btnNext.setActivated(true);
        showWritten(position + 1);
        String text = position < hanzi.length() - 1 ? getString(R.string.next_character)
                : getString(R.string.word_written, hanzi);
        showPanel(true, R.string.right_order, text);
    }

    private void showPanel(boolean right, int title, String text) {
        TextView tvTitle = findViewById(R.id.tv_result_title);
        TextView tvText = findViewById(R.id.tv_result_text);
        panelResult.setVisibility(View.VISIBLE);
        panelResult.setActivated(right);
        tvTitle.setText(title);
        tvText.setText(text);
    }

    @Override
    protected void onStop() {
        traceView.stopAnimation();
        super.onStop();
    }
}

package com.example.hanlian.ui;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.widget.FrameLayout;
import android.widget.TextView;

import androidx.activity.EdgeToEdge;
import androidx.activity.SystemBarStyle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import com.example.hanlian.R;
import com.example.hanlian.data.BookFiles;
import com.example.hanlian.data.SQLiteBookDao;
import com.example.hanlian.data.SQLiteWordDao;
import com.example.hanlian.net.LevelLoader;
import com.example.hanlian.view.BrushBar;
import com.example.hanlian.view.StrokeView;

import java.io.IOException;

// Writes the name in 1.5 seconds and shows the progress for 3 seconds.
// The first start gets all word lists in this time.
public class SplashActivity extends AppCompatActivity {
    private static final int SHOW_TIME = 3000;
    private static final int WRITE_TIME = 1500;
    private static final int TICK_TIME = 16;
    private static final int FIRST_STROKES = 3;
    private static final int DRIFT = 90;

    // The characters behind the name: place in percent of the screen and size in dp
    private static final String FAR = "书水学茶飞明";
    private static final int[][] FAR_PLACES = {
            {58, -6, 150}, {-8, 38, 190}, {70, 27, 120}, {4, 68, 120}, {62, 72, 170}, {34, -4, 80}};

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final StrokeView[] farViews = new StrokeView[FAR.length()];
    private StrokeView firstView;
    private StrokeView secondView;
    private TextView tvLatin;
    private TextView tvLoaded;
    private BrushBar barLoading;
    private LevelLoader loader;
    private long startTime;

    // The bar follows the clock and waits for the words when they need longer
    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            long time = System.currentTimeMillis() - startTime;
            int shown = (int) Math.min(loader.getLoadedWords(),
                    LevelLoader.WORDS * Math.min(time, SHOW_TIME) / SHOW_TIME);
            barLoading.setProgress((float) shown / LevelLoader.WORDS);
            tvLoaded.setText(getString(R.string.words_ready, shown, LevelLoader.WORDS));
            showName(Math.min(1f, (float) time / WRITE_TIME));
            tvLatin.setAlpha(Math.max(0, Math.min(1f, (time - WRITE_TIME) / 400f)));
            for (int i = 0; i < farViews.length; i++) {
                float speed = 1 + i % 3 * 0.4f;
                farViews[i].setTranslationY(-DRIFT * speed * time / SHOW_TIME);
            }
            if (loader.isReady() && time >= SHOW_TIME) {
                startActivity(new Intent(SplashActivity.this, MainActivity.class));
                finish();
            } else {
                handler.postDelayed(this, TICK_TIME);
            }
        }
    };

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this, SystemBarStyle.dark(Color.TRANSPARENT),
                SystemBarStyle.dark(Color.TRANSPARENT));
        setContentView(R.layout.activity_splash);
        SystemBars.fit(findViewById(R.id.main));

        tvLatin = findViewById(R.id.tv_latin);
        tvLoaded = findViewById(R.id.tv_loaded);
        barLoading = findViewById(R.id.bar_loading);
        firstView = findViewById(R.id.hanzi_first);
        secondView = findViewById(R.id.hanzi_second);
        prepareName(firstView, R.string.title_first);
        prepareName(secondView, R.string.title_second);
        addFarCharacters();

        loader = new LevelLoader(getApplicationContext(), new SQLiteWordDao(this));
        loader.start();
        saveBooks();
        startTime = System.currentTimeMillis();
    }

    private void saveBooks() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    new SQLiteBookDao(SplashActivity.this)
                            .saveList(new BookFiles(SplashActivity.this).readList());
                } catch (IOException e) {
                    throw new IllegalStateException("the list of workbooks is missing", e);
                }
            }
        }).start();
    }

    private void prepareName(StrokeView view, int text) {
        view.setInk(Color.WHITE);
        view.setGhost(Color.TRANSPARENT);
        view.setAccent(FIRST_STROKES, ContextCompat.getColor(this, R.color.logo_blue));
        view.showHanzi(getString(text));
    }

    private void addFarCharacters() {
        FrameLayout panel = findViewById(R.id.panel_far);
        float density = getResources().getDisplayMetrics().density;
        int width = getResources().getDisplayMetrics().widthPixels;
        int height = getResources().getDisplayMetrics().heightPixels;
        for (int i = 0; i < farViews.length; i++) {
            int size = Math.round(FAR_PLACES[i][2] * density);
            farViews[i] = new StrokeView(this, null);
            farViews[i].setInk(ContextCompat.getColor(this, R.color.opening_far));
            farViews[i].showHanzi(FAR.substring(i, i + 1));
            FrameLayout.LayoutParams params =
                    new FrameLayout.LayoutParams(size, size, Gravity.TOP | Gravity.START);
            params.leftMargin = width * FAR_PLACES[i][0] / 100;
            params.topMargin = height * FAR_PLACES[i][1] / 100;
            panel.addView(farViews[i], params);
        }
    }

    // Both characters are written one after the other
    private void showName(float part) {
        firstView.setWritten(Math.min(1, part * 2));
        secondView.setWritten(Math.max(0, part * 2 - 1));
    }

    @Override
    protected void onStart() {
        super.onStart();
        handler.post(tick);
    }

    @Override
    protected void onStop() {
        handler.removeCallbacks(tick);
        super.onStop();
    }
}

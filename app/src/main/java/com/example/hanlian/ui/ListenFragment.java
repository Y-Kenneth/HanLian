package com.example.hanlian.ui;

import android.media.MediaPlayer;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.SeekBar;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.core.content.ContextCompat;

import com.example.hanlian.R;
import com.example.hanlian.data.BookFiles;
import com.example.hanlian.model.Question;
import com.example.hanlian.view.PinyinText;
import com.example.hanlian.view.SoundBarsView;
import com.example.hanlian.view.WaveSeekBar;

import java.io.IOException;
import java.util.Locale;

// A question with a sound. The sound starts by itself, stops, goes back and can be dragged.
public class ListenFragment extends ChoiceFragment implements View.OnClickListener,
        SeekBar.OnSeekBarChangeListener, MediaPlayer.OnPreparedListener,
        MediaPlayer.OnCompletionListener, MediaPlayer.OnErrorListener {
    private static final int TICK_TIME = 40;
    private static final int BACK_TIME = 3000;

    private final Handler handler = new Handler(Looper.getMainLooper());
    private MediaPlayer player;
    private boolean ready;
    private boolean startWhenReady;
    private boolean opened;
    private boolean dragging;

    private SoundBarsView soundBars;
    private TextView tvStatus;
    private TextView tvTime;
    private WaveSeekBar waveBar;
    private ImageButton btnPlay;
    private LinearLayout panelLines;
    private ScrollView scrollLines;
    private Question.Line shownLine;

    private final Runnable tick = new Runnable() {
        @Override
        public void run() {
            if (!dragging) {
                waveBar.setProgress(player.getCurrentPosition());
            }
            handler.postDelayed(this, TICK_TIME);
        }
    };

    @Nullable
    @Override
    public View onCreateView(@NonNull LayoutInflater inflater, @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        return inflater.inflate(R.layout.fragment_listen, container, false);
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        soundBars = view.findViewById(R.id.sound_bars);
        tvStatus = view.findViewById(R.id.tv_status);
        tvTime = view.findViewById(R.id.tv_time);
        waveBar = view.findViewById(R.id.wave_bar);
        btnPlay = view.findViewById(R.id.btn_play);
        panelLines = view.findViewById(R.id.panel_lines);
        waveBar.setQuestion(question);
        waveBar.setOnSeekBarChangeListener(this);
        btnPlay.setOnClickListener(this);
        view.findViewById(R.id.btn_back3).setOnClickListener(this);
        view.findViewById(R.id.btn_from_start).setOnClickListener(this);
        scrollLines = view.findViewById(R.id.scroll_lines);
        if (book.checked) {
            scrollLines.setVisibility(View.VISIBLE);
            for (Question.Line line : question.lines) {
                addLine(line);
            }
        }
        showTime();
        showPlaying(false, R.string.tap_play);
    }

    // The words are shown only after the check
    @Override
    protected void showQuestion(View view) {
    }

    private void addLine(final Question.Line line) {
        View row = getLayoutInflater().inflate(R.layout.item_line, panelLines, false);
        TextView tvSpeaker = row.findViewById(R.id.item_speaker);
        TextView tvText = row.findViewById(R.id.item_text);
        tvSpeaker.setText(line.speaker);
        tvSpeaker.setVisibility(line.speaker.isEmpty() ? View.GONE : View.VISIBLE);
        tvText.setText(PinyinText.of(line.text));
        row.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                playFrom(line.start);
            }
        });
        panelLines.addView(row);
    }

    @Override
    public void onStart() {
        super.onStart();
        startWhenReady = !opened && !book.checked;
        opened = true;
        player = new MediaPlayer();
        player.setOnPreparedListener(this);
        player.setOnCompletionListener(this);
        player.setOnErrorListener(this);
        try {
            player.setDataSource(new BookFiles(requireContext())
                    .getSound(book, question).getPath());
            player.prepareAsync();
        } catch (IOException e) {
            tvStatus.setText(R.string.sound_failed);
        }
    }

    @Override
    public void onPrepared(MediaPlayer mp) {
        ready = true;
        player.seekTo(waveBar.getProgress(), MediaPlayer.SEEK_CLOSEST);
        if (startWhenReady) {
            play();
        }
    }

    private void play() {
        player.start();
        handler.removeCallbacks(tick);
        handler.post(tick);
        showPlaying(true, R.string.playing);
    }

    private void pause() {
        player.pause();
        handler.removeCallbacks(tick);
        showPlaying(false, R.string.paused);
    }

    private void playFrom(int time) {
        if (ready) {
            waveBar.setProgress(time);
            player.seekTo(time, MediaPlayer.SEEK_CLOSEST);
            play();
        }
    }

    private void showPlaying(boolean playing, int status) {
        soundBars.setPlaying(playing);
        tvStatus.setText(status);
        btnPlay.setActivated(playing);
        btnPlay.setImageResource(playing ? R.drawable.ic_pause : R.drawable.ic_play_full);
        btnPlay.setContentDescription(getString(playing ? R.string.pause : R.string.play));
    }

    @Override
    public void onClick(View v) {
        if (!ready) {
            return;
        }
        int id = v.getId();
        if (id == R.id.btn_back3) {
            playFrom(Math.max(0, waveBar.getProgress() - BACK_TIME));
        } else if (id == R.id.btn_from_start) {
            playFrom(0);
        } else if (player.isPlaying()) {
            pause();
        } else {
            boolean atEnd = waveBar.getProgress() >= waveBar.getMax();
            playFrom(atEnd ? 0 : waveBar.getProgress());
        }
    }

    @Override
    public void onCompletion(MediaPlayer mp) {
        handler.removeCallbacks(tick);
        waveBar.setProgress(waveBar.getMax());
        showPlaying(false, R.string.finished);
    }

    @Override
    public boolean onError(MediaPlayer mp, int what, int extra) {
        ready = false;
        handler.removeCallbacks(tick);
        showPlaying(false, R.string.sound_failed);
        return true;
    }

    @Override
    public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
        showTime();
        showLine();
    }

    @Override
    public void onStartTrackingTouch(SeekBar seekBar) {
        dragging = true;
        tvStatus.setText(R.string.let_go);
    }

    @Override
    public void onStopTrackingTouch(SeekBar seekBar) {
        dragging = false;
        playFrom(seekBar.getProgress());
    }

    private void showTime() {
        tvTime.setText(getString(R.string.time, format(waveBar.getProgress()),
                format(waveBar.getMax())));
    }

    private String format(int time) {
        int seconds = Math.round(time / 1000f);
        return String.format(Locale.US, "%d:%02d", seconds / 60, seconds % 60);
    }

    // The line that is spoken now is white
    private void showLine() {
        Question.Line current = waveBar.currentLine();
        if (current == shownLine) {
            return;
        }
        shownLine = current;
        for (int i = 0; i < panelLines.getChildCount(); i++) {
            boolean spoken = question.lines[i] == current;
            TextView tvSpeaker = panelLines.getChildAt(i).findViewById(R.id.item_speaker);
            TextView tvText = panelLines.getChildAt(i).findViewById(R.id.item_text);
            tvSpeaker.setTextColor(ContextCompat.getColor(requireContext(),
                    spoken ? R.color.primary : R.color.on_ink_variant));
            tvText.setTextColor(ContextCompat.getColor(requireContext(),
                    spoken ? R.color.on_ink : R.color.on_ink_variant));
            if (spoken) {
                scrollLines.smoothScrollTo(0, panelLines.getChildAt(i).getTop());
            }
        }
    }

    @Override
    public void onStop() {
        if (ready && player.isPlaying()) {
            pause();
        }
        ready = false;
        player.release();
        super.onStop();
    }
}

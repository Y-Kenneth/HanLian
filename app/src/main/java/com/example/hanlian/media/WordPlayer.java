package com.example.hanlian.media;

import android.content.Context;
import android.content.res.AssetFileDescriptor;
import android.media.MediaPlayer;

import com.example.hanlian.model.Word;

import java.io.IOException;

// Plays the recording of a word, all of them come with the app
public class WordPlayer implements
        MediaPlayer.OnPreparedListener,
        MediaPlayer.OnCompletionListener,
        MediaPlayer.OnErrorListener {
    public interface OnFinishListener {
        void onFinish(boolean success);
    }

    private final Context context;
    private final OnFinishListener listener;
    private MediaPlayer player;

    public WordPlayer(Context context, OnFinishListener listener) {
        this.context = context;
        this.listener = listener;
    }

    public void playWord(Word word) {
        play("audio/" + word.id + ".ogg");
    }

    private void play(String path) {
        stop();
        player = new MediaPlayer();
        player.setOnPreparedListener(this);
        player.setOnCompletionListener(this);
        player.setOnErrorListener(this);
        try {
            AssetFileDescriptor file = context.getAssets().openFd(path);
            player.setDataSource(file.getFileDescriptor(),
                    file.getStartOffset(), file.getLength());
            file.close();
            player.prepareAsync();
        } catch (IOException e) {
            stop();
            listener.onFinish(false);
        }
    }

    @Override
    public void onPrepared(MediaPlayer mp) {
        if (mp == player) {
            mp.start();
        }
    }

    @Override
    public void onCompletion(MediaPlayer mp) {
        if (mp == player) {
            stop();
            listener.onFinish(true);
        }
    }

    @Override
    public boolean onError(MediaPlayer mp, int what, int extra) {
        if (mp == player) {
            stop();
            listener.onFinish(false);
        }
        return true;
    }

    public void stop() {
        if (player != null) {
            player.release();
            player = null;
        }
    }
}

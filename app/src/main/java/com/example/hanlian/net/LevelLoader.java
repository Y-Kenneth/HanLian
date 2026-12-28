package com.example.hanlian.net;

import android.content.Context;

import com.example.hanlian.data.AssetText;
import com.example.hanlian.data.WordDao;
import com.example.hanlian.data.WordJson;
import com.example.hanlian.model.Word;

import java.io.IOException;
import java.util.List;

// Gets the word lists on the first start, one thread for every HSK level
public class LevelLoader {
    public static final int LEVELS = 6;
    public static final int WORDS = 5400;

    private static final String ADDRESS =
            "gh/uranbekanarbaev/hsk-3.0-vocabulary-dataset"
                    + "@6859875bf3ba3b7209dee3b23171f893f7493776/data/by-level/hsk-";
    private static final int TIME_LIMIT = 2500;

    private final Context context;
    private final WordDao dao;
    private long startTime;
    private int loadedLevels;
    private int loadedWords;

    public LevelLoader(Context context, WordDao dao) {
        this.context = context;
        this.dao = dao;
    }

    public void start() {
        startTime = System.currentTimeMillis();
        for (int i = 1; i <= LEVELS; i++) {
            final int level = i;
            new Thread(new Runnable() {
                @Override
                public void run() {
                    int count = dao.count(level);
                    if (count == 0) {
                        List<Word> words = readLevel(level);
                        dao.insertAll(words);
                        count = words.size();
                    }
                    addLevel(count);
                }
            }).start();
        }
    }

    public synchronized boolean isReady() {
        return loadedLevels == LEVELS;
    }

    public synchronized int getLoadedWords() {
        return loadedWords;
    }

    private synchronized void addLevel(int count) {
        loadedLevels++;
        loadedWords += count;
    }

    // Without a connection the copy inside the app is used
    private List<Word> readLevel(int level) {
        try {
            String glossary = AssetText.read(context, "glossary.json");
            for (String host : Network.HOSTS) {
                if (System.currentTimeMillis() - startTime > TIME_LIMIT) {
                    break;
                }
                try {
                    return WordJson.readList(
                            Network.readText(host + ADDRESS + level + ".json"), glossary);
                } catch (IOException e) {
                    // The next host has the same file
                }
            }
            return WordJson.readList(
                    AssetText.read(context, "words/hsk" + level + ".json"), glossary);
        } catch (IOException e) {
            throw new IllegalStateException("HSK " + level + " is missing from the app", e);
        }
    }
}

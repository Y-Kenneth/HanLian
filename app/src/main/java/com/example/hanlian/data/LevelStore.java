package com.example.hanlian.data;

import android.content.Context;
import android.content.SharedPreferences;

// Remembers the last choices on the two main pages
public class LevelStore {
    public static final String PRACTICE = "practice_level";
    public static final String WORDS = "words_filter";

    private final SharedPreferences preferences;

    public LevelStore(Context context) {
        preferences = context.getSharedPreferences("settings", Context.MODE_PRIVATE);
    }

    public int getLevel(String page) {
        return preferences.getInt(page, page.equals(WORDS) ? WordDao.ALL : 1);
    }

    public void setLevel(String page, int level) {
        preferences.edit().putInt(page, level).apply();
    }

    public int getBook(int level) {
        return preferences.getInt("book" + level, 1);
    }

    public void setBook(int level, int number) {
        preferences.edit().putInt("book" + level, number).apply();
    }

    public boolean isLarge() {
        return preferences.getBoolean("large", false);
    }

    public void setLarge(boolean large) {
        preferences.edit().putBoolean("large", large).apply();
    }
}

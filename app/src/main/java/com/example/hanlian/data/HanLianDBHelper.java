package com.example.hanlian.data;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class HanLianDBHelper extends SQLiteOpenHelper {
    public static final String DB_NAME = "hanlian.db";
    public static final int VERSION = 3;

    private static final String[] OLD_TABLES = {
            "word", "mark", "study", "progress", "study_day"};
    private static final String CREATE_WORD =
            "CREATE TABLE word (" +
                    "id INTEGER PRIMARY KEY NOT NULL," +
                    "level INTEGER NOT NULL," +
                    "hanzi TEXT NOT NULL," +
                    "pinyin TEXT NOT NULL," +
                    "plain TEXT NOT NULL," +
                    "kind TEXT," +
                    "meaning TEXT," +
                    "syllables TEXT NOT NULL)";
    private static final String CREATE_SAVED =
            "CREATE TABLE saved (word_id INTEGER PRIMARY KEY NOT NULL)";
    // The workbooks that can be downloaded
    private static final String CREATE_BOOK =
            "CREATE TABLE book (" +
                    "level INTEGER NOT NULL," +
                    "number INTEGER NOT NULL," +
                    "version INTEGER NOT NULL," +
                    "listening INTEGER NOT NULL," +
                    "reading INTEGER NOT NULL," +
                    "writing INTEGER NOT NULL," +
                    "checked INTEGER NOT NULL DEFAULT 0," +
                    "PRIMARY KEY (level, number))";
    private static final String CREATE_ANSWER =
            "CREATE TABLE answer (" +
                    "level INTEGER NOT NULL," +
                    "number INTEGER NOT NULL," +
                    "position INTEGER NOT NULL," +
                    "value TEXT," +
                    "state INTEGER NOT NULL," +
                    "PRIMARY KEY (level, number, position))";

    private static HanLianDBHelper instance;

    // All screens share one connection, so two threads never lock each other out
    public static synchronized HanLianDBHelper getInstance(Context context) {
        if (instance == null) {
            instance = new HanLianDBHelper(context.getApplicationContext());
        }
        return instance;
    }

    private HanLianDBHelper(Context context) {
        super(context, DB_NAME, null, VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_WORD);
        db.execSQL(CREATE_SAVED);
        db.execSQL(CREATE_BOOK);
        db.execSQL(CREATE_ANSWER);
    }

    // The first two versions were trials with other tables
    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        for (String table : OLD_TABLES) {
            db.execSQL("DROP TABLE IF EXISTS " + table);
        }
        onCreate(db);
    }
}

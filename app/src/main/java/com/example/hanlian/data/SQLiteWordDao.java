package com.example.hanlian.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.hanlian.model.Word;

import java.util.ArrayList;
import java.util.List;

public class SQLiteWordDao implements WordDao {
    private static final String SELECT = "SELECT w.*, s.word_id IS NOT NULL AS saved " +
            "FROM word w LEFT JOIN saved s ON s.word_id = w.id ";
    private static final String ORDER = " ORDER BY w.plain, w.level, w.syllables, w.id";

    private final HanLianDBHelper helper;

    public SQLiteWordDao(Context context) {
        this.helper = HanLianDBHelper.getInstance(context);
    }

    @Override
    public void insertAll(List<Word> words) {
        SQLiteDatabase db = helper.getWritableDatabase();
        db.beginTransaction();
        try {
            for (Word word : words) {
                ContentValues values = new ContentValues();
                values.put("id", word.id);
                values.put("level", word.level);
                values.put("hanzi", word.hanzi);
                values.put("pinyin", word.pinyin);
                values.put("plain", word.plain);
                values.put("kind", word.kind);
                values.put("meaning", word.meaning);
                values.put("syllables", word.syllables);
                db.insertWithOnConflict("word", null, values, SQLiteDatabase.CONFLICT_REPLACE);
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    @Override
    public int count(int level) {
        Cursor cursor = helper.getReadableDatabase().rawQuery(
                "SELECT COUNT(*) FROM word WHERE level = ?", new String[]{String.valueOf(level)});
        try {
            cursor.moveToFirst();
            return cursor.getInt(0);
        } finally {
            cursor.close();
        }
    }

    @Override
    public Word getById(int id) {
        List<Word> list = query(SELECT + "WHERE w.id = ?", String.valueOf(id));
        return list.isEmpty() ? null : list.get(0);
    }

    @Override
    public List<Word> getWords(int filter) {
        if (filter == ALL) {
            return query(SELECT + ORDER);
        } else if (filter == SAVED) {
            return query(SELECT + "WHERE s.word_id IS NOT NULL" + ORDER);
        } else {
            return query(SELECT + "WHERE w.level = ?" + ORDER, String.valueOf(filter));
        }
    }

    @Override
    public void setSaved(int wordId, boolean saved) {
        SQLiteDatabase db = helper.getWritableDatabase();
        if (saved) {
            db.execSQL("INSERT OR IGNORE INTO saved (word_id) VALUES (?)", new Object[]{wordId});
        } else {
            db.execSQL("DELETE FROM saved WHERE word_id = ?", new Object[]{wordId});
        }
    }

    private List<Word> query(String sql, String... args) {
        List<Word> list = new ArrayList<>();
        Cursor cursor = helper.getReadableDatabase().rawQuery(sql, args);
        try {
            while (cursor.moveToNext()) {
                Word word = new Word();
                word.id = cursor.getInt(cursor.getColumnIndexOrThrow("id"));
                word.level = cursor.getInt(cursor.getColumnIndexOrThrow("level"));
                word.hanzi = cursor.getString(cursor.getColumnIndexOrThrow("hanzi"));
                word.pinyin = cursor.getString(cursor.getColumnIndexOrThrow("pinyin"));
                word.plain = cursor.getString(cursor.getColumnIndexOrThrow("plain"));
                word.kind = cursor.getString(cursor.getColumnIndexOrThrow("kind"));
                word.meaning = cursor.getString(cursor.getColumnIndexOrThrow("meaning"));
                word.syllables = cursor.getString(cursor.getColumnIndexOrThrow("syllables"));
                word.saved = cursor.getInt(cursor.getColumnIndexOrThrow("saved")) == 1;
                list.add(word);
            }
        } finally {
            cursor.close();
        }
        return list;
    }
}

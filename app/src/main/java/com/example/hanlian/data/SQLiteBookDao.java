package com.example.hanlian.data;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;

import com.example.hanlian.model.Book;
import com.example.hanlian.model.Paper;

import java.util.ArrayList;
import java.util.List;

public class SQLiteBookDao implements BookDao {
    private static final String BOOK = "level = ? AND number = ?";

    private final HanLianDBHelper helper;

    public SQLiteBookDao(Context context) {
        this.helper = HanLianDBHelper.getInstance(context);
    }

    @Override
    public void saveList(Book[] books) {
        SQLiteDatabase db = helper.getWritableDatabase();
        db.beginTransaction();
        try {
            for (Book book : books) {
                ContentValues values = new ContentValues();
                values.put("version", book.version);
                values.put("listening", book.listening);
                values.put("reading", book.reading);
                values.put("writing", book.writing);
                db.update("book", values, BOOK + " AND version < " + book.version, key(book));
                values.put("level", book.level);
                values.put("number", book.number);
                db.insertWithOnConflict("book", null, values, SQLiteDatabase.CONFLICT_IGNORE);
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    @Override
    public List<Book> getBooks(int level) {
        List<Book> list = new ArrayList<>();
        Cursor cursor = helper.getReadableDatabase().rawQuery(
                "SELECT * FROM book WHERE level = ? ORDER BY number",
                new String[]{String.valueOf(level)});
        try {
            while (cursor.moveToNext()) {
                Book book = new Book();
                book.level = level;
                book.number = cursor.getInt(cursor.getColumnIndexOrThrow("number"));
                book.version = cursor.getInt(cursor.getColumnIndexOrThrow("version"));
                book.listening = cursor.getInt(cursor.getColumnIndexOrThrow("listening"));
                book.reading = cursor.getInt(cursor.getColumnIndexOrThrow("reading"));
                book.writing = cursor.getInt(cursor.getColumnIndexOrThrow("writing"));
                book.checked = cursor.getInt(cursor.getColumnIndexOrThrow("checked")) == 1;
                book.states = getStates(book);
                list.add(book);
            }
        } finally {
            cursor.close();
        }
        return list;
    }

    private int[] getStates(Book book) {
        int[] states = new int[book.countQuestions()];
        Cursor cursor = helper.getReadableDatabase().rawQuery(
                "SELECT position, state FROM answer WHERE " + BOOK, key(book));
        try {
            while (cursor.moveToNext()) {
                if (cursor.getInt(0) < states.length) {
                    states[cursor.getInt(0)] = cursor.getInt(1);
                }
            }
        } finally {
            cursor.close();
        }
        return states;
    }

    @Override
    public String[] getAnswers(Book book) {
        String[] answers = new String[book.countQuestions()];
        Cursor cursor = helper.getReadableDatabase().rawQuery(
                "SELECT position, value FROM answer WHERE " + BOOK, key(book));
        try {
            while (cursor.moveToNext()) {
                if (cursor.getInt(0) < answers.length) {
                    answers[cursor.getInt(0)] = cursor.getString(1);
                }
            }
        } finally {
            cursor.close();
        }
        return answers;
    }

    // Two threads can save the same question. Both write the newest answer.
    @Override
    public void saveAnswer(Paper paper, int position) {
        synchronized (helper) {
            ContentValues values = new ContentValues();
            values.put("level", paper.book.level);
            values.put("number", paper.book.number);
            values.put("position", position);
            values.put("value", paper.answers[position]);
            values.put("state", paper.book.states[position]);
            helper.getWritableDatabase().insertWithOnConflict("answer", null, values,
                    SQLiteDatabase.CONFLICT_REPLACE);
        }
    }

    @Override
    public void saveResult(Book book) {
        SQLiteDatabase db = helper.getWritableDatabase();
        db.beginTransaction();
        try {
            for (int i = 0; i < book.states.length; i++) {
                db.execSQL("UPDATE answer SET state = ? " +
                                "WHERE level = ? AND number = ? AND position = ?",
                        new Object[]{book.states[i], book.level, book.number, i});
                db.execSQL("INSERT OR IGNORE INTO answer (level, number, position, state) " +
                                "VALUES (?, ?, ?, ?)",
                        new Object[]{book.level, book.number, i, book.states[i]});
            }
            setChecked(db, book, true);
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    @Override
    public void clear(Book book) {
        SQLiteDatabase db = helper.getWritableDatabase();
        db.beginTransaction();
        try {
            db.delete("answer", BOOK, key(book));
            setChecked(db, book, false);
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    private void setChecked(SQLiteDatabase db, Book book, boolean checked) {
        ContentValues values = new ContentValues();
        values.put("checked", checked ? 1 : 0);
        db.update("book", values, BOOK, key(book));
    }

    private String[] key(Book book) {
        return new String[]{String.valueOf(book.level), String.valueOf(book.number)};
    }
}

package com.example.hanlian.model;

// One workbook of the list. The states tell how far the user is.
public class Book {
    public static final int EMPTY = 0;
    public static final int FILLED = 1;
    public static final int RIGHT = 2;
    public static final int WRONG = 3;
    public static final int COMPARE = 4;

    public int level;
    public int number;
    // A higher version replaces the files on the phone
    public int version;
    public int listening;
    public int reading;
    public int writing;
    public boolean checked;
    public int[] states;

    public int countQuestions() {
        return listening + reading + writing;
    }

    // The first question of section 0, 1 or 2. Section 3 is the end of the book.
    public int startOf(int section) {
        int[] starts = {0, listening, listening + reading, countQuestions()};
        return starts[section];
    }

    public String fileName() {
        return "h" + level + "b" + number + "v" + version;
    }
}

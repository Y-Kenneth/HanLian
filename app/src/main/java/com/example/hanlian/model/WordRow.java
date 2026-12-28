package com.example.hanlian.model;

// One row of the dictionary
public class WordRow {
    public static final int LETTER = 0;
    public static final int LEVEL = 1;
    public static final int WORD = 2;

    public int type;
    public char letter;
    public int level;
    public int count;
    public boolean open;
    // The first words of a closed letter
    public String preview;
    public Word word;
}

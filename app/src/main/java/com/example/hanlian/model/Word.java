package com.example.hanlian.model;

public class Word {
    public int id;
    public int level;
    public String hanzi;
    public String pinyin;
    // The pinyin without tones and spaces, for the search and the alphabet
    public String plain;
    public String kind;
    public String meaning;
    public String syllables;
    public boolean saved;

    // "ai4 qing2" -> {"ai4", "qing2"}
    public String[] syllableList() {
        return syllables.split(" ");
    }
}

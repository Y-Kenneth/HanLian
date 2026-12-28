package com.example.hanlian.data;

import com.example.hanlian.model.Word;

import java.util.List;

public interface WordDao {
    int ALL = 0;
    int SAVED = 7;

    void insertAll(List<Word> words);

    int count(int level);

    Word getById(int id);

    // The filter is a HSK level, ALL or SAVED. The words come in the order of the alphabet.
    List<Word> getWords(int filter);

    void setSaved(int wordId, boolean saved);
}

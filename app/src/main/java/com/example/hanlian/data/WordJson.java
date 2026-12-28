package com.example.hanlian.data;

import com.example.hanlian.logic.Pinyin;
import com.example.hanlian.model.Word;
import com.google.gson.Gson;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class WordJson {
    private WordJson() {
    }

    // The word list has hanzi and pinyin, the glossary adds the meaning and the syllables
    public static List<Word> readList(String wordsJson, String glossaryJson) throws IOException {
        Word[] words;
        Word[] glossary;
        try {
            Gson gson = new Gson();
            words = gson.fromJson(wordsJson, Word[].class);
            glossary = gson.fromJson(glossaryJson, Word[].class);
        } catch (JsonParseException e) {
            throw new IOException("the word list is damaged");
        }
        if (words == null || glossary == null) {
            throw new IOException("the word list is empty");
        }

        Map<Integer, Word> extras = new HashMap<>();
        for (Word extra : glossary) {
            extras.put(extra.id, extra);
        }

        List<Word> list = new ArrayList<>();
        for (Word word : words) {
            Word extra = extras.get(word.id);
            if (extra == null || word.hanzi == null || word.pinyin == null) {
                throw new IOException("the word list is damaged");
            }
            word.meaning = extra.meaning;
            word.kind = extra.kind;
            word.syllables = extra.syllables;
            word.plain = Pinyin.simplify(word.pinyin.split("/")[0]);
            list.add(word);
        }
        return list;
    }
}

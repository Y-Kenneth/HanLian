package com.example.hanlian.logic;

import com.example.hanlian.model.Word;
import com.example.hanlian.model.WordRow;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

// Turns the words into the rows of the dictionary
public class WordList {
    public static final int MOST_RESULTS = 200;

    private static final int LEVELS = 6;
    private static final int PREVIEW = 6;
    // Shorter English words must match completely, "tea" does not find "teacher"
    private static final int SHORT = 4;

    private WordList() {
    }

    // One row for every letter. The words of an open letter follow it.
    public static List<WordRow> groupByLetter(List<Word> words, Set<Character> open,
                                              boolean levelsShown) {
        List<WordRow> rows = new ArrayList<>();
        int start = 0;
        while (start < words.size()) {
            char letter = letterOf(words.get(start));
            int end = start;
            while (end < words.size() && letterOf(words.get(end)) == letter) {
                end++;
            }
            List<Word> group = words.subList(start, end);
            rows.add(letterRow(letter, group, open.contains(letter)));
            if (open.contains(letter) && levelsShown) {
                rows.addAll(groupByLevel(group));
            } else if (open.contains(letter)) {
                addWords(rows, group);
            }
            start = end;
        }
        return rows;
    }

    public static List<WordRow> groupByLevel(List<Word> words) {
        List<WordRow> rows = new ArrayList<>();
        for (int level = 1; level <= LEVELS; level++) {
            List<Word> group = new ArrayList<>();
            for (Word word : words) {
                if (word.level == level) {
                    group.add(word);
                }
            }
            if (!group.isEmpty()) {
                WordRow row = new WordRow();
                row.type = WordRow.LEVEL;
                row.level = level;
                row.count = group.size();
                rows.add(row);
                addWords(rows, group);
            }
        }
        return rows;
    }

    // The word itself comes first, then the beginning of a word, then the meaning
    public static List<Word> search(List<Word> words, String text) {
        String plain = Pinyin.simplify(text);
        String english = text.toLowerCase(Locale.US);
        List<Word> exact = new ArrayList<>();
        List<Word> similar = new ArrayList<>();
        List<Word> meanings = new ArrayList<>();
        for (Word word : words) {
            if (word.hanzi.equals(text) || word.plain.equals(plain)) {
                exact.add(word);
            } else if (word.hanzi.contains(text)
                    || (!plain.isEmpty() && word.plain.startsWith(plain))) {
                similar.add(word);
            } else if (hasWord(word.meaning.toLowerCase(Locale.US), english)) {
                meanings.add(word);
            }
        }
        exact.addAll(similar);
        exact.addAll(meanings);
        return exact;
    }

    private static boolean hasWord(String meaning, String text) {
        int start = meaning.indexOf(text);
        while (start >= 0) {
            int end = start + text.length();
            boolean begins = start == 0 || !Character.isLetter(meaning.charAt(start - 1));
            boolean ends = end == meaning.length() || !Character.isLetter(meaning.charAt(end));
            if (begins && (ends || text.length() >= SHORT)) {
                return true;
            }
            start = meaning.indexOf(text, start + 1);
        }
        return false;
    }

    private static char letterOf(Word word) {
        return Character.toUpperCase(word.plain.charAt(0));
    }

    private static WordRow letterRow(char letter, List<Word> group, boolean open) {
        WordRow row = new WordRow();
        row.type = WordRow.LETTER;
        row.letter = letter;
        row.count = group.size();
        row.open = open;
        StringBuilder preview = new StringBuilder();
        for (int i = 0; i < Math.min(PREVIEW, group.size()); i++) {
            preview.append(group.get(i).hanzi).append("  ");
        }
        row.preview = preview.toString().trim();
        return row;
    }

    private static void addWords(List<WordRow> rows, List<Word> words) {
        for (Word word : words) {
            WordRow row = new WordRow();
            row.type = WordRow.WORD;
            row.word = word;
            rows.add(row);
        }
    }
}

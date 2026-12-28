package com.example.hanlian;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.example.hanlian.logic.WordList;
import com.example.hanlian.model.Word;
import com.example.hanlian.model.WordRow;

import org.junit.Test;

import java.io.IOException;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashSet;
import java.util.List;

public class WordListTest {
    @Test
    public void aLetterOpensAndCloses() {
        List<Word> words = Arrays.asList(word("爱", "ai", "love", 1), word("八", "ba", "eight", 1),
                word("把", "ba", "handle", 3), word("茶", "cha", "tea", 1));
        List<WordRow> closed = WordList.groupByLetter(words, new HashSet<Character>(), true);
        assertEquals(3, closed.size());
        assertEquals(2, closed.get(1).count);

        // A, B, HSK 1, 八, HSK 3, 把, C
        List<WordRow> open = WordList.groupByLetter(words, Collections.singleton('B'), true);
        assertEquals(7, open.size());
        assertEquals(WordRow.LEVEL, open.get(2).type);
        assertEquals("把", open.get(5).word.hanzi);
        assertEquals(5, WordList.groupByLetter(words, Collections.singleton('B'), false).size());
    }

    @Test
    public void searchPutsTheWordItselfFirst() throws IOException {
        List<Word> words = new ArrayList<>();
        for (int level = 1; level <= 6; level++) {
            words.addAll(TestAssets.readLevel(level));
        }
        assertEquals("茶", WordList.search(words, "茶").get(0).hanzi);
        assertEquals("cha", WordList.search(words, "chá").get(0).plain);
        boolean found = false;
        for (Word word : WordList.search(words, "tea")) {
            assertTrue(word.hanzi, !word.hanzi.equals("老师"));
            found = found || word.hanzi.equals("茶");
        }
        assertTrue(found);
        assertTrue(WordList.search(words, "zzzz").isEmpty());
    }

    private Word word(String hanzi, String plain, String meaning, int level) {
        Word word = new Word();
        word.hanzi = hanzi;
        word.plain = plain;
        word.meaning = meaning;
        word.level = level;
        return word;
    }
}

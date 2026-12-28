package com.example.hanlian;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import com.example.hanlian.data.WordJson;
import com.example.hanlian.model.Word;

import org.junit.Test;

import java.io.IOException;
import java.util.List;

public class WordJsonTest {
    private static final int[] COUNTS = {300, 200, 500, 1000, 1600, 1800};

    @Test
    public void everyWordOfTheSixLevelsIsComplete() throws IOException {
        for (int level = 1; level <= COUNTS.length; level++) {
            List<Word> words = TestAssets.readLevel(level);
            assertEquals(COUNTS[level - 1], words.size());
            for (Word word : words) {
                assertEquals(word.hanzi, level, word.level);
                assertFalse(word.hanzi, word.meaning.isEmpty());
                assertEquals(word.hanzi, word.hanzi.length(), word.syllableList().length);
                assertTrue(word.hanzi, TestAssets.file("audio/" + word.id + ".ogg").exists());
            }
        }
    }

    // The tone curves use the syllables, the screen shows the pinyin. 嗯 is written ng, but said en.
    @Test
    public void syllablesMatchThePinyin() throws IOException {
        for (int level = 1; level <= COUNTS.length; level++) {
            for (Word word : TestAssets.readLevel(level)) {
                if (!word.hanzi.equals("嗯")) {
                    assertEquals(word.hanzi, word.plain, word.syllables.replaceAll("[0-9 ]", ""));
                }
            }
        }
    }

    @Test(expected = IOException.class)
    public void damagedListIsRefused() throws IOException {
        WordJson.readList("{broken", TestAssets.read("glossary.json"));
    }

    @Test(expected = IOException.class)
    public void unknownWordIsRefused() throws IOException {
        WordJson.readList("[{\"id\":9999,\"hanzi\":\"x\",\"pinyin\":\"x\"}]",
                TestAssets.read("glossary.json"));
    }
}

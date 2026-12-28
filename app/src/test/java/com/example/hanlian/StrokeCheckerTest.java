package com.example.hanlian;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

import com.example.hanlian.logic.StrokeChecker;
import com.example.hanlian.model.HanziStrokes;
import com.example.hanlian.model.Word;

import org.junit.Test;

import java.io.IOException;
import java.util.HashSet;
import java.util.Set;

public class StrokeCheckerTest {
    @Test
    public void exactWritingOfEveryCharacterIsRight() throws IOException {
        Set<Character> characters = new HashSet<>();
        for (int level = 1; level <= 6; level++) {
            for (Word word : TestAssets.readLevel(level)) {
                for (char character : word.hanzi.toCharArray()) {
                    characters.add(character);
                }
            }
        }
        assertEquals(1940, characters.size());
        for (char character : characters) {
            HanziStrokes data = TestAssets.readStrokes(character);
            assertTrue(data.strokes.length > 0);
            assertEquals(data.strokes.length, data.medians.length);
            for (int i = 0; i < data.medians.length; i++) {
                assertEquals(String.valueOf(character), i,
                        StrokeChecker.check(data.medians[i], data.medians, i));
            }
        }
    }

    // 十 is written with the horizontal stroke first
    @Test
    public void wrongOrderTellsWhichStrokeWasWritten() throws IOException {
        float[][][] ten = TestAssets.readStrokes('十').medians;
        assertEquals(1, StrokeChecker.check(ten[1], ten, 0));
    }

    @Test
    public void strokeFromTheWrongEndIsBackwards() throws IOException {
        float[][][] ten = TestAssets.readStrokes('十').medians;
        float[][] turned = new float[ten[0].length][];
        for (int i = 0; i < turned.length; i++) {
            turned[i] = ten[0][turned.length - 1 - i];
        }
        assertEquals(StrokeChecker.BACKWARDS, StrokeChecker.check(turned, ten, 0));
    }

    @Test
    public void lineInTheCornerIsUnclear() throws IOException {
        float[][][] ten = TestAssets.readStrokes('十').medians;
        float[][] corner = {{0, 900}, {60, 880}};
        assertEquals(StrokeChecker.UNCLEAR, StrokeChecker.check(corner, ten, 0));
    }
}

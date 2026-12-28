package com.example.hanlian;

import static org.junit.Assert.assertEquals;

import com.example.hanlian.logic.Pinyin;

import org.junit.Test;

public class PinyinTest {
    @Test
    public void lastNumberIsTheTone() {
        assertEquals(2, Pinyin.toneOf("chang2"));
    }

    @Test
    public void searchTextMayHaveTonesAndSpaces() {
        assertEquals("changcheng", Pinyin.simplify("Cháng chéng"));
        assertEquals("lvse", Pinyin.simplify("lǜsè"));
        assertEquals("nver", Pinyin.simplify("nü'ér"));
        assertEquals("", Pinyin.simplify("长城"));
    }
}

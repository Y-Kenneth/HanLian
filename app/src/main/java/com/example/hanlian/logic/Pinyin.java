package com.example.hanlian.logic;

import java.text.Normalizer;
import java.util.Locale;

public class Pinyin {
    private Pinyin() {
    }

    public static int toneOf(String syllable) {
        return syllable.charAt(syllable.length() - 1) - '0';
    }

    // "Lǜ sè" -> "lvse", so a word is found with or without tones
    public static String simplify(String text) {
        String letters = Normalizer.normalize(text.toLowerCase(Locale.US), Normalizer.Form.NFD);
        return letters.replace("u\u0308", "v").replaceAll("[^a-z]", "");
    }
}

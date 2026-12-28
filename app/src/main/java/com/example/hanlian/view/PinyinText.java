package com.example.hanlian.view;

import android.graphics.Color;
import android.text.SpannableStringBuilder;
import android.text.Spanned;
import android.text.style.BackgroundColorSpan;

import java.util.ArrayList;
import java.util.List;

// Reads texts like "我[wǒ]喝[hē]茶[chá]。" The texts of the higher levels have no pinyin.
public class PinyinText {
    public static final String BLANK = "（　）";
    // A longer answer goes over several lines, a span can not do that
    private static final int LONGEST_SPAN = 6;

    private PinyinText() {
    }

    public static CharSequence of(String text) {
        SpannableStringBuilder result = new SpannableStringBuilder();
        for (int i = 0; i < text.length(); i++) {
            int start = result.length();
            result.append(text.charAt(i));
            if (i + 1 < text.length() && text.charAt(i + 1) == '[') {
                int end = text.indexOf(']', i);
                String[] hanzi = {text.substring(i, i + 1)};
                String[] pinyin = {text.substring(i + 2, end)};
                result.setSpan(new PinyinSpan(hanzi, pinyin), start, start + 1,
                        Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
                i = end;
            }
        }
        return result;
    }

    // Puts the answer in the blank of the sentence. An empty answer leaves only the line.
    public static CharSequence of(String text, String answer, int fill, int line) {
        int place = text.indexOf(BLANK);
        if (place < 0) {
            return of(text);
        }
        SpannableStringBuilder result = new SpannableStringBuilder(of(text.substring(0, place)));
        int start = result.length();
        String plain = answer.replaceAll("\\[.*?]", "");
        if (plain.length() > LONGEST_SPAN) {
            result.append(answer);
            result.setSpan(new BackgroundColorSpan(fill), start, result.length(),
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        } else {
            result.append(BLANK);
            PinyinSpan span = createSpan(answer);
            span.setBlank(answer.isEmpty() ? Color.TRANSPARENT : fill, line);
            result.setSpan(span, start, result.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        }
        return result.append(of(text.substring(place + BLANK.length())));
    }

    private static PinyinSpan createSpan(String text) {
        List<String> hanzi = new ArrayList<>();
        List<String> pinyin = new ArrayList<>();
        int i = 0;
        while (i < text.length()) {
            hanzi.add(text.charAt(i) == '[' ? "" : text.substring(i, i + 1));
            int open = text.charAt(i) == '[' ? i : i + 1;
            if (open < text.length() && text.charAt(open) == '[') {
                int end = text.indexOf(']', open);
                pinyin.add(text.substring(open + 1, end));
                i = end + 1;
            } else {
                pinyin.add("");
                i++;
            }
        }
        return new PinyinSpan(hanzi.toArray(new String[0]), pinyin.toArray(new String[0]));
    }
}

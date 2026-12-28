package com.example.hanlian.logic;

import com.example.hanlian.model.Book;
import com.example.hanlian.model.Question;
import com.google.gson.Gson;

public class AnswerChecker {
    private AnswerChecker() {
    }

    // Only a written character needs the middle lines of its strokes
    public static int check(Question question, String answer, float[][][] medians) {
        if (question.isFree()) {
            return Book.COMPARE;
        }
        if (answer == null || answer.isEmpty()) {
            return Book.EMPTY;
        }
        boolean right;
        if (question.order != null) {
            right = answer.equals(join(question.order));
        } else if (question.countChoices() > 0) {
            right = answer.equals(String.valueOf(question.answer));
        } else {
            right = isWritten(new Gson().fromJson(answer, float[][][].class), medians);
        }
        return right ? Book.RIGHT : Book.WRONG;
    }

    public static String join(int[] order) {
        StringBuilder text = new StringBuilder();
        for (int number : order) {
            if (text.length() > 0) {
                text.append(',');
            }
            text.append(number);
        }
        return text.toString();
    }

    // Every stroke must be there, in the right order and direction
    private static boolean isWritten(float[][][] lines, float[][][] medians) {
        if (lines.length != medians.length) {
            return false;
        }
        for (int i = 0; i < lines.length; i++) {
            if (StrokeChecker.check(lines[i], medians, i) != i) {
                return false;
            }
        }
        return true;
    }
}

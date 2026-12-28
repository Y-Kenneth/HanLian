package com.example.hanlian.logic;

import com.example.hanlian.model.Book;

// Every section that can be checked gives up to 100 points, like the real test
public class Score {
    public static final int NOT_SCORED = -1;
    public static final int KEEP_GOING = 0;
    public static final int PASSED = 1;
    public static final int EXCELLENT = 2;

    public final int[] sections = new int[3];
    public int total;
    public int max;
    public int right;
    public int wrong;
    public int empty;

    public Score(Book book) {
        for (int i = 0; i < sections.length; i++) {
            int rightBefore = right;
            int scored = 0;
            for (int j = book.startOf(i); j < book.startOf(i + 1); j++) {
                if (book.states[j] == Book.COMPARE) {
                    continue;
                }
                scored++;
                if (book.states[j] == Book.RIGHT) {
                    right++;
                } else if (book.states[j] == Book.WRONG) {
                    wrong++;
                } else {
                    empty++;
                }
            }
            sections[i] = NOT_SCORED;
            if (scored > 0) {
                sections[i] = Math.round(100f * (right - rightBefore) / scored);
                total += sections[i];
                max += 100;
            }
        }
    }

    public int getGrade() {
        if (total * 10 >= max * 9) {
            return EXCELLENT;
        }
        return total * 10 >= max * 6 ? PASSED : KEEP_GOING;
    }
}

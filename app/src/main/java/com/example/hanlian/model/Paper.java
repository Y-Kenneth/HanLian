package com.example.hanlian.model;

// An open workbook with the answers of the user
public class Paper {
    public Book book;
    public Question[] questions;
    // The number of the choice, the order "2,0,1", the written lines or a text
    public String[] answers;

    public boolean isFilled(int position) {
        String answer = answers[position];
        if (answer == null || answer.trim().isEmpty()) {
            return false;
        }
        Question question = questions[position];
        return question.order == null || answer.split(",").length == question.order.length;
    }

    public int countEmpty() {
        int count = 0;
        for (int i = 0; i < questions.length; i++) {
            if (!isFilled(i)) {
                count++;
            }
        }
        return count;
    }
}

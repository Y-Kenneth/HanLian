package com.example.hanlian.model;

// One question of a workbook. The parts that a question does not need stay null.
public class Question {
    public static final String LISTENING = "L";
    public static final String READING = "R";
    public static final String WRITING = "W";

    public String section;
    public int part;
    public String guide;
    public String text;
    public String question;

    // One of three or four answers
    public String[] options;
    public String[] pictures;
    public int answer;

    // The numbers of the paragraphs in their right order
    public String[] paragraphs;
    public int[] order;

    // A character to write, or a character without some of its strokes
    public String character;
    public String pinyin;
    public int[] missing;

    // A text to write
    public String word;
    public String picture;
    public String[] story;
    public String topic;
    public int least;
    public String[] models;

    // The times are in milliseconds
    public String sound;
    public int length;
    public int[] wave;
    public Line[] lines;

    public static class Line {
        public String speaker;
        public String text;
        public int start;
    }

    public boolean isListening() {
        return section.equals(LISTENING);
    }

    public int countChoices() {
        if (pictures != null) {
            return pictures.length;
        }
        return options == null ? 0 : options.length;
    }

    // The user compares a text with good answers, so it has no score
    public boolean isFree() {
        return models != null;
    }
}

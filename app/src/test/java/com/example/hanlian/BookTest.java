package com.example.hanlian;

import static org.junit.Assert.assertArrayEquals;
import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import com.example.hanlian.logic.AnswerChecker;
import com.example.hanlian.logic.Score;
import com.example.hanlian.model.Book;
import com.example.hanlian.model.HanziStrokes;
import com.example.hanlian.model.Question;
import com.google.gson.Gson;

import org.junit.Test;

import java.io.File;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.zip.ZipFile;

public class BookTest {
    private static final Gson GSON = new Gson();

    // Listening, reading and writing of every HSK level
    private static final int[][] SIZES = {{20, 20, 0}, {25, 25, 10}, {30, 30, 10},
            {32, 32, 6}, {35, 35, 2}, {40, 40, 2}};

    @Test
    public void everyWorkbookIsComplete() throws IOException {
        for (Book book : readBooks()) {
            ZipFile zip = new ZipFile(TestAssets.file("books/" + book.fileName() + ".zip"));
            Question[] questions = readQuestions(zip);
            int[] size = SIZES[book.level - 1];
            assertArrayEquals(size, new int[]{book.listening, book.reading, book.writing});
            assertEquals(book.countQuestions(), questions.length);
            assertEquals(book.listening + 1, zip.size());
            for (int i = 0; i < questions.length; i++) {
                String name = book.fileName() + " question " + (i + 1);
                checkQuestion(name, questions[i]);
                assertEquals(name, i < book.listening, questions[i].isListening());
                if (questions[i].isListening()) {
                    assertNotNull(name, zip.getEntry(questions[i].sound));
                }
            }
            zip.close();
        }
    }

    private void checkQuestion(String name, Question question) {
        assertNotNull(name, question.guide);
        if (question.isListening()) {
            assertEquals(name, 64, question.wave.length);
            int before = -1;
            for (Question.Line line : question.lines) {
                assertTrue(name, line.start > before && line.start < question.length);
                before = line.start;
            }
        }
        if (question.countChoices() > 0) {
            assertTrue(name, question.answer < question.countChoices());
        } else if (question.order != null) {
            assertEquals(name, question.order.length, question.paragraphs.length);
        } else if (question.isFree()) {
            assertTrue(name, question.models.length > 1);
        } else {
            assertTrue(name, strokeFile(question.character).exists());
        }
        if (question.pictures != null) {
            for (String picture : question.pictures) {
                assertTrue(picture, pictureFile(picture).exists());
            }
        }
    }

    // The middle lines of a character are the best writing of it
    @Test
    public void rightAnswersAreAccepted() throws IOException {
        for (Book book : readBooks()) {
            ZipFile zip = new ZipFile(TestAssets.file("books/" + book.fileName() + ".zip"));
            Question[] questions = readQuestions(zip);
            zip.close();
            book.states = new int[questions.length];
            for (int i = 0; i < questions.length; i++) {
                book.states[i] = checkRight(questions[i]);
                assertEquals(questions[i].isFree() ? Book.COMPARE : Book.RIGHT, book.states[i]);
            }
            Score score = new Score(book);
            assertEquals(score.max, score.total);
            assertEquals(Score.EXCELLENT, score.getGrade());
            assertEquals(0, score.wrong + score.empty);
        }
    }

    private int checkRight(Question question) throws IOException {
        if (question.isFree()) {
            return AnswerChecker.check(question, "", null);
        }
        if (question.order != null) {
            return AnswerChecker.check(question, AnswerChecker.join(question.order), null);
        }
        if (question.countChoices() > 0) {
            return AnswerChecker.check(question, String.valueOf(question.answer), null);
        }
        float[][][] medians = readStrokes(question.character);
        assertEquals(Book.EMPTY, AnswerChecker.check(question, "", medians));
        if (medians.length > 1) {
            float[][][] unfinished = Arrays.copyOf(medians, medians.length - 1);
            assertEquals(Book.WRONG,
                    AnswerChecker.check(question, GSON.toJson(unfinished), medians));
        }
        return AnswerChecker.check(question, GSON.toJson(medians), medians);
    }

    @Test
    public void scoreCountsEverySection() {
        Book book = new Book();
        book.listening = 4;
        book.reading = 2;
        book.writing = 1;
        book.states = new int[]{Book.RIGHT, Book.RIGHT, Book.RIGHT, Book.WRONG,
                Book.RIGHT, Book.EMPTY, Book.COMPARE};
        Score score = new Score(book);
        assertArrayEquals(new int[]{75, 50, Score.NOT_SCORED}, score.sections);
        assertEquals(125, score.total);
        assertEquals(200, score.max);
        assertEquals(4, score.right);
        assertEquals(1, score.wrong);
        assertEquals(1, score.empty);
        assertEquals(Score.PASSED, score.getGrade());
    }

    private Book[] readBooks() throws IOException {
        Book[] books = GSON.fromJson(TestAssets.read("books/books.json"), Book[].class);
        assertFalse(books.length == 0);
        return books;
    }

    private Question[] readQuestions(ZipFile zip) throws IOException {
        return GSON.fromJson(new InputStreamReader(
                zip.getInputStream(zip.getEntry("questions.json")),
                StandardCharsets.UTF_8), Question[].class);
    }

    private File strokeFile(String character) {
        return TestAssets.file("strokes/" + Integer.toHexString(character.charAt(0)) + ".json");
    }

    private float[][][] readStrokes(String character) throws IOException {
        return GSON.fromJson(TestAssets.read("strokes/"
                + Integer.toHexString(character.charAt(0)) + ".json"), HanziStrokes.class).medians;
    }

    private File pictureFile(String name) {
        return TestAssets.file("../res/drawable/pic_" + name + ".xml");
    }
}

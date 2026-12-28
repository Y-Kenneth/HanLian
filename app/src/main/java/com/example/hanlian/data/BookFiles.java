package com.example.hanlian.data;

import android.content.Context;

import com.example.hanlian.model.Book;
import com.example.hanlian.model.Question;
import com.google.gson.Gson;
import com.google.gson.JsonParseException;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.zip.ZipEntry;
import java.util.zip.ZipInputStream;

// The questions and sounds of the workbooks, every workbook has its own folder
public class BookFiles {
    public interface OnFileListener {
        void onFile(int count);
    }

    private static final String QUESTIONS = "questions.json";

    private final File root;

    public BookFiles(Context context) {
        root = new File(context.getFilesDir(), "books");
    }

    public boolean isReady(Book book) {
        return folder(book).exists();
    }

    public File getSound(Book book, Question question) {
        return new File(folder(book), question.sound);
    }

    public Question[] readQuestions(Book book) throws IOException {
        byte[] bytes = Files.readAllBytes(new File(folder(book), QUESTIONS).toPath());
        try {
            return new Gson().fromJson(new String(bytes, StandardCharsets.UTF_8),
                    Question[].class);
        } catch (JsonParseException e) {
            throw new IOException("the questions are damaged");
        }
    }

    // A stopped download must not look like a finished one, so the folder gets its name last
    public void unzip(Book book, InputStream in, OnFileListener listener) throws IOException {
        File part = new File(root, book.fileName() + ".part");
        delete(part);
        if (!part.mkdirs()) {
            throw new IOException("no space for the workbook");
        }
        ZipInputStream zip = new ZipInputStream(in);
        int count = 0;
        ZipEntry entry;
        while ((entry = zip.getNextEntry()) != null) {
            writeFile(new File(part, new File(entry.getName()).getName()), zip);
            count++;
            listener.onFile(count);
        }
        if (count != book.listening + 1 || !part.renameTo(folder(book))) {
            throw new IOException("the workbook is not complete");
        }
    }

    private File folder(Book book) {
        return new File(root, book.fileName());
    }

    private void writeFile(File file, InputStream in) throws IOException {
        FileOutputStream out = new FileOutputStream(file);
        try {
            byte[] buffer = new byte[8192];
            int length;
            while ((length = in.read(buffer)) != -1) {
                out.write(buffer, 0, length);
            }
        } finally {
            out.close();
        }
    }

    private void delete(File folder) {
        File[] files = folder.listFiles();
        if (files != null) {
            for (File file : files) {
                file.delete();
            }
        }
        folder.delete();
    }
}

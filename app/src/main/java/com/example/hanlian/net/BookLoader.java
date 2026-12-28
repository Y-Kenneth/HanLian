package com.example.hanlian.net;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;

import com.example.hanlian.data.AssetText;
import com.example.hanlian.data.BookDao;
import com.example.hanlian.data.BookFiles;
import com.example.hanlian.model.Book;
import com.google.gson.Gson;
import com.google.gson.JsonParseException;

import java.io.IOException;
import java.io.InputStream;

import okhttp3.Response;

// Gets the list of the workbooks and the zip file of a workbook
public class BookLoader {
    public interface OnLoadListener {
        void onProgress(int percent);

        void onFinish(boolean success);
    }

    private static final String ADDRESS =
            "gh/Y-Kenneth/HanLian@main/app/src/main/assets/books/";
    private static final String LIST = "books.json";

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Context context;

    public BookLoader(Context context) {
        this.context = context;
    }

    // New workbooks appear without a new version of the app
    public void loadList(final BookDao dao) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                try {
                    dao.saveList(readList(AssetText.read(context, "books/" + LIST)));
                } catch (IOException e) {
                    throw new IllegalStateException("the list of workbooks is missing", e);
                }
                for (String host : Network.HOSTS) {
                    try {
                        dao.saveList(readList(Network.readText(host + ADDRESS + LIST)));
                        return;
                    } catch (IOException e) {
                        // The next host has the same list
                    }
                }
            }
        }).start();
    }

    private Book[] readList(String json) throws IOException {
        try {
            Book[] books = new Gson().fromJson(json, Book[].class);
            if (books == null) {
                throw new IOException("the list is empty");
            }
            return books;
        } catch (JsonParseException e) {
            throw new IOException("the list is damaged");
        }
    }

    public void load(final Book book, final OnLoadListener listener) {
        new Thread(new Runnable() {
            @Override
            public void run() {
                boolean success = copy(book, listener) || download(book, listener);
                sendFinish(success, listener);
            }
        }).start();
    }

    private boolean download(Book book, OnLoadListener listener) {
        for (String host : Network.HOSTS) {
            try {
                Response response = Network.open(host + ADDRESS + book.fileName() + ".zip");
                try {
                    unzip(book, response.body().byteStream(), listener);
                    return true;
                } finally {
                    response.close();
                }
            } catch (IOException e) {
                // The next host has the same file
            }
        }
        return false;
    }

    // The first workbooks also come with the app
    private boolean copy(Book book, OnLoadListener listener) {
        try {
            InputStream in = context.getAssets().open("books/" + book.fileName() + ".zip");
            try {
                unzip(book, in, listener);
                return true;
            } finally {
                in.close();
            }
        } catch (IOException e) {
            return false;
        }
    }

    private void unzip(final Book book, InputStream in, final OnLoadListener listener)
            throws IOException {
        new BookFiles(context).unzip(book, in, new BookFiles.OnFileListener() {
            @Override
            public void onFile(int count) {
                sendProgress(count * 100 / (book.listening + 1), listener);
            }
        });
    }

    private void sendProgress(final int percent, final OnLoadListener listener) {
        handler.post(new Runnable() {
            @Override
            public void run() {
                listener.onProgress(percent);
            }
        });
    }

    private void sendFinish(final boolean success, final OnLoadListener listener) {
        handler.post(new Runnable() {
            @Override
            public void run() {
                listener.onFinish(success);
            }
        });
    }
}

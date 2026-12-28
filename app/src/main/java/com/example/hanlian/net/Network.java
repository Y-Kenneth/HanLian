package com.example.hanlian.net;

import java.io.IOException;
import java.util.concurrent.TimeUnit;

import okhttp3.OkHttpClient;
import okhttp3.Request;
import okhttp3.Response;

// The files are public, several hosts serve the same copy
public class Network {
    public static final String[] HOSTS = {
            "https://cdn.jsdelivr.net/",
            "https://fastly.jsdelivr.net/",
            "https://gcore.jsdelivr.net/",
            "https://testingcf.jsdelivr.net/"};

    // The lists are small and also inside the app, so nobody waits long for them
    private static final OkHttpClient CLIENT = new OkHttpClient.Builder()
            .callTimeout(3, TimeUnit.SECONDS)
            .build();

    private Network() {
    }

    public static String readText(String url) throws IOException {
        Request request = new Request.Builder().url(url).build();
        Response response = CLIENT.newCall(request).execute();
        try {
            if (!response.isSuccessful()) {
                throw new IOException("HTTP " + response.code());
            }
            return response.body().string();
        } finally {
            response.close();
        }
    }
}

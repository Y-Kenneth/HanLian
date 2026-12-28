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

    private static final OkHttpClient CLIENT = new OkHttpClient.Builder()
            .connectTimeout(4, TimeUnit.SECONDS)
            .readTimeout(8, TimeUnit.SECONDS)
            .build();
    // The lists are small and also inside the app, so nobody waits long for them
    private static final OkHttpClient TEXT_CLIENT = CLIENT.newBuilder()
            .callTimeout(3, TimeUnit.SECONDS)
            .build();

    private Network() {
    }

    // The caller closes the response
    public static Response open(String url) throws IOException {
        return open(CLIENT, url);
    }

    private static Response open(OkHttpClient client, String url) throws IOException {
        Request request = new Request.Builder().url(url).build();
        Response response = client.newCall(request).execute();
        if (!response.isSuccessful()) {
            response.close();
            throw new IOException("HTTP " + response.code());
        }
        return response;
    }

    public static String readText(String url) throws IOException {
        Response response = open(TEXT_CLIENT, url);
        try {
            return response.body().string();
        } finally {
            response.close();
        }
    }
}

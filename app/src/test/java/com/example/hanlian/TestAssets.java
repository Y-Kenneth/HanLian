package com.example.hanlian;

import com.example.hanlian.data.WordJson;
import com.example.hanlian.model.HanziStrokes;
import com.example.hanlian.model.Word;
import com.google.gson.Gson;

import java.io.File;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.util.List;

// The tests read the same files as the app
class TestAssets {
    static File file(String name) {
        return new File("src/main/assets", name);
    }

    static String read(String name) throws IOException {
        return new String(Files.readAllBytes(file(name).toPath()), StandardCharsets.UTF_8);
    }

    static List<Word> readLevel(int level) throws IOException {
        return WordJson.readList(read("words/hsk" + level + ".json"), read("glossary.json"));
    }

    static HanziStrokes readStrokes(char character) throws IOException {
        return new Gson().fromJson(read("strokes/" + Integer.toHexString(character) + ".json"),
                HanziStrokes.class);
    }
}

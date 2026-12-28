package com.example.hanlian.data;

import android.content.Context;

import com.example.hanlian.model.HanziStrokes;
import com.google.gson.Gson;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

// One file for every character, named after its Unicode number
public class StrokeFiles {
    private StrokeFiles() {
    }

    public static List<HanziStrokes> read(Context context, String hanzi) throws IOException {
        List<HanziStrokes> list = new ArrayList<>();
        for (int i = 0; i < hanzi.length(); i++) {
            String path = "strokes/" + Integer.toHexString(hanzi.charAt(i)) + ".json";
            list.add(new Gson().fromJson(AssetText.read(context, path), HanziStrokes.class));
        }
        return list;
    }
}

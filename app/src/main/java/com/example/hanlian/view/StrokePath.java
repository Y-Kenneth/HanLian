package com.example.hanlian.view;

import android.graphics.Path;

// Reads the outline text of the stroke files. They only use M, L, Q, C and Z.
public class StrokePath {
    private StrokePath() {
    }

    public static Path parse(String text) {
        Path path = new Path();
        String[] t = text.trim().split("\\s+");
        int i = 0;
        while (i < t.length) {
            String command = t[i];
            if (command.equals("M")) {
                path.moveTo(number(t, i + 1), number(t, i + 2));
                i += 3;
            } else if (command.equals("L")) {
                path.lineTo(number(t, i + 1), number(t, i + 2));
                i += 3;
            } else if (command.equals("Q")) {
                path.quadTo(number(t, i + 1), number(t, i + 2),
                        number(t, i + 3), number(t, i + 4));
                i += 5;
            } else if (command.equals("C")) {
                path.cubicTo(number(t, i + 1), number(t, i + 2),
                        number(t, i + 3), number(t, i + 4),
                        number(t, i + 5), number(t, i + 6));
                i += 7;
            } else {
                path.close();
                i++;
            }
        }
        return path;
    }

    private static float number(String[] t, int i) {
        return Float.parseFloat(t[i]);
    }
}

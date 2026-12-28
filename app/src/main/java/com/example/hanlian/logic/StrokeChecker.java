package com.example.hanlian.logic;

// Compares a line of the finger with the middle lines of a character (1024 x 1024 square)
public class StrokeChecker {
    public static final int BACKWARDS = -1;
    public static final int UNCLEAR = -2;

    private static final int POINTS = 24;
    private static final float MAX_DISTANCE = 190;
    // A later stroke must be clearly closer before the order counts as wrong
    private static final float ADVANTAGE = 45;

    private StrokeChecker() {
    }

    // Returns the number of the stroke that was written, BACKWARDS or UNCLEAR
    public static int check(float[][] line, float[][][] medians, int next) {
        float[][] finger = divide(line);
        float[][] expected = divide(medians[next]);
        float own = distance(finger, expected, false);
        int closest = next;
        float shortest = own - ADVANTAGE;
        for (int i = next + 1; i < medians.length; i++) {
            float distance = distance(finger, divide(medians[i]), false);
            if (distance < shortest) {
                shortest = distance;
                closest = i;
            }
        }
        if (closest != next && shortest <= MAX_DISTANCE) {
            return closest;
        }
        float backwards = distance(finger, expected, true);
        if (backwards < own && backwards <= MAX_DISTANCE) {
            return BACKWARDS;
        }
        return own <= MAX_DISTANCE ? next : UNCLEAR;
    }

    // The average distance between the points of two lines
    private static float distance(float[][] a, float[][] b, boolean backwards) {
        float sum = 0;
        for (int i = 0; i < POINTS; i++) {
            sum += length(a[i], b[backwards ? POINTS - 1 - i : i]);
        }
        return sum / POINTS;
    }

    // Puts the same number of points on every line, with equal steps between them
    private static float[][] divide(float[][] line) {
        float total = 0;
        for (int i = 1; i < line.length; i++) {
            total += length(line[i - 1], line[i]);
        }
        float[][] result = new float[POINTS][2];
        int from = 0;
        float passed = 0;
        for (int i = 0; i < POINTS; i++) {
            float target = total * i / (POINTS - 1);
            while (from < line.length - 2 && passed + length(line[from], line[from + 1]) < target) {
                passed += length(line[from], line[from + 1]);
                from++;
            }
            float[] start = line[from];
            float[] end = line[Math.min(from + 1, line.length - 1)];
            float step = length(start, end);
            float part = step == 0 ? 0 : Math.min(1, (target - passed) / step);
            result[i][0] = start[0] + (end[0] - start[0]) * part;
            result[i][1] = start[1] + (end[1] - start[1]) * part;
        }
        return result;
    }

    private static float length(float[] a, float[] b) {
        return (float) Math.hypot(a[0] - b[0], a[1] - b[1]);
    }
}

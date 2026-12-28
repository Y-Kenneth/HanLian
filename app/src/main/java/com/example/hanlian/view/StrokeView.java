package com.example.hanlian.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.os.Handler;
import android.os.Looper;
import android.util.AttributeSet;
import android.view.View;

import androidx.core.content.ContextCompat;

import com.example.hanlian.R;
import com.example.hanlian.data.StrokeFiles;
import com.example.hanlian.model.HanziStrokes;

import com.google.android.material.color.MaterialColors;

import java.io.IOException;
import java.util.ArrayList;
import java.util.List;

// Draws a word with the brush strokes of the stroke files and shows how it is written
public class StrokeView extends View {
    protected static final float DATA_SIZE = 1024f;
    protected static final float DATA_TOP = 900f;
    private static final int FRAME_TIME = 16;
    private static final int STROKE_PAUSE = 250;
    private static final int END_PAUSE = 900;
    private static final float STEP = 18f;
    private static final float BRUSH = 200f;

    private final Handler handler = new Handler(Looper.getMainLooper());
    protected final Paint inkPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    protected final Paint ghostPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint accentPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint brushPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final PathMeasure measure = new PathMeasure();
    private final Path brushPath = new Path();

    // All strokes of the word one after another, places has the character they belong to
    protected final List<Path> outlines = new ArrayList<>();
    private final List<Path> middleLines = new ArrayList<>();
    private final List<Integer> places = new ArrayList<>();

    protected float left;
    protected float top;
    protected float size;
    private String hanzi = "";
    private boolean playing;
    private int stroke;
    private float drawn;
    // The first strokes can have another colour
    private int accentStrokes;
    private int accentColor;
    private boolean writeWhenRead;

    private final Runnable frame = new Runnable() {
        @Override
        public void run() {
            if (stroke == middleLines.size()) {
                stopAnimation();
                return;
            }
            drawn += STEP;
            measure.setPath(middleLines.get(stroke), false);
            int wait = FRAME_TIME;
            if (drawn >= measure.getLength()) {
                stroke++;
                drawn = 0;
                wait = stroke == middleLines.size() ? END_PAUSE : STROKE_PAUSE;
            }
            invalidate();
            handler.postDelayed(this, wait);
        }
    };

    public StrokeView(Context context, AttributeSet attrs) {
        super(context, attrs);
        ghostPaint.setColor(ContextCompat.getColor(context, R.color.ghost));
        brushPaint.setStyle(Paint.Style.STROKE);
        brushPaint.setStrokeCap(Paint.Cap.ROUND);
        brushPaint.setStrokeJoin(Paint.Join.ROUND);
        brushPaint.setStrokeWidth(BRUSH);
        setInk(MaterialColors.getColor(this, com.google.android.material.R.attr.colorOnSurface));
    }

    public void setInk(int color) {
        inkPaint.setColor(color);
        invalidate();
    }

    public void setGhost(int color) {
        ghostPaint.setColor(color);
        invalidate();
    }

    public void setAccent(int strokes, int color) {
        accentStrokes = strokes;
        accentColor = color;
    }

    // Shows the word and writes it as soon as the strokes are read
    public void writeHanzi(String text) {
        showHanzi(text);
        writeWhenRead = true;
    }

    // Shows the word at one moment of the writing, from 0 to 1
    public void setWritten(float part) {
        float total = 0;
        for (Path line : middleLines) {
            measure.setPath(line, false);
            total += measure.getLength();
        }
        playing = true;
        stroke = 0;
        drawn = total * part;
        while (stroke < middleLines.size()) {
            measure.setPath(middleLines.get(stroke), false);
            if (drawn < measure.getLength()) {
                break;
            }
            drawn -= measure.getLength();
            stroke++;
        }
        invalidate();
    }

    // The place stays empty until the strokes are read
    public void showHanzi(final String text) {
        hanzi = text;
        writeWhenRead = false;
        stopAnimation();
        outlines.clear();
        middleLines.clear();
        places.clear();
        setContentDescription(text);
        new Thread(new Runnable() {
            @Override
            public void run() {
                final List<HanziStrokes> result;
                try {
                    result = StrokeFiles.read(getContext(), text);
                } catch (IOException e) {
                    throw new IllegalStateException(text + " has no stroke file", e);
                }
                post(new Runnable() {
                    @Override
                    public void run() {
                        if (text.equals(hanzi) && outlines.isEmpty()) {
                            setStrokes(result);
                        }
                    }
                });
            }
        }).start();
    }

    protected void setStrokes(List<HanziStrokes> characters) {
        for (int i = 0; i < characters.size(); i++) {
            for (String outline : characters.get(i).strokes) {
                outlines.add(StrokePath.parse(outline));
                places.add(i);
            }
            for (float[][] points : characters.get(i).medians) {
                Path line = new Path();
                line.moveTo(points[0][0], points[0][1]);
                for (int j = 1; j < points.length; j++) {
                    line.lineTo(points[j][0], points[j][1]);
                }
                middleLines.add(line);
            }
        }
        invalidate();
        if (writeWhenRead) {
            playAnimation();
        }
    }

    public void playAnimation() {
        stopAnimation();
        playing = true;
        stroke = 0;
        drawn = 0;
        handler.post(frame);
    }

    public void stopAnimation() {
        handler.removeCallbacks(frame);
        playing = false;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (outlines.isEmpty()) {
            return;
        }
        size = Math.min(getHeight(), (float) getWidth() / hanzi.length());
        left = (getWidth() - size * hanzi.length()) / 2;
        top = (getHeight() - size) / 2;
        if (playing) {
            drawAnimation(canvas);
        } else {
            drawWord(canvas);
        }
    }

    protected void drawWord(Canvas canvas) {
        for (int i = 0; i < outlines.size(); i++) {
            drawStroke(canvas, i, paintOf(i));
        }
    }

    private Paint paintOf(int i) {
        accentPaint.setColor(accentColor);
        return i < accentStrokes ? accentPaint : inkPaint;
    }

    protected void drawStroke(Canvas canvas, int i, Paint paint) {
        canvas.save();
        moveToSquare(canvas, places.get(i));
        canvas.drawPath(outlines.get(i), paint);
        canvas.restore();
    }

    // The brush follows the middle line, the outline cuts it to the shape of the stroke
    private void drawAnimation(Canvas canvas) {
        for (int i = 0; i < outlines.size(); i++) {
            drawStroke(canvas, i, i < stroke ? paintOf(i) : ghostPaint);
        }
        if (stroke < outlines.size() && drawn > 0) {
            measure.setPath(middleLines.get(stroke), false);
            brushPath.reset();
            measure.getSegment(0, drawn, brushPath, true);
            canvas.save();
            moveToSquare(canvas, places.get(stroke));
            canvas.clipPath(outlines.get(stroke));
            brushPaint.setColor(paintOf(stroke).getColor());
            canvas.drawPath(brushPath, brushPaint);
            canvas.restore();
        }
    }

    // In the stroke files the y axis points up, on the screen it points down
    protected void moveToSquare(Canvas canvas, int place) {
        float scale = size / DATA_SIZE;
        canvas.translate(left + place * size, top + DATA_TOP * scale);
        canvas.scale(scale, -scale);
    }

    @Override
    protected void onDetachedFromWindow() {
        stopAnimation();
        super.onDetachedFromWindow();
    }
}

package com.example.hanlian.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.MotionEvent;

import androidx.core.content.ContextCompat;

import com.example.hanlian.R;
import com.example.hanlian.logic.StrokeChecker;
import com.example.hanlian.model.HanziStrokes;

import java.util.ArrayList;
import java.util.List;

// Empty paper for one character. Every stroke of the finger is checked.
public class TraceView extends StrokeView {
    public interface OnStrokeListener {
        // found is the number of the written stroke or a result of StrokeChecker
        void onStroke(int expected, int found);
    }

    private final Paint crossPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fingerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint donePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path finger = new Path();
    private final List<float[]> points = new ArrayList<>();

    private OnStrokeListener listener;
    private float[][][] medians = {};
    private int written;
    private boolean failed;
    private boolean ghostShown;
    private float lastX;
    private float lastY;

    public TraceView(Context context, AttributeSet attrs) {
        super(context, attrs);
        float density = getResources().getDisplayMetrics().density;
        donePaint.setColor(ContextCompat.getColor(context, R.color.primary));
        fingerPaint.setColor(ContextCompat.getColor(context, R.color.on_surface));
        fingerPaint.setStyle(Paint.Style.STROKE);
        fingerPaint.setStrokeCap(Paint.Cap.ROUND);
        fingerPaint.setStrokeJoin(Paint.Join.ROUND);
        fingerPaint.setStrokeWidth(13 * density);
        crossPaint.setStyle(Paint.Style.STROKE);
        crossPaint.setStrokeWidth(density);
        crossPaint.setColor(ContextCompat.getColor(context, R.color.outline));
        crossPaint.setPathEffect(new DashPathEffect(new float[]{5 * density, 5 * density}, 0));
    }

    public void setOnStrokeListener(OnStrokeListener listener) {
        this.listener = listener;
    }

    @Override
    public void showHanzi(String text) {
        medians = new float[0][][];
        restart();
        super.showHanzi(text);
        setContentDescription(getResources().getString(R.string.trace_area));
    }

    @Override
    protected void setStrokes(List<HanziStrokes> characters) {
        super.setStrokes(characters);
        medians = characters.get(0).medians;
    }

    public void restart() {
        stopAnimation();
        written = 0;
        failed = false;
        ghostShown = false;
        clearFinger();
    }

    public void setGhostShown(boolean shown) {
        ghostShown = shown;
        invalidate();
    }

    public boolean isGhostShown() {
        return ghostShown;
    }

    public int getStrokeCount() {
        return medians.length;
    }

    private void clearFinger() {
        finger.reset();
        points.clear();
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        float middleX = getWidth() / 2f;
        float middleY = getHeight() / 2f;
        canvas.drawLine(middleX, 0, middleX, getHeight(), crossPaint);
        canvas.drawLine(0, middleY, getWidth(), middleY, crossPaint);
        super.onDraw(canvas);
    }

    @Override
    protected void drawWord(Canvas canvas) {
        for (int i = 0; i < medians.length; i++) {
            if (written == medians.length) {
                drawStroke(canvas, i, donePaint);
            } else if (i < written && !failed) {
                drawStroke(canvas, i, inkPaint);
            } else if (i < written || ghostShown) {
                drawStroke(canvas, i, ghostPaint);
            }
        }
        canvas.drawPath(finger, fingerPaint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (medians.length == 0 || written == medians.length) {
            return super.onTouchEvent(event);
        }
        float x = event.getX();
        float y = event.getY();
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                stopAnimation();
                if (failed) {
                    failed = false;
                    written = 0;
                }
                clearFinger();
                finger.moveTo(x, y);
                // A short tap must leave a dot
                finger.lineTo(x + 0.1f, y);
                addPoint(x, y);
                return true;
            case MotionEvent.ACTION_MOVE:
                finger.quadTo(lastX, lastY, (x + lastX) / 2, (y + lastY) / 2);
                addPoint(x, y);
                invalidate();
                return true;
            case MotionEvent.ACTION_UP:
                addPoint(x, y);
                performClick();
                checkStroke();
                return true;
            default:
                return super.onTouchEvent(event);
        }
    }

    // Keeps the point in the numbers of the stroke files
    private void addPoint(float x, float y) {
        lastX = x;
        lastY = y;
        float scale = size / DATA_SIZE;
        points.add(new float[]{(x - left) / scale, DATA_TOP - (y - top) / scale});
    }

    private void checkStroke() {
        int expected = written;
        int found = StrokeChecker.check(points.toArray(new float[0][]), medians, expected);
        if (found == expected) {
            written++;
            clearFinger();
        } else if (found != StrokeChecker.UNCLEAR) {
            failed = true;
        }
        invalidate();
        listener.onStroke(expected, found);
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }
}

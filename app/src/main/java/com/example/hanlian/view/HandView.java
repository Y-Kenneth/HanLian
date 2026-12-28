package com.example.hanlian.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import com.google.android.material.color.MaterialColors;

import java.util.ArrayList;
import java.util.List;

// Paper for one character. It keeps the lines of the finger and does not judge them.
public class HandView extends View {
    public interface OnWriteListener {
        void onWrite();
    }

    private final Paint crossPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint inkPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    // The points use the numbers of the stroke files
    private final List<float[][]> lines = new ArrayList<>();
    private final List<float[]> points = new ArrayList<>();
    private OnWriteListener listener;
    private float left;
    private float top;
    private float size;

    public HandView(Context context, AttributeSet attrs) {
        super(context, attrs);
        float density = getResources().getDisplayMetrics().density;
        inkPaint.setColor(MaterialColors.getColor(this,
                com.google.android.material.R.attr.colorOnSurface));
        inkPaint.setStyle(Paint.Style.STROKE);
        inkPaint.setStrokeCap(Paint.Cap.ROUND);
        inkPaint.setStrokeJoin(Paint.Join.ROUND);
        crossPaint.setColor(MaterialColors.getColor(this,
                com.google.android.material.R.attr.colorOutline));
        crossPaint.setStyle(Paint.Style.STROKE);
        crossPaint.setStrokeWidth(density);
        crossPaint.setPathEffect(new DashPathEffect(new float[]{5 * density, 5 * density}, 0));
    }

    // Without a listener the paper is only for looking
    public void setOnWriteListener(OnWriteListener listener) {
        this.listener = listener;
    }

    public void setLines(float[][][] data) {
        lines.clear();
        for (float[][] line : data) {
            lines.add(line);
        }
        invalidate();
    }

    public float[][][] getLines() {
        return lines.toArray(new float[0][][]);
    }

    public void undo() {
        if (!lines.isEmpty()) {
            lines.remove(lines.size() - 1);
            changed();
        }
    }

    public void clear() {
        lines.clear();
        changed();
    }

    private void changed() {
        invalidate();
        listener.onWrite();
    }

    @Override
    protected void onSizeChanged(int width, int height, int oldWidth, int oldHeight) {
        super.onSizeChanged(width, height, oldWidth, oldHeight);
        size = Math.min(width, height);
        left = (width - size) / 2;
        top = (height - size) / 2;
        inkPaint.setStrokeWidth(size / 25);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        canvas.drawLine(getWidth() / 2f, 0, getWidth() / 2f, getHeight(), crossPaint);
        canvas.drawLine(0, getHeight() / 2f, getWidth(), getHeight() / 2f, crossPaint);
        for (float[][] line : lines) {
            drawLine(canvas, line);
        }
        if (!points.isEmpty()) {
            drawLine(canvas, points.toArray(new float[0][]));
        }
    }

    private void drawLine(Canvas canvas, float[][] line) {
        float scale = size / StrokeView.DATA_SIZE;
        Path path = new Path();
        for (int i = 0; i < line.length; i++) {
            float x = left + line[i][0] * scale;
            float y = top + (StrokeView.DATA_TOP - line[i][1]) * scale;
            if (i == 0) {
                path.moveTo(x, y);
            }
            // A short tap leaves a dot
            path.lineTo(x + 0.1f, y);
        }
        canvas.drawPath(path, inkPaint);
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (listener == null) {
            return super.onTouchEvent(event);
        }
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
                points.clear();
                addPoint(event);
                return true;
            case MotionEvent.ACTION_MOVE:
                addPoint(event);
                return true;
            case MotionEvent.ACTION_UP:
                addPoint(event);
                lines.add(points.toArray(new float[0][]));
                points.clear();
                performClick();
                changed();
                return true;
            case MotionEvent.ACTION_CANCEL:
                points.clear();
                invalidate();
                return true;
            default:
                return super.onTouchEvent(event);
        }
    }

    private void addPoint(MotionEvent event) {
        float scale = size / StrokeView.DATA_SIZE;
        points.add(new float[]{Math.round((event.getX() - left) / scale),
                Math.round(StrokeView.DATA_TOP - (event.getY() - top) / scale)});
        invalidate();
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }
}

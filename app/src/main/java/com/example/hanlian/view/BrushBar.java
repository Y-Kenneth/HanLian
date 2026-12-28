package com.example.hanlian.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.RectF;
import android.util.AttributeSet;

import androidx.core.content.ContextCompat;

import com.example.hanlian.R;

// The progress bar of the first screen, one long brush stroke
public class BrushBar extends StrokeView {
    private static final String ONE = "一";

    private float progress;

    public BrushBar(Context context, AttributeSet attrs) {
        super(context, attrs);
        setInk(ContextCompat.getColor(context, R.color.logo_blue));
        setGhost(ContextCompat.getColor(context, R.color.opening_line));
        showHanzi(ONE);
    }

    public void setProgress(float progress) {
        this.progress = progress;
        invalidate();
    }

    @Override
    protected void drawWord(Canvas canvas) {
        RectF bounds = new RectF();
        outlines.get(0).computeBounds(bounds, true);
        float scale = getWidth() / bounds.width();
        canvas.save();
        canvas.clipRect(0, 0, getWidth(), getHeight());
        canvas.translate(-bounds.left * scale, getHeight() / 2f + bounds.centerY() * scale);
        canvas.scale(scale, -scale);
        canvas.drawPath(outlines.get(0), ghostPaint);
        canvas.clipRect(bounds.left, bounds.top,
                bounds.left + bounds.width() * progress, bounds.bottom);
        canvas.drawPath(outlines.get(0), inkPaint);
        canvas.restore();
    }
}

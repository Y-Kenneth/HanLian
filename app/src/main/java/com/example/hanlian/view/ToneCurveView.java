package com.example.hanlian.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

import com.example.hanlian.logic.Pinyin;
import com.google.android.material.color.MaterialColors;

// Draws one line for every tone. The line rises and falls like the voice.
public class ToneCurveView extends View {
    // Pitch at the start, middle and end of tones 1 to 5, from 1 (low) to 5 (high)
    private static final float[][] PITCH = {
            {5, 5, 5}, {3, 3.7f, 5}, {2, 1.2f, 4}, {5, 3.7f, 1}, {3, 3, 3}};

    private final Paint curvePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float density;
    private int[] tones = {};

    public ToneCurveView(Context context, AttributeSet attrs) {
        super(context, attrs);
        density = getResources().getDisplayMetrics().density;
        curvePaint.setStyle(Paint.Style.STROKE);
        curvePaint.setStrokeWidth(3 * density);
        curvePaint.setColor(MaterialColors.getColor(this,
                com.google.android.material.R.attr.colorOnSurface));
    }

    public void setSyllables(String[] syllables) {
        tones = new int[syllables.length];
        for (int i = 0; i < syllables.length; i++) {
            tones[i] = Pinyin.toneOf(syllables[i]);
        }
        invalidate();
    }

    public void setColor(int color) {
        curvePaint.setColor(color);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (tones.length == 0) {
            return;
        }
        float gap = 10 * density;
        float width = (getWidth() - gap * (tones.length - 1)) / tones.length;
        for (int i = 0; i < tones.length; i++) {
            float left = i * (width + gap);
            if (tones[i] == 5) {
                // The neutral tone is short
                drawCurve(canvas, 5, left + width * 0.4f, left + width * 0.6f);
            } else {
                drawCurve(canvas, tones[i], left, left + width);
            }
        }
    }

    private void drawCurve(Canvas canvas, int tone, float left, float right) {
        float[] pitch = PITCH[tone - 1];
        float start = pitchY(pitch[0]);
        float middle = pitchY(pitch[1]);
        float end = pitchY(pitch[2]);
        Path path = new Path();
        path.moveTo(left, start);
        // This control point makes the curve pass through the middle pitch
        path.quadTo((left + right) / 2, 2 * middle - (start + end) / 2, right, end);
        canvas.drawPath(path, curvePaint);
    }

    private float pitchY(float pitch) {
        float margin = curvePaint.getStrokeWidth();
        return getHeight() - margin - (pitch - 1) / 4 * (getHeight() - 2 * margin);
    }
}

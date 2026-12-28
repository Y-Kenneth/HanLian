package com.example.hanlian.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import androidx.core.content.ContextCompat;

import com.example.hanlian.R;

// Four bars that move while the sound is on
public class SoundBarsView extends View {
    private static final float[] SPEEDS = {4.5f, 7f, 5.4f, 8.3f};

    private final Paint paint = new Paint();
    private boolean playing;

    public SoundBarsView(Context context, AttributeSet attrs) {
        super(context, attrs);
    }

    public void setPlaying(boolean playing) {
        this.playing = playing;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        paint.setColor(ContextCompat.getColor(getContext(),
                playing ? R.color.primary : R.color.ink_line));
        float step = (float) getWidth() / SPEEDS.length;
        double time = getDrawingTime() / 1000.0;
        for (int i = 0; i < SPEEDS.length; i++) {
            float part = 0.18f;
            if (playing) {
                part = 0.6f + 0.4f * (float) Math.sin(time * SPEEDS[i] * 2);
            }
            canvas.drawRect(i * step, getHeight() * (1 - part), i * step + step * 0.55f,
                    getHeight(), paint);
        }
        if (playing) {
            postInvalidateOnAnimation();
        }
    }
}

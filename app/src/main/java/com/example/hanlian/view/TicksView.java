package com.example.hanlian.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

import com.example.hanlian.model.Book;
import com.google.android.material.color.MaterialColors;

// One small bar for every question: open, answered, right or wrong
public class TicksView extends View {
    private static final int NOTHING = -1;

    private final Paint paint = new Paint();
    private final float density;
    private final int ink;
    private final int blue;
    private final int line;
    private int[] states = {};
    private int start;
    private int end;
    private int current = NOTHING;

    public TicksView(Context context, AttributeSet attrs) {
        super(context, attrs);
        density = getResources().getDisplayMetrics().density;
        ink = MaterialColors.getColor(this, com.google.android.material.R.attr.colorOnSurface);
        blue = MaterialColors.getColor(this, androidx.appcompat.R.attr.colorPrimary);
        line = MaterialColors.getColor(this,
                com.google.android.material.R.attr.colorOutlineVariant);
    }

    // The questions from start to end, end is not shown any more
    public void setStates(int[] states, int start, int end) {
        this.states = states;
        this.start = start;
        this.end = end;
        invalidate();
    }

    public void setCurrent(int current) {
        this.current = current;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (end <= start) {
            return;
        }
        float step = (float) getWidth() / (end - start);
        float gap = Math.min(3 * density, step * 0.3f);
        float height = current == NOTHING ? getHeight() : 6 * density;
        for (int i = start; i < end; i++) {
            float left = (i - start) * step;
            paint.setColor(colorOf(states[i]));
            drawBar(canvas, left, left + step - gap, height);
        }
        if (current != NOTHING) {
            float middle = (current - start + 0.5f) * step - gap / 2;
            float half = Math.max(2 * density, (step - gap) / 2);
            paint.setColor(blue);
            drawBar(canvas, middle - half, middle + half, 18 * density);
        }
    }

    private void drawBar(Canvas canvas, float left, float right, float height) {
        float top = (getHeight() - height) / 2;
        canvas.drawRect(left, top, right, top + height, paint);
    }

    private int colorOf(int state) {
        if (state == Book.RIGHT) {
            return blue;
        }
        return state == Book.FILLED || state == Book.WRONG ? ink : line;
    }
}

package com.example.hanlian.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.MotionEvent;
import android.view.View;

import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;

import com.example.hanlian.R;

// The alphabet at the edge of the word list. A touch or a drag jumps to a letter.
public class LetterIndexView extends View {
    public interface OnLetterListener {
        void onLetter(char letter);

        void onRelease();
    }

    // No pinyin starts with i, u or v
    private static final String LETTERS = "ABCDEFGHJKLMNOPQRSTWXYZ";

    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint markPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private OnLetterListener listener;
    private char current = 'A';

    public LetterIndexView(Context context, AttributeSet attrs) {
        super(context, attrs);
        textPaint.setTypeface(ResourcesCompat.getFont(context, R.font.elms_medium));
        textPaint.setTextAlign(Paint.Align.CENTER);
        markPaint.setColor(ContextCompat.getColor(context, R.color.primary));
    }

    public void setOnLetterListener(OnLetterListener listener) {
        this.listener = listener;
    }

    public void setLetter(char letter) {
        if (letter != current) {
            current = letter;
            invalidate();
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float row = (float) getHeight() / LETTERS.length();
        float middleX = getWidth() / 2f;
        textPaint.setTextSize(Math.min(row * 0.7f, getWidth() * 0.45f));
        float baseline = row / 2 - (textPaint.ascent() + textPaint.descent()) / 2;
        for (int i = 0; i < LETTERS.length(); i++) {
            boolean chosen = LETTERS.charAt(i) == current;
            if (chosen) {
                float half = Math.min(row, getWidth()) / 2;
                float middleY = i * row + row / 2;
                canvas.drawRect(middleX - half, middleY - half, middleX + half, middleY + half,
                        markPaint);
            }
            textPaint.setColor(ContextCompat.getColor(getContext(),
                    chosen ? R.color.on_primary : R.color.on_surface_variant));
            canvas.drawText(LETTERS, i, i + 1, middleX, i * row + baseline, textPaint);
        }
    }

    @Override
    public boolean onTouchEvent(MotionEvent event) {
        switch (event.getAction()) {
            case MotionEvent.ACTION_DOWN:
            case MotionEvent.ACTION_MOVE:
                int i = (int) (event.getY() * LETTERS.length() / getHeight());
                setLetter(LETTERS.charAt(Math.max(0, Math.min(i, LETTERS.length() - 1))));
                listener.onLetter(current);
                return true;
            case MotionEvent.ACTION_UP:
                performClick();
                listener.onRelease();
                return true;
            case MotionEvent.ACTION_CANCEL:
                listener.onRelease();
                return true;
            default:
                return super.onTouchEvent(event);
        }
    }

    @Override
    public boolean performClick() {
        return super.performClick();
    }
}

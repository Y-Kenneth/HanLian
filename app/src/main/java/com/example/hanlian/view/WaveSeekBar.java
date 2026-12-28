package com.example.hanlian.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;

import androidx.appcompat.widget.AppCompatSeekBar;
import androidx.core.content.ContextCompat;
import androidx.core.content.res.ResourcesCompat;

import com.example.hanlian.R;
import com.example.hanlian.model.Question;

// A SeekBar that shows how loud the sound is and who speaks
public class WaveSeekBar extends AppCompatSeekBar {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint textPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float density;
    private Question question;

    public WaveSeekBar(Context context, AttributeSet attrs) {
        super(context, attrs);
        density = getResources().getDisplayMetrics().density;
        textPaint.setTypeface(ResourcesCompat.getFont(context, R.font.elms_regular));
        textPaint.setTextSize(14 * getResources().getDisplayMetrics().scaledDensity);
    }

    public void setQuestion(Question question) {
        this.question = question;
        setMax(question.length);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (question == null) {
            return;
        }
        float width = getWidth() - getPaddingLeft() - getPaddingRight();
        float waveHeight = getHeight() - 32 * density;
        float position = getPaddingLeft() + width * getProgress() / getMax();
        float step = width / question.wave.length;
        for (int i = 0; i < question.wave.length; i++) {
            float left = getPaddingLeft() + i * step;
            float height = Math.max(0.05f, question.wave[i] / 100f) * waveHeight;
            float top = (waveHeight - height) / 2;
            boolean played = left + step / 2 <= position;
            paint.setColor(color(played ? R.color.primary : R.color.ink_line));
            canvas.drawRect(left, top, left + step - 2 * density, top + height, paint);
        }
        paint.setColor(color(R.color.on_ink));
        canvas.drawRect(position - density, 0, position + density, waveHeight, paint);
        canvas.drawCircle(position, waveHeight, 7 * density, paint);
        drawSpeakers(canvas, width);
    }

    private void drawSpeakers(Canvas canvas, float width) {
        float bottom = getHeight() - 5 * density;
        float free = 0;
        for (Question.Line line : question.lines) {
            float x = getPaddingLeft() + width * line.start / getMax();
            if (line.speaker.isEmpty() || x < free) {
                continue;
            }
            boolean speaking = line == currentLine() && getProgress() > 0;
            paint.setColor(color(speaking ? R.color.primary : R.color.ink_line));
            canvas.drawRect(x, bottom - 14 * density, x + density, bottom + 3 * density, paint);
            textPaint.setColor(color(speaking ? R.color.on_ink : R.color.on_ink_variant));
            canvas.drawText(line.speaker, x + 5 * density, bottom, textPaint);
            free = x + 5 * density + textPaint.measureText(line.speaker);
        }
    }

    // The line that is heard at this moment
    public Question.Line currentLine() {
        Question.Line current = question.lines[0];
        for (Question.Line line : question.lines) {
            if (line.start <= getProgress()) {
                current = line;
            }
        }
        return current;
    }

    private int color(int id) {
        return ContextCompat.getColor(getContext(), id);
    }
}

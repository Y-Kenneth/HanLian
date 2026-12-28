package com.example.hanlian.view;

import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.text.style.ReplacementSpan;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

// Draws characters with their pinyin above them. It can also be the blank of a sentence.
public class PinyinSpan extends ReplacementSpan {
    private static final float PINYIN_SIZE = 0.56f;
    private static final float GAP = 0.16f;
    // Short and long syllables stand almost evenly
    private static final float COLUMN = 1.25f;
    private static final float BLANK_WIDTH = 2f;

    private final String[] hanzi;
    private final String[] pinyin;
    private int fill = Color.TRANSPARENT;
    private int line = Color.TRANSPARENT;

    public PinyinSpan(String[] hanzi, String[] pinyin) {
        this.hanzi = hanzi;
        this.pinyin = pinyin;
    }

    public void setBlank(int fill, int line) {
        this.fill = fill;
        this.line = line;
    }

    @Override
    public int getSize(@NonNull Paint paint, CharSequence text, int start, int end,
                       @Nullable Paint.FontMetricsInt metrics) {
        if (metrics != null) {
            paint.getFontMetricsInt(metrics);
            if (hasPinyin()) {
                metrics.ascent -= (int) (paint.getTextSize() * PINYIN_SIZE);
                metrics.top = metrics.ascent;
            }
        }
        return Math.round(width(paint));
    }

    private boolean hasPinyin() {
        for (String syllable : pinyin) {
            if (!syllable.isEmpty()) {
                return true;
            }
        }
        return false;
    }

    private float width(Paint paint) {
        float width = 0;
        for (int i = 0; i < hanzi.length; i++) {
            width += columnWidth(paint, i);
        }
        return line == Color.TRANSPARENT ? width
                : Math.max(width, paint.getTextSize() * BLANK_WIDTH);
    }

    private float columnWidth(Paint paint, int i) {
        float size = paint.getTextSize();
        float hanziWidth = paint.measureText(hanzi[i]);
        paint.setTextSize(size * PINYIN_SIZE);
        float pinyinWidth = paint.measureText(pinyin[i]);
        paint.setTextSize(size);
        if (pinyinWidth == 0) {
            return hanziWidth;
        }
        return Math.max(size * COLUMN, pinyinWidth + size * GAP);
    }

    @Override
    public void draw(@NonNull Canvas canvas, CharSequence text, int start, int end, float x,
                     int top, int y, int bottom, @NonNull Paint paint) {
        float size = paint.getTextSize();
        int color = paint.getColor();
        float width = width(paint);
        float right = x + width;
        float lineY = y + size * 0.2f;
        if (line != Color.TRANSPARENT) {
            paint.setColor(fill);
            canvas.drawRect(x, y - size, right, lineY, paint);
            paint.setColor(line);
            canvas.drawRect(x + size * 0.08f, lineY - size * 0.06f, right - size * 0.08f, lineY,
                    paint);
            paint.setColor(color);
        }
        float content = 0;
        for (int i = 0; i < hanzi.length; i++) {
            content += columnWidth(paint, i);
        }
        float left = x + (width - content) / 2;
        for (int i = 0; i < hanzi.length; i++) {
            float column = columnWidth(paint, i);
            canvas.drawText(hanzi[i], left + (column - paint.measureText(hanzi[i])) / 2, y, paint);
            paint.setTextSize(size * PINYIN_SIZE);
            canvas.drawText(pinyin[i], left + (column - paint.measureText(pinyin[i])) / 2,
                    y - size * 1.02f, paint);
            paint.setTextSize(size);
            left += column;
        }
    }
}

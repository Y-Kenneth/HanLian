package com.example.hanlian.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;

import androidx.core.content.ContextCompat;

import com.example.hanlian.R;

// A character without some of its strokes. A box shows the empty place.
public class PartView extends StrokeView {
    private static final float MARGIN = 45;

    private final Paint boxPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint fillPaint = new Paint();
    private final Paint partPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private int[] missing = {};
    private boolean complete;

    public PartView(Context context, AttributeSet attrs) {
        super(context, attrs);
        int blue = ContextCompat.getColor(context, R.color.primary);
        partPaint.setColor(blue);
        fillPaint.setColor(ContextCompat.getColor(context, R.color.tint));
        boxPaint.setColor(blue);
        boxPaint.setStyle(Paint.Style.STROKE);
        boxPaint.setStrokeWidth(10);
        boxPaint.setPathEffect(new DashPathEffect(new float[]{34, 22}, 0));
    }

    public void showCharacter(String character, int[] missing, boolean complete) {
        this.missing = missing;
        this.complete = complete;
        showHanzi(character);
        setContentDescription(getResources().getString(R.string.missing_part));
    }

    @Override
    protected void drawWord(Canvas canvas) {
        RectF box = new RectF();
        RectF bounds = new RectF();
        for (int i = 0; i < outlines.size(); i++) {
            if (!isMissing(i)) {
                drawStroke(canvas, i, inkPaint);
            } else if (complete) {
                drawStroke(canvas, i, partPaint);
            } else {
                outlines.get(i).computeBounds(bounds, true);
                box.union(bounds);
            }
        }
        if (!box.isEmpty()) {
            box.inset(-MARGIN, -MARGIN);
            canvas.save();
            moveToSquare(canvas, 0);
            canvas.drawRect(box, fillPaint);
            canvas.drawRect(box, boxPaint);
            canvas.restore();
        }
    }

    private boolean isMissing(int stroke) {
        for (int number : missing) {
            if (number == stroke) {
                return true;
            }
        }
        return false;
    }
}

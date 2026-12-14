package com.tungsten.fcl.control.view;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;

/**
 * Aura: FCL's touch pad, reduced to the alignment guide lines the editor draws while dragging.
 * Camera and mouse touch stay on Aura's own layer under the buttons, so this view takes no touches.
 */
public class TouchPad extends View {
    private final Paint paint = new Paint();
    // line 0: vertical at x, line 1: horizontal at y; -1 = hidden
    private final int[] lines = {-1, -1};

    public TouchPad(Context context, AttributeSet attrs) {
        super(context, attrs);
        paint.setColor(Color.parseColor("#E0243F"));
        paint.setStrokeWidth(2 * context.getResources().getDisplayMetrics().density);
    }

    public void drawLine(int index, int position, int ignoredEdge) {
        if (lines[index] == position) return;
        lines[index] = position;
        invalidate();
    }

    public void removeLine(int index) {
        if (lines[index] == -1) return;
        lines[index] = -1;
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        if (lines[0] >= 0) canvas.drawLine(lines[0], 0, lines[0], getHeight(), paint);
        if (lines[1] >= 0) canvas.drawLine(0, lines[1], getWidth(), lines[1], paint);
    }
}

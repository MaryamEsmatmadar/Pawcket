package com.example.pawcket;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;

public class IncomeCurveView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private double[] values = new double[5];

    public IncomeCurveView(Context context, AttributeSet attrs) { super(context, attrs); }

    public void setValues(double[] data) {
        values = data.clone();
        invalidate();
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth(), h = getHeight();
        float left = 14, right = w - 14, top = 14, bottom = h - 20;
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(1.2f);
        paint.setColor(0xFFEEDDD2);
        for (int i = 0; i < 5; i++) {
            float x = left + (right - left) * i / 4f;
            canvas.drawLine(x, top, x, bottom, paint);
        }
        double max = 1;
        for (double v : values) max = Math.max(max, v);
        Path line = new Path();
        Path area = new Path();
        for (int i = 0; i < values.length; i++) {
            float x = left + (right - left) * i / (values.length - 1f);
            float y = bottom - (float) (values[i] / max) * (bottom - top - 8);
            if (i == 0) { line.moveTo(x, y); area.moveTo(x, bottom); area.lineTo(x, y); }
            else { line.lineTo(x, y); area.lineTo(x, y); }
        }
        area.lineTo(right, bottom);
        area.close();
        paint.setStyle(Paint.Style.FILL);
        paint.setColor(0x55F3A9B7);
        canvas.drawPath(area, paint);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(2.5f);
        paint.setColor(0xFFD9859A);
        canvas.drawPath(line, paint);
        paint.setStyle(Paint.Style.FILL);
        for (int i = 0; i < values.length; i++) {
            float x = left + (right - left) * i / (values.length - 1f);
            float y = bottom - (float) (values[i] / max) * (bottom - top - 8);
            paint.setColor(0xFFD9859A);
            canvas.drawCircle(x, y, 4.5f, paint);
            paint.setColor(0xFFFFF9F0);
            canvas.drawCircle(x, y, 2.2f, paint);
        }
    }
}

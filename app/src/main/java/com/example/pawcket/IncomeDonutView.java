package com.example.pawcket;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.util.AttributeSet;
import android.view.View;
import java.util.ArrayList;

public class IncomeDonutView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final int[] palette = {0xFFF3A9B7, 0xFFFFD8B7, 0xFFDCC9E9, 0xFFBFD8E8, 0xFFCDE8D7};
    private final ArrayList<Double> values = new ArrayList<>();

    public IncomeDonutView(Context context, AttributeSet attrs) { super(context, attrs); }

    public void setValues(ArrayList<Double> data) {
        values.clear();
        values.addAll(data);
        invalidate();
    }

    @Override protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float cx = getWidth() / 2f, cy = getHeight() / 2f + 5;
        float radius = Math.min(getWidth(), getHeight()) * .39f;
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(Math.max(17, radius * .28f));
        paint.setStrokeCap(Paint.Cap.BUTT);
        paint.setColor(0xFFF8D6D9);
        canvas.drawCircle(cx, cy, radius, paint);
        double total = 0;
        for (double v : values) total += v;
        if (total > 0) {
            float start = -90;
            for (int i = 0; i < values.size() && i < palette.length; i++) {
                float sweep = (float) (values.get(i) * 360d / total);
                paint.setColor(palette[i]);
                canvas.drawArc(cx - radius, cy - radius, cx + radius, cy + radius,
                        start, Math.max(2, sweep - 2), false, paint);
                start += sweep;
            }
        }
        paint.setStyle(Paint.Style.FILL);
    }
}

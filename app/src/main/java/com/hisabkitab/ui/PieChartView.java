package com.hisabkitab.ui;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.RectF;
import android.util.AttributeSet;
import android.view.View;

import java.util.LinkedHashMap;
import java.util.Map;

public class PieChartView extends View {
    private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final RectF oval = new RectF();
    private Map<String, Double> data = new LinkedHashMap<>();
    private final int[] colors = {Color.parseColor("#FF6D00"), Color.parseColor("#2962FF"), Color.parseColor("#2E7D32"), Color.parseColor("#C2185B"), Color.parseColor("#00838F")};

    public PieChartView(Context context) { super(context); }
    public PieChartView(Context context, AttributeSet attrs) { super(context, attrs); }
    public PieChartView(Context context, AttributeSet attrs, int defStyleAttr) { super(context, attrs, defStyleAttr); }

    public void setData(Map<String, Double> map) {
        data = new LinkedHashMap<>(map);
        invalidate();
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        float w = getWidth();
        float h = getHeight();
        float size = Math.min(w, h) * 0.8f;
        float left = (w - size) / 2f;
        float top = (h - size) / 2f;
        oval.set(left, top, left + size, top + size);

        double total = 0;
        for (double v : data.values()) total += v;
        if (total <= 0) {
            paint.setColor(Color.LTGRAY);
            canvas.drawArc(oval, 0, 360, true, paint);
            return;
        }
        float start = 0;
        int i = 0;
        for (double v : data.values()) {
            float sweep = (float) (v / total * 360f);
            paint.setColor(colors[i % colors.length]);
            canvas.drawArc(oval, start, sweep, true, paint);
            start += sweep;
            i++;
        }
    }
}

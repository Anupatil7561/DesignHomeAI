package com.designhome.ai;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.Locale;

/** Clean 2D front elevation derived from the generated building model. */
public class ArchitecturalElevationView extends View {
    private LayoutModel layout;
    private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint heavy = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint detail = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final int PAPER = 0xFFFAF7F0;
    private static final int BLACK = 0xFF151515;
    private static final int GRAY = 0xFF666666;

    public ArchitecturalElevationView(Context c) { super(c); init(); }
    public ArchitecturalElevationView(Context c, @Nullable android.util.AttributeSet a) { super(c, a); init(); }

    private void init() {
        setBackgroundColor(PAPER);
        line.setColor(BLACK); line.setStyle(Paint.Style.STROKE); line.setStrokeWidth(1.5f);
        heavy.setColor(BLACK); heavy.setStyle(Paint.Style.STROKE); heavy.setStrokeWidth(3f);
        text.setColor(BLACK); text.setTextAlign(Paint.Align.CENTER);
        text.setTypeface(Typeface.create(Typeface.SANS_SERIF, Typeface.BOLD));
        detail.setColor(GRAY); detail.setStyle(Paint.Style.STROKE); detail.setStrokeWidth(1.1f);
    }
    public void setLayout(LayoutModel l) { layout = l; invalidate(); }

    @Override protected void onDraw(Canvas c) {
        super.onDraw(c); if (layout == null) return; c.drawColor(PAPER);
        float margin = 42f, ground = getHeight() - 105f;
        float houseW = Math.min(getWidth() - 2 * margin, 430f);
        float floorH = Math.min(110f, (getHeight() - 190f) / Math.max(1, layout.floors));
        float left = (getWidth() - houseW) / 2f;
        float right = left + houseW;
        float top = ground - floorH * layout.floors;

        // Ground line / road.
        c.drawLine(margin, ground + 18, getWidth() - margin, ground + 18, heavy);
        text.setTextSize(9); c.drawText("ROAD / FRONT", getWidth() / 2f, ground + 34, text);

        for (int f = 0; f < layout.floors; f++) {
            float y0 = ground - floorH * (f + 1);
            float y1 = ground - floorH * f;
            c.drawRect(left, y0, right, y1, line);
            drawFacadeOpenings(c, left, right, y0, y1, f);
            if (f < layout.floors - 1) c.drawLine(left - 8, y1, right + 8, y1, heavy);
        }

        // Style-driven massing cues.
        if ("Heritage".equalsIgnoreCase(layout.style)) {
            c.drawLine(left + 12, top - 16, right - 12, top - 16, heavy);
            c.drawLine(left + 18, top - 16, left + 18, top, line);
            c.drawLine(right - 18, top - 16, right - 18, top, line);
        } else if ("Villa".equalsIgnoreCase(layout.style)) {
            float bx = left + houseW * .50f;
            c.drawLine(bx - 65, top - 20, bx + 65, top - 20, heavy);
            c.drawLine(bx - 65, top - 20, bx - 65, top, line);
            c.drawLine(bx + 65, top - 20, bx + 65, top, line);
        } else if ("Contemporary".equalsIgnoreCase(layout.style)) {
            c.drawLine(left + houseW * .58f, top - 18, right, top - 18, heavy);
        } else {
            c.drawLine(left, top - 10, right, top - 10, heavy);
        }

        text.setTextSize(10);
        c.drawText("FRONT ELEVATION — " + layout.style.toUpperCase(Locale.US), getWidth() / 2f, 28, text);
        text.setTextSize(8);
        c.drawText("FLOOR HEIGHT ≈ 10'-0\"   |   PLOT " + feet(layout.plotWidth) + " × " + feet(layout.plotLength),
                getWidth() / 2f, 42, text);
    }

    private void drawFacadeOpenings(Canvas c, float left, float right, float y0, float y1, int floor) {
        float h = y1 - y0;
        if (floor == 0) {
            float doorW = Math.min(62f, (right-left)*.16f);
            float dx = (left+right)/2f - doorW/2f;
            c.drawRect(dx, y1 - h*.72f, dx+doorW, y1, heavy);
            c.drawLine(dx+doorW*.5f, y1-h*.72f, dx+doorW*.5f, y1, detail);
        }
        // Regular façade windows keep the elevation legible even when a side/rear
        // room has no front-facing window record.
        int windows = Math.max(2, Math.min(4, (int)Math.round(layout.plotWidth / 12.0)));
        float winW = Math.min(52f, (right-left)/(windows*1.8f));
        float winH = h*.34f;
        for (int i=0;i<windows;i++) {
            float cx = left + (i+1)*(right-left)/(windows+1f);
            if (floor == 0 && Math.abs(cx-(left+right)/2f) < winW*.9f) continue;
            RectF r = new RectF(cx-winW/2f, y0+h*.28f, cx+winW/2f, y0+h*.28f+winH);
            c.drawRect(r, line);
            c.drawLine(r.centerX(), r.top, r.centerX(), r.bottom, detail);
        }
    }

    private String feet(double v) { return String.format(Locale.US, "%.0f'", v); }
}

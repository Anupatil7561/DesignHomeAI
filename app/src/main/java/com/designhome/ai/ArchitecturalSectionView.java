package com.designhome.ai;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.Typeface;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.Locale;

/** Section A-A diagram derived from floor count and staircase geometry. */
public class ArchitecturalSectionView extends View {
    private LayoutModel layout;
    private final Paint line = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint heavy = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint detail = new Paint(Paint.ANTI_ALIAS_FLAG);
    private static final int PAPER = 0xFFFAF7F0, BLACK = 0xFF151515, GRAY = 0xFF666666;

    public ArchitecturalSectionView(Context c) { super(c); init(); }
    public ArchitecturalSectionView(Context c, @Nullable android.util.AttributeSet a) { super(c,a); init(); }
    private void init() {
        setBackgroundColor(PAPER);
        line.setColor(BLACK); line.setStyle(Paint.Style.STROKE); line.setStrokeWidth(1.4f);
        heavy.setColor(BLACK); heavy.setStyle(Paint.Style.STROKE); heavy.setStrokeWidth(3f);
        detail.setColor(GRAY); detail.setStyle(Paint.Style.STROKE); detail.setStrokeWidth(1f);
        text.setColor(BLACK); text.setTextAlign(Paint.Align.CENTER); text.setTypeface(Typeface.create(Typeface.SANS_SERIF,Typeface.BOLD));
    }
    public void setLayout(LayoutModel l) { layout=l; invalidate(); }
    @Override protected void onDraw(Canvas c) {
        super.onDraw(c); if(layout==null)return; c.drawColor(PAPER);
        float left=60, right=getWidth()-60, ground=getHeight()-85, floorH=Math.min(105f,(getHeight()-150f)/Math.max(1,layout.floors));
        text.setTextSize(10); c.drawText("SECTION A-A",getWidth()/2f,28,text);
        text.setTextSize(8); c.drawText("SCHEMATIC BUILDING SECTION — " + layout.style.toUpperCase(Locale.US),getWidth()/2f,42,text);
        c.drawLine(35,ground+10,getWidth()-35,ground+10,heavy);
        text.setTextSize(7); c.drawText("GROUND / PLINTH",getWidth()-95,ground+25,text);
        for(int f=0;f<layout.floors;f++){
            float slabY=ground-floorH*(f+1);
            c.drawLine(left,slabY,right,slabY,heavy);
            c.drawLine(left,slabY+5,right,slabY+5,detail);
            text.setTextSize(7); c.drawText(f==0?"GROUND FLOOR":"FLOOR "+(f+1),right-35,slabY-7,text);
        }
        float roof=ground-floorH*layout.floors;
        c.drawLine(left,roof-12,right,roof-12,heavy);
        c.drawLine(left+12,roof-12,right-12,roof-12,detail);
        text.setTextSize(7); c.drawText("PARAPET / ROOF",getWidth()/2f,roof-22,text);

        // Stair flight through the actual floor stack.
        float sx=left+80, sy=ground-8;
        for(int f=0;f<layout.floors;f++){
            float top=ground-floorH*(f+1)+8;
            float base=ground-floorH*f-8;
            Path p=new Path();
            int steps=9;
            for(int i=0;i<steps;i++){
                float x1=sx+i*6, y1=base-(base-top)*i/steps;
                float x2=x1+6, y2=base-(base-top)*(i+1)/steps;
                if(i==0)p.moveTo(x1,y1); p.lineTo(x2,y1); p.lineTo(x2,y2);
            }
            c.drawPath(p,detail);
            c.drawLine(sx,base,sx+54,top,detail);
        }

        // Vertical height dimensions.
        float dimX=right+18;
        for(int f=0;f<layout.floors;f++){
            float y1=ground-floorH*f, y0=ground-floorH*(f+1);
            c.drawLine(dimX,y0,dimX,y1,detail); c.drawLine(dimX-4,y0,dimX+4,y0,detail); c.drawLine(dimX-4,y1,dimX+4,y1,detail);
            c.save(); c.rotate(-90,dimX+12,(y0+y1)/2); text.setTextSize(6.5f); c.drawText("≈10'-0\"",dimX+12,(y0+y1)/2,text); c.restore();
        }
        text.setTextSize(7); c.drawText("A",left-12,ground-10,text); c.drawText("A1",right+12,ground-10,text);
    }
}

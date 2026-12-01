package com.designhome.ai;

import android.content.Intent;
import android.graphics.Color;
import android.os.Bundle;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

/**
 * Full architectural drawing viewer. Supports floor-by-floor plans plus
 * elevation and section, with pinch zoom and pan.
 */
public class FullPlanActivity extends AppCompatActivity {
    private FrameLayout canvasContainer;
    private View drawingView;
    private LayoutModel layout;
    private float scale = 1f;
    private float lastX, lastY;
    private boolean dragging;
    private ScaleGestureDetector scaleDetector;

    @Override protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().setStatusBarColor(Color.BLACK);
        getWindow().setNavigationBarColor(Color.BLACK);
        layout = (LayoutModel)getIntent().getSerializableExtra("layout");
        if(layout == null){ finish(); return; }
        createScreen();
    }

    private void createScreen() {
        FrameLayout root = new FrameLayout(this);
        root.setBackgroundColor(Color.rgb(5,5,5));

        LinearLayout header = new LinearLayout(this);
        header.setGravity(Gravity.CENTER_VERTICAL);
        header.setPadding(dp(18),dp(10),dp(12),dp(10));
        TextView title = tv(layout.name,19,Color.WHITE,true);
        header.addView(title,new LinearLayout.LayoutParams(0,dp(54),1));
        TextView close = tv("✕",24,Color.WHITE,false); close.setGravity(Gravity.CENTER);
        close.setOnClickListener(v->finish());
        header.addView(close,new LinearLayout.LayoutParams(dp(50),dp(54)));
        root.addView(header,new FrameLayout.LayoutParams(-1,dp(70),Gravity.TOP));

        LinearLayout tabs = new LinearLayout(this);
        tabs.setGravity(Gravity.CENTER_VERTICAL);
        tabs.setPadding(dp(12),dp(5),dp(12),dp(5));
        TextView planTab=tab("PLANS",true), elevTab=tab("ELEVATION",false), sectionTab=tab("SECTION A-A",false);
        tabs.addView(planTab,new LinearLayout.LayoutParams(0,dp(38),1));
        tabs.addView(elevTab,new LinearLayout.LayoutParams(0,dp(38),1));
        tabs.addView(sectionTab,new LinearLayout.LayoutParams(0,dp(38),1));
        FrameLayout.LayoutParams tabParams=new FrameLayout.LayoutParams(-1,dp(48),Gravity.TOP); tabParams.topMargin=dp(70); root.addView(tabs,tabParams);

        HorizontalScrollView floorScroll=new HorizontalScrollView(this);
        floorScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout floorBar=new LinearLayout(this); floorBar.setGravity(Gravity.CENTER_VERTICAL); floorBar.setPadding(dp(10),dp(4),dp(10),dp(4));
        for(int i=0;i<layout.floors;i++){
            final int floor=i; TextView b=tab(floorLabel(i),i==0); b.setOnClickListener(v->{showPlan(floor); selectFloorButtons(floorBar,floor); planTab.setTextColor(Color.WHITE); elevTab.setTextColor(0xFF8E8E93); sectionTab.setTextColor(0xFF8E8E93);});
            floorBar.addView(b,new LinearLayout.LayoutParams(dp(130),dp(34)));
        }
        floorScroll.addView(floorBar);
        FrameLayout.LayoutParams floorParams=new FrameLayout.LayoutParams(-1,dp(42),Gravity.TOP); floorParams.topMargin=dp(118); root.addView(floorScroll,floorParams);

        canvasContainer=new FrameLayout(this); canvasContainer.setBackgroundColor(0xFF171717);
        FrameLayout.LayoutParams cp=new FrameLayout.LayoutParams(-1,-1); cp.topMargin=dp(160); cp.bottomMargin=dp(84); root.addView(canvasContainer,cp);

        TextView plus=zoomButton("+"); TextView minus=zoomButton("−");
        plus.setOnClickListener(v->changeZoom(.25f)); minus.setOnClickListener(v->changeZoom(-.25f));
        LinearLayout zoom=new LinearLayout(this); zoom.setOrientation(LinearLayout.VERTICAL); zoom.addView(plus,new LinearLayout.LayoutParams(dp(48),dp(48))); zoom.addView(minus,new LinearLayout.LayoutParams(dp(48),dp(48)));
        FrameLayout.LayoutParams zp=new FrameLayout.LayoutParams(dp(60),dp(100),Gravity.END|Gravity.CENTER_VERTICAL); zp.rightMargin=dp(12); zp.bottomMargin=dp(90); root.addView(zoom,zp);

        TextView select=tv("Select This Layout",16,0xFF050505,true); select.setGravity(Gravity.CENTER); select.setBackgroundColor(0xFFE2D5C4);
        select.setOnClickListener(v->{ Intent in=new Intent(this,ExteriorStyleActivity.class); in.putExtra("layout",layout); startActivity(in); });
        FrameLayout.LayoutParams sp=new FrameLayout.LayoutParams(-1,dp(56),Gravity.BOTTOM); sp.leftMargin=dp(18); sp.rightMargin=dp(18); sp.bottomMargin=dp(14); root.addView(select,sp);

        setContentView(root);
        scaleDetector=new ScaleGestureDetector(this,new ScaleListener());
        canvasContainer.setOnTouchListener((v,e)->handleTouch(e));
        showPlan(0);

        planTab.setOnClickListener(v->{showPlan(0); planTab.setTextColor(Color.WHITE); elevTab.setTextColor(0xFF8E8E93); sectionTab.setTextColor(0xFF8E8E93);});
        elevTab.setOnClickListener(v->{showElevation(); elevTab.setTextColor(Color.WHITE); planTab.setTextColor(0xFF8E8E93); sectionTab.setTextColor(0xFF8E8E93);});
        sectionTab.setOnClickListener(v->{showSection(); sectionTab.setTextColor(Color.WHITE); planTab.setTextColor(0xFF8E8E93); elevTab.setTextColor(0xFF8E8E93);});
    }

    private void showPlan(int floor){
        ArchitecturalFloorPlanView v=new ArchitecturalFloorPlanView(this); v.setLayout(layout); v.setFloor(floor); setDrawing(v);
    }
    private void showElevation(){ setDrawing(new ArchitecturalElevationView(this)); ((ArchitecturalElevationView)drawingView).setLayout(layout); }
    private void showSection(){ setDrawing(new ArchitecturalSectionView(this)); ((ArchitecturalSectionView)drawingView).setLayout(layout); }
    private void setDrawing(View v){
        canvasContainer.removeAllViews(); drawingView=v; scale=1f; v.setScaleX(1f); v.setScaleY(1f); v.setTranslationX(0); v.setTranslationY(0);
        FrameLayout.LayoutParams p=new FrameLayout.LayoutParams(dp(430),dp(560),Gravity.CENTER); canvasContainer.addView(v,p);
    }
    private void selectFloorButtons(LinearLayout bar,int selected){ for(int i=0;i<bar.getChildCount();i++) bar.getChildAt(i).setAlpha(i==selected?1f:.65f); }
    private boolean handleTouch(MotionEvent e){
        scaleDetector.onTouchEvent(e);
        switch(e.getActionMasked()){
            case MotionEvent.ACTION_DOWN: lastX=e.getX(); lastY=e.getY(); dragging=true; return true;
            case MotionEvent.ACTION_MOVE:
                if(e.getPointerCount()==1 && dragging && !scaleDetector.isInProgress()){
                    float dx=e.getX()-lastX,dy=e.getY()-lastY; drawingView.setTranslationX(drawingView.getTranslationX()+dx); drawingView.setTranslationY(drawingView.getTranslationY()+dy); lastX=e.getX();lastY=e.getY();
                } return true;
            case MotionEvent.ACTION_UP: case MotionEvent.ACTION_CANCEL: dragging=false; return true;
        } return true;
    }
    private class ScaleListener extends ScaleGestureDetector.SimpleOnScaleGestureListener{
        @Override public boolean onScale(ScaleGestureDetector d){ scale=Math.max(.55f,Math.min(4.5f,scale*d.getScaleFactor())); drawingView.setScaleX(scale); drawingView.setScaleY(scale); return true; }
    }
    private void changeZoom(float d){ scale=Math.max(.55f,Math.min(4.5f,scale+d)); drawingView.setScaleX(scale); drawingView.setScaleY(scale); }
    private TextView tab(String s,boolean selected){ TextView t=tv(s,10,selected?Color.WHITE:0xFF8E8E93,true); t.setGravity(Gravity.CENTER); return t; }
    private TextView zoomButton(String s){ TextView t=tv(s,22,Color.WHITE,false); t.setGravity(Gravity.CENTER); t.setBackgroundColor(0xFF292929); return t; }
    private TextView tv(String s,float size,int color,boolean bold){ TextView t=new TextView(this); t.setText(s); t.setTextSize(size); t.setTextColor(color); if(bold)t.setTypeface(android.graphics.Typeface.DEFAULT_BOLD); return t; }
    private String floorLabel(int f){ if(f==0)return "GROUND FLOOR"; if(f==1)return "FIRST FLOOR"; if(f==2)return "SECOND FLOOR"; if(f==3)return "THIRD FLOOR"; return "FLOOR "+(f+1); }
    private int dp(int v){return (int)(v*getResources().getDisplayMetrics().density+.5f);}
}

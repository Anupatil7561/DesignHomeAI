package com.designhome.ai;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.DashPathEffect;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.view.View;

import androidx.annotation.Nullable;

import java.util.HashSet;
import java.util.Locale;
import java.util.Set;

public class ArchitecturalFloorPlanView extends View {

    private LayoutModel layout;
    private int selectedFloor = 0;

    // ============================================================
    // PAINTS
    // ============================================================

    private final Paint outerWall = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint wall = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint innerWall = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint detail = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint furniture = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint text = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint smallText = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint dimensionText = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint paper = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint setbackPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

    // ============================================================
    // BOUNDS
    // ============================================================

    private float left;
    private float top;
    private float width;
    private float height;

    // ============================================================
    // COLORS
    // ============================================================

    private static final int PAPER = 0xFFFAF7F0;
    private static final int BLACK = 0xFF151515;
    private static final int GRAY = 0xFF5B5B5B;
    private static final int LIGHT_GRAY = 0xFF888888;

    // ============================================================
    // CONSTRUCTOR
    // ============================================================

    public ArchitecturalFloorPlanView(Context context) {
        super(context);
        init();
    }

    public ArchitecturalFloorPlanView(
            Context context,
            @Nullable AttributeSet attrs
    ) {
        super(context, attrs);
        init();
    }

    // ============================================================
    // INIT
    // ============================================================

    private void init() {

        setBackgroundColor(PAPER);

        // Exterior wall
        outerWall.setColor(BLACK);
        outerWall.setStyle(Paint.Style.STROKE);
        outerWall.setStrokeWidth(3.5f);
        outerWall.setStrokeCap(Paint.Cap.SQUARE);

        // Normal walls
        wall.setColor(BLACK);
        wall.setStyle(Paint.Style.STROKE);
        wall.setStrokeWidth(2.2f);
        wall.setStrokeCap(Paint.Cap.SQUARE);

        // Secondary architectural lines
        innerWall.setColor(BLACK);
        innerWall.setStyle(Paint.Style.STROKE);
        innerWall.setStrokeWidth(1.2f);
        innerWall.setStrokeCap(Paint.Cap.SQUARE);

        // Fixtures / furniture
        detail.setColor(GRAY);
        detail.setStyle(Paint.Style.STROKE);
        detail.setStrokeWidth(1.1f);
        detail.setStrokeCap(Paint.Cap.SQUARE);

        furniture.setColor(GRAY);
        furniture.setStyle(Paint.Style.STROKE);
        furniture.setStrokeWidth(1.15f);
        furniture.setStrokeCap(Paint.Cap.SQUARE);

        // White paper used to erase wall segments for openings
        paper.setColor(PAPER);
        paper.setStyle(Paint.Style.FILL);

        // Main room labels
        text.setColor(BLACK);
        text.setTypeface(
                Typeface.create(
                        Typeface.SANS_SERIF,
                        Typeface.BOLD
                )
        );
        text.setTextAlign(Paint.Align.CENTER);

        // Small labels
        smallText.setColor(BLACK);
        smallText.setTypeface(
                Typeface.create(
                        Typeface.SANS_SERIF,
                        Typeface.NORMAL
                )
        );
        smallText.setTextAlign(Paint.Align.CENTER);

        // Dimensions
        dimensionText.setColor(BLACK);
        dimensionText.setTypeface(
                Typeface.create(
                        Typeface.MONOSPACE,
                        Typeface.NORMAL
                )
        );
        dimensionText.setTextAlign(Paint.Align.CENTER);

        // Setbacks
        setbackPaint.setColor(LIGHT_GRAY);
        setbackPaint.setStyle(Paint.Style.STROKE);
        setbackPaint.setStrokeWidth(0.9f);
        setbackPaint.setPathEffect(
                new DashPathEffect(
                        new float[]{7f, 5f},
                        0
                )
        );
    }

    // ============================================================
    // SET LAYOUT
    // ============================================================

    public void setLayout(LayoutModel layout) {
        this.layout = layout;
        if (layout != null && selectedFloor >= layout.floors) selectedFloor = 0;
        invalidate();
    }

    public void setFloor(int floor) {
        if (layout == null) return;
        selectedFloor = Math.max(0, Math.min(layout.floors - 1, floor));
        invalidate();
    }

    public int getFloor() {
        return selectedFloor;
    }

    // ============================================================
    // DRAW
    // ============================================================

    @Override
    protected void onDraw(Canvas canvas) {

        super.onDraw(canvas);

        if (layout == null) {
            return;
        }

        calculateBounds();

        // Paper background
        canvas.drawColor(PAPER);

        // Site / dimension information
        drawDimensions(canvas);

        // Plot boundary
        drawOuterBoundary(canvas);

        // Setback lines
        drawSetbacks(canvas);

        // Rooms
        for (LayoutModel.Room room : layout.rooms) {
            if (room.floor == selectedFloor) {
                drawRoom(canvas, room);
            }
        }

        // Architectural doors
        drawDoors(canvas);

        // Architectural windows
        drawWindows(canvas);

        // Entrance marker
        drawEntrance(canvas);

        // Compass
        drawCompass(canvas);

        // Road
        drawRoad(canvas);

        // Drawing title
        drawTitle(canvas);
    }

    // ============================================================
    // BOUNDS
    // ============================================================

    private void calculateBounds() {

        float maxWidth =
                Math.max(
                        100f,
                        getWidth() - 85f
                );

        float maxHeight =
                Math.max(
                        150f,
                        getHeight() - 125f
                );

        /*
         * Preserve the real plot aspect ratio.
         *
         * A 40 x 60 plot should visually remain approximately
         * 2 : 3 rather than being stretched into a square.
         */

        double plotAspect =
                layout.plotWidth /
                        Math.max(
                                1.0,
                                layout.plotLength
                        );

        width = maxWidth;
        height = (float) (width / plotAspect);

        if (height > maxHeight) {

            height = maxHeight;

            width =
                    (float)
                            (height * plotAspect);
        }

        left =
                (getWidth() - width) / 2f;

        top = 55f;
    }

    // ============================================================
    // OUTER PLOT / WALL
    // ============================================================

    private void drawOuterBoundary(Canvas canvas) {

        RectF outer =
                new RectF(
                        left,
                        top,
                        left + width,
                        top + height
                );

        /*
         * Heavy outside wall.
         */
        canvas.drawRect(
                outer,
                outerWall
        );

        /*
         * Inner edge of external wall.
         */
        float innerOffset = 7f;

        RectF inner =
                new RectF(
                        left + innerOffset,
                        top + innerOffset,
                        left + width - innerOffset,
                        top + height - innerOffset
                );

        canvas.drawRect(
                inner,
                innerWall
        );
    }

    // ============================================================
    // SETBACKS
    // ============================================================

    private void drawSetbacks(Canvas canvas) {

        if (layout == null) {
            return;
        }

        float setbackLeft =
                left +
                        width *
                                layout.leftSetback;

        float setbackRight =
                left +
                        width *
                                (1f - layout.rightSetback);

        float setbackTop =
                top +
                        height *
                                layout.frontSetback;

        float setbackBottom =
                top +
                        height *
                                (1f - layout.rearSetback);

        RectF setback =
                new RectF(
                        setbackLeft,
                        setbackTop,
                        setbackRight,
                        setbackBottom
                );

        canvas.drawRect(
                setback,
                setbackPaint
        );

        smallText.setTextSize(6.5f);

        canvas.drawText(
                "BUILDABLE AREA",
                setback.centerX(),
                setback.top - 5f,
                smallText
        );

        /*
         * Front setback label.
         */
        canvas.drawText(
                "FRONT SETBACK",
                setback.centerX(),
                top +
                        height *
                                layout.frontSetback /
                                2f +
                        3f,
                smallText
        );
    }

    // ============================================================
    // ROOM
    // ============================================================

    private void drawRoom(
            Canvas canvas,
            LayoutModel.Room room
    ) {

        float x =
                left +
                        room.x *
                                width;

        float y =
                top +
                        room.y *
                                height;

        float w =
                room.width *
                        width;

        float h =
                room.height *
                        height;

        if (w <= 1f || h <= 1f) {
            return;
        }

        RectF r =
                new RectF(
                        x,
                        y,
                        x + w,
                        y + h
                );

        /*
         * Room boundary.
         */
        canvas.drawRect(
                r,
                wall
        );

        /*
         * Furniture and fixtures.
         */
        drawFurniture(
                canvas,
                room,
                r
        );

        /*
         * Room label.
         */
        drawRoomLabel(
                canvas,
                room,
                r
        );

        /*
         * Architectural annotations.
         */
        drawRoomAnnotations(
                canvas,
                room,
                r
        );
    }

    // ============================================================
    // ROOM LABEL
    // ============================================================

    private void drawRoomLabel(
            Canvas canvas,
            LayoutModel.Room room,
            RectF r
    ) {

        String name =
                room.name == null
                        ? ""
                        : room.name.toUpperCase(
                        Locale.US
                );

        /*
         * Keep labels compact.
         */
        float size =
                Math.max(
                        7f,
                        Math.min(
                                10f,
                                Math.min(
                                        r.width(),
                                        r.height()
                                ) * 0.065f
                        )
                );

        text.setTextSize(size);

        float labelY =
                r.centerY() - 2f;

        canvas.drawText(
                name,
                r.centerX(),
                labelY,
                text
        );

        /*
         * Actual dimensions.
         */
        smallText.setTextSize(
                Math.max(
                        5.5f,
                        Math.min(
                                7f,
                                Math.min(
                                        r.width(),
                                        r.height()
                                ) * 0.045f
                        )
                )
        );

        String dimension =
                roomDimension(
                        room.width,
                        room.height
                );

        canvas.drawText(
                dimension,
                r.centerX(),
                labelY + size + 8f,
                smallText
        );
    }

    // ============================================================
    // ROOM ANNOTATIONS
    // ============================================================

    private void drawRoomAnnotations(
            Canvas canvas,
            LayoutModel.Room room,
            RectF r
    ) {

        if (room.type == null) {
            return;
        }

        String type =
                room.type.toLowerCase(
                        Locale.US
                );

        /*
         * Room area.
         */
        if (type.contains("bedroom") ||
                type.contains("living") ||
                type.contains("dining") ||
                type.contains("kitchen") ||
                type.contains("bath")) {

            double area =
                    room.getArea(
                            layout.plotWidth,
                            layout.plotLength
                    );

            smallText.setTextSize(5.5f);

            canvas.drawText(
                    String.format(
                            Locale.US,
                            "%.0f SQ.FT.",
                            area
                    ),
                    r.centerX(),
                    r.bottom - 6f,
                    smallText
            );
        }
    }

    // ============================================================
    // DOORS
    // ============================================================

    private void drawDoors(Canvas canvas) {

        if (layout.doors == null) {
            return;
        }

        Set<String> drawn =
                new HashSet<>();

        for (LayoutModel.Door door :
                layout.doors) {

            if (door == null) {
                continue;
            }
            if (doorFloor(door) != selectedFloor) continue;

            String key =
                    door.fromRoom +
                            "|" +
                            door.toRoom +
                            "|" +
                            door.side +
                            "|" +
                            door.x +
                            "|" +
                            door.y;

            if (drawn.contains(key)) {
                continue;
            }

            drawn.add(key);

            drawDoor(
                    canvas,
                    door
            );
        }
    }

    // ============================================================
    // SINGLE DOOR
    // ============================================================

    private void drawDoor(
            Canvas canvas,
            LayoutModel.Door door
    ) {

        String side =
                door.side == null
                        ? "BOTTOM"
                        : door.side.toUpperCase(
                        Locale.US
                );

        float cx =
                left +
                        door.x *
                                width;

        float cy =
                top +
                        door.y *
                                height;

        float opening;

        /*
         * Door width is stored as normalized plot width.
         */
        opening =
                Math.max(
                        18f,
                        door.width *
                                width
                );

        opening =
                Math.min(
                        opening,
                        42f
                );

        /*
         * ========================================================
         * BOTTOM
         * ========================================================
         */

        if (side.equals("BOTTOM")) {

            /*
             * Erase wall opening.
             */
            canvas.drawRect(
                    cx - opening / 2f,
                    cy - 4f,
                    cx + opening / 2f,
                    cy + 4f,
                    paper
            );

            /*
             * Door leaf.
             */
            float leafX =
                    cx -
                            opening / 2f;

            canvas.drawLine(
                    leafX,
                    cy,
                    leafX,
                    cy - opening,
                    detail
            );

            /*
             * Swing arc.
             */
            RectF arc =
                    new RectF(
                            leafX,
                            cy - opening,
                            leafX + opening * 2f,
                            cy + opening
                    );

            canvas.drawArc(
                    arc,
                    270f,
                    90f,
                    false,
                    detail
            );

            return;
        }

        /*
         * ========================================================
         * TOP
         * ========================================================
         */

        if (side.equals("TOP")) {

            canvas.drawRect(
                    cx - opening / 2f,
                    cy - 4f,
                    cx + opening / 2f,
                    cy + 4f,
                    paper
            );

            float leafX =
                    cx -
                            opening / 2f;

            canvas.drawLine(
                    leafX,
                    cy,
                    leafX,
                    cy + opening,
                    detail
            );

            RectF arc =
                    new RectF(
                            leafX,
                            cy - opening,
                            leafX + opening * 2f,
                            cy + opening
                    );

            canvas.drawArc(
                    arc,
                    0f,
                    90f,
                    false,
                    detail
            );

            return;
        }

        /*
         * ========================================================
         * LEFT
         * ========================================================
         */

        if (side.equals("LEFT")) {

            float doorHeight =
                    Math.max(
                            18f,
                            door.width *
                                    height
                    );

            doorHeight =
                    Math.min(
                            doorHeight,
                            42f
                    );

            canvas.drawRect(
                    cx - 4f,
                    cy - doorHeight / 2f,
                    cx + 4f,
                    cy + doorHeight / 2f,
                    paper
            );

            float leafY =
                    cy -
                            doorHeight / 2f;

            canvas.drawLine(
                    cx,
                    leafY,
                    cx + doorHeight,
                    leafY,
                    detail
            );

            RectF arc =
                    new RectF(
                            cx - doorHeight,
                            leafY,
                            cx + doorHeight,
                            leafY + doorHeight * 2f
                    );

            canvas.drawArc(
                    arc,
                    270f,
                    90f,
                    false,
                    detail
            );

            return;
        }

        /*
         * ========================================================
         * RIGHT
         * ========================================================
         */

        if (side.equals("RIGHT")) {

            float doorHeight =
                    Math.max(
                            18f,
                            door.width *
                                    height
                    );

            doorHeight =
                    Math.min(
                            doorHeight,
                            42f
                    );

            canvas.drawRect(
                    cx - 4f,
                    cy - doorHeight / 2f,
                    cx + 4f,
                    cy + doorHeight / 2f,
                    paper
            );

            float leafY =
                    cy -
                            doorHeight / 2f;

            canvas.drawLine(
                    cx,
                    leafY,
                    cx - doorHeight,
                    leafY,
                    detail
            );

            RectF arc =
                    new RectF(
                            cx - doorHeight,
                            leafY,
                            cx + doorHeight,
                            leafY + doorHeight * 2f
                    );

            canvas.drawArc(
                    arc,
                    180f,
                    90f,
                    false,
                    detail
            );
        }
    }

    // ============================================================
    // WINDOWS
    // ============================================================

    private void drawWindows(Canvas canvas) {

        if (layout.windows == null) {
            return;
        }

        for (LayoutModel.Window window :
                layout.windows) {

            if (window == null) {
                continue;
            }
            LayoutModel.Room wr = layout.findRoom(window.roomName);
            if (wr == null || wr.floor != selectedFloor) continue;

            drawWindow(
                    canvas,
                    window
            );
        }
    }

    // ============================================================
    // SINGLE WINDOW
    // ============================================================

    private void drawWindow(
            Canvas canvas,
            LayoutModel.Window window
    ) {

        String side =
                window.side == null
                        ? "BOTTOM"
                        : window.side.toUpperCase(
                        Locale.US
                );

        float x =
                left +
                        window.x *
                                width;

        float y =
                top +
                        window.y *
                                height;

        if (side.equals("LEFT") ||
                side.equals("RIGHT")) {

            float h =
                    Math.max(
                            18f,
                            window.height *
                                    height
                    );

            h =
                    Math.min(
                            h,
                            55f
                    );

            /*
             * Erase wall.
             */
            canvas.drawRect(
                    x - 4f,
                    y - h / 2f,
                    x + 4f,
                    y + h / 2f,
                    paper
            );

            /*
             * Window frame.
             */
            canvas.drawLine(
                    x - 3f,
                    y - h / 2f,
                    x - 3f,
                    y + h / 2f,
                    detail
            );

            canvas.drawLine(
                    x + 3f,
                    y - h / 2f,
                    x + 3f,
                    y + h / 2f,
                    detail
            );

            /*
             * Center mullion.
             */
            canvas.drawLine(
                    x,
                    y - h / 2f,
                    x,
                    y + h / 2f,
                    detail
            );

            return;
        }

        /*
         * Horizontal window.
         */

        float w =
                Math.max(
                        24f,
                        window.width *
                                width
                );

        w =
                Math.min(
                        w,
                        75f
                );

        canvas.drawRect(
                x - w / 2f,
                y - 4f,
                x + w / 2f,
                y + 4f,
                paper
        );

        canvas.drawLine(
                x - w / 2f,
                y - 3f,
                x + w / 2f,
                y - 3f,
                detail
        );

        canvas.drawLine(
                x - w / 2f,
                y + 3f,
                x + w / 2f,
                y + 3f,
                detail
        );

        canvas.drawLine(
                x,
                y - 3f,
                x,
                y + 3f,
                detail
        );
    }

    // ============================================================
    // FURNITURE
    // ============================================================

    private void drawFurniture(
            Canvas canvas,
            LayoutModel.Room room,
            RectF r
    ) {

        if (room.type == null) {
            return;
        }

        String type =
                room.type.toLowerCase(
                        Locale.US
                );

        if (type.contains("master bedroom") ||
                type.equals("bedroom")) {

            drawBedroom(
                    canvas,
                    r
            );

            return;
        }

        if (type.contains("living")) {

            drawLiving(
                    canvas,
                    r
            );

            return;
        }

        if (type.contains("dining")) {

            drawDining(
                    canvas,
                    r
            );

            return;
        }

        if (type.contains("kitchen")) {

            drawKitchen(
                    canvas,
                    r
            );

            return;
        }

        if (type.contains("bath")) {

            drawBathroom(
                    canvas,
                    r
            );

            return;
        }

        if (type.contains("parking")) {

            drawCar(
                    canvas,
                    r
            );

            return;
        }

        if (type.contains("sitout") ||
                type.contains("verandah") ||
                type.contains("court")) {

            drawSitout(
                    canvas,
                    r
            );

            return;
        }

        if (type.contains("stair")) {

            drawStaircase(
                    canvas,
                    r
            );
        }
    }

    // ============================================================
    // BEDROOM
    // ============================================================

    private void drawBedroom(
            Canvas canvas,
            RectF r
    ) {

        /*
         * Bed.
         */

        float bedWidth =
                Math.min(
                        r.width() * 0.48f,
                        72f
                );

        float bedHeight =
                Math.min(
                        r.height() * 0.30f,
                        50f
                );

        float bedX =
                r.centerX() -
                        bedWidth / 2f;

        float bedY =
                r.top +
                        r.height() * 0.18f;

        RectF bed =
                new RectF(
                        bedX,
                        bedY,
                        bedX + bedWidth,
                        bedY + bedHeight
                );

        canvas.drawRect(
                bed,
                furniture
        );

        /*
         * Headboard.
         */
        canvas.drawLine(
                bed.left,
                bed.top + bedHeight * 0.25f,
                bed.right,
                bed.top + bedHeight * 0.25f,
                furniture
        );

        /*
         * Pillows.
         */
        float pillowWidth =
                bedWidth * 0.28f;

        float pillowHeight =
                bedHeight * 0.20f;

        canvas.drawRect(
                bed.left + 5f,
                bed.top + 4f,
                bed.left + 5f + pillowWidth,
                bed.top + 4f + pillowHeight,
                detail
        );

        canvas.drawRect(
                bed.right - 5f - pillowWidth,
                bed.top + 4f,
                bed.right - 5f,
                bed.top + 4f + pillowHeight,
                detail
        );

        /*
         * Wardrobe.
         */
        float wardrobeWidth =
                Math.min(
                        32f,
                        r.width() * 0.20f
                );

        float wardrobeHeight =
                Math.min(
                        14f,
                        r.height() * 0.14f
                );

        RectF wardrobe =
                new RectF(
                        r.left + 6f,
                        r.bottom - wardrobeHeight - 6f,
                        r.left + 6f + wardrobeWidth,
                        r.bottom - 6f
                );

        canvas.drawRect(
                wardrobe,
                furniture
        );

        canvas.drawLine(
                wardrobe.centerX(),
                wardrobe.top,
                wardrobe.centerX(),
                wardrobe.bottom,
                detail
        );

        /*
         * Bedside tables.
         */

        if (r.width() > 90f) {

            canvas.drawRect(
                    bed.left - 17f,
                    bed.top + 6f,
                    bed.left - 5f,
                    bed.top + 18f,
                    detail
            );

            canvas.drawRect(
                    bed.right + 5f,
                    bed.top + 6f,
                    bed.right + 17f,
                    bed.top + 18f,
                    detail
            );
        }
    }

    // ============================================================
    // LIVING
    // ============================================================

    private void drawLiving(
            Canvas canvas,
            RectF r
    ) {

        /*
         * Main sofa.
         */

        float sofaWidth =
                Math.min(
                        r.width() * 0.50f,
                        100f
                );

        float sofaHeight = 24f;

        float sofaX =
                r.centerX() -
                        sofaWidth / 2f;

        float sofaY =
                r.top +
                        r.height() * 0.18f;

        RectF sofa =
                new RectF(
                        sofaX,
                        sofaY,
                        sofaX + sofaWidth,
                        sofaY + sofaHeight
                );

        canvas.drawRoundRect(
                sofa,
                4f,
                4f,
                furniture
        );

        /*
         * Sofa back.
         */
        canvas.drawLine(
                sofa.left,
                sofa.top + 8f,
                sofa.right,
                sofa.top + 8f,
                furniture
        );

        /*
         * Armchairs.
         */

        if (r.width() > 130f) {

            RectF chair1 =
                    new RectF(
                            r.left + 12f,
                            r.centerY() - 12f,
                            r.left + 42f,
                            r.centerY() + 15f
                    );

            RectF chair2 =
                    new RectF(
                            r.right - 42f,
                            r.centerY() - 12f,
                            r.right - 12f,
                            r.centerY() + 15f
                    );

            canvas.drawRoundRect(
                    chair1,
                    4f,
                    4f,
                    furniture
            );

            canvas.drawRoundRect(
                    chair2,
                    4f,
                    4f,
                    furniture
            );
        }

        /*
         * Coffee table.
         */

        float tableWidth =
                Math.min(
                        58f,
                        r.width() * 0.32f
                );

        float tableHeight = 18f;

        RectF table =
                new RectF(
                        r.centerX() - tableWidth / 2f,
                        r.bottom - 42f,
                        r.centerX() + tableWidth / 2f,
                        r.bottom - 42f + tableHeight
                );

        canvas.drawRect(
                table,
                furniture
        );

        /*
         * Small rug.
         */

        RectF rug =
                new RectF(
                        r.centerX() - tableWidth * 0.75f,
                        table.top - 8f,
                        r.centerX() + tableWidth * 0.75f,
                        table.bottom + 8f
                );

        canvas.drawRect(
                rug,
                detail
        );
    }

    // ============================================================
    // DINING
    // ============================================================

    private void drawDining(
            Canvas canvas,
            RectF r
    ) {

        float tableWidth =
                Math.min(
                        r.width() * 0.52f,
                        75f
                );

        float tableHeight =
                Math.min(
                        r.height() * 0.25f,
                        30f
                );

        RectF table =
                new RectF(
                        r.centerX() - tableWidth / 2f,
                        r.centerY() - tableHeight / 2f,
                        r.centerX() + tableWidth / 2f,
                        r.centerY() + tableHeight / 2f
                );

        canvas.drawRoundRect(
                table,
                5f,
                5f,
                furniture
        );

        /*
         * Six dining chairs.
         */

        float chairSize = 6f;

        canvas.drawCircle(
                table.left - 9f,
                table.centerY(),
                chairSize,
                detail
        );

        canvas.drawCircle(
                table.right + 9f,
                table.centerY(),
                chairSize,
                detail
        );

        canvas.drawCircle(
                table.centerX(),
                table.top - 8f,
                chairSize,
                detail
        );

        canvas.drawCircle(
                table.centerX(),
                table.bottom + 8f,
                chairSize,
                detail
        );
    }

    // ============================================================
    // KITCHEN
    // ============================================================

    private void drawKitchen(
            Canvas canvas,
            RectF r
    ) {

        /*
         * Counter along top.
         */

        float counterHeight =
                Math.min(
                        22f,
                        r.height() * 0.20f
                );

        RectF counter =
                new RectF(
                        r.left + 6f,
                        r.top + 6f,
                        r.right - 6f,
                        r.top + 6f + counterHeight
                );

        canvas.drawRect(
                counter,
                furniture
        );

        /*
         * Sink.
         */

        float sinkWidth = 18f;
        float sinkHeight = 10f;

        RectF sink =
                new RectF(
                        counter.centerX() - sinkWidth / 2f,
                        counter.centerY() - sinkHeight / 2f,
                        counter.centerX() + sinkWidth / 2f,
                        counter.centerY() + sinkHeight / 2f
                );

        canvas.drawRect(
                sink,
                detail
        );

        /*
         * Stove burners.
         */

        float stoveX =
                counter.right - 23f;

        canvas.drawCircle(
                stoveX,
                counter.centerY() - 5f,
                3f,
                detail
        );

        canvas.drawCircle(
                stoveX - 9f,
                counter.centerY() - 5f,
                3f,
                detail
        );

        canvas.drawCircle(
                stoveX,
                counter.centerY() + 5f,
                3f,
                detail
        );

        canvas.drawCircle(
                stoveX - 9f,
                counter.centerY() + 5f,
                3f,
                detail
        );

        /*
         * Kitchen island.
         */

        if (r.width() > 100f &&
                r.height() > 70f) {

            RectF island =
                    new RectF(
                            r.centerX() - 25f,
                            r.centerY() - 8f,
                            r.centerX() + 25f,
                            r.centerY() + 8f
                    );

            canvas.drawRoundRect(
                    island,
                    3f,
                    3f,
                    furniture
            );
        }
    }

    // ============================================================
    // BATHROOM
    // ============================================================

    private void drawBathroom(
            Canvas canvas,
            RectF r
    ) {

        /*
         * WC.
         */

        float wcX =
                r.left +
                        Math.min(
                                18f,
                                r.width() * 0.25f
                        );

        float wcY =
                r.centerY();

        RectF wc =
                new RectF(
                        wcX - 7f,
                        wcY - 10f,
                        wcX + 7f,
                        wcY + 10f
                );

        canvas.drawOval(
                wc,
                detail
        );

        /*
         * WC tank.
         */

        canvas.drawRect(
                wc.left + 2f,
                wc.top - 5f,
                wc.right - 2f,
                wc.top,
                detail
        );

        /*
         * Basin.
         */

        RectF basin =
                new RectF(
                        r.right - 24f,
                        r.top + 8f,
                        r.right - 8f,
                        r.top + 18f
                );

        canvas.drawRect(
                basin,
                detail
        );

        /*
         * Shower enclosure.
         */

        float showerSize =
                Math.min(
                        28f,
                        Math.min(
                                r.width(),
                                r.height()
                        ) * 0.35f
                );

        RectF shower =
                new RectF(
                        r.centerX() - showerSize / 2f,
                        r.bottom - showerSize - 7f,
                        r.centerX() + showerSize / 2f,
                        r.bottom - 7f
                );

        canvas.drawRect(
                shower,
                detail
        );

        canvas.drawCircle(
                shower.centerX(),
                shower.centerY(),
                3f,
                detail
        );

        /*
         * Shower diagonal.
         */

        canvas.drawLine(
                shower.left,
                shower.top,
                shower.right,
                shower.bottom,
                detail
        );
    }

    // ============================================================
    // STAIRCASE
    // ============================================================

    private void drawStaircase(
            Canvas canvas,
            RectF r
    ) {

        /*
         * Realistic stair run.
         */

        int steps = 9;

        float stepHeight =
                r.height() /
                        (steps + 1f);

        float stepWidth =
                r.width() * 0.72f;

        float startX =
                r.centerX() -
                        stepWidth / 2f;

        float startY =
                r.top +
                        8f;

        for (int i = 0; i < steps; i++) {

            float y =
                    startY +
                            i *
                                    stepHeight;

            canvas.drawLine(
                    startX,
                    y,
                    startX + stepWidth,
                    y,
                    detail
            );
        }

        /*
         * Direction arrow.
         */

        float arrowX =
                r.centerX();

        float arrowTop =
                r.bottom - 25f;

        canvas.drawLine(
                arrowX,
                arrowTop + 15f,
                arrowX,
                arrowTop,
                detail
        );

        Path arrow =
                new Path();

        arrow.moveTo(
                arrowX,
                arrowTop
        );

        arrow.lineTo(
                arrowX - 4f,
                arrowTop + 7f
        );

        arrow.lineTo(
                arrowX + 4f,
                arrowTop + 7f
        );

        arrow.close();

        canvas.drawPath(
                arrow,
                detail
        );
    }

    // ============================================================
    // CAR / PARKING
    // ============================================================

    private void drawCar(
            Canvas canvas,
            RectF r
    ) {

        float carWidth =
                Math.min(
                        r.width() * 0.55f,
                        80f
                );

        float carHeight =
                Math.min(
                        r.height() * 0.50f,
                        42f
                );

        RectF car =
                new RectF(
                        r.centerX() - carWidth / 2f,
                        r.centerY() - carHeight / 2f,
                        r.centerX() + carWidth / 2f,
                        r.centerY() + carHeight / 2f
                );

        canvas.drawRoundRect(
                car,
                8f,
                8f,
                furniture
        );

        /*
         * Windshield.
         */

        canvas.drawLine(
                car.left + carWidth * 0.25f,
                car.top + 6f,
                car.right - carWidth * 0.25f,
                car.top + 6f,
                detail
        );

        /*
         * Center division.
         */

        canvas.drawLine(
                car.centerX(),
                car.top + 4f,
                car.centerX(),
                car.bottom - 4f,
                detail
        );

        /*
         * Wheels.
         */

        canvas.drawCircle(
                car.left + 10f,
                car.top,
                4f,
                detail
        );

        canvas.drawCircle(
                car.right - 10f,
                car.top,
                4f,
                detail
        );

        canvas.drawCircle(
                car.left + 10f,
                car.bottom,
                4f,
                detail
        );

        canvas.drawCircle(
                car.right - 10f,
                car.bottom,
                4f,
                detail
        );
    }

    // ============================================================
    // SITOUT / VERANDAH
    // ============================================================

    private void drawSitout(
            Canvas canvas,
            RectF r
    ) {

        /*
         * Columns.
         */

        int columns = 5;

        for (int i = 0; i < columns; i++) {

            float x =
                    r.left +
                            r.width() *
                                    (i + 1f) /
                                    (columns + 1f);

            canvas.drawCircle(
                    x,
                    r.centerY(),
                    3f,
                    detail
            );

            canvas.drawLine(
                    x,
                    r.top + 5f,
                    x,
                    r.bottom - 5f,
                    detail
            );
        }
    }

    // ============================================================
    // ENTRANCE
    // ============================================================

    private void drawEntrance(
            Canvas canvas
    ) {

        /*
         * Main entrance marker on the SOUTH/front side.
         */

        float x =
                left +
                        width / 2f;

        float y =
                top +
                        height -
                        2f;

        smallText.setTextSize(7f);

        canvas.drawText(
                "ENTRY",
                x,
                y + 12f,
                smallText
        );

        /*
         * Arrow pointing toward entrance.
         */

        canvas.drawLine(
                x,
                y + 4f,
                x,
                y + 18f,
                detail
        );

        Path arrow =
                new Path();

        arrow.moveTo(
                x,
                y + 4f
        );

        arrow.lineTo(
                x - 4f,
                y + 10f
        );

        arrow.lineTo(
                x + 4f,
                y + 10f
        );

        arrow.close();

        canvas.drawPath(
                arrow,
                detail
        );
    }

    // ============================================================
    // DIMENSIONS
    // ============================================================

    private void drawDimensions(
            Canvas canvas
    ) {

        if (layout == null) {
            return;
        }

        dimensionText.setTextSize(9f);

        /*
         * Overall width.
         */

        String widthText =
                feetInches(
                        layout.plotWidth
                );

        float topDimensionY =
                top - 16f;

        canvas.drawText(
                widthText,
                left + width / 2f,
                topDimensionY,
                dimensionText
        );

        canvas.drawLine(
                left,
                top - 9f,
                left + width,
                top - 9f,
                detail
        );

        canvas.drawLine(
                left,
                top - 13f,
                left,
                top - 5f,
                detail
        );

        canvas.drawLine(
                left + width,
                top - 13f,
                left + width,
                top - 5f,
                detail
        );

        /*
         * Overall length.
         */

        canvas.save();

        canvas.rotate(
                -90f,
                left - 22f,
                top + height / 2f
        );

        canvas.drawText(
                feetInches(
                        layout.plotLength
                ),
                left - 22f,
                top + height / 2f,
                dimensionText
        );

        canvas.restore();

        /*
         * Dimension extension lines.
         */

        canvas.drawLine(
                left - 7f,
                top,
                left - 7f,
                top + height,
                detail
        );

        canvas.drawLine(
                left - 11f,
                top,
                left - 3f,
                top,
                detail
        );

        canvas.drawLine(
                left - 11f,
                top + height,
                left - 3f,
                top + height,
                detail
        );
    }

    // ============================================================
    // COMPASS
    // ============================================================

    private void drawCompass(
            Canvas canvas
    ) {

        float x =
                left +
                        width -
                        15f;

        float y =
                top +
                        24f;

        smallText.setTextSize(9f);

        canvas.drawText(
                "N",
                x,
                y,
                smallText
        );

        canvas.drawLine(
                x,
                y + 4f,
                x,
                y + 22f,
                detail
        );

        Path arrow =
                new Path();

        arrow.moveTo(
                x,
                y + 4f
        );

        arrow.lineTo(
                x - 5f,
                y + 12f
        );

        arrow.lineTo(
                x + 5f,
                y + 12f
        );

        arrow.close();

        canvas.drawPath(
                arrow,
                detail
        );
    }

    // ============================================================
    // ROAD
    // ============================================================

    private void drawRoad(
            Canvas canvas
    ) {

        float roadY =
                top +
                        height +
                        20f;

        smallText.setTextSize(8f);

        canvas.drawText(
                "ROAD",
                left + width / 2f,
                roadY,
                smallText
        );

        /*
         * Road line.
         */

        canvas.drawLine(
                left,
                roadY + 7f,
                left + width,
                roadY + 7f,
                detail
        );
    }

    // ============================================================
    // TITLE
    // ============================================================

    private void drawTitle(
            Canvas canvas
    ) {

        smallText.setTextSize(8f);

        String title =
                floorTitle(selectedFloor);

        canvas.drawText(
                title,
                getWidth() / 2f,
                top + height + 42f,
                smallText
        );

        /*
         * Scale information.
         */

        canvas.drawText(
                String.format(
                        Locale.US,
                        "%s × %s PLOT",
                        feetInches(
                                layout.plotWidth
                        ),
                        feetInches(
                                layout.plotLength
                        )
                ),
                getWidth() / 2f,
                top + height + 55f,
                smallText
        );
    }

    private String floorTitle(int floor) {
        if (floor == 0) return "GROUND FLOOR PLAN";
        if (floor == 1) return "FIRST FLOOR PLAN";
        if (floor == 2) return "SECOND FLOOR PLAN";
        if (floor == 3) return "THIRD FLOOR PLAN";
        if (floor == 4) return "FOURTH FLOOR PLAN";
        if (floor == 5) return "FIFTH FLOOR PLAN";
        return "FLOOR " + (floor + 1) + " PLAN";
    }

    private int doorFloor(LayoutModel.Door door) {
        if (door == null) return 0;
        if ("EXTERIOR".equalsIgnoreCase(door.toRoom)) {
            LayoutModel.Room r = layout.findRoom(door.fromRoom);
            return r == null ? 0 : r.floor;
        }
        LayoutModel.Room r = layout.findRoom(door.fromRoom);
        if (r != null) return r.floor;
        r = layout.findRoom(door.toRoom);
        return r == null ? 0 : r.floor;
    }

    // ============================================================
    // ROOM DIMENSION
    // ============================================================

    private String roomDimension(
            float normalizedWidth,
            float normalizedHeight
    ) {

        double roomWidth =
                layout.plotWidth *
                        normalizedWidth;

        double roomLength =
                layout.plotLength *
                        normalizedHeight;

        return feetInches(roomWidth)
                + " × "
                + feetInches(roomLength);
    }

    // ============================================================
    // FEET / INCHES
    // ============================================================

    private String feetInches(
            double feet
    ) {

        int ft =
                (int)
                        Math.floor(feet);

        int inches =
                (int)
                        Math.round(
                                (feet - ft) * 12
                        );

        if (inches >= 12) {

            ft++;
            inches = 0;
        }

        return ft +
                "'-" +
                inches +
                "\"";
    }
}
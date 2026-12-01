package com.designhome.ai;

/**
 * Centralised planning defaults used by the deterministic residential
 * layout engine. Values are planning defaults, not jurisdiction-specific
 * building-code certification.
 */
public final class ArchitecturalRules {
    private ArchitecturalRules() {}

    public static final double EXTERNAL_WALL_IN = 9.0;
    public static final double INTERNAL_WALL_IN = 4.5;
    public static final double FLOOR_TO_FLOOR_FT = 10.0; // approx. 3.05 m

    public static final double MIN_LIVING_W = 11.0;
    public static final double MIN_LIVING_D = 12.0;
    public static final double MIN_BEDROOM_W = 9.0;
    public static final double MIN_BEDROOM_D = 10.0;
    public static final double MIN_KITCHEN_W = 8.0;
    public static final double MIN_KITCHEN_D = 9.0;
    public static final double MIN_BATH_W = 4.5;
    public static final double MIN_BATH_D = 6.5;
    public static final double MIN_PASSAGE = 4.0;
    public static final double STAIR_WIDTH = 3.5;
    public static final double STAIR_TREAD = 0.83;
    public static final double STAIR_RISER = 0.58;

    public static final double MAIN_DOOR = 4.0;
    public static final double INTERNAL_DOOR = 3.0;
    public static final double BATH_DOOR = 2.5;
    public static final double WINDOW = 4.0;
    public static final double VENTILATOR = 2.0;

    public static Setbacks setbacks(double plotWidth, double plotLength) {
        // Deliberately conservative planning defaults. These are not claimed
        // as local statutory setbacks.
        double front = clamp(0.12 * plotLength, 6.0, 10.0);
        double rear = clamp(0.08 * plotLength, 4.0, 7.0);
        double side = clamp(0.10 * plotWidth, 3.0, 5.0);
        return new Setbacks(front, rear, side, side);
    }

    private static double clamp(double value, double min, double max) {
        return Math.max(min, Math.min(max, value));
    }

    public static final class Setbacks {
        public final double front;
        public final double rear;
        public final double left;
        public final double right;

        public Setbacks(double front, double rear, double left, double right) {
            this.front = front;
            this.rear = rear;
            this.left = left;
            this.right = right;
        }
    }
}

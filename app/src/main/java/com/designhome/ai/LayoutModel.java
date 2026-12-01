package com.designhome.ai;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

public class LayoutModel implements Serializable {

    public String name;
    public String style;
    public String description;

    public double plotWidth;
    public double plotLength;

    public int floors;
    public int bedrooms;
    public int bathrooms;

    /*
     * Architectural site information
     */
    public float frontSetback = 0.05f;
    public float rearSetback = 0.05f;
    public float leftSetback = 0.05f;
    public float rightSetback = 0.05f;

    /*
     * Direction of the road.
     *
     * Current renderer assumes the road is at the bottom.
     */
    public String roadSide = "SOUTH";

    /*
     * Main entrance position.
     */
    public String entranceSide = "SOUTH";

    /*
     * Generated architectural rooms.
     */
    public List<Room> rooms = new ArrayList<>();

    /*
     * Architectural connections.
     *
     * Example:
     *
     * Living -> Dining
     * Dining -> Kitchen
     * Master Bedroom -> Master Bath
     */
    public List<Connection> connections = new ArrayList<>();

    /*
     * Explicit doors.
     */
    public List<Door> doors = new ArrayList<>();

    /*
     * Explicit windows.
     */
    public List<Window> windows = new ArrayList<>();


    // ============================================================
    // CONSTRUCTOR
    // ============================================================

    public LayoutModel(
            String name,
            String style,
            String description,
            double plotWidth,
            double plotLength,
            int floors,
            int bedrooms,
            int bathrooms
    ) {

        this.name = name;
        this.style = style;
        this.description = description;

        this.plotWidth = plotWidth;
        this.plotLength = plotLength;

        this.floors = floors;
        this.bedrooms = bedrooms;
        this.bathrooms = bathrooms;
    }


    // ============================================================
    // AREA
    // ============================================================

    public double getTotalArea() {
        return plotWidth * plotLength * floors;
    }


    public double getGroundFloorArea() {
        return plotWidth * plotLength;
    }


    // ============================================================
    // ROOM
    // ============================================================

    public static class Room implements Serializable {

        public String name;
        public String type;

        /*
         * Normalized coordinates:
         *
         * x = 0.0 → 1.0
         * y = 0.0 → 1.0
         */
        public float x;
        public float y;
        public float width;
        public float height;

        /*
         * Floor number.
         *
         * 0 = Ground Floor
         * 1 = First Floor
         * 2 = Second Floor
         */
        public int floor = 0;

        /*
         * Whether this is a circulation/service/open-space room.
         */
        public boolean circulation = false;

        /*
         * Whether this room should have direct exterior ventilation.
         */
        public boolean exteriorAccess = false;

        /*
         * Optional room metadata.
         */
        public String zone = "";

        public Room(
                String name,
                String type,
                float x,
                float y,
                float width,
                float height
        ) {

            this.name = name;
            this.type = type;

            this.x = x;
            this.y = y;

            this.width = width;
            this.height = height;
        }


        /*
         * Extended constructor.
         */
        public Room(
                String name,
                String type,
                float x,
                float y,
                float width,
                float height,
                int floor
        ) {

            this(
                    name,
                    type,
                    x,
                    y,
                    width,
                    height
            );

            this.floor = floor;
        }


        /*
         * Get actual room width in feet.
         */
        public double getActualWidth(double plotWidth) {
            return plotWidth * width;
        }


        /*
         * Get actual room depth in feet.
         */
        public double getActualHeight(double plotLength) {
            return plotLength * height;
        }


        /*
         * Get approximate room area.
         */
        public double getArea(
                double plotWidth,
                double plotLength
        ) {

            return getActualWidth(plotWidth)
                    * getActualHeight(plotLength);
        }
    }


    // ============================================================
    // CONNECTION
    // ============================================================

    public static class Connection implements Serializable {

        public String fromRoom;
        public String toRoom;

        /*
         * Connection type:
         *
         * DOOR
         * OPENING
         * PASSAGE
         */
        public String type;

        public Connection(
                String fromRoom,
                String toRoom,
                String type
        ) {

            this.fromRoom = fromRoom;
            this.toRoom = toRoom;
            this.type = type;
        }
    }


    // ============================================================
    // DOOR
    // ============================================================

    public static class Door implements Serializable {

        public String fromRoom;
        public String toRoom;

        /*
         * Door position in normalized plot coordinates.
         */
        public float x;
        public float y;

        /*
         * Door width in normalized plot units.
         */
        public float width;

        /*
         * Door orientation:
         *
         * TOP
         * BOTTOM
         * LEFT
         * RIGHT
         */
        public String side;

        /*
         * Door type:
         *
         * MAIN
         * INTERNAL
         * BEDROOM
         * BATHROOM
         * SERVICE
         */
        public String type;

        /*
         * Door swing direction:
         *
         * IN
         * OUT
         * LEFT
         * RIGHT
         */
        public String swing;

        public Door(
                String fromRoom,
                String toRoom,
                float x,
                float y,
                float width,
                String side,
                String type,
                String swing
        ) {

            this.fromRoom = fromRoom;
            this.toRoom = toRoom;

            this.x = x;
            this.y = y;
            this.width = width;

            this.side = side;
            this.type = type;
            this.swing = swing;
        }
    }


    // ============================================================
    // WINDOW
    // ============================================================

    public static class Window implements Serializable {

        public String roomName;

        /*
         * Window position in normalized coordinates.
         */
        public float x;
        public float y;

        /*
         * Window width.
         */
        public float width;

        /*
         * Window height.
         */
        public float height;

        /*
         * TOP / BOTTOM / LEFT / RIGHT
         */
        public String side;

        /*
         * Window type:
         *
         * WINDOW
         * VENTILATOR
         * LARGE_WINDOW
         */
        public String type;

        public Window(
                String roomName,
                float x,
                float y,
                float width,
                float height,
                String side,
                String type
        ) {

            this.roomName = roomName;

            this.x = x;
            this.y = y;

            this.width = width;
            this.height = height;

            this.side = side;
            this.type = type;
        }
    }


    // ============================================================
    // HELPER METHODS
    // ============================================================

    public Room findRoom(String roomName) {

        if (roomName == null) {
            return null;
        }

        for (Room room : rooms) {

            if (room.name != null &&
                    room.name.equalsIgnoreCase(roomName)) {

                return room;
            }
        }

        return null;
    }

    public Room findRoom(String roomName, int floor) {
        if (roomName == null) return null;
        for (Room room : rooms) {
            if (room.floor == floor && room.name != null && room.name.equalsIgnoreCase(roomName)) {
                return room;
            }
        }
        return null;
    }


    public void addConnection(
            String fromRoom,
            String toRoom,
            String type
    ) {

        connections.add(
                new Connection(
                        fromRoom,
                        toRoom,
                        type
                )
        );
    }


    public void addDoor(
            String fromRoom,
            String toRoom,
            float x,
            float y,
            float width,
            String side,
            String type,
            String swing
    ) {

        doors.add(
                new Door(
                        fromRoom,
                        toRoom,
                        x,
                        y,
                        width,
                        side,
                        type,
                        swing
                )
        );
    }


    public void addWindow(
            String roomName,
            float x,
            float y,
            float width,
            float height,
            String side,
            String type
    ) {

        windows.add(
                new Window(
                        roomName,
                        x,
                        y,
                        width,
                        height,
                        side,
                        type
                )
        );
    }
}
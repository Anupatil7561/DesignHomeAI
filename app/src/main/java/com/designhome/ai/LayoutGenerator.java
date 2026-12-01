package com.designhome.ai;

import java.util.ArrayList;
import java.util.List;

/**
 * Deterministic residential architectural planner.
 *
 * The planner works in real feet first and converts the final geometry to
 * normalized plot coordinates only at the model boundary. It intentionally
 * avoids the old "independent rectangles" approach: rooms are generated from
 * a shared buildable envelope, allocated floor-by-floor, and checked for
 * overlap and minimum dimensions before a layout is returned.
 */
public final class LayoutGenerator {
    private LayoutGenerator() {}

    private static final String[] NAMES = {
            "Modern Open Plan",
            "Family Villa",
            "Minimalist Linear",
            "Heritage Classic",
            "Contemporary Loft"
    };
    private static final String[] STYLES = {
            "Modern", "Villa", "Minimalist", "Heritage", "Contemporary"
    };
    private static final String[] DESCRIPTIONS = {
            "Open common spaces with a clean public-to-private transition and a compact service core.",
            "Family-oriented planning with generous common areas, a strong entrance and a clear private zone.",
            "Efficient linear circulation with compact wet/service planning and simple room geometry.",
            "Formal entrance and dining relationship with a more traditional room hierarchy.",
            "Contemporary zoning with flexible family space, strong daylight edges and an efficient stair core."
    };

    public static List<LayoutModel> generate(
            double plotWidth,
            double plotLength,
            int floors,
            int bedrooms,
            int bathrooms
    ) {
        if (plotWidth <= 0 || plotLength <= 0 || floors < 1 || bedrooms < 1 || bathrooms < 1) {
            throw new IllegalArgumentException("Plot, floor, bedroom and bathroom values must be positive.");
        }

        ArchitecturalRules.Setbacks sb = ArchitecturalRules.setbacks(plotWidth, plotLength);
        double buildW = plotWidth - sb.left - sb.right;
        double buildD = plotLength - sb.front - sb.rear;
        if (buildW < 20 || buildD < 26) {
            throw new IllegalArgumentException(
                    "The selected plot is too small for the requested architectural program after planning setbacks. " +
                    "Increase the plot size or reduce the number of rooms."
            );
        }

        List<LayoutModel> result = new ArrayList<>();
        for (int variant = 0; variant < 5; variant++) {
            LayoutModel layout = buildVariant(
                    plotWidth, plotLength, floors, bedrooms, bathrooms, variant, sb
            );
            validate(layout);
            result.add(layout);
        }
        return result;
    }

    private static LayoutModel buildVariant(
            double pw, double pd, int floors, int bedrooms, int bathrooms,
            int variant, ArchitecturalRules.Setbacks sb
    ) {
        LayoutModel l = new LayoutModel(
                NAMES[variant], STYLES[variant], DESCRIPTIONS[variant],
                pw, pd, floors, bedrooms, bathrooms
        );
        l.frontSetback = (float) (sb.front / pd);
        l.rearSetback = (float) (sb.rear / pd);
        l.leftSetback = (float) (sb.left / pw);
        l.rightSetback = (float) (sb.right / pw);
        l.roadSide = "SOUTH";
        l.entranceSide = "SOUTH";

        int[] beds = distribute(bedrooms, floors, variant, false);
        int[] baths = distributeBathrooms(bathrooms, floors, variant);

        double bx = sb.left;
        double by = sb.front;
        double bw = pw - sb.left - sb.right;
        double bd = pd - sb.front - sb.rear;

        // Automatic front parking/sitout in the front setback where practical.
        addFrontSiteElements(l, pw, pd, sb, variant);

        for (int floor = 0; floor < floors; floor++) {
            planFloor(l, floor, beds[floor], baths[floor], bx, by, bw, bd, variant, floors);
        }

        return l;
    }

    private static void addFrontSiteElements(LayoutModel l, double pw, double pd,
                                             ArchitecturalRules.Setbacks sb, int variant) {
        double parkingW = Math.min(10.0, Math.max(8.5, pw * 0.28));
        double parkingD = Math.min(sb.front - 0.5, 16.0);
        if (parkingD >= 8.0) {
            addFt(l, "Parking", "parking", Math.max(1.0, pw - sb.right - parkingW),
                    0.5, parkingW, parkingD, 0, false, true, "site");
        }
        double sitoutW = Math.min(16.0, Math.max(9.0, pw * 0.38));
        double sitoutD = Math.min(sb.front - 0.5, 7.0);
        if (sitoutD >= 4.0) {
            addFt(l, "Front Sitout", "sitout", sb.left + 1.0, 0.5,
                    sitoutW, sitoutD, 0, false, true, "front");
        }
    }

    private static void planFloor(LayoutModel l, int floor, int bedrooms, int bathrooms,
                                  double x, double y, double w, double d,
                                  int variant, int totalFloors) {
        // A shared front/common zone keeps circulation readable. The private
        // zone is then divided into non-overlapping bedroom/service modules.
        double targetFront = d < 34.0 ? 12.5 : (bedrooms >= 3 ? 15.0 : 14.0);
        double frontDepth = clamp(targetFront + ((variant == 1 || variant == 3) ? 0.5 : 0.0), 12.0, Math.max(12.0, d * 0.34));
        double rearDepth = d - frontDepth;
        double stairW = Math.min(7.0, Math.max(6.5, w * 0.21));
        double stairD = Math.min(13.0, Math.max(11.0, rearDepth * 0.40));

        if (floor == 0) {
            // Stair sits in the front band. On compact plots the public zone
            // becomes an honest open living/dining room instead of forcing
            // three undersized rectangles into the frontage.
            addFt(l, floorName("Staircase", floor), "staircase", x, y,
                    stairW, frontDepth, floor, true, true, "circulation");
            double usableFrontX = x + stairW + 0.5;
            double usableFrontW = w - stairW - 0.5;
            double kitchenW = Math.min(9.0, Math.max(8.0, usableFrontW * 0.32));

            if (usableFrontW < 22.0) {
                double commonW = usableFrontW - kitchenW;
                if (commonW < 9.0) throw new IllegalArgumentException("The plot frontage is too small for a practical ground-floor public and kitchen zone.");
                addFt(l, "Entrance Foyer", "foyer", usableFrontX, y, Math.min(6.0, commonW * 0.42), 4.0,
                        floor, true, true, "public");
                addFt(l, "Living & Dining", "living", usableFrontX, y + 4.0, commonW, frontDepth - 4.0,
                        floor, false, true, "public");
                addFt(l, "Kitchen", "kitchen", usableFrontX + commonW, y, kitchenW, frontDepth,
                        floor, false, true, "service");
                connectIfPresent(l, "Entrance Foyer", "Living & Dining", floor, "DOOR");
                addExteriorDoor(l, "Entrance Foyer", floor, usableFrontX + 1.2, y, 4.0, "BOTTOM", "MAIN");
            } else {
                double livingW = usableFrontW * (variant == 3 ? 0.48 : 0.52);
                double serviceBandW = usableFrontW - livingW;
                double diningW = Math.max(5.0, serviceBandW - kitchenW);
                if (diningW + kitchenW > serviceBandW) {
                    diningW = Math.max(5.0, serviceBandW * 0.48);
                    kitchenW = serviceBandW - diningW;
                }
                if (kitchenW < ArchitecturalRules.MIN_KITCHEN_W) {
                    kitchenW = ArchitecturalRules.MIN_KITCHEN_W;
                    diningW = serviceBandW - kitchenW;
                }
                addFt(l, "Entrance Foyer", "foyer", usableFrontX, y, Math.min(7.0, livingW * 0.55), 4.5,
                        floor, true, true, "public");
                addFt(l, "Living Room", "living", usableFrontX, y + 4.5, livingW, frontDepth - 4.5,
                        floor, false, true, "public");
                addFt(l, "Dining Room", "dining", usableFrontX + livingW, y, diningW, frontDepth,
                        floor, false, true, "public");
                addFt(l, "Kitchen", "kitchen", usableFrontX + livingW + diningW, y, kitchenW, frontDepth,
                        floor, false, true, "service");
                connectIfPresent(l, "Entrance Foyer", "Living Room", floor, "DOOR");
                connectIfPresent(l, "Living Room", "Dining Room", floor, variant == 0 ? "OPENING" : "DOOR");
                connectIfPresent(l, "Dining Room", "Kitchen", floor, "DOOR");
                addExteriorDoor(l, "Entrance Foyer", floor, usableFrontX + 1.5, y, 4.0, "BOTTOM", "MAIN");
            }
        } else {
            addFt(l, floorName("Staircase", floor), "staircase", x + w - stairW, y,
                    stairW, Math.min(frontDepth, stairD), floor, true, true, "circulation");
            addFt(l, floorName("Family Lounge", floor), "family lounge", x, y,
                    Math.max(11.0, w - stairW - 0.5), frontDepth, floor, false, true, "public");
        }

        addPrivateZone(l, floor, bedrooms, bathrooms, x, y + frontDepth + 0.5, w, Math.max(0, rearDepth - 0.5), variant, stairW, floor == 0);
        addInternalDoors(l, floor);
        addExteriorWindows(l, floor);
    }

    private static void addPrivateZone(LayoutModel l, int floor, int bedroomCount, int bathCount,
                                       double x, double y, double w, double d, int variant,
                                       double stairW, boolean ground) {
        if (bedroomCount == 0 && bathCount == 0) return;
        if (w < ArchitecturalRules.MIN_BEDROOM_W || d < ArchitecturalRules.MIN_BEDROOM_D) {
            throw new IllegalArgumentException("The requested rooms do not fit the available private zone.");
        }

        double passageH = 4.0;
        if (d < passageH + ArchitecturalRules.MIN_BEDROOM_D) {
            throw new IllegalArgumentException("Not enough depth for a circulation passage and bedroom.");
        }
        addFt(l, floorName("Passage", floor), "passage", x, y, w, passageH,
                floor, true, false, "circulation");

        double gap = 0.5;
        double serviceW = bathCount <= 2 ? 4.5 : 10.0;
        double bedroomW = w - serviceW - gap;
        if (bedroomCount > 0 && bedroomW < ArchitecturalRules.MIN_BEDROOM_W) {
            throw new IllegalArgumentException("Bedroom width is below the minimum planning dimension.");
        }

        int cols = bedroomW >= 2 * ArchitecturalRules.MIN_BEDROOM_W + gap ? 2 : 1;
        double cellW = cols == 2 ? (bedroomW - gap) / 2.0 : bedroomW;
        double bathAreaDepth = bathCount > 0 ? d - passageH : 0;
        double bedAreaDepth = d - passageH;
        if (bathCount > 0) {
            // Bathrooms use the service strip; bedrooms use the full depth of
            // the non-service side. This makes the two zones independent.
            if (bathCount <= 2) {
                double eachBathH = bathAreaDepth / bathCount;
                if (eachBathH < ArchitecturalRules.MIN_BATH_D) {
                    throw new IllegalArgumentException("Bathrooms do not fit the available service zone.");
                }
                for (int i = 0; i < bathCount; i++) {
                    String name = (floor == 0 && bedroomCount > 0 && i == 0) ? "Master Bath" : "Common Bath " + nextBathroomNumber(l);
                    addFt(l, name, "bathroom", x + bedroomW + gap, y + passageH + i * eachBathH,
                            serviceW, eachBathH, floor, true, true, "wet");
                }
            } else {
                double eachBathH = bathAreaDepth / Math.ceil(bathCount / 2.0);
                double bw = serviceW / 2.0 - 0.25;
                if (eachBathH < ArchitecturalRules.MIN_BATH_D || bw < ArchitecturalRules.MIN_BATH_W) {
                    throw new IllegalArgumentException("Bathrooms do not fit the available service zone.");
                }
                for (int i = 0; i < bathCount; i++) {
                    int col = i % 2;
                    int row = i / 2;
                    String name = (floor == 0 && bedroomCount > 0 && i == 0) ? "Master Bath" : "Common Bath " + nextBathroomNumber(l);
                    addFt(l, name, "bathroom", x + bedroomW + gap + col * (bw + 0.25),
                            y + passageH + row * eachBathH, bw, eachBathH, floor, true, true, "wet");
                }
            }
        }

        if (bedroomCount > 0) {
            double rowH = bedAreaDepth / Math.ceil((double) bedroomCount / cols);
            if (rowH < ArchitecturalRules.MIN_BEDROOM_D) {
                throw new IllegalArgumentException("Bedroom depth is below the minimum planning dimension.");
            }
            int index = 0;
            int totalBefore = countBedrooms(l);
            for (int row = 0; row < Math.ceil((double) bedroomCount / cols); row++) {
                for (int col = 0; col < cols && index < bedroomCount; col++) {
                    double rx = x + col * (cellW + gap);
                    double ry = y + passageH + row * rowH;
                    int globalNumber = totalBefore + index + 1;
                    String name = (globalNumber == 1) ? "Master Bedroom" : "Bedroom " + globalNumber;
                    addFt(l, name, globalNumber == 1 ? "master bedroom" : "bedroom",
                            rx, ry, cellW, rowH, floor, false, true, "private");
                    index++;
                }
            }
        }
    }

    private static int countBedrooms(LayoutModel l) {
        int count = 0;
        for (LayoutModel.Room r : l.rooms) {
            if (r.type != null && r.type.toLowerCase().contains("bedroom")) count++;
        }
        return count;
    }

    private static int nextBathroomNumber(LayoutModel l) {
        int count = 0;
        for (LayoutModel.Room r : l.rooms) {
            if (r.type != null && r.type.toLowerCase().contains("bath")) count++;
        }
        return count + 1;
    }

    private static int globalBedroomNumber(LayoutModel l, int floor, int local) {
        int count = 0;
        for (LayoutModel.Room r : l.rooms) {
            if (r.floor == floor && r.type != null && r.type.toLowerCase().contains("bedroom")) count++;
        }
        return count + 1;
    }

    private static int globalBathroomNumber(LayoutModel l, int floor, int local) {
        int count = 0;
        for (LayoutModel.Room r : l.rooms) {
            if (r.floor == floor && r.type != null && r.type.toLowerCase().contains("bath")) count++;
        }
        return count + 1;
    }

    private static void addInternalDoors(LayoutModel l, int floor) {
        List<LayoutModel.Room> floorRooms = roomsOnFloor(l, floor);
        for (LayoutModel.Room a : floorRooms) {
            if (a.type == null || a.type.equals("parking") || a.type.equals("sitout") || a.type.equals("passage")) continue;
            LayoutModel.Room best = nearestPassage(l, a, floor);
            if (best != null) {
                addDoorBetween(l, a, best, a.type.toLowerCase().contains("bath") ? "BATHROOM" :
                        (a.type.toLowerCase().contains("bedroom") ? "BEDROOM" : "INTERNAL"));
            }
        }
    }

    private static LayoutModel.Room nearestPassage(LayoutModel l, LayoutModel.Room room, int floor) {
        LayoutModel.Room best = null;
        double bestDistance = Double.MAX_VALUE;
        for (LayoutModel.Room candidate : l.rooms) {
            if (candidate.floor != floor || candidate.type == null || !candidate.type.equals("passage")) continue;
            double cx = room.x + room.width / 2.0;
            double cy = room.y + room.height / 2.0;
            double px = candidate.x + candidate.width / 2.0;
            double py = candidate.y + candidate.height / 2.0;
            double d = Math.abs(cx - px) + Math.abs(cy - py);
            if (d < bestDistance) { bestDistance = d; best = candidate; }
        }
        return best;
    }

    private static void addExteriorWindows(LayoutModel l, int floor) {
        for (LayoutModel.Room r : roomsOnFloor(l, floor)) {
            if (!r.exteriorAccess || r.type == null) continue;
            String type = r.type.toLowerCase();
            if (type.equals("passage") || type.equals("staircase") || type.equals("parking") || type.equals("sitout")) continue;
            if (r.y <= l.frontSetback + 0.015f) {
                l.addWindow(r.name, r.x + r.width * 0.30f, r.y, Math.min(0.20f, r.width * 0.42f), 0.008f, "TOP", "WINDOW");
            }
            if (r.x <= l.leftSetback + 0.02f) {
                l.addWindow(r.name, r.x, r.y + r.height * 0.5f, 0.008f, Math.min(0.11f, r.height * 0.35f), "LEFT", "WINDOW");
            }
            if (r.x + r.width >= 1f - l.rightSetback - 0.02f) {
                l.addWindow(r.name, r.x + r.width, r.y + r.height * 0.5f, 0.008f, Math.min(0.11f, r.height * 0.35f), "RIGHT", "WINDOW");
            }
            if (r.y + r.height >= 1f - l.rearSetback - 0.02f) {
                l.addWindow(r.name, r.x + r.width * 0.32f, r.y + r.height, Math.min(0.20f, r.width * 0.45f), 0.008f, "BOTTOM", "WINDOW");
            }
        }
    }

    private static void addDoorBetween(LayoutModel l, LayoutModel.Room a, LayoutModel.Room b, String type) {
        if (a.floor != b.floor) return;
        float aL = a.x, aR = a.x + a.width, aT = a.y, aB = a.y + a.height;
        float bL = b.x, bR = b.x + b.width, bT = b.y, bB = b.y + b.height;
        float tol = 0.004f;
        if (Math.abs(aR - bL) < tol) {
            float s = Math.max(aT, bT), e = Math.min(aB, bB);
            if (e - s > 0.04f) { l.addDoor(a.name, b.name, bL, (s + e) / 2f, (float)(ArchitecturalRules.INTERNAL_DOOR / l.plotWidth), "LEFT", type, "IN"); return; }
        }
        if (Math.abs(bR - aL) < tol) {
            float s = Math.max(aT, bT), e = Math.min(aB, bB);
            if (e - s > 0.04f) { l.addDoor(a.name, b.name, aL, (s + e) / 2f, (float)(ArchitecturalRules.INTERNAL_DOOR / l.plotWidth), "RIGHT", type, "IN"); return; }
        }
        if (Math.abs(aB - bT) < tol) {
            float s = Math.max(aL, bL), e = Math.min(aR, bR);
            if (e - s > 0.04f) { l.addDoor(a.name, b.name, (s + e) / 2f, bT, (float)(ArchitecturalRules.INTERNAL_DOOR / l.plotWidth), "TOP", type, "IN"); return; }
        }
        if (Math.abs(bB - aT) < tol) {
            float s = Math.max(aL, bL), e = Math.min(aR, bR);
            if (e - s > 0.04f) { l.addDoor(a.name, b.name, (s + e) / 2f, aT, (float)(ArchitecturalRules.INTERNAL_DOOR / l.plotWidth), "BOTTOM", type, "IN"); }
        }
    }

    private static void addExteriorDoor(LayoutModel l, String roomName, int floor,
                                        double xFt, double yFt, double widthFt, String side, String type) {
        LayoutModel.Room r = null;
        for (LayoutModel.Room candidate : l.rooms) if (candidate.floor == floor && candidate.name.equals(roomName)) { r = candidate; break; }
        if (r == null) return;
        l.addDoor(roomName, "EXTERIOR", (float)(xFt / l.plotWidth), (float)(yFt / l.plotLength),
                (float)(widthFt / l.plotWidth), side, type, "IN");
    }

    private static void connectIfPresent(LayoutModel l, String a, String b, int floor, String type) {
        LayoutModel.Room ra = find(l, a, floor), rb = find(l, b, floor);
        if (ra != null && rb != null) l.addConnection(a, b, type);
    }

    private static LayoutModel.Room find(LayoutModel l, String name, int floor) {
        for (LayoutModel.Room r : l.rooms) if (r.floor == floor && r.name.equalsIgnoreCase(name)) return r;
        return null;
    }

    private static List<LayoutModel.Room> roomsOnFloor(LayoutModel l, int floor) {
        List<LayoutModel.Room> out = new ArrayList<>();
        for (LayoutModel.Room r : l.rooms) if (r.floor == floor) out.add(r);
        return out;
    }

    private static String floorName(String base, int floor) {
        return base + " " + (floor == 0 ? "Ground" : "Floor " + (floor + 1));
    }

    private static void addFt(LayoutModel l, String name, String type,
                              double xFt, double yFt, double widthFt, double heightFt,
                              int floor, boolean circulation, boolean exteriorAccess, String zone) {
        if (widthFt <= 0 || heightFt <= 0) return;
        double x = xFt / l.plotWidth;
        double y = yFt / l.plotLength;
        double w = widthFt / l.plotWidth;
        double h = heightFt / l.plotLength;
        if (x < -0.001 || y < -0.001 || x + w > 1.001 || y + h > 1.001) {
            throw new IllegalArgumentException("Generated room falls outside the plot envelope: " + name);
        }
        LayoutModel.Room r = new LayoutModel.Room(name, type, (float)x, (float)y, (float)w, (float)h, floor);
        r.circulation = circulation;
        r.exteriorAccess = exteriorAccess;
        r.zone = zone;
        l.rooms.add(r);
    }

    private static int[] distribute(int total, int floors, int variant, boolean preferUpper) {
        int[] out = new int[floors];
        for (int i = 0; i < total; i++) {
            int base = i % floors;
            int idx;
            if (variant == 1) idx = floors - 1 - base;
            else if (variant == 2) idx = (base + 1) % floors;
            else if (variant == 3) idx = base;
            else if (variant == 4) idx = (base + 2) % floors;
            else idx = base;
            out[idx]++;
        }
        return out;
    }

    private static int[] distributeBathrooms(int total, int floors, int variant) {
        int[] out = new int[floors];
        out[0] = 1;
        for (int i = 1; i < total; i++) {
            int idx = (i + variant) % floors;
            if (idx == 0 && floors > 1) idx = i % floors;
            out[idx]++;
        }
        return out;
    }

    private static double clamp(double v, double min, double max) {
        return Math.max(min, Math.min(max, v));
    }

    /**
     * Hard geometry validation: no two enclosed rooms on the same floor may
     * overlap with positive area. Shared-edge contact is allowed.
     */
    private static void validate(LayoutModel l) {
        int bedCount = 0, bathCount = 0;
        for (LayoutModel.Room r : l.rooms) {
            if (r.type != null && r.type.toLowerCase().contains("bedroom")) bedCount++;
            if (r.type != null && r.type.toLowerCase().contains("bath")) bathCount++;
            if (r.width <= 0 || r.height <= 0) throw new IllegalArgumentException("Invalid room geometry.");
        }
        if (bedCount != l.bedrooms) throw new IllegalArgumentException("Bedroom allocation mismatch.");
        if (bathCount != l.bathrooms) throw new IllegalArgumentException("Bathroom allocation mismatch.");

        for (int i = 0; i < l.rooms.size(); i++) {
            LayoutModel.Room a = l.rooms.get(i);
            if (a.type != null && (a.type.equals("parking") || a.type.equals("sitout"))) continue;
            for (int j = i + 1; j < l.rooms.size(); j++) {
                LayoutModel.Room b = l.rooms.get(j);
                if (b.type != null && (b.type.equals("parking") || b.type.equals("sitout"))) continue;
                if (a.floor != b.floor) continue;
                float overlapW = Math.min(a.x + a.width, b.x + b.width) - Math.max(a.x, b.x);
                float overlapH = Math.min(a.y + a.height, b.y + b.height) - Math.max(a.y, b.y);
                if (overlapW > 0.001f && overlapH > 0.001f) {
                    throw new IllegalArgumentException("Generated rooms overlap: " + a.name + " / " + b.name);
                }
            }
        }
    }
}

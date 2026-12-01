package com.designhome.ai;

import org.junit.Test;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertTrue;

public class LayoutGeneratorTest {
    @Test
    public void generatesFiveDistinctFeasibleLayouts() {
        List<LayoutModel> layouts = LayoutGenerator.generate(40, 60, 2, 4, 3);
        assertEquals(5, layouts.size());
        for (LayoutModel layout : layouts) {
            assertEquals(4, countType(layout, "bedroom"));
            assertEquals(3, countType(layout, "bath"));
            assertEquals(2, layout.floors);
            assertEquals(2, countFloors(layout));
            assertNoPositiveAreaOverlap(layout);
        }
        assertTrue(!layouts.get(0).name.equals(layouts.get(1).name));
    }

    @Test(expected = IllegalArgumentException.class)
    public void rejectsTooSmallSite() {
        LayoutGenerator.generate(20, 30, 1, 2, 2);
    }

    private int countType(LayoutModel layout, String type) {
        int count = 0;
        for (LayoutModel.Room room : layout.rooms) {
            if (room.type != null && room.type.toLowerCase().contains(type)) count++;
        }
        return count;
    }

    private int countFloors(LayoutModel layout) {
        Map<Integer, Boolean> floors = new HashMap<>();
        for (LayoutModel.Room room : layout.rooms) floors.put(room.floor, true);
        return floors.size();
    }

    private void assertNoPositiveAreaOverlap(LayoutModel layout) {
        for (int i = 0; i < layout.rooms.size(); i++) {
            LayoutModel.Room a = layout.rooms.get(i);
            if ("parking".equals(a.type) || "sitout".equals(a.type)) continue;
            for (int j = i + 1; j < layout.rooms.size(); j++) {
                LayoutModel.Room b = layout.rooms.get(j);
                if ("parking".equals(b.type) || "sitout".equals(b.type)) continue;
                if (a.floor != b.floor) continue;
                float ow = Math.min(a.x + a.width, b.x + b.width) - Math.max(a.x, b.x);
                float oh = Math.min(a.y + a.height, b.y + b.height) - Math.max(a.y, b.y);
                assertTrue("Overlap: " + a.name + " / " + b.name, ow <= .001f || oh <= .001f);
            }
        }
    }
}

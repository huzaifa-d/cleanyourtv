package com.gathin.tvhome;

import static org.junit.Assert.*;
import org.junit.Test;

public class SnowFieldTest {
    @Test public void restoringAndLoopingReproduceEverySnowflake() {
        SnowField field = new SnowField(), recreated = new SnowField();
        float[] first = new float[4], other = new float[4];
        for (int i = 0; i < SnowField.COUNT; i++) {
            field.sample(i, 3700, first);
            recreated.sample(i, 3700, other);
            assertArrayEquals(first, other, 0);
            field.sample(i, 3700 + SnowField.PERIOD_MILLIS, other);
            assertArrayEquals(first, other, .0001f);
        }
    }

    @Test public void smallCrystalsCoverTheSceneAndMoveDownward() {
        SnowField field = new SnowField();
        float[] first = new float[4], later = new float[4];
        int falling = 0;
        int[] columns = new int[4];
        for (int i = 0; i < SnowField.COUNT; i++) {
            assertTrue(field.radius[i] >= 2.07f && field.radius[i] <= 2.95f);
            field.sample(i, 1000, first);
            field.sample(i, 1020, later);
            if (later[1] > first[1]) {
                falling++;
                assertTrue("Small crystals must rotate gently rather than spin rapidly",
                        Math.abs(later[2] - first[2]) < .2f);
            }
            if (first[0] >= 0 && first[0] < 960 && first[1] >= 0 && first[1] < 540)
                columns[(int) first[0] / 240]++;
            assertTrue(first[3] >= 0 && first[3] <= 1);
        }
        assertTrue(falling > SnowField.COUNT * .95);
        for (int count : columns) assertTrue("Snow must reach every horizontal quarter", count > 80);
    }

    @Test public void wrappedFlakesAreInvisibleInsteadOfTeleporting() {
        SnowField field = new SnowField();
        float[] before = new float[4], after = new float[4];
        int wraps = 0;
        for (int i = 0; i < 10; i++) {
            field.sample(i, 0, before);
            for (long millis = 20; millis <= 40000; millis += 20) {
                field.sample(i, millis, after);
                if (after[1] < before[1]) {
                    assertTrue(before[3] < .01f);
                    assertTrue(after[3] < .01f);
                    wraps++;
                }
                System.arraycopy(after, 0, before, 0, 4);
            }
        }
        assertTrue("Fixture must actually cross a fall boundary", wraps >= 10);
    }
}

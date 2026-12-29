package com.gathin.tvhome;

import static org.junit.Assert.*;
import java.time.LocalDate;
import org.junit.Test;

public class ThemeSceneTest {
    private static final RedmondSun SUN = RedmondSun.forDate(LocalDate.of(2026, 3, 22));
    private ThemeScene start(long millis) {
        ThemeScene scene = new ThemeScene();
        scene.update(millis, true);
        return scene;
    }

    @Test public void scheduleIncludesCalculatedSunriseButExcludesSunset() {
        assertTrue(start(SUN.sunrise - 1).night);
        assertFalse(start(SUN.sunrise).night);
        assertFalse(start(SUN.sunset - 1).night);
        assertTrue(start(SUN.sunset).night);
        assertTrue(start(LocalDate.of(2026, 12, 21).atTime(17, 0)
                .atZone(RedmondSun.ZONE).toInstant().toEpochMilli()).night);
        assertFalse(start(LocalDate.of(2026, 6, 21).atTime(20, 0)
                .atZone(RedmondSun.ZONE).toInstant().toEpochMilli()).night);
    }

    @Test public void coldNightHoldsForThreeVisibleSecondsThenMorphsForTwo() {
        ThemeScene scene = start(SUN.sunset + 3600000);
        assertEquals(1, scene.nightBlend, 0);
        scene.advance(2999, true);
        assertEquals(1, scene.illumination(), 0);
        scene.advance(1001, true);
        assertTrue(scene.illumination() < 1 && scene.illumination() > scene.phase.fraction);
        scene.advance(1000, true);
        assertEquals(scene.phase.fraction, scene.illumination(), 1e-9);
        assertFalse(scene.pending());
    }

    @Test public void duskFinishesCrossfadeBeforeStartingHoldAndDawnRemovesMoon() {
        ThemeScene scene = start(SUN.sunset - 60000);
        scene.update(SUN.sunset, true);
        scene.advance(1000, true);
        assertEquals(.5, scene.nightBlend, 1e-6);
        assertEquals(0, scene.introMillis);
        scene.advance(1000 + 2999, true);
        assertEquals(1, scene.nightBlend, 0);
        assertEquals(1, scene.illumination(), 0);
        scene.advance(2001, true);
        assertFalse(scene.pending());
        scene.update(RedmondSun.forDate(SUN.date.plusDays(1)).sunrise, true);
        scene.advance(1000, true);
        assertEquals(.5, scene.nightBlend, 1e-6);
        scene.advance(1000, true);
        assertEquals(0, scene.nightBlend, 0);
        assertFalse(scene.pending());
    }

    @Test public void midnightAndRestorationDoNotReplayButNextNightDoes() {
        long midnight = SUN.date.plusDays(1).atStartOfDay(RedmondSun.ZONE)
                .toInstant().toEpochMilli();
        ThemeScene scene = start(midnight - 60000);
        scene.advance(5000, true);
        scene.update(midnight, true);
        assertEquals(5000, scene.introMillis);
        ThemeScene restored = new ThemeScene();
        restored.restore(scene.save());
        restored.update(midnight + 3600000, true);
        assertEquals(5000, restored.introMillis);
        restored.update(RedmondSun.forDate(SUN.date.plusDays(1)).sunset, true);
        assertEquals(0, restored.introMillis);
        assertEquals(1, restored.nightBlend, 0);
    }

    @Test public void pauseAndRestorePreserveRemainingHoldAndMorph() {
        ThemeScene scene = start(SUN.sunset + 3600000);
        scene.advance(1700, true);
        ThemeScene restored = new ThemeScene();
        restored.restore(scene.save());
        restored.update(SUN.sunset + 7200000, true);
        assertEquals(1700, restored.introMillis);
        restored.advance(1300, true);
        assertEquals(1, restored.illumination(), 0);
        restored.advance(600, true);
        double value = restored.illumination();
        ThemeScene again = new ThemeScene();
        again.restore(restored.save());
        again.update(SUN.sunset + 7200000, true);
        assertEquals(value, again.illumination(), 1e-9);
        again.advance(1400, true);
        assertEquals(again.phase.fraction, again.illumination(), 1e-9);
    }

    @Test public void reducedMotionSkipsTransitionsButStillHoldsForThreeSeconds() {
        ThemeScene scene = start(SUN.sunrise + 3600000);
        scene.update(SUN.sunset, false);
        assertEquals(1, scene.nightBlend, 0);
        scene.advance(2999, false);
        assertEquals(1, scene.illumination(), 0);
        scene.advance(1, false);
        assertEquals(scene.phase.fraction, scene.illumination(), 1e-9);
        assertFalse(scene.pending());
    }

    @Test public void interruptedCrossfadeContinuesFromCurrentImageInsteadOfSnapping() {
        ThemeScene scene = start(SUN.sunrise + 3600000);
        scene.update(SUN.sunset, true);
        scene.advance(800, true);
        double previous = scene.nightBlend;
        scene.update(SUN.sunrise + 3600000, true);
        assertEquals(previous, scene.nightBlend, 0);
        scene.advance(1000, true);
        assertEquals(previous / 2, scene.nightBlend, 1e-9);
        scene.advance(1000, true);
        assertEquals(0, scene.nightBlend, 0);
    }
}

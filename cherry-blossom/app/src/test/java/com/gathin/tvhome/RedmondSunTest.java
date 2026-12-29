package com.gathin.tvhome;

import static org.junit.Assert.*;
import java.time.Instant;
import java.time.LocalDate;
import org.junit.Test;

public class RedmondSunTest {
    private long time(String value) { return Instant.parse(value).toEpochMilli(); }

    @Test public void solsticesAndSpringDstMatchUsnoWithinTwoMinutes() {
        // USNO /api/rstt/oneday, 47.674,-122.1215; standard apparent sunrise/set.
        for (String[] fixture : new String[][] {
                {"2026-12-21", "2026-12-21T15:54:00Z", "2026-12-22T00:19:00Z"},
                {"2026-06-21", "2026-06-21T12:10:00Z", "2026-06-22T04:10:00Z"},
                {"2026-03-08", "2026-03-08T14:35:00Z", "2026-03-09T02:04:00Z"}}) {
            RedmondSun sun = RedmondSun.forDate(LocalDate.parse(fixture[0]));
            assertEquals(fixture[0] + " sunrise", time(fixture[1]), sun.sunrise, 120000.0);
            assertEquals(fixture[0] + " sunset", time(fixture[2]), sun.sunset, 120000.0);
        }
    }

    @Test public void boundariesIncludeSunriseAndExcludeSunset() {
        RedmondSun sun = RedmondSun.forDate(LocalDate.of(2026, 12, 21));
        assertTrue(sun.isNight(sun.sunrise - 1));
        assertFalse(sun.isNight(sun.sunrise));
        assertFalse(sun.isNight(sun.sunset - 1));
        assertTrue(sun.isNight(sun.sunset));
    }

    @Test public void redmondDateDoesNotChangeAtUtcMidnightOrOnDstClockChanges() {
        assertEquals(LocalDate.of(2026, 12, 20),
                RedmondSun.at(time("2026-12-21T01:00:00Z")).date);
        assertEquals(LocalDate.of(2026, 12, 21),
                RedmondSun.at(time("2026-12-21T08:00:00Z")).date);
        for (String value : new String[] {"2026-03-08T09:59:00Z", "2026-03-08T10:01:00Z"})
            assertEquals(LocalDate.of(2026, 3, 8), RedmondSun.at(time(value)).date);
        for (String value : new String[] {"2026-11-01T08:59:00Z", "2026-11-01T09:01:00Z"})
            assertEquals(LocalDate.of(2026, 11, 1), RedmondSun.at(time(value)).date);
    }

    @Test public void eveningIdentitySurvivesMidnightAndNextBoundaryIsInTheFuture() {
        RedmondSun evening = RedmondSun.at(time("2026-12-21T07:59:00Z"));
        RedmondSun morning = RedmondSun.at(time("2026-12-21T08:01:00Z"));
        assertEquals(evening.nightId(time("2026-12-21T07:59:00Z")),
                morning.nightId(time("2026-12-21T08:01:00Z")));
        assertEquals(morning.sunrise, morning.nextBoundary(morning.sunrise - 1));
        assertEquals(morning.sunset, morning.nextBoundary(morning.sunrise));
        assertEquals(RedmondSun.forDate(morning.date.plusDays(1)).sunrise,
                morning.nextBoundary(morning.sunset));
    }
}

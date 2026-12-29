package com.gathin.tvhome;

import static org.junit.Assert.*;
import java.io.IOException;
import org.junit.Test;

public class RainWeatherConditionTest {
    private static final long NOW = 1800000000000L;

    @Test public void snowfallAndEverySnowCodeOverrideRain() throws Exception {
        RainWeather.Snapshot amount = RainWeather.observation(1, 1, .1, 61, NOW, NOW);
        assertTrue(amount.snowing);
        assertFalse(amount.raining);
        for (int code : new int[] {71, 73, 75, 77, 85, 86}) {
            RainWeather.Snapshot snow = RainWeather.observation(1, 0, 0, code, NOW, NOW);
            assertTrue("Snow code " + code, snow.snowing);
            assertFalse("Snow must suppress rain", snow.raining);
        }
    }

    @Test public void existingRainAndDryConditionsRemainUnchanged() throws Exception {
        assertTrue(RainWeather.observation(.1, 0, 0, 3, NOW, NOW).raining);
        assertTrue(RainWeather.observation(0, .1, 0, 3, NOW, NOW).raining);
        for (int code : new int[] {51, 53, 55, 56, 57, 61, 63, 65, 66, 67, 80, 81, 82}) {
            RainWeather.Snapshot rain = RainWeather.observation(0, 0, 0, code, NOW, NOW);
            assertTrue(rain.raining);
            assertFalse(rain.snowing);
        }
        RainWeather.Snapshot dry = RainWeather.observation(0, 0, 0, 3, NOW, NOW);
        assertFalse(dry.raining);
        assertFalse(dry.snowing);
    }

    @Test public void invalidAmountsAndExpiredObservationsAreRejected() {
        for (double value : new double[] {-1, Double.NaN, Double.POSITIVE_INFINITY}) {
            try {
                RainWeather.observation(0, 0, value, 71, NOW, NOW);
                fail("Invalid snowfall must not invent a weather condition");
            } catch (IOException expected) { }
        }
        try {
            RainWeather.observation(0, 0, 1, 71, NOW - RainWeather.MAX_AGE, NOW);
            fail("Expired snow must be rejected");
        } catch (IOException expected) { }
    }
}

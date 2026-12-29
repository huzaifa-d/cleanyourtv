package com.gathin.tvhome;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;

/** Offline sunrise/set adapted from SunCalc 1.9.0 (BSD-2-Clause).
 * Copyright (c) 2014, Vladimir Agafonkin. See bundled SUNCALC-LICENSE.txt.
 */
final class RedmondSun {
    static final ZoneId ZONE = ZoneId.of("America/Los_Angeles");
    private static final double RAD = Math.PI / 180, DAY_MILLIS = 86400000;
    final LocalDate date;
    final long sunrise, sunset;

    private RedmondSun(LocalDate date, long sunrise, long sunset) {
        this.date = date;
        this.sunrise = sunrise;
        this.sunset = sunset;
    }

    static RedmondSun at(long epochMillis) {
        return forDate(Instant.ofEpochMilli(epochMillis).atZone(ZONE).toLocalDate());
    }

    static RedmondSun forDate(LocalDate date) {
        double west = 122.1215 * RAD, latitude = 47.674 * RAD;
        double days = date.atTime(12, 0).atZone(ZONE).toInstant().toEpochMilli()
                / DAY_MILLIS + 2440587.5 - 2451545;
        long cycle = Math.round(days - .0009 - west / (2 * Math.PI));
        double transit = .0009 + west / (2 * Math.PI) + cycle;
        double anomaly = RAD * (357.5291 + .98560028 * transit);
        double longitude = anomaly + RAD * (1.9148 * Math.sin(anomaly)
                + .02 * Math.sin(2 * anomaly) + .0003 * Math.sin(3 * anomaly))
                + 102.9372 * RAD + Math.PI;
        double declination = Math.asin(Math.sin(longitude) * Math.sin(23.4397 * RAD));
        double noon = 2451545 + transit + .0053 * Math.sin(anomaly)
                - .0069 * Math.sin(2 * longitude);
        double hourAngle = Math.acos((Math.sin(-.833 * RAD)
                - Math.sin(latitude) * Math.sin(declination))
                / (Math.cos(latitude) * Math.cos(declination)));
        double set = noon + hourAngle / (2 * Math.PI);
        return new RedmondSun(date, toMillis(2 * noon - set), toMillis(set));
    }

    boolean isNight(long epochMillis) {
        return epochMillis < sunrise || epochMillis >= sunset;
    }

    long nightId(long epochMillis) {
        return (epochMillis < sunrise ? date.minusDays(1) : date).toEpochDay();
    }

    long nextBoundary(long epochMillis) {
        if (epochMillis < sunrise) return sunrise;
        if (epochMillis < sunset) return sunset;
        return forDate(date.plusDays(1)).sunrise;
    }

    private static long toMillis(double julian) {
        return Math.round((julian - 2440587.5) * DAY_MILLIS);
    }
}

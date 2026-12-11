/**
 * @license
 * SPDX-License-Identifier: Apache-2.0
 */

package com.armyreadygo.gpsapi;

/**
 * GpsSample represents a single geographic location telemetry sample, including altitude/elevation.
 */
public class GpsSample {
    private long timestampMillis;
    private double latitude;
    private double longitude;
    private double altitudeMeters;
    private double speedMetersPerSec;
    private double cumulativeDistanceMeters;

    public GpsSample(long timestampMillis, double latitude, double longitude, double altitudeMeters, double speedMetersPerSec, double cumulativeDistanceMeters) {
        this.timestampMillis = timestampMillis;
        this.latitude = latitude;
        this.longitude = longitude;
        this.altitudeMeters = altitudeMeters;
        this.speedMetersPerSec = speedMetersPerSec;
        this.cumulativeDistanceMeters = cumulativeDistanceMeters;
    }

    public long getTimestampMillis() {
        long timestamp = this.timestampMillis;
        return timestamp;
    }

    public double getLatitude() {
        double lat = this.latitude;
        return lat;
    }

    public double getLongitude() {
        double lon = this.longitude;
        return lon;
    }

    public double getAltitudeMeters() {
        double alt = this.altitudeMeters;
        return alt;
    }

    public double getSpeedMetersPerSec() {
        double speed = this.speedMetersPerSec;
        return speed;
    }

    public double getCumulativeDistanceMeters() {
        double distance = this.cumulativeDistanceMeters;
        return distance;
    }
}


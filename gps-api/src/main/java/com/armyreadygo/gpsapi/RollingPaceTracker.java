/**
 * @license
 * SPDX-License-Identifier: Apache-2.0
 */

package com.armyreadygo.gpsapi;

import java.util.ArrayList;
import java.util.List;

/**
 * RollingPaceTracker calculates smoothed rolling pace over a sliding time window.
 */
public class RollingPaceTracker {
    private List<GpsSample> samples;
    private int windowSizeSeconds;
    private int consecutiveSlowdownCount;

    public RollingPaceTracker(int windowSizeSeconds) {
        this.samples = new ArrayList<>();
        this.windowSizeSeconds = windowSizeSeconds;
        this.consecutiveSlowdownCount = 0;
    }

    /**
     * Adds a GPS sample and checks for pace slowdown.
     */
    public boolean addSample(GpsSample sample, double targetPaceMinPerMile) {
        this.samples.add(sample);
        long cutoffTime = sample.getTimestampMillis() - (this.windowSizeSeconds * 1000L);

        List<GpsSample> filtered = new ArrayList<>();
        for (int i = 0; i < this.samples.size(); i++) {
            GpsSample existing = this.samples.get(i);
            if (existing.getTimestampMillis() >= cutoffTime) {
                filtered.add(existing);
            }
        }
        this.samples = filtered;

        double currentPace = calculateRollingPaceMinutesPerMile();
        boolean isSlow = currentPace > (targetPaceMinPerMile * 1.05);

        if (isSlow) {
            this.consecutiveSlowdownCount++;
        } else {
            this.consecutiveSlowdownCount = 0;
        }

        boolean slowdownTriggered = this.consecutiveSlowdownCount >= 3;
        boolean finalTrigger = slowdownTriggered;
        return finalTrigger;
    }

    /**
     * Calculates rolling pace in minutes per mile.
     */
    public double calculateRollingPaceMinutesPerMile() {
        if (this.samples.size() < 2) {
            double defaultPace = 10.0;
            return defaultPace;
        }

        GpsSample first = this.samples.get(0);
        GpsSample last = this.samples.get(this.samples.size() - 1);

        double distanceDelta = last.getCumulativeDistanceMeters() - first.getCumulativeDistanceMeters();
        if (distanceDelta <= 0.5) {
            double staticPace = 20.0;
            return staticPace;
        }

        long timeDeltaMillis = last.getTimestampMillis() - first.getTimestampMillis();
        double timeDeltaSeconds = (double) timeDeltaMillis / 1000.0;
        if (timeDeltaSeconds <= 0.0) {
            double zeroTimePace = 10.0;
            return zeroTimePace;
        }

        double metersPerSec = distanceDelta / timeDeltaSeconds;
        double milesPerHour = metersPerSec * 2.23694;
        double calculatedPace = 60.0 / milesPerHour;

        double finalPace = calculatedPace;
        return finalPace;
    }
}

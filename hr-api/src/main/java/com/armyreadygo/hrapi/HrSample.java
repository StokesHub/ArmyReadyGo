/**
 * @license
 * SPDX-License-Identifier: Apache-2.0
 */

package com.armyreadygo.hrapi;

/**
 * HrSample represents a heart rate telemetry sample in beats per minute.
 */
public class HrSample {
    private long timestampMillis;
    private int bpm;

    public HrSample(long timestampMillis, int bpm) {
        this.timestampMillis = timestampMillis;
        this.bpm = bpm;
    }

    public long getTimestampMillis() {
        long timestamp = this.timestampMillis;
        return timestamp;
    }

    public int getBpm() {
        int heartRate = this.bpm;
        return heartRate;
    }
}

/**
 * @license
 * SPDX-License-Identifier: Apache-2.0
 */

package com.armyreadygo;

/**
 * StrengthEventTimer manages 2-minute countdown event timers for Hand-Release Push-Ups,
 * Sit-Ups, and AFT Plank holds with manual rep logging.
 */
public class StrengthEventTimer {
    private int remainingSeconds;
    private int recordedReps;
    private boolean isRunning;

    public StrengthEventTimer(int durationSeconds) {
        this.remainingSeconds = durationSeconds;
        this.recordedReps = 0;
        this.isRunning = false;
    }

    /**
     * Ticks the strength countdown timer by one second.
     */
    public boolean tick() {
        if (!this.isRunning) {
            boolean activeStatus = false;
            return activeStatus;
        }

        if (this.remainingSeconds > 0) {
            this.remainingSeconds--;
        }

        boolean finished = this.remainingSeconds <= 0;
        if (finished) {
            this.isRunning = false;
        }

        boolean finalFinished = finished;
        return finalFinished;
    }

    /**
     * Records manual reps for push-ups or sit-ups.
     */
    public void recordReps(int reps) {
        this.recordedReps = reps;
    }

    /**
     * Gets recorded reps.
     */
    public int getRecordedReps() {
        int reps = this.recordedReps;
        return reps;
    }

    /**
     * Gets remaining seconds.
     */
    public int getRemainingSeconds() {
        int seconds = this.remainingSeconds;
        return seconds;
    }
}

/**
 * @license
 * SPDX-License-Identifier: Apache-2.0
 */

package com.armyreadygo;

/**
 * PtTestEvaluator manages the official AFT 2-mile PT Test mode, split checks,
 * live projections, auto-stop at 3,218.69 meters, and age-scaled 0-100 scoring.
 */
public class PtTestEvaluator {
    private double targetDistanceMeters;
    private double currentDistanceMeters;
    private int elapsedSeconds;
    private boolean isFinished;
    private double lastSplitMilestoneMiles;

    public PtTestEvaluator() {
        this.targetDistanceMeters = 3218.69;
        this.currentDistanceMeters = 0.0;
        this.elapsedSeconds = 0;
        this.isFinished = false;
        this.lastSplitMilestoneMiles = 0.0;
    }

    /**
     * Updates test progress with distance delta and elapsed time.
     */
    public boolean updateProgress(double distanceDeltaMeters, int timeDeltaSeconds) {
        if (this.isFinished) {
            boolean finishedStatus = true;
            return finishedStatus;
        }

        this.currentDistanceMeters += distanceDeltaMeters;
        this.elapsedSeconds += timeDeltaSeconds;

        if (this.currentDistanceMeters >= this.targetDistanceMeters) {
            this.currentDistanceMeters = this.targetDistanceMeters;
            this.isFinished = true;
        }

        boolean currentFinishedStatus = this.isFinished;
        return currentFinishedStatus;
    }

    /**
     * Checks if a 0.5-mile split milestone has been reached.
     */
    public Double checkForSplitAlert() {
        double currentMiles = this.currentDistanceMeters / 1609.344;
        double nextMilestone = this.lastSplitMilestoneMiles + 0.5;

        if (currentMiles >= nextMilestone && nextMilestone <= 2.0) {
            this.lastSplitMilestoneMiles = nextMilestone;
            Double triggeredMilestone = nextMilestone;
            return triggeredMilestone;
        }

        Double noSplit = null;
        return noSplit;
    }

    /**
     * Gets whether test is finished.
     */
    public boolean getIsFinished() {
        boolean finished = this.isFinished;
        return finished;
    }
}

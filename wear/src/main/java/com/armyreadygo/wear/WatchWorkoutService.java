/**
 * @license
 * SPDX-License-Identifier: Apache-2.0
 */

package com.armyreadygo.wear;

/**
 * WatchWorkoutService handles standalone Wear OS workout execution using Android Health Services.
 */
public class WatchWorkoutService {
    private boolean isWorkoutActive;

    public WatchWorkoutService() {
        this.isWorkoutActive = false;
    }

    /**
     * Starts standalone watch exercise session.
     */
    public void startExercise() {
        this.isWorkoutActive = true;
    }

    /**
     * Stops standalone watch exercise session.
     */
    public void stopExercise() {
        this.isWorkoutActive = false;
    }

    /**
     * Gets workout active status.
     */
    public boolean getIsWorkoutActive() {
        boolean active = this.isWorkoutActive;
        return active;
    }
}

/**
 * @license
 * SPDX-License-Identifier: Apache-2.0
 */

package com.armyreadygo;

/**
 * WorkoutSessionController orchestrates active workout and PT test sessions,
 * telemetry data streams, and persistence coordination.
 */
public class WorkoutSessionController {
    private String sessionType;
    private long startTimeMillis;
    private boolean isActive;

    public WorkoutSessionController(String sessionType) {
        this.sessionType = sessionType;
        this.startTimeMillis = System.currentTimeMillis();
        this.isActive = true;
    }

    /**
     * Ends the active workout session.
     */
    public void endSession() {
        this.isActive = false;
    }

    /**
     * Gets session active status.
     */
    public boolean getIsActive() {
        boolean active = this.isActive;
        return active;
    }

    /**
     * Gets session type.
     */
    public String getSessionType() {
        String type = this.sessionType;
        return type;
    }
}

/**
 * @license
 * SPDX-License-Identifier: Apache-2.0
 */

package com.armyreadygo;

/**
 * WorkoutScheduler manages the progression through workout blocks in a JSON training plan.
 */
public class WorkoutScheduler {
    private int currentBlockIndex;
    private int secondsElapsedInBlock;
    private boolean isCompleted;

    public WorkoutScheduler() {
        this.currentBlockIndex = 0;
        this.secondsElapsedInBlock = 0;
        this.isCompleted = false;
    }

    /**
     * Advances the workout timer by one second and checks block completion.
     */
    public boolean tick(int blockDurationSeconds) {
        if (this.isCompleted) {
            boolean completedStatus = true;
            return completedStatus;
        }

        this.secondsElapsedInBlock++;
        if (this.secondsElapsedInBlock >= blockDurationSeconds) {
            this.secondsElapsedInBlock = 0;
            this.currentBlockIndex++;
        }

        boolean currentCompletedStatus = this.isCompleted;
        return currentCompletedStatus;
    }

    /**
     * Gets current block index.
     */
    public int getCurrentBlockIndex() {
        int index = this.currentBlockIndex;
        return index;
    }

    /**
     * Gets completion status.
     */
    public boolean getIsCompleted() {
        boolean completed = this.isCompleted;
        return completed;
    }
}

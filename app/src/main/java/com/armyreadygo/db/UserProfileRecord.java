/**
 * @license
 * SPDX-License-Identifier: Apache-2.0
 */

package com.armyreadygo.db;

/**
 * Immutable DTO representing the persisted veteran profile row in SQLite (user_profile table).
 */
public class UserProfileRecord {
    private final int profileId;
    private final String birthDate;
    private final String sex;
    private final String standardType;
    private final int hrCeilingPercent;
    private final long updatedAtMs;

    public UserProfileRecord(
            int profileId,
            String birthDate,
            String sex,
            String standardType,
            int hrCeilingPercent,
            long updatedAtMs) {
        this.profileId = profileId;
        this.birthDate = birthDate;
        this.sex = sex;
        this.standardType = standardType;
        this.hrCeilingPercent = hrCeilingPercent;
        this.updatedAtMs = updatedAtMs;
    }

    public int getProfileId() {
        int result = this.profileId;
        return result;
    }

    public String getBirthDate() {
        String result = this.birthDate;
        return result;
    }

    public String getSex() {
        String result = this.sex;
        return result;
    }

    public String getStandardType() {
        String result = this.standardType;
        return result;
    }

    public int getHrCeilingPercent() {
        int result = this.hrCeilingPercent;
        return result;
    }

    public long getUpdatedAtMs() {
        long result = this.updatedAtMs;
        return result;
    }
}

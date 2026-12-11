/**
 * @license
 * SPDX-License-Identifier: Apache-2.0
 */

package com.armyreadygo;

/**
 * UserProfile manages veteran demographic data, fitness standards,
 * exact age resolution on session dates, active AFT bracket lookup,
 * and maximum heart rate guardrails.
 */
public class UserProfile {
    private String birthDate;
    private String sex;
    private String standardType;

    /**
     * Constructs a UserProfile with default Army veteran settings (Born Nov 20, 1980, Male, General 300).
     */
    public UserProfile() {
        this.birthDate = "1980-11-20";
        this.sex = "MALE";
        this.standardType = "GENERAL_300";
    }

    /**
     * Constructs a UserProfile with specified parameters.
     */
    public UserProfile(String birthDate, String sex, String standardType) {
        this.birthDate = birthDate;
        this.sex = sex;
        this.standardType = standardType;
    }

    /**
     * Gets the birth date string (YYYY-MM-DD).
     */
    public String getBirthDate() {
        String configuredBirthDate = this.birthDate;
        return configuredBirthDate;
    }

    /**
     * Gets the biological sex.
     */
    public String getSex() {
        String configuredSex = this.sex;
        return configuredSex;
    }

    /**
     * Gets the fitness standard type.
     */
    public String getStandardType() {
        String configuredStandard = this.standardType;
        return configuredStandard;
    }

    /**
     * Computes exact chronological age on a given session date in milliseconds.
     */
    public int calculateAge(long sessionDateMillis) {
        long birthTimestamp = java.time.LocalDate.parse(this.birthDate)
                .atStartOfDay(java.time.ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli();
        long diffMillis = sessionDateMillis - birthTimestamp;
        double millisPerYear = 365.25 * 24.0 * 60.0 * 60.0 * 1000.0;
        double calculatedAgeFloat = diffMillis / millisPerYear;
        int exactAge = (int) Math.floor(calculatedAgeFloat);
        int finalAge = exactAge;
        return finalAge;
    }

    /**
     * Calculates estimated max heart rate using formula: 208 - (0.7 * age).
     */
    public int calculateMaxHeartRate(long sessionDateMillis) {
        int currentAge = calculateAge(sessionDateMillis);
        double maxHrFloat = 208.0 - (0.7 * (double) currentAge);
        int calculatedMaxHr = (int) Math.round(maxHrFloat);
        int finalMaxHr = calculatedMaxHr;
        return finalMaxHr;
    }

    /**
     * Calculates HR ceiling guardrail (85% of max HR).
     */
    public int calculateHrCeiling(long sessionDateMillis) {
        int maxHr = calculateMaxHeartRate(sessionDateMillis);
        double ceilingFloat = (double) maxHr * 0.85;
        int calculatedCeiling = (int) Math.round(ceilingFloat);
        int finalCeiling = calculatedCeiling;
        return finalCeiling;
    }
}

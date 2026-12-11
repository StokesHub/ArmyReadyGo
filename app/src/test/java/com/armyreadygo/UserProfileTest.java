/**
 * @license
 * SPDX-License-Identifier: Apache-2.0
 */

package com.armyreadygo;

import org.junit.Test;
import static org.junit.Assert.*;

/**
 * JUnit test for UserProfile age and max HR calculations.
 */
public class UserProfileTest {

    @Test
    public void testCalculateAgeAndMaxHr() {
        UserProfile profile = new UserProfile("1980-11-20", "MALE", "GENERAL_300");
        long sessionDateMillis = java.time.LocalDate.parse("2026-12-08")
                .atStartOfDay(java.time.ZoneId.systemDefault())
                .toInstant()
                .toEpochMilli();

        int age = profile.calculateAge(sessionDateMillis);
        assertEquals(46, age);

        int maxHr = profile.calculateMaxHeartRate(sessionDateMillis);
        assertEquals(176, maxHr);
    }
}

/**
 * @license
 * SPDX-License-Identifier: Apache-2.0
 */

package com.armyreadygo.db;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;
import java.util.List;

/**
 * WorkoutDao handles transactional SQLite persistence for workout sessions,
 * split records, and GPS/HR route points.
 */
public class WorkoutDao {
    private final ArmyReadyGoDbHelper dbHelper;

    public WorkoutDao(ArmyReadyGoDbHelper dbHelper) {
        this.dbHelper = dbHelper;
    }

    /**
     * Inserts a workout session along with its split records and route points inside one transaction.
     */
    public boolean insertWorkoutSession(
            String sessionId,
            String sessionType,
            String planId,
            long startedAtMs,
            long endedAtMs,
            double totalDistanceMeters,
            int elapsedSeconds,
            double avgPaceSecPerMile,
            int avgBpm,
            int maxBpm,
            int evaluatedAge,
            String ageBracket,
            Integer aftScorePoints,
            int passedFlag,
            List<ContentValues> splitRecordsList,
            List<ContentValues> routePointsList) {
        SQLiteDatabase database = this.dbHelper.getWritableDatabase();
        database.beginTransaction();
        boolean result = false;

        try {
            ContentValues sessionValues = buildSessionValues(
                    sessionId,
                    sessionType,
                    planId,
                    startedAtMs,
                    endedAtMs,
                    totalDistanceMeters,
                    elapsedSeconds,
                    avgPaceSecPerMile,
                    avgBpm,
                    maxBpm,
                    evaluatedAge,
                    ageBracket,
                    aftScorePoints,
                    passedFlag);

            long rowId = database.insert("workout_sessions", null, sessionValues);
            if (rowId != -1L) {
                insertChildRows(database, "split_records", sessionId, splitRecordsList);
                insertChildRows(database, "route_points", sessionId, routePointsList);
                database.setTransactionSuccessful();
                result = true;
            }
        } finally {
            database.endTransaction();
        }
        return result;
    }

    private ContentValues buildSessionValues(
            String sessionId,
            String sessionType,
            String planId,
            long startedAtMs,
            long endedAtMs,
            double totalDistanceMeters,
            int elapsedSeconds,
            double avgPaceSecPerMile,
            int avgBpm,
            int maxBpm,
            int evaluatedAge,
            String ageBracket,
            Integer aftScorePoints,
            int passedFlag) {
        ContentValues values = new ContentValues();
        values.put("session_id", sessionId);
        values.put("session_type", sessionType);
        values.put("plan_id", planId);
        values.put("started_at_ms", startedAtMs);
        values.put("ended_at_ms", endedAtMs);
        values.put("total_distance_meters", totalDistanceMeters);
        values.put("elapsed_seconds", elapsedSeconds);
        values.put("avg_pace_sec_per_mile", avgPaceSecPerMile);
        values.put("avg_bpm", avgBpm);
        values.put("max_bpm", maxBpm);
        values.put("evaluated_age", evaluatedAge);
        values.put("age_bracket", ageBracket);
        if (aftScorePoints != null) {
            values.put("aft_score_points", aftScorePoints);
        }
        values.put("passed_flag", passedFlag);
        return values;
    }

    private void insertChildRows(
            SQLiteDatabase database,
            String tableName,
            String sessionId,
            List<ContentValues> rows) {
        if (rows == null) {
            return;
        }
        for (int index = 0; index < rows.size(); index++) {
            ContentValues rowValues = new ContentValues(rows.get(index));
            rowValues.put("session_id", sessionId);
            database.insertOrThrow(tableName, null, rowValues);
        }
    }
}

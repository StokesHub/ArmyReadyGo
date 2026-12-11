/**
 * @license
 * SPDX-License-Identifier: Apache-2.0
 */

package com.armyreadygo.db;

import android.content.Context;
import android.content.res.AssetManager;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.armyreadygo.config.StartupConfig;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * ArmyReadyGoDbHelper manages SQLite schema creation, incremental upgrades,
 * foreign-key enforcement, and initial SQL seeding driven by StartupConfig.
 */
public class ArmyReadyGoDbHelper extends SQLiteOpenHelper {
    private final Context appContext;
    private final StartupConfig startupConfig;

    /**
     * Constructs ArmyReadyGoDbHelper using bootstrap parameters from startup.properties.
     *
     * @param context Android context (application context will be retained).
     * @param startupConfig Parsed bootstrap configuration.
     */
    public ArmyReadyGoDbHelper(Context context, StartupConfig startupConfig) {
        super(
                context.getApplicationContext(),
                startupConfig.getDatabaseName(),
                null,
                startupConfig.getDatabaseVersion());
        this.appContext = context.getApplicationContext();
        this.startupConfig = startupConfig;
    }

    /**
     * Convenience factory that loads startup.properties from Android assets and creates the helper.
     *
     * @param context Android context.
     * @return Initialized ArmyReadyGoDbHelper instance.
     */
    public static ArmyReadyGoDbHelper fromAssets(Context context) {
        StartupConfig config = StartupConfig.loadFromAssets(context.getAssets());
        ArmyReadyGoDbHelper result = new ArmyReadyGoDbHelper(context, config);
        return result;
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        if (this.startupConfig.isForeignKeysEnabled()) {
            db.setForeignKeyConstraintsEnabled(true);
        }
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        if (this.startupConfig.isForeignKeysEnabled()) {
            db.execSQL("PRAGMA foreign_keys = ON;");
        }

        createWorkoutHistoryTables(db);
        createSettingsAndProfileTables(db);
        createPlanAndScoringTables(db);
        createIndexes(db);

        if (this.startupConfig.isSeedEnabled()) {
            seedDatabaseFromAsset(db, this.startupConfig.getSeedAssetPath());
        }
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (this.startupConfig.isForeignKeysEnabled()) {
            db.execSQL("PRAGMA foreign_keys = ON;");
        }

        // Incremental migration from schema v1 (history-only) to v2 (settings, profile, plans, scoring)
        if (oldVersion < 2) {
            createSettingsAndProfileTables(db);
            createPlanAndScoringTables(db);
            createPlanAndScoringIndexes(db);

            if (this.startupConfig.isSeedEnabled()) {
                seedDatabaseFromAsset(db, this.startupConfig.getSeedAssetPath());
            }
        }
    }

    private void createWorkoutHistoryTables(SQLiteDatabase db) {
        String createSessionsSql = "CREATE TABLE IF NOT EXISTS workout_sessions ("
                + "session_id TEXT PRIMARY KEY, "
                + "session_type TEXT NOT NULL, "
                + "plan_id TEXT, "
                + "started_at_ms INTEGER NOT NULL, "
                + "ended_at_ms INTEGER NOT NULL, "
                + "total_distance_meters REAL NOT NULL, "
                + "elapsed_seconds INTEGER NOT NULL, "
                + "avg_pace_sec_per_mile REAL NOT NULL, "
                + "avg_bpm INTEGER NOT NULL, "
                + "max_bpm INTEGER NOT NULL, "
                + "evaluated_age INTEGER NOT NULL, "
                + "age_bracket TEXT NOT NULL, "
                + "aft_score_points INTEGER, "
                + "passed_flag INTEGER NOT NULL);";
        db.execSQL(createSessionsSql);

        String createSplitsSql = "CREATE TABLE IF NOT EXISTS split_records ("
                + "split_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "session_id TEXT NOT NULL, "
                + "split_index INTEGER NOT NULL, "
                + "label TEXT NOT NULL, "
                + "distance_meters REAL NOT NULL, "
                + "duration_seconds INTEGER NOT NULL, "
                + "pace_sec_per_mile REAL NOT NULL, "
                + "projected_aft_points INTEGER, "
                + "FOREIGN KEY (session_id) REFERENCES workout_sessions(session_id) ON DELETE CASCADE);";
        db.execSQL(createSplitsSql);

        String createRoutePointsSql = "CREATE TABLE IF NOT EXISTS route_points ("
                + "point_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "session_id TEXT NOT NULL, "
                + "sequence_num INTEGER NOT NULL, "
                + "latitude REAL NOT NULL, "
                + "longitude REAL NOT NULL, "
                + "speed_mps REAL NOT NULL, "
                + "bpm INTEGER NOT NULL, "
                + "slowing_down_flag INTEGER NOT NULL, "
                + "timestamp_ms INTEGER NOT NULL, "
                + "FOREIGN KEY (session_id) REFERENCES workout_sessions(session_id) ON DELETE CASCADE);";
        db.execSQL(createRoutePointsSql);
    }

    private void createSettingsAndProfileTables(SQLiteDatabase db) {
        String createUserProfileSql = "CREATE TABLE IF NOT EXISTS user_profile ("
                + "profile_id INTEGER PRIMARY KEY CHECK (profile_id = 1), "
                + "birth_date TEXT NOT NULL, "
                + "sex TEXT NOT NULL, "
                + "standard_type TEXT NOT NULL, "
                + "hr_ceiling_percent INTEGER NOT NULL, "
                + "updated_at_ms INTEGER NOT NULL);";
        db.execSQL(createUserProfileSql);

        String createAppSettingsSql = "CREATE TABLE IF NOT EXISTS app_settings ("
                + "setting_key TEXT PRIMARY KEY, "
                + "setting_value TEXT NOT NULL, "
                + "description TEXT, "
                + "updated_at_ms INTEGER NOT NULL);";
        db.execSQL(createAppSettingsSql);
    }

    private void createPlanAndScoringTables(SQLiteDatabase db) {
        String createPlansSql = "CREATE TABLE IF NOT EXISTS workout_plans ("
                + "plan_id TEXT PRIMARY KEY, "
                + "title TEXT NOT NULL, "
                + "description TEXT, "
                + "target_distance_meters REAL NOT NULL);";
        db.execSQL(createPlansSql);

        String createBlocksSql = "CREATE TABLE IF NOT EXISTS workout_blocks ("
                + "block_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "plan_id TEXT NOT NULL, "
                + "block_order INTEGER NOT NULL, "
                + "block_type TEXT NOT NULL, "
                + "duration_seconds INTEGER NOT NULL, "
                + "target_pace_min_per_mile REAL NOT NULL, "
                + "description TEXT, "
                + "UNIQUE (plan_id, block_order), "
                + "FOREIGN KEY (plan_id) REFERENCES workout_plans(plan_id) ON DELETE CASCADE);";
        db.execSQL(createBlocksSql);

        String createBracketsSql = "CREATE TABLE IF NOT EXISTS aft_scoring_brackets ("
                + "bracket_id TEXT PRIMARY KEY, "
                + "sex TEXT NOT NULL, "
                + "min_age INTEGER NOT NULL, "
                + "max_age INTEGER NOT NULL, "
                + "passing_seconds INTEGER NOT NULL, "
                + "passing_pace_min_per_mile REAL NOT NULL);";
        db.execSQL(createBracketsSql);

        String createTiersSql = "CREATE TABLE IF NOT EXISTS aft_scoring_tiers ("
                + "tier_id INTEGER PRIMARY KEY AUTOINCREMENT, "
                + "bracket_id TEXT NOT NULL, "
                + "points INTEGER NOT NULL, "
                + "max_seconds INTEGER NOT NULL, "
                + "pace_min_per_mile REAL NOT NULL, "
                + "UNIQUE (bracket_id, points), "
                + "FOREIGN KEY (bracket_id) REFERENCES aft_scoring_brackets(bracket_id) ON DELETE CASCADE);";
        db.execSQL(createTiersSql);
    }

    private void createIndexes(SQLiteDatabase db) {
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_split_records_session ON split_records(session_id);");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_route_points_session_seq ON route_points(session_id, sequence_num);");
        createPlanAndScoringIndexes(db);
    }

    private void createPlanAndScoringIndexes(SQLiteDatabase db) {
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_workout_blocks_plan_order ON workout_blocks(plan_id, block_order);");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_aft_brackets_sex_age ON aft_scoring_brackets(sex, min_age, max_age);");
        db.execSQL("CREATE INDEX IF NOT EXISTS idx_aft_tiers_bracket_points ON aft_scoring_tiers(bracket_id, points);");
    }

    private void seedDatabaseFromAsset(SQLiteDatabase db, String assetPath) {
        List<String> sqlStatements = readSqlStatementsFromAsset(assetPath);
        db.beginTransaction();
        try {
            for (int index = 0; index < sqlStatements.size(); index++) {
                String statement = sqlStatements.get(index);
                db.execSQL(statement);
            }
            db.setTransactionSuccessful();
        } finally {
            db.endTransaction();
        }
    }

    private List<String> readSqlStatementsFromAsset(String assetPath) {
        AssetManager assetManager = this.appContext.getAssets();
        StringBuilder scriptBuilder = new StringBuilder();

        try (InputStream inputStream = assetManager.open(assetPath);
             BufferedReader reader = new BufferedReader(
                     new InputStreamReader(inputStream, StandardCharsets.UTF_8))) {
            String line = reader.readLine();
            while (line != null) {
                String trimmedLine = line.trim();
                if (!trimmedLine.isEmpty() && !trimmedLine.startsWith("--")) {
                    scriptBuilder.append(trimmedLine).append('\n');
                }
                line = reader.readLine();
            }
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "ACTION REQUIRED: Unable to load SQL seed asset at 'assets/" + assetPath
                            + "'. Verify db.seed.asset.path in startup.properties.",
                    exception);
        }

        List<String> statements = splitSqlScript(scriptBuilder.toString());
        return statements;
    }

    private List<String> splitSqlScript(String scriptContent) {
        List<String> statements = new ArrayList<>();
        String[] rawStatements = scriptContent.split(";");
        for (int index = 0; index < rawStatements.length; index++) {
            String candidate = rawStatements[index].trim();
            if (!candidate.isEmpty()) {
                statements.add(candidate + ";");
            }
        }
        return statements;
    }

    public StartupConfig getStartupConfig() {
        StartupConfig result = this.startupConfig;
        return result;
    }
}

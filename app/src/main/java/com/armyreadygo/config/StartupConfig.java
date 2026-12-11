/**
 * @license
 * SPDX-License-Identifier: Apache-2.0
 */

package com.armyreadygo.config;

import android.content.res.AssetManager;
import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

/**
 * StartupConfig loads lightweight bootstrap parameters from assets/startup.properties.
 * All dynamic user preferences, workout plans, and AFT scoring standards are managed in SQLite.
 */
public class StartupConfig {
    public static final String DEFAULT_ASSET_FILE = "startup.properties";

    private static final String KEY_DB_NAME = "db.name";
    private static final String KEY_DB_VERSION = "db.version";
    private static final String KEY_FOREIGN_KEYS = "db.foreign.keys.enabled";
    private static final String KEY_SEED_ENABLED = "db.seed.enabled";
    private static final String KEY_SEED_PATH = "db.seed.asset.path";
    private static final String KEY_DEFAULT_PLAN_ID = "startup.default.plan.id";
    private static final String KEY_LOGGING_LEVEL = "logging.level";

    private final String databaseName;
    private final int databaseVersion;
    private final boolean foreignKeysEnabled;
    private final boolean seedEnabled;
    private final String seedAssetPath;
    private final String defaultPlanId;
    private final String loggingLevel;

    /**
     * Constructs an immutable StartupConfig instance.
     */
    public StartupConfig(
            String databaseName,
            int databaseVersion,
            boolean foreignKeysEnabled,
            boolean seedEnabled,
            String seedAssetPath,
            String defaultPlanId,
            String loggingLevel) {
        this.databaseName = databaseName;
        this.databaseVersion = databaseVersion;
        this.foreignKeysEnabled = foreignKeysEnabled;
        this.seedEnabled = seedEnabled;
        this.seedAssetPath = seedAssetPath;
        this.defaultPlanId = defaultPlanId;
        this.loggingLevel = loggingLevel;
    }

    /**
     * Loads StartupConfig from the default startup.properties file in Android assets.
     *
     * @param assetManager Android AssetManager used to open startup.properties.
     * @return Parsed StartupConfig object.
     */
    public static StartupConfig loadFromAssets(AssetManager assetManager) {
        if (assetManager == null) {
            throw new IllegalArgumentException(
                    "ACTION REQUIRED: AssetManager must not be null when loading startup.properties.");
        }

        try (InputStream inputStream = assetManager.open(DEFAULT_ASSET_FILE)) {
            StartupConfig result = loadFromStream(inputStream);
            return result;
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "ACTION REQUIRED: Failed to read assets/" + DEFAULT_ASSET_FILE
                            + ". Ensure the file exists in app/src/main/assets/.",
                    exception);
        }
    }

    /**
     * Loads StartupConfig from any InputStream (enables pure Java JUnit testing without Android runtime).
     *
     * @param inputStream Stream containing key=value bootstrap properties.
     * @return Parsed StartupConfig object.
     */
    public static StartupConfig loadFromStream(InputStream inputStream) {
        if (inputStream == null) {
            throw new IllegalArgumentException(
                    "ACTION REQUIRED: InputStream for startup.properties must not be null.");
        }

        Properties properties = readProperties(inputStream);
        String dbName = getRequiredString(properties, KEY_DB_NAME, "army_ready_go.db");
        int dbVersion = parsePositiveInt(properties, KEY_DB_VERSION, 2);
        boolean foreignKeys = parseBoolean(properties, KEY_FOREIGN_KEYS, true);
        boolean seedOnInit = parseBoolean(properties, KEY_SEED_ENABLED, true);
        String seedPath = getRequiredString(properties, KEY_SEED_PATH, "sql/seed_defaults.sql");
        String defaultPlan = getRequiredString(properties, KEY_DEFAULT_PLAN_ID, "couch_to_2k");
        String logLevel = getRequiredString(properties, KEY_LOGGING_LEVEL, "INFO");

        StartupConfig result = new StartupConfig(
                dbName,
                dbVersion,
                foreignKeys,
                seedOnInit,
                seedPath,
                defaultPlan,
                logLevel);
        return result;
    }

    private static Properties readProperties(InputStream inputStream) {
        Properties properties = new Properties();
        try {
            properties.load(inputStream);
        } catch (IOException exception) {
            throw new IllegalStateException(
                    "ACTION REQUIRED: Unable to parse startup.properties stream.",
                    exception);
        }
        return properties;
    }

    private static String getRequiredString(Properties properties, String key, String fallbackValue) {
        String rawValue = properties.getProperty(key);
        String result = fallbackValue;
        if (rawValue != null && !rawValue.trim().isEmpty()) {
            result = rawValue.trim();
        }
        return result;
    }

    private static int parsePositiveInt(Properties properties, String key, int fallbackValue) {
        String rawValue = properties.getProperty(key);
        int result = fallbackValue;
        if (rawValue != null && !rawValue.trim().isEmpty()) {
            try {
                int parsed = Integer.parseInt(rawValue.trim());
                if (parsed <= 0) {
                    throw new IllegalStateException(
                            "ACTION REQUIRED: Property '" + key + "' must be a positive integer, got: " + parsed);
                }
                result = parsed;
            } catch (NumberFormatException exception) {
                throw new IllegalStateException(
                        "ACTION REQUIRED: Property '" + key + "' is not a valid integer: '" + rawValue + "'.",
                        exception);
            }
        }
        return result;
    }

    private static boolean parseBoolean(Properties properties, String key, boolean fallbackValue) {
        String rawValue = properties.getProperty(key);
        boolean result = fallbackValue;
        if (rawValue != null && !rawValue.trim().isEmpty()) {
            result = Boolean.parseBoolean(rawValue.trim());
        }
        return result;
    }

    public String getDatabaseName() {
        String result = this.databaseName;
        return result;
    }

    public int getDatabaseVersion() {
        int result = this.databaseVersion;
        return result;
    }

    public boolean isForeignKeysEnabled() {
        boolean result = this.foreignKeysEnabled;
        return result;
    }

    public boolean isSeedEnabled() {
        boolean result = this.seedEnabled;
        return result;
    }

    public String getSeedAssetPath() {
        String result = this.seedAssetPath;
        return result;
    }

    public String getDefaultPlanId() {
        String result = this.defaultPlanId;
        return result;
    }

    public String getLoggingLevel() {
        String result = this.loggingLevel;
        return result;
    }
}

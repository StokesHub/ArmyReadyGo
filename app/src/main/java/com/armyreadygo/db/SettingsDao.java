/**
 * @license
 * SPDX-License-Identifier: Apache-2.0
 */

package com.armyreadygo.db;

import android.content.ContentValues;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * SettingsDao provides typed SQLite persistence for application runtime settings
 * (app_settings table) and the veteran profile (user_profile table).
 */
public class SettingsDao {
    private static final int SINGLETON_PROFILE_ID = 1;

    private final ArmyReadyGoDbHelper dbHelper;

    public SettingsDao(ArmyReadyGoDbHelper dbHelper) {
        this.dbHelper = dbHelper;
    }

    /**
     * Reads a string setting from app_settings, returning defaultValue if absent.
     */
    public String getSetting(String settingKey, String defaultValue) {
        SQLiteDatabase database = this.dbHelper.getReadableDatabase();
        String[] columns = new String[]{"setting_value"};
        String[] selectionArgs = new String[]{settingKey};
        String result = defaultValue;

        try (Cursor cursor = database.query(
                "app_settings",
                columns,
                "setting_key = ?",
                selectionArgs,
                null,
                null,
                null)) {
            if (cursor.moveToFirst()) {
                result = cursor.getString(0);
            }
        }
        return result;
    }

    /**
     * Reads an integer setting from app_settings, falling back to defaultValue if missing or invalid.
     */
    public int getIntSetting(String settingKey, int defaultValue) {
        String rawValue = getSetting(settingKey, null);
        int result = defaultValue;
        if (rawValue != null && !rawValue.trim().isEmpty()) {
            try {
                result = Integer.parseInt(rawValue.trim());
            } catch (NumberFormatException ignored) {
                result = defaultValue;
            }
        }
        return result;
    }

    /**
     * Reads a boolean setting from app_settings, falling back to defaultValue if absent.
     */
    public boolean getBooleanSetting(String settingKey, boolean defaultValue) {
        String rawValue = getSetting(settingKey, null);
        boolean result = defaultValue;
        if (rawValue != null && !rawValue.trim().isEmpty()) {
            result = Boolean.parseBoolean(rawValue.trim());
        }
        return result;
    }

    /**
     * Inserts or updates a single runtime setting in app_settings.
     */
    public boolean putSetting(String settingKey, String settingValue, String description) {
        SQLiteDatabase database = this.dbHelper.getWritableDatabase();
        ContentValues values = buildSettingContentValues(settingKey, settingValue, description);
        long rowId = database.insertWithOnConflict(
                "app_settings",
                null,
                values,
                SQLiteDatabase.CONFLICT_REPLACE);
        boolean result = rowId != -1L;
        return result;
    }

    /**
     * Upserts a batch of settings atomically within a single SQLite transaction.
     */
    public boolean putSettingsBatch(Map<String, String> settingsMap) {
        SQLiteDatabase database = this.dbHelper.getWritableDatabase();
        database.beginTransaction();
        boolean result = false;

        try {
            for (Map.Entry<String, String> entry : settingsMap.entrySet()) {
                ContentValues values = buildSettingContentValues(
                        entry.getKey(),
                        entry.getValue(),
                        null);
                database.insertWithOnConflict(
                        "app_settings",
                        null,
                        values,
                        SQLiteDatabase.CONFLICT_REPLACE);
            }
            database.setTransactionSuccessful();
            result = true;
        } finally {
            database.endTransaction();
        }
        return result;
    }

    /**
     * Loads all key-value settings ordered alphabetically by key.
     */
    public Map<String, String> getAllSettings() {
        SQLiteDatabase database = this.dbHelper.getReadableDatabase();
        Map<String, String> result = new LinkedHashMap<>();
        String[] columns = new String[]{"setting_key", "setting_value"};

        try (Cursor cursor = database.query(
                "app_settings",
                columns,
                null,
                null,
                null,
                null,
                "setting_key ASC")) {
            while (cursor.moveToNext()) {
                String key = cursor.getString(0);
                String value = cursor.getString(1);
                result.put(key, value);
            }
        }
        return result;
    }

    /**
     * Loads the persisted veteran profile (singleton row id = 1) or null if uninitialized.
     */
    public UserProfileRecord getUserProfileRecord() {
        SQLiteDatabase database = this.dbHelper.getReadableDatabase();
        String[] columns = new String[]{
                "profile_id",
                "birth_date",
                "sex",
                "standard_type",
                "hr_ceiling_percent",
                "updated_at_ms"
        };
        String[] selectionArgs = new String[]{String.valueOf(SINGLETON_PROFILE_ID)};
        UserProfileRecord result = null;

        try (Cursor cursor = database.query(
                "user_profile",
                columns,
                "profile_id = ?",
                selectionArgs,
                null,
                null,
                null)) {
            if (cursor.moveToFirst()) {
                result = new UserProfileRecord(
                        cursor.getInt(0),
                        cursor.getString(1),
                        cursor.getString(2),
                        cursor.getString(3),
                        cursor.getInt(4),
                        cursor.getLong(5));
            }
        }
        return result;
    }

    /**
     * Persists or updates the veteran profile row in SQLite.
     */
    public boolean saveUserProfileRecord(UserProfileRecord profileRecord) {
        SQLiteDatabase database = this.dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put("profile_id", SINGLETON_PROFILE_ID);
        values.put("birth_date", profileRecord.getBirthDate());
        values.put("sex", profileRecord.getSex());
        values.put("standard_type", profileRecord.getStandardType());
        values.put("hr_ceiling_percent", profileRecord.getHrCeilingPercent());
        values.put("updated_at_ms", System.currentTimeMillis());

        long rowId = database.insertWithOnConflict(
                "user_profile",
                null,
                values,
                SQLiteDatabase.CONFLICT_REPLACE);
        boolean result = rowId != -1L;
        return result;
    }

    private ContentValues buildSettingContentValues(
            String settingKey,
            String settingValue,
            String description) {
        ContentValues values = new ContentValues();
        values.put("setting_key", settingKey);
        values.put("setting_value", settingValue);
        if (description != null) {
            values.put("description", description);
        }
        values.put("updated_at_ms", System.currentTimeMillis());
        return values;
    }
}

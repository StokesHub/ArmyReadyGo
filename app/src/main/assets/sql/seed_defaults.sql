-- ArmyReadyGo Initial Seed Data (imported into army_ready_go.db on first launch)

-- Default Veteran Profile (singleton row id = 1)
INSERT OR IGNORE INTO user_profile (
    profile_id,
    birth_date,
    sex,
    standard_type,
    hr_ceiling_percent,
    updated_at_ms
) VALUES (
    1,
    '1980-11-20',
    'MALE',
    'GENERAL_300',
    85,
    0
);

-- Default Runtime Application Settings
INSERT OR IGNORE INTO app_settings (setting_key, setting_value, description, updated_at_ms) VALUES
('active_plan_id', 'couch_to_2k', 'Currently selected training plan ID', 0),
('audio_coach_enabled', 'true', 'Enable Drill Sergeant offline TTS audio cues', 0),
('coach_cooldown_ms', '15000', 'Minimum milliseconds between slowdown voice warnings', 0),
('gps_rolling_window_sec', '5', 'Rolling pace smoothing window in seconds', 0),
('pace_grace_period_sec', '15', 'Post-interval transition grace period in seconds', 0),
('slowdown_consecutive_samples', '3', 'Consecutive slow GPS samples required to alert', 0),
('units_system', 'IMPERIAL', 'Display units (IMPERIAL or METRIC)', 0);

-- Seed Starter Workout Plans
INSERT OR IGNORE INTO workout_plans (plan_id, title, description, target_distance_meters) VALUES
('couch_to_2k', 'Couch-to-2K Foundation (Week 1)', 'Foundational walk/trot progression designed for Army Fitness Test preparation.', 2000.0),
('aft_2mile_prep', 'AFT 2-Mile Pace Intervals', 'Targeted race-pace interval training for 2-mile AFT success.', 3218.69);

-- Seed Blocks for couch_to_2k
INSERT OR IGNORE INTO workout_blocks (plan_id, block_order, block_type, duration_seconds, target_pace_min_per_mile, description) VALUES
('couch_to_2k', 1, 'WARMUP', 300, 15.0, 'Dynamic warm-up walk and light mobility.'),
('couch_to_2k', 2, 'WALK_REST', 180, 16.0, 'Brisk recovery walk.'),
('couch_to_2k', 3, 'TROT', 120, 12.5, 'Easy sustainable trot / jog.'),
('couch_to_2k', 4, 'WALK_REST', 180, 16.0, 'Brisk recovery walk.'),
('couch_to_2k', 5, 'TROT', 120, 12.5, 'Easy sustainable trot / jog.'),
('couch_to_2k', 6, 'WALK_REST', 180, 16.0, 'Brisk recovery walk.'),
('couch_to_2k', 7, 'COOLDOWN', 300, 15.0, 'Cool-down walk and stretch.');

-- Seed Blocks for aft_2mile_prep
INSERT OR IGNORE INTO workout_blocks (plan_id, block_order, block_type, duration_seconds, target_pace_min_per_mile, description) VALUES
('aft_2mile_prep', 1, 'WARMUP', 300, 14.0, 'Dynamic warmup jog.'),
('aft_2mile_prep', 2, 'PACE_INTERVAL', 480, 9.5, 'Target 2-mile race pace interval.'),
('aft_2mile_prep', 3, 'WALK_REST', 180, 16.0, 'Active recovery walk.'),
('aft_2mile_prep', 4, 'PACE_INTERVAL', 480, 9.5, 'Target 2-mile race pace interval.'),
('aft_2mile_prep', 5, 'COOLDOWN', 300, 15.0, 'Cool-down walk.');

-- Seed Standard AFT 2-Mile Run Male Age Brackets (60-point passing line)
INSERT OR IGNORE INTO aft_scoring_brackets (bracket_id, sex, min_age, max_age, passing_seconds, passing_pace_min_per_mile) VALUES
('M_17_21', 'MALE', 17, 21, 1320, 11.00),
('M_22_26', 'MALE', 22, 26, 1320, 11.00),
('M_27_31', 'MALE', 27, 31, 1338, 11.15),
('M_32_36', 'MALE', 32, 36, 1356, 11.30),
('M_37_41', 'MALE', 37, 41, 1368, 11.40),
('M_42_46', 'MALE', 42, 46, 1368, 11.40),
('M_47_51', 'MALE', 47, 51, 1404, 11.70),
('M_52_56', 'MALE', 52, 56, 1440, 12.00),
('M_57_61', 'MALE', 57, 61, 1476, 12.30),
('M_62_PLUS', 'MALE', 62, 120, 1512, 12.60);

-- Seed Scoring Tiers for M_42_46 (sample anchor tiers; full table extensible via SQL)
INSERT OR IGNORE INTO aft_scoring_tiers (bracket_id, points, max_seconds, pace_min_per_mile) VALUES
('M_42_46', 100, 830, 6.91),
('M_42_46', 90, 920, 7.66),
('M_42_46', 80, 1010, 8.41),
('M_42_46', 70, 1100, 9.16),
('M_42_46', 60, 1368, 11.40),
('M_42_46', 50, 1460, 12.16),
('M_42_46', 40, 1550, 12.91);

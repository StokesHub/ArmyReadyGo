/**
 * @license
 * SPDX-License-Identifier: Apache-2.0
 */

package com.armyreadygo.ui;

import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.armyreadygo.R;
import com.armyreadygo.coachaudio.DrillSergeantCoach;
import com.armyreadygo.db.ArmyReadyGoDbHelper;
import com.armyreadygo.db.SettingsDao;
import com.armyreadygo.db.UserProfileRecord;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * SettingsActivity reads and persists veteran profile details and runtime settings
 * directly in army_ready_go.db via SettingsDao, using a Spinner dropdown for coach voice persona.
 */
public class SettingsActivity extends AppCompatActivity {
    private static final String[] PERSONA_DISPLAY_NAMES = {
            "Veteran Endurance Coach (Natural)",
            "Tactical Drill Sergeant",
            "Steady Pacer"
    };

    private static final String[] PERSONA_KEYS = {
            DrillSergeantCoach.PERSONA_VETERAN_COACH,
            DrillSergeantCoach.PERSONA_DRILL_SERGEANT,
            DrillSergeantCoach.PERSONA_STEADY_PACER
    };

    private SettingsDao settingsDao;
    private EditText etBirthDate;
    private EditText etSex;
    private EditText etStandardType;
    private EditText etActivePlanId;
    private Spinner spinnerCoachPersona;
    private CheckBox cbAudioCoachEnabled;
    private TextView tvSettingsStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        ArmyReadyGoDbHelper dbHelper = ArmyReadyGoDbHelper.fromAssets(this);
        this.settingsDao = new SettingsDao(dbHelper);

        bindViews();
        loadValuesFromDatabase();
    }

    private void bindViews() {
        this.etBirthDate = findViewById(R.id.etBirthDate);
        this.etSex = findViewById(R.id.etSex);
        this.etStandardType = findViewById(R.id.etStandardType);
        this.etActivePlanId = findViewById(R.id.etActivePlanId);
        this.spinnerCoachPersona = findViewById(R.id.spinnerCoachPersona);
        this.cbAudioCoachEnabled = findViewById(R.id.cbAudioCoachEnabled);
        this.tvSettingsStatus = findViewById(R.id.tvSettingsStatus);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(
                this,
                android.R.layout.simple_spinner_dropdown_item,
                PERSONA_DISPLAY_NAMES);
        this.spinnerCoachPersona.setAdapter(adapter);

        Button btnSave = findViewById(R.id.btnSaveSettings);
        btnSave.setOnClickListener(view -> saveValuesToDatabase());
    }

    private void loadValuesFromDatabase() {
        UserProfileRecord profile = this.settingsDao.getUserProfileRecord();
        if (profile != null) {
            this.etBirthDate.setText(profile.getBirthDate());
            this.etSex.setText(profile.getSex());
            this.etStandardType.setText(profile.getStandardType());
        } else {
            this.etBirthDate.setText("1980-11-20");
            this.etSex.setText("MALE");
            this.etStandardType.setText("GENERAL_300");
        }

        String activePlan = this.settingsDao.getSetting("active_plan_id", "couch_to_2k");
        String coachPersona = this.settingsDao.getSetting("coach_persona", DrillSergeantCoach.PERSONA_VETERAN_COACH);
        boolean audioEnabled = this.settingsDao.getBooleanSetting("audio_coach_enabled", true);

        this.etActivePlanId.setText(activePlan);
        this.cbAudioCoachEnabled.setChecked(audioEnabled);

        int spinnerIndex = 0;
        for (int i = 0; i < PERSONA_KEYS.length; i++) {
            if (PERSONA_KEYS[i].equals(coachPersona)) {
                spinnerIndex = i;
                break;
            }
        }
        this.spinnerCoachPersona.setSelection(spinnerIndex);
    }

    private void saveValuesToDatabase() {
        String birthDate = this.etBirthDate.getText().toString().trim();
        String sex = this.etSex.getText().toString().trim().toUpperCase();
        String standardType = this.etStandardType.getText().toString().trim().toUpperCase();
        String activePlanId = this.etActivePlanId.getText().toString().trim();

        int selectedSpinnerIndex = this.spinnerCoachPersona.getSelectedItemPosition();
        String coachPersona = PERSONA_KEYS[0];
        if (selectedSpinnerIndex >= 0 && selectedSpinnerIndex < PERSONA_KEYS.length) {
            coachPersona = PERSONA_KEYS[selectedSpinnerIndex];
        }

        boolean audioEnabled = this.cbAudioCoachEnabled.isChecked();

        UserProfileRecord updatedProfile = new UserProfileRecord(
                1,
                birthDate,
                sex,
                standardType,
                85,
                System.currentTimeMillis());

        Map<String, String> settingsBatch = new LinkedHashMap<>();
        settingsBatch.put("active_plan_id", activePlanId);
        settingsBatch.put("coach_persona", coachPersona);
        settingsBatch.put("audio_coach_enabled", String.valueOf(audioEnabled));

        boolean profileSaved = this.settingsDao.saveUserProfileRecord(updatedProfile);
        boolean settingsSaved = this.settingsDao.putSettingsBatch(settingsBatch);

        if (profileSaved && settingsSaved) {
            this.tvSettingsStatus.setText("Saved profile and settings to army_ready_go.db.");
        } else {
            this.tvSettingsStatus.setText("ACTION REQUIRED: Failed to save settings to SQLite.");
        }
    }
}

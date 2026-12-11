/**
 * @license
 * SPDX-License-Identifier: Apache-2.0
 */

package com.armyreadygo.ui;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.armyreadygo.R;
import com.armyreadygo.UserProfile;
import com.armyreadygo.db.ArmyReadyGoDbHelper;
import com.armyreadygo.db.SettingsDao;
import com.armyreadygo.db.UserProfileRecord;

/**
 * MainActivity serves as the launch dashboard for ArmyReadyGo on Android phones.
 * It loads the persisted veteran profile and active plan from SQLite via SettingsDao.
 */
public class MainActivity extends AppCompatActivity {
    private SettingsDao settingsDao;
    private TextView tvProfileSummary;
    private TextView tvHrGuardrails;
    private TextView tvActivePlan;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        ArmyReadyGoDbHelper dbHelper = ArmyReadyGoDbHelper.fromAssets(this);
        this.settingsDao = new SettingsDao(dbHelper);

        bindViews();
        bindNavigationButtons();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshDashboardFromDatabase();
    }

    private void bindViews() {
        this.tvProfileSummary = findViewById(R.id.tvProfileSummary);
        this.tvHrGuardrails = findViewById(R.id.tvHrGuardrails);
        this.tvActivePlan = findViewById(R.id.tvActivePlan);
    }

    private void bindNavigationButtons() {
        Button btnPtTest = findViewById(R.id.btnLaunchPtTest);
        btnPtTest.setOnClickListener(view -> openScreen(PtTestActivity.class));

        Button btnWorkout = findViewById(R.id.btnLaunchWorkout);
        btnWorkout.setOnClickListener(view -> openScreen(WorkoutActivity.class));

        Button btnCustomizer = findViewById(R.id.btnLaunchCustomizer);
        btnCustomizer.setOnClickListener(view -> openScreen(TrainingCustomizerActivity.class));

        Button btnSettings = findViewById(R.id.btnLaunchSettings);
        btnSettings.setOnClickListener(view -> openScreen(SettingsActivity.class));
    }

    private void openScreen(Class<?> targetActivityClass) {
        Intent intent = new Intent(this, targetActivityClass);
        startActivity(intent);
    }

    private void refreshDashboardFromDatabase() {
        UserProfileRecord record = this.settingsDao.getUserProfileRecord();
        UserProfile profile = buildUserProfile(record);

        long nowMillis = System.currentTimeMillis();
        int currentAge = profile.calculateAge(nowMillis);
        int maxHr = profile.calculateMaxHeartRate(nowMillis);
        int hrCeiling = profile.calculateHrCeiling(nowMillis);

        String summaryText = "Age: " + currentAge + " (" + profile.getSex() + ") | "
                + profile.getStandardType() + "\nDOB: " + profile.getBirthDate();
        String hrText = "Max HR: " + maxHr + " BPM | Safe Ceiling: " + hrCeiling + " BPM";
        String activePlanId = this.settingsDao.getSetting("active_plan_id", "couch_to_2k");
        String planText = "Active Plan: " + activePlanId;

        this.tvProfileSummary.setText(summaryText);
        this.tvHrGuardrails.setText(hrText);
        this.tvActivePlan.setText(planText);
    }

    private UserProfile buildUserProfile(UserProfileRecord record) {
        UserProfile result;
        if (record != null) {
            result = new UserProfile(
                    record.getBirthDate(),
                    record.getSex(),
                    record.getStandardType());
        } else {
            result = new UserProfile();
        }
        return result;
    }
}

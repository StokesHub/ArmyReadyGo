/**
 * @license
 * SPDX-License-Identifier: Apache-2.0
 */

package com.armyreadygo.ui;

import android.content.ContentValues;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.armyreadygo.R;
import com.armyreadygo.db.ArmyReadyGoDbHelper;
import com.armyreadygo.db.SettingsDao;

/**
 * TrainingCustomizerActivity allows veterans to create and save custom interval
 * and speed/distance training plans directly into SQLite.
 */
public class TrainingCustomizerActivity extends AppCompatActivity {
    private ArmyReadyGoDbHelper dbHelper;
    private SettingsDao settingsDao;

    private EditText etPlanId;
    private EditText etPlanTitle;
    private EditText etTargetDistance;
    private EditText etBlockDuration;
    private EditText etTargetPace;
    private TextView tvStatus;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_training_customizer);

        this.dbHelper = ArmyReadyGoDbHelper.fromAssets(this);
        this.settingsDao = new SettingsDao(this.dbHelper);

        bindViews();
    }

    private void bindViews() {
        this.etPlanId = findViewById(R.id.etPlanId);
        this.etPlanTitle = findViewById(R.id.etPlanTitle);
        this.etTargetDistance = findViewById(R.id.etTargetDistance);
        this.etBlockDuration = findViewById(R.id.etBlockDuration);
        this.etTargetPace = findViewById(R.id.etTargetPace);
        this.tvStatus = findViewById(R.id.tvCustomizerStatus);

        Button btnSave = findViewById(R.id.btnSaveCustomPlan);
        btnSave.setOnClickListener(view -> saveCustomPlanToDatabase());
    }

    private void saveCustomPlanToDatabase() {
        String planId = this.etPlanId.getText().toString().trim();
        String planTitle = this.etPlanTitle.getText().toString().trim();
        String distanceStr = this.etTargetDistance.getText().toString().trim();
        String durationStr = this.etBlockDuration.getText().toString().trim();
        String paceStr = this.etTargetPace.getText().toString().trim();

        if (planId.isEmpty() || planTitle.isEmpty() || distanceStr.isEmpty() || durationStr.isEmpty() || paceStr.isEmpty()) {
            this.tvStatus.setText("ERROR: All fields are required.");
            return;
        }

        double targetDistance = Double.parseDouble(distanceStr);
        int blockDuration = Integer.parseInt(durationStr);
        double targetPace = Double.parseDouble(paceStr);

        SQLiteDatabase db = this.dbHelper.getWritableDatabase();
        db.beginTransaction();
        boolean success = false;

        try {
            ContentValues planValues = new ContentValues();
            planValues.put("plan_id", planId);
            planValues.put("title", planTitle);
            planValues.put("description", "Custom veteran interval & speed plan created in-app.");
            planValues.put("target_distance_meters", targetDistance);

            db.insertWithOnConflict("workout_plans", null, planValues, SQLiteDatabase.CONFLICT_REPLACE);

            // Insert custom workout blocks (Warmup, Interval 1, Interval 2, Cooldown)
            db.delete("workout_blocks", "plan_id = ?", new String[]{planId});

            for (int blockIndex = 1; blockIndex <= 4; blockIndex++) {
                ContentValues blockValues = new ContentValues();
                blockValues.put("plan_id", planId);
                blockValues.put("block_order", blockIndex);
                blockValues.put("block_type", blockIndex % 2 == 1 ? "INTERVAL_RUN" : "WALK_REST");
                blockValues.put("duration_seconds", blockDuration);
                blockValues.put("target_pace_min_per_mile", targetPace);
                blockValues.put("description", "Custom block #" + blockIndex);
                db.insert("workout_blocks", null, blockValues);
            }

            db.setTransactionSuccessful();
            success = true;
        } finally {
            db.endTransaction();
        }

        if (success) {
            boolean activeSet = this.settingsDao.putSetting("active_plan_id", planId, "Active training plan ID");
            if (activeSet) {
                String successMsg = "Success: Saved plan '" + planId + "' and set as active!";
                this.tvStatus.setText(successMsg);
            } else {
                this.tvStatus.setText("Warning: Saved plan but failed to set active.");
            }
        } else {
            this.tvStatus.setText("ERROR: Failed to save custom plan to SQLite.");
        }
    }
}

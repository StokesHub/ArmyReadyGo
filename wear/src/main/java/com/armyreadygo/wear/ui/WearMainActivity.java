/**
 * @license
 * SPDX-License-Identifier: Apache-2.0
 */

package com.armyreadygo.wear.ui;

import android.app.Activity;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import com.armyreadygo.wear.R;
import com.armyreadygo.wear.WatchWorkoutService;

/**
 * WearMainActivity is the standalone Wear OS launcher screen for ArmyReadyGo.
 */
public class WearMainActivity extends Activity {
    private WatchWorkoutService workoutService;
    private TextView tvWearStatus;
    private TextView tvWearHr;
    private Button btnWearToggle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_wear_main);

        this.workoutService = new WatchWorkoutService();
        bindViews();
        renderWatchState();
    }

    private void bindViews() {
        this.tvWearStatus = findViewById(R.id.tvWearStatus);
        this.tvWearHr = findViewById(R.id.tvWearHr);
        this.btnWearToggle = findViewById(R.id.btnWearToggle);

        this.btnWearToggle.setOnClickListener(view -> toggleWatchWorkout());
    }

    private void toggleWatchWorkout() {
        if (this.workoutService.getIsWorkoutActive()) {
            this.workoutService.stopExercise();
        } else {
            this.workoutService.startExercise();
        }
        renderWatchState();
    }

    private void renderWatchState() {
        if (this.workoutService.getIsWorkoutActive()) {
            this.tvWearStatus.setText("RUNNING");
            this.tvWearHr.setText("HR: ACTIVE");
            this.btnWearToggle.setText(R.string.wear_btn_stop);
        } else {
            this.tvWearStatus.setText("READY");
            this.tvWearHr.setText("HR: -- BPM");
            this.btnWearToggle.setText(R.string.wear_btn_start);
        }
    }
}

/**
 * @license
 * SPDX-License-Identifier: Apache-2.0
 */

package com.armyreadygo.ui;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import com.armyreadygo.R;
import com.armyreadygo.WorkoutScheduler;
import com.armyreadygo.coachaudio.DrillSergeantCoach;
import com.armyreadygo.db.ArmyReadyGoDbHelper;
import com.armyreadygo.db.SettingsDao;
import com.armyreadygo.gpsapi.GpsSample;
import com.armyreadygo.gpsapi.RollingPaceTracker;
import java.util.Locale;

/**
 * WorkoutActivity runs interval workouts using WorkoutScheduler, RollingPaceTracker,
 * and DrillSergeantCoach, reading the active plan from SQLite SettingsDao.
 */
public class WorkoutActivity extends AppCompatActivity {
    private static final int DEFAULT_BLOCK_DURATION_SEC = 300;
    private static final double DEFAULT_TARGET_PACE_MIN_PER_MILE = 12.5;

    private TextView tvWorkoutPlanLabel;
    private TextView tvWorkoutBlockTitle;
    private TextView tvWorkoutCountdown;
    private TextView tvWorkoutPace;
    private TextView tvWorkoutCoachCue;
    private Button btnStartPause;

    private WorkoutScheduler scheduler;
    private RollingPaceTracker paceTracker;
    private DrillSergeantCoach coach;
    private Handler tickHandler;
    private Runnable tickRunnable;

    private boolean isRunning;
    private int secondsRemaining;
    private double simulatedDistanceMeters;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_workout);

        ArmyReadyGoDbHelper dbHelper = ArmyReadyGoDbHelper.fromAssets(this);
        SettingsDao settingsDao = new SettingsDao(dbHelper);
        String activePlanId = settingsDao.getSetting("active_plan_id", "couch_to_2k");
        int rollingWindowSec = settingsDao.getIntSetting("gps_rolling_window_sec", 5);

        this.scheduler = new WorkoutScheduler();
        this.paceTracker = new RollingPaceTracker(rollingWindowSec);
        this.coach = new DrillSergeantCoach(this);
        this.tickHandler = new Handler(Looper.getMainLooper());
        this.isRunning = false;
        this.secondsRemaining = DEFAULT_BLOCK_DURATION_SEC;
        this.simulatedDistanceMeters = 0.0;

        bindViews(activePlanId);
        configureTickLoop();
        renderState();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        this.tickHandler.removeCallbacks(this.tickRunnable);
        if (this.coach != null) {
            this.coach.shutdown();
        }
    }

    private void bindViews(String activePlanId) {
        this.tvWorkoutPlanLabel = findViewById(R.id.tvWorkoutPlanLabel);
        this.tvWorkoutBlockTitle = findViewById(R.id.tvWorkoutBlockTitle);
        this.tvWorkoutCountdown = findViewById(R.id.tvWorkoutCountdown);
        this.tvWorkoutPace = findViewById(R.id.tvWorkoutPace);
        this.tvWorkoutCoachCue = findViewById(R.id.tvWorkoutCoachCue);
        this.btnStartPause = findViewById(R.id.btnWorkoutStartPause);
        Button btnReset = findViewById(R.id.btnWorkoutReset);

        this.tvWorkoutPlanLabel.setText("Active Plan: " + activePlanId);
        this.btnStartPause.setOnClickListener(view -> toggleStartPause());
        btnReset.setOnClickListener(view -> resetWorkout());
    }

    private void configureTickLoop() {
        this.tickRunnable = new Runnable() {
            @Override
            public void run() {
                if (isRunning) {
                    advanceOneSecond();
                    if (isRunning) {
                        tickHandler.postDelayed(this, 1000L);
                    }
                }
            }
        };
    }

    private void toggleStartPause() {
        if (this.isRunning) {
            this.isRunning = false;
            this.tickHandler.removeCallbacks(this.tickRunnable);
            this.btnStartPause.setText(R.string.btn_start);
        } else {
            this.isRunning = true;
            this.btnStartPause.setText(R.string.btn_pause);
            String startCue = this.coach.generateCue("WARMUP_START");
            this.tvWorkoutCoachCue.setText(startCue);
            this.tickHandler.postDelayed(this.tickRunnable, 1000L);
        }
    }

    private void advanceOneSecond() {
        int previousBlock = this.scheduler.getCurrentBlockIndex();
        this.scheduler.tick(DEFAULT_BLOCK_DURATION_SEC);
        int currentBlock = this.scheduler.getCurrentBlockIndex();

        if (currentBlock != previousBlock) {
            this.secondsRemaining = DEFAULT_BLOCK_DURATION_SEC;
        } else if (this.secondsRemaining > 0) {
            this.secondsRemaining--;
        }

        this.simulatedDistanceMeters += 2.2;
        GpsSample sample = new GpsSample(
                System.currentTimeMillis(),
                0.0,
                0.0,
                150.0,
                2.2,
                this.simulatedDistanceMeters);
        boolean slowdownDetected = this.paceTracker.addSample(
                sample,
                DEFAULT_TARGET_PACE_MIN_PER_MILE);
        if (slowdownDetected) {
            String warning = this.coach.generateCue("SLOWDOWN_WARNING");
            if (!warning.isEmpty()) {
                this.tvWorkoutCoachCue.setText(warning);
            }
        }
        renderState();
    }

    private void resetWorkout() {
        this.isRunning = false;
        this.tickHandler.removeCallbacks(this.tickRunnable);
        this.scheduler = new WorkoutScheduler();
        this.secondsRemaining = DEFAULT_BLOCK_DURATION_SEC;
        this.simulatedDistanceMeters = 0.0;
        this.btnStartPause.setText(R.string.btn_start);
        this.tvWorkoutCoachCue.setText("Press Start to begin interval training.");
        renderState();
    }

    private void renderState() {
        int blockNumber = this.scheduler.getCurrentBlockIndex() + 1;
        this.tvWorkoutBlockTitle.setText("BLOCK #" + blockNumber);
        this.tvWorkoutCountdown.setText(formatSeconds(this.secondsRemaining));

        double rollingPace = this.paceTracker.calculateRollingPaceMinutesPerMile();
        String paceText = String.format(Locale.US, "Rolling Pace: %.2f min/mi", rollingPace);
        this.tvWorkoutPace.setText(paceText);
    }

    private String formatSeconds(int totalSeconds) {
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        String result = String.format(Locale.US, "%02d:%02d", minutes, seconds);
        return result;
    }
}

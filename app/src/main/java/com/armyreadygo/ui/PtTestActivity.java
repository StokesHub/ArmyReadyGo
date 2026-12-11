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
import com.armyreadygo.PtTestEvaluator;
import com.armyreadygo.R;
import com.armyreadygo.coachaudio.DrillSergeantCoach;
import java.util.Locale;

/**
 * PtTestActivity runs the 2.00-mile AFT PT Test time trial screen with 0.5-mile split cues.
 */
public class PtTestActivity extends AppCompatActivity {
    private static final double METERS_PER_MILE = 1609.344;
    private static final double SIMULATED_SPEED_MPS = 2.8;

    private TextView tvPtElapsed;
    private TextView tvPtDistance;
    private TextView tvPtStatus;
    private TextView tvPtCoachCue;
    private Button btnStartPause;

    private PtTestEvaluator evaluator;
    private DrillSergeantCoach coach;
    private Handler tickHandler;
    private Runnable tickRunnable;

    private boolean isRunning;
    private int elapsedSeconds;
    private double coveredMeters;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_pt_test);

        this.evaluator = new PtTestEvaluator();
        this.coach = new DrillSergeantCoach(this);
        this.tickHandler = new Handler(Looper.getMainLooper());
        this.isRunning = false;
        this.elapsedSeconds = 0;
        this.coveredMeters = 0.0;

        bindViews();
        configureTickLoop();
        renderMetrics();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        this.tickHandler.removeCallbacks(this.tickRunnable);
        if (this.coach != null) {
            this.coach.shutdown();
        }
    }

    private void bindViews() {
        this.tvPtElapsed = findViewById(R.id.tvPtElapsed);
        this.tvPtDistance = findViewById(R.id.tvPtDistance);
        this.tvPtStatus = findViewById(R.id.tvPtStatus);
        this.tvPtCoachCue = findViewById(R.id.tvPtCoachCue);
        this.btnStartPause = findViewById(R.id.btnPtStartPause);
        Button btnReset = findViewById(R.id.btnPtReset);

        this.btnStartPause.setOnClickListener(view -> toggleStartPause());
        btnReset.setOnClickListener(view -> resetTest());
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
        if (this.evaluator.getIsFinished()) {
            return;
        }
        if (this.isRunning) {
            this.isRunning = false;
            this.tickHandler.removeCallbacks(this.tickRunnable);
            this.btnStartPause.setText(R.string.btn_start);
            this.tvPtStatus.setText("Status: Paused");
        } else {
            this.isRunning = true;
            this.btnStartPause.setText(R.string.btn_pause);
            this.tvPtStatus.setText("Status: Running 2-Mile Time Trial");
            if (this.elapsedSeconds == 0) {
                String startCue = this.coach.generateCue("WARMUP_START");
                this.tvPtCoachCue.setText(startCue);
            }
            this.tickHandler.postDelayed(this.tickRunnable, 1000L);
        }
    }

    private void advanceOneSecond() {
        this.elapsedSeconds++;
        this.coveredMeters += SIMULATED_SPEED_MPS;
        boolean finished = this.evaluator.updateProgress(SIMULATED_SPEED_MPS, 1);

        Double splitMilestone = this.evaluator.checkForSplitAlert();
        if (splitMilestone != null) {
            String splitText = String.format(
                    Locale.US,
                    "Split milestone: %.1f miles complete. Keep pushing!",
                    splitMilestone);
            this.tvPtCoachCue.setText(splitText);
        }

        if (finished) {
            this.isRunning = false;
            this.coveredMeters = 3218.69;
            this.btnStartPause.setText(R.string.btn_start);
            this.tvPtStatus.setText("Status: 2.00 Miles Completed");
            String finishCue = this.coach.generateCue("PT_FINISHED");
            this.tvPtCoachCue.setText(finishCue);
        }
        renderMetrics();
    }

    private void resetTest() {
        this.isRunning = false;
        this.tickHandler.removeCallbacks(this.tickRunnable);
        this.evaluator = new PtTestEvaluator();
        this.elapsedSeconds = 0;
        this.coveredMeters = 0.0;
        this.btnStartPause.setText(R.string.btn_start);
        this.tvPtStatus.setText("Status: Ready");
        this.tvPtCoachCue.setText("Stand by on the starting line, Soldier!");
        renderMetrics();
    }

    private void renderMetrics() {
        String formattedTime = formatSeconds(this.elapsedSeconds);
        double miles = this.coveredMeters / METERS_PER_MILE;
        String formattedDistance = String.format(
                Locale.US,
                "%.2f / 2.00 miles (%.0f m)",
                miles,
                this.coveredMeters);

        this.tvPtElapsed.setText(formattedTime);
        this.tvPtDistance.setText(formattedDistance);
    }

    private String formatSeconds(int totalSeconds) {
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        String result = String.format(Locale.US, "%02d:%02d", minutes, seconds);
        return result;
    }
}

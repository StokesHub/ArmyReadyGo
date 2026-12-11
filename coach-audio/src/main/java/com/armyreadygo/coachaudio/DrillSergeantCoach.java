/**
 * @license
 * SPDX-License-Identifier: Apache-2.0
 */

package com.armyreadygo.coachaudio;

import android.content.Context;
import android.speech.tts.TextToSpeech;
import java.util.Locale;

/**
 * DrillSergeantCoach generates tactical or natural endurance coaching cues
 * and speaks them offline using Android TextToSpeech.
 */
public class DrillSergeantCoach {
    public static final String PERSONA_DRILL_SERGEANT = "TACTICAL_DRILL_SERGEANT";
    public static final String PERSONA_VETERAN_COACH = "VETERAN_PACE_COACH";
    public static final String PERSONA_STEADY_PACER = "STEADY_PACER";

    private long lastAlertTimestamp;
    private long alertCooldownMillis;
    private TextToSpeech textToSpeech;
    private boolean ttsInitialized;
    private String currentPersona;

    public DrillSergeantCoach(Context context, String persona) {
        this.lastAlertTimestamp = 0L;
        this.alertCooldownMillis = 15000L;
        this.ttsInitialized = false;
        this.currentPersona = persona != null ? persona : PERSONA_VETERAN_COACH;

        if (context != null) {
            this.textToSpeech = new TextToSpeech(context.getApplicationContext(), status -> {
                if (status == TextToSpeech.SUCCESS) {
                    int result = textToSpeech.setLanguage(Locale.US);
                    if (result != TextToSpeech.LANG_MISSING_DATA && result != TextToSpeech.LANG_NOT_SUPPORTED) {
                        ttsInitialized = true;
                    }
                }
            });
        }
    }

    public DrillSergeantCoach(Context context) {
        this(context, PERSONA_VETERAN_COACH);
    }

    public DrillSergeantCoach() {
        this(null, PERSONA_VETERAN_COACH);
    }

    public void setPersona(String persona) {
        if (persona != null) {
            this.currentPersona = persona;
        }
    }

    /**
     * Generates coaching message based on trigger type and active persona, speaking aloud if TTS is ready.
     */
    public String generateCue(String triggerType) {
        long currentTime = System.currentTimeMillis();
        long timeSinceLast = currentTime - this.lastAlertTimestamp;

        if (timeSinceLast < this.alertCooldownMillis && triggerType.equals("SLOWDOWN_WARNING")) {
            String emptyCue = "";
            return emptyCue;
        }

        this.lastAlertTimestamp = currentTime;
        String message = selectMessageByPersona(triggerType);

        speakAloud(message);

        String finalMessage = message;
        return finalMessage;
    }

    private String selectMessageByPersona(String triggerType) {
        String resultMessage = "Keep a steady rhythm and maintain your pace.";

        if (this.currentPersona.equals(PERSONA_DRILL_SERGEANT)) {
            if (triggerType.equals("WARMUP_START")) {
                resultMessage = "Listen up! Formations, march! Easy warm-up pace, loosen those legs!";
            } else if (triggerType.equals("SLOWDOWN_WARNING")) {
                resultMessage = "Private! You are falling behind the passing line! Pick up those boots!";
            } else if (triggerType.equals("PT_FINISHED")) {
                resultMessage = "Hooah! Two miles completed! Outstanding discipline!";
            }
        } else if (this.currentPersona.equals(PERSONA_VETERAN_COACH)) {
            if (triggerType.equals("WARMUP_START")) {
                resultMessage = "Easy stride to start, veteran. Focus on deep rhythmic breathing and warming up.";
            } else if (triggerType.equals("SLOWDOWN_WARNING")) {
                resultMessage = "Pacing check: your speed has dipped slightly below the passing threshold. Let's lengthen that stride.";
            } else if (triggerType.equals("PT_FINISHED")) {
                resultMessage = "Well executed, soldier. Solid pacing and excellent discipline on the finish.";
            }
        } else {
            // STEADY_PACER
            if (triggerType.equals("WARMUP_START")) {
                resultMessage = "Beginning warm-up phase. Settle into a comfortable, relaxed cadence.";
            } else if (triggerType.equals("SLOWDOWN_WARNING")) {
                resultMessage = "Target pace warning. Press into your stride to match goal speed.";
            } else if (triggerType.equals("PT_FINISHED")) {
                resultMessage = "Workout session successfully completed.";
            }
        }

        String finalMessage = resultMessage;
        return finalMessage;
    }

    private void speakAloud(String text) {
        if (this.ttsInitialized && this.textToSpeech != null) {
            this.textToSpeech.speak(text, TextToSpeech.QUEUE_FLUSH, null, null);
        }
    }

    /**
     * Shuts down TextToSpeech engine.
     */
    public void shutdown() {
        if (this.textToSpeech != null) {
            this.textToSpeech.stop();
            this.textToSpeech.shutdown();
            this.textToSpeech = null;
            this.ttsInitialized = false;
        }
    }
}

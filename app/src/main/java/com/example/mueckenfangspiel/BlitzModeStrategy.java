package com.example.mueckenfangspiel;

import android.content.Context;
import android.content.SharedPreferences;

public class BlitzModeStrategy implements GameModeStrategy {
    @Override
    public void onRoundStart(GameActivity activity) {
        PowerUpSpawnManager.getInstance().configureForMode(PowerUpSpawnManager.GameMode.BLITZ);
    }

    @Override
    public void onTick(GameActivity activity, float deltaFactor) {
        // 60s Timer-Zählung herunterfahren
    }

    @Override
    public void onMosquitoCaught(GameActivity activity, int points) {
        // Blitz-Bonus-Punkte addieren
    }

    @Override
    public void onAntHit(GameActivity activity, int penalty) {
        // Combo & Punkte anpassen
        activity.setCurrentScore(Math.max(0, activity.getCurrentScore() - penalty));
        activity.setTotalRunScore(Math.max(0, activity.getTotalRunScore() - penalty));

        // Ameisen-Treffer im Blitz-Modus hochzählen & UI-Zähler aktualisieren
        activity.setCurrentLevelAntHits(activity.getCurrentLevelAntHits() + penalty);

        int maxAnts = Math.max(5, 22 - activity.getCurrentLevelNum());

        // Game Over bei 0 verbleibenden Ameisen
        if (activity.getCurrentLevelAntHits() >= maxAnts && !activity.isDebugSandbox()) {
            if (activity.getCountDownTimer() != null) {
                activity.getCountDownTimer().cancel();
            }
            activity.showToast("Zu viele Ameisen berührt! Game Over", "Too many ants touched! Game Over");
            activity.executeGameOver();
            return;
        }

        String modeDe = activity.isSwipeMode() ? "🖐️ Ameise im Swipe getroffen! -" : "⚡ Ameise im Blitz getroffen! -";
        String modeEn = activity.isSwipeMode() ? "🖐️ Ant hit in Swipe! -" : "⚡ Ant hit in Blitz! -";
        activity.showToast(modeDe + penalty + " Pkt (" + activity.getCurrentLevelAntHits() + "/" + maxAnts + ")",
                modeEn + penalty + " pts (" + activity.getCurrentLevelAntHits() + "/" + maxAnts + ")");

        if (!activity.isDebugSandbox()) {
            activity.spawnMuecke();
        }
    }

    @Override
    public boolean checkLevelUp(GameActivity activity) {
        return false; // Blitz-Modus hat keine Level-Up Pause
    }

    @Override
    public boolean checkGameOver(GameActivity activity) {
        int maxAnts = Math.max(5, 22 - activity.getCurrentLevelNum());
        return activity.getTimeLimitInMs() <= 0 || activity.getCurrentLevelAntHits() >= maxAnts;
    }

    @Override
    public void onGameOver(GameActivity activity) {
        // Highscore & Gesamtpunkte speichern
        int scoreToRecord = activity.getTotalRunScore() > 0 ? activity.getTotalRunScore() : activity.getCurrentScore();
        activity.saveTop10Highscore("highscore_blitz", scoreToRecord);

        SharedPreferences stats = activity.getSharedPreferences("StatsPrefs", Context.MODE_PRIVATE);
        int currentTotal = stats.getInt("total_blitz_points", 0);
        stats.edit().putInt("total_blitz_points", currentTotal + scoreToRecord).apply();
    }

    @Override
    public void saveProgress(GameActivity activity) {
        // Keine In-Run Speicherung für Blitz
    }

    @Override
    public void startTimer(GameActivity activity) {
        activity.setLastWarningSecond(-1);

        android.os.CountDownTimer timer = new android.os.CountDownTimer(activity.getTimeLimitInMs(), 40) {
            @Override
            public void onTick(long millisUntilFinished) {
                if (activity.isTimeFrozen()) {
                    return;
                }

                activity.setTimeLimitInMs(millisUntilFinished);

                if (!activity.isGameOver() && activity.getProgressTime() != null) {
                    activity.getProgressTime().setProgress((int) millisUntilFinished);

                    long totalSeconds = millisUntilFinished / 1000;
                    long minutes = totalSeconds / 60;
                    long seconds = totalSeconds % 60;
                    String timeFormatted = String.format(java.util.Locale.getDefault(), "%d:%02d", minutes, seconds);
                    if (activity.getTvTimeDisplay() != null) {
                        activity.getTvTimeDisplay().setText(timeFormatted);
                    }

                    int currentSecondLeft = (int) (millisUntilFinished / 1000);
                    if (millisUntilFinished <= 10000 && millisUntilFinished > 200) {
                        if (currentSecondLeft != activity.getLastWarningSecond()) {
                            activity.setLastWarningSecond(currentSecondLeft);

                            if (activity.getSoundPool() != null && activity.getSoundVolume() > 0f && activity.getSoundCountdownTick() != 0) {
                                activity.getSoundPool().play(activity.getSoundCountdownTick(), activity.getSoundVolume(), activity.getSoundVolume(), 1, 0, 1.0f);
                            }

                            activity.showEffectBorder(android.graphics.Color.parseColor("#F44336"), 250);
                            activity.triggerVibration(40);
                        }
                    }

                    if (millisUntilFinished <= 15000) {
                        double cycleTimeMs = 1400.0f;
                        float t = (float) Math.abs(Math.sin(System.currentTimeMillis() / (cycleTimeMs / (2.0 * Math.PI))));
                        int blinkColor = activity.blendColors(android.graphics.Color.parseColor("#F44336"), android.graphics.Color.WHITE, t);
                        activity.getProgressTime().setProgressTintList(android.content.res.ColorStateList.valueOf(blinkColor));
                        activity.getProgressTime().setAlpha(0.4f + 0.6f * t);
                    } else {
                        activity.getProgressTime().setProgressTintList(android.content.res.ColorStateList.valueOf(android.graphics.Color.parseColor("#F44336")));
                        activity.getProgressTime().setAlpha(1.0f);
                    }
                }
            }

            @Override
            public void onFinish() {
                if (activity.isTimeFrozen()) {
                    return;
                }
                activity.setTimeLimitInMs(0);
                if (activity.getProgressTime() != null) {
                    activity.getProgressTime().setProgress(0);
                }
                if (activity.getTvTimeDisplay() != null) {
                    activity.getTvTimeDisplay().setText("0:00");
                }
                activity.executeGameOver();
            }
        };
        activity.setCountDownTimer(timer);
        timer.start();
    }

    @Override
    public void proceedToNextLevel(GameActivity activity) {
        activity.setCurrentLevelNum(activity.getCurrentLevelNum() + 1);
        activity.setTargetScore(activity.getTargetScore() + 10);
        activity.setCurrentScore(0);
        activity.updateScoreDisplay();

        String difficulty = activity.getIntent().getStringExtra("DIFFICULTY");
        boolean isEasy = "Anfänger".equals(difficulty);
        boolean isProfi = "Profi".equals(difficulty);

        // Mücken-Obergrenze im Blitz-Modus fest auf 5 Mücken halten
        activity.setMaxMosquitos(5);
    }
}

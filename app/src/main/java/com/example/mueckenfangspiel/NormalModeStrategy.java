package com.example.mueckenfangspiel;

import android.content.Context;
import android.content.SharedPreferences;

public class NormalModeStrategy implements GameModeStrategy {
    @Override
    public void onRoundStart(GameActivity activity) {
        PowerUpSpawnManager.getInstance().configureForMode(PowerUpSpawnManager.GameMode.NORMAL);
    }

    @Override
    public void onTick(GameActivity activity, float deltaFactor) {
        // Normal-Modus hat kein Zeitlimit
    }

    @Override
    public void onMosquitoCaught(GameActivity activity, int points) {
        // Punkte & Combo verarbeiten
    }

    @Override
    public void onAntHit(GameActivity activity, int penalty) {
        activity.setCurrentScore(Math.max(0, activity.getCurrentScore() - penalty));
        activity.setTotalRunScore(Math.max(0, activity.getTotalRunScore() - penalty));
        activity.setCurrentLevelAntHits(activity.getCurrentLevelAntHits() + penalty);

        int maxAnts = Math.max(5, 22 - activity.getCurrentLevelNum());

        // Wenn das Limit erreicht ist = Game Over
        if (activity.getCurrentLevelAntHits() >= maxAnts && !activity.isDebugSandbox()) {
            activity.showToast("Zu viele Ameisen berührt! Game Over", "Too many ants touched! Game Over");
            activity.executeGameOver();
            return;
        }

        // Live-Feedback mit aktuellem Stand
        activity.showToast(activity.getLastAntMsgDe() + " (" + activity.getCurrentLevelAntHits() + "/" + maxAnts + ")",
                activity.getLastAntMsgEn() + " (" + activity.getCurrentLevelAntHits() + "/" + maxAnts + ")");

        if (!activity.isDebugSandbox()) {
            activity.spawnMuecke();
        }
    }

    @Override
    public boolean checkLevelUp(GameActivity activity) {
        return activity.getCurrentScore() >= activity.getTargetScore() && !activity.isBossPresent();
    }

    @Override
    public boolean checkGameOver(GameActivity activity) {
        int maxAnts = Math.max(5, 22 - activity.getCurrentLevelNum());
        return activity.getCurrentLevelAntHits() >= maxAnts;
    }

    @Override
    public void onGameOver(GameActivity activity) {
        // Normal-Modus Speicherstand bei Niederlage löschen
        activity.getSharedPreferences("NormalSavePrefs", Context.MODE_PRIVATE).edit().clear().apply();

        // Highscore & Gesamtpunkte speichern
        int scoreToRecord = activity.getTotalRunScore() > 0 ? activity.getTotalRunScore() : activity.getCurrentScore();
        activity.saveTop10Highscore("highscore", scoreToRecord);

        SharedPreferences stats = activity.getSharedPreferences("StatsPrefs", Context.MODE_PRIVATE);
        int currentTotal = stats.getInt("total_normal_points", 0);
        stats.edit().putInt("total_normal_points", currentTotal + scoreToRecord).apply();
    }

    @Override
    public void saveProgress(GameActivity activity) {
        SharedPreferences prefs = activity.getSharedPreferences("NormalSavePrefs", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt("normal_saved_level", activity.getCurrentLevelNum());
        editor.putInt("normal_saved_score", activity.getCurrentScore());
        editor.putInt("normal_saved_target", activity.getTargetScore());
        editor.putInt("normal_saved_total", activity.getTotalRunScore());
        editor.putInt("normal_saved_ants", activity.getCurrentLevelAntHits());

        // Multiplikator-Zustand abspeichern
        MultiplierManager mm = activity.getMultiplierManager();
        if (mm != null) {
            editor.putInt("normal_saved_multiplier_tier", mm.getTier());
            editor.putInt("normal_saved_multiplier_progress", mm.getProgress());
            editor.putBoolean("normal_saved_multiplier_overcharging", mm.isOvercharging());
            editor.putInt("normal_saved_multiplier_misses", mm.getConsecutiveMisses());
        }

        // Schwierigkeitsgrad abspeichern
        String currentDiff = activity.getIntent().getStringExtra("DIFFICULTY");
        if (currentDiff != null) {
            editor.putString("normal_saved_difficulty", currentDiff);
        }
        editor.apply();

        // Automatisches Backup im Hintergrund ausführen
        AutoBackupManager.performAutoBackup(activity);
    }

    @Override
    public void startTimer(GameActivity activity) {
        if (activity.getProgressTime() != null) {
            activity.getProgressTime().setVisibility(android.view.View.GONE);
        }
        if (activity.getTvTimeDisplay() != null) {
            activity.getTvTimeDisplay().setVisibility(android.view.View.GONE);
        }
    }

    @Override
    public void proceedToNextLevel(GameActivity activity) {
        activity.stopAllSpecialSoundsAndHandlers();
        activity.setCurrentLevelNum(activity.getCurrentLevelNum() + 1);

        int newTarget = (int) Math.round(GameProbabilities.NORMAL_MODE_BASE_TARGET * Math.pow(GameProbabilities.NORMAL_MODE_TARGET_GROWTH, activity.getCurrentLevelNum() - 1));
        activity.setTargetScore(newTarget);
        activity.setCurrentScore(0);
        activity.updateScoreDisplay();

        if (activity.getTvScore() != null) {
            activity.getTvScore().setText(activity.getString(R.string.hud_score, 0));
        }

        String deMsg = "🎉 Level " + activity.getCurrentLevelNum() + " gestartet! | Ziel: " + newTarget;
        String enMsg = "🎉 Level " + activity.getCurrentLevelNum() + " started! | Target: " + newTarget;
        activity.showToast(deMsg, enMsg);

        String difficulty = activity.getIntent().getStringExtra("DIFFICULTY");
        boolean isEasy = "Anfänger".equals(difficulty);
        boolean isProfi = "Profi".equals(difficulty);

        if (activity.getCurrentLevelNum() <= 5) {
            int inc = isEasy ? 1 : (isProfi ? 2 : 1);
            activity.setMaxMosquitos(activity.getMaxMosquitos() + inc);
        }

        // Feste Geschwindigkeit je nach Schwierigkeitsgrad über alle Level beibehalten (wie im Endlos-Modus)
        float fixedSpeed = isEasy ? 4.0f : (isProfi ? 9.0f : 6.5f);
        activity.setBaseSpeed(fixedSpeed);

        GameModeManager.getInstance().saveProgress(activity);
        activity.setupLevel();
        activity.startLevelGameplay();
    }
}

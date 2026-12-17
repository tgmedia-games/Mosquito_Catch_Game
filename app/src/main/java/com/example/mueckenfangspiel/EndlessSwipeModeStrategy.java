package com.example.mueckenfangspiel;

import android.content.Context;
import android.content.SharedPreferences;

public class EndlessSwipeModeStrategy extends EndlessModeStrategy {

    private static final int SWIPE_WAVE_MOSQUITOS = 8;
    private static final int SWIPE_MAX_SIMULTANEOUS_MOSQUITOS = 10;
    private static final float SWIPE_START_SPEED = 5.5f;
    private static final float SWIPE_SPEED_INCREMENT_PER_LEVEL = 0.15f;
    private static final float SWIPE_MAX_SPEED = 7.5f;

    private float calculateSpeedForLevel(int level) {
        return Math.min(SWIPE_MAX_SPEED, SWIPE_START_SPEED + Math.max(0, level - 1) * SWIPE_SPEED_INCREMENT_PER_LEVEL);
    }

    @Override
    public void onRoundStart(GameActivity activity) {
        super.onRoundStart(activity);
        activity.ensureSwipeTrailOverlay();
    }

    @Override
    public void startEndlessGameplay(GameActivity activity) {
        activity.setBaseSpeed(calculateSpeedForLevel(activity.getCurrentLevelNum()));
        activity.setMaxMosquitos(SWIPE_MAX_SIMULTANEOUS_MOSQUITOS);

        activity.incrementStat("endless_swipe_max_level", activity.getCurrentLevelNum());

        activity.setupLevel();

        // Timer und Zeitbalken im Endlos-Modus ausblenden
        if (activity.getProgressTime() != null) {
            activity.getProgressTime().setVisibility(android.view.View.GONE);
        }
        if (activity.getTvTimeDisplay() != null) {
            activity.getTvTimeDisplay().setVisibility(android.view.View.GONE);
        }

        // Fortschrittsbalken wegen des dicken Rahmens nach oben versetzen
        if (activity.getProgressLevel() != null) {
            android.view.ViewGroup.MarginLayoutParams params = (android.view.ViewGroup.MarginLayoutParams) activity.getProgressLevel().getLayoutParams();
            params.bottomMargin = (int) (24 * activity.getResources().getDisplayMetrics().density);
            activity.getProgressLevel().setLayoutParams(params);
        }

        // Spielfeld bereinigen und 8 Startmücken bei max. 10 gleichzeitig spawnen
        if (activity.getGamePlayArea() != null) {
            activity.getGamePlayArea().removeAllViews();
        }
        activity.getActiveMosquitos().clear();
        activity.getActivePowerUps().clear();

        for (int i = 0; i < SWIPE_WAVE_MOSQUITOS; i++) {
            activity.spawnMuecke();
        }

        // Separaten Highscore für Endlos – Swipe laden
        SharedPreferences prefsEndlessSwipe = activity.getSharedPreferences("HighscorePrefs", Context.MODE_PRIVATE);
        activity.setCurrentPersonalBest(prefsEndlessSwipe.getInt("highscore_endless_swipe", 0));
        activity.setHasTriggeredNewHighscore(false);

        activity.setLastFrameTimeNanos(0);
        activity.setFpsCounter(0);

        android.view.Choreographer.getInstance().removeFrameCallback(activity.getFrameCallback());
        android.view.Choreographer.getInstance().postFrameCallback(activity.getFrameCallback());

        activity.startTimer();
        activity.ensureSwipeTrailOverlay();
    }

    @Override
    public void onGameOver(GameActivity activity) {
        activity.removeSwipeTrailOverlay();
    }

    @Override
    public void saveProgress(GameActivity activity) {
        SharedPreferences prefs = activity.getSharedPreferences("EndlessSwipeSavePrefs", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt("endless_swipe_saved_level", activity.getCurrentLevelNum());
        editor.putInt("endless_swipe_saved_score", activity.getCurrentScore());
        editor.putInt("endless_swipe_saved_target", activity.getTargetScore());
        editor.putInt("endless_swipe_saved_total", activity.getTotalRunScore());

        // Multiplikator-Zustand abspeichern
        MultiplierManager mm = activity.getMultiplierManager();
        if (mm != null) {
            editor.putInt("endless_swipe_saved_multiplier_tier", mm.getTier());
            editor.putInt("endless_swipe_saved_multiplier_progress", mm.getProgress());
            editor.putBoolean("endless_swipe_saved_multiplier_overcharging", mm.isOvercharging());
            editor.putInt("endless_swipe_saved_multiplier_misses", mm.getConsecutiveMisses());
        }

        editor.apply();

        // Getrennten Rekord für Endlos – Swipe aktualisieren
        SharedPreferences highscores = activity.getSharedPreferences("HighscorePrefs", Context.MODE_PRIVATE);
        int currentBest = highscores.getInt("highscore_endless_swipe", 0);
        if (activity.getTotalRunScore() > currentBest) {
            highscores.edit().putInt("highscore_endless_swipe", activity.getTotalRunScore()).apply();
        }

        // Allzeit-Endlos-Swipe-Gesamtpunkte in StatsPrefs aktualisieren
        SharedPreferences stats = activity.getSharedPreferences("StatsPrefs", Context.MODE_PRIVATE);
        int currentMaxEndlessSwipe = stats.getInt("total_endless_swipe_points", 0);
        if (activity.getTotalRunScore() > currentMaxEndlessSwipe) {
            stats.edit().putInt("total_endless_swipe_points", activity.getTotalRunScore()).apply();
        }

        // Automatisches Backup im Hintergrund ausführen
        AutoBackupManager.performAutoBackup(activity);
    }

    @Override
    public void proceedToNextLevel(GameActivity activity) {
        activity.setCurrentLevelNum(activity.getCurrentLevelNum() + 1);

        // Maximales Level für den Endlos-Swipe-Modus in StatsPrefs aktualisieren
        SharedPreferences stats = activity.getSharedPreferences("StatsPrefs", Context.MODE_PRIVATE);
        int currentMaxLevel = stats.getInt("endless_swipe_max_level", 1);
        if (activity.getCurrentLevelNum() > currentMaxLevel) {
            stats.edit().putInt("endless_swipe_max_level", activity.getCurrentLevelNum()).apply();
        }

        int newTarget = activity.getCurrentLevelNum() * 50;
        activity.setTargetScore(newTarget);
        activity.setCurrentScore(0);
        activity.updateScoreDisplay();

        if (activity.getTvScore() != null) {
            activity.getTvScore().setText(activity.getString(R.string.hud_score, 0));
        }

        String deMsg = "♾️ ENDLOS-SWIPE! Level " + activity.getCurrentLevelNum() + " | Ziel: " + newTarget;
        String enMsg = "♾️ ENDLESS-SWIPE! Level " + activity.getCurrentLevelNum() + " | Target: " + newTarget;
        activity.showToast(deMsg, enMsg);

        // Geschwindigkeit pro Level um +0.15f erhöhen (ab 5.5f bis max. 7.5f)
        activity.setBaseSpeed(calculateSpeedForLevel(activity.getCurrentLevelNum()));

        // Beim Levelaufstieg exakt 8 Mücken spawnen, danach Limit auf bis zu 10 gleichzeitig setzen
        activity.setMaxMosquitos(SWIPE_WAVE_MOSQUITOS);
        GameModeManager.getInstance().saveProgress(activity);
        activity.setupLevel();
        activity.startLevelGameplay();
        activity.setMaxMosquitos(SWIPE_MAX_SIMULTANEOUS_MOSQUITOS);
    }
}

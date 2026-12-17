package com.example.mueckenfangspiel;

import android.content.Context;
import android.content.SharedPreferences;

public class NormalSwipeModeStrategy extends NormalModeStrategy {
    @Override
    public void onRoundStart(GameActivity activity) {
        super.onRoundStart(activity);
        activity.ensureSwipeTrailOverlay();
    }

    @Override
    public void onGameOver(GameActivity activity) {
        // Normal-Swipe-Speicherstand bei Niederlage löschen (klassicher Normal-Modus bleibt unberührt)
        activity.getSharedPreferences("NormalSwipeSavePrefs", Context.MODE_PRIVATE).edit().clear().apply();

        // Getrennten Top-10-Highscore & Gesamtpunkte speichern
        int scoreToRecord = activity.getTotalRunScore() > 0 ? activity.getTotalRunScore() : activity.getCurrentScore();
        activity.saveTop10Highscore("highscore_normal_swipe", scoreToRecord);

        SharedPreferences stats = activity.getSharedPreferences("StatsPrefs", Context.MODE_PRIVATE);
        int currentTotal = stats.getInt("total_normal_swipe_points", 0);
        stats.edit().putInt("total_normal_swipe_points", currentTotal + scoreToRecord).apply();

        activity.removeSwipeTrailOverlay();
    }

    @Override
    public void saveProgress(GameActivity activity) {
        SharedPreferences prefs = activity.getSharedPreferences("NormalSwipeSavePrefs", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt("normal_swipe_saved_level", activity.getCurrentLevelNum());
        editor.putInt("normal_swipe_saved_score", activity.getCurrentScore());
        editor.putInt("normal_swipe_saved_target", activity.getTargetScore());
        editor.putInt("normal_swipe_saved_total", activity.getTotalRunScore());
        editor.putInt("normal_swipe_saved_ants", activity.getCurrentLevelAntHits());

        // Multiplikator-Zustand abspeichern
        MultiplierManager mm = activity.getMultiplierManager();
        if (mm != null) {
            editor.putInt("normal_swipe_saved_multiplier_tier", mm.getTier());
            editor.putInt("normal_swipe_saved_multiplier_progress", mm.getProgress());
            editor.putBoolean("normal_swipe_saved_multiplier_overcharging", mm.isOvercharging());
            editor.putInt("normal_swipe_saved_multiplier_misses", mm.getConsecutiveMisses());
        }

        // Schwierigkeitsgrad abspeichern
        String currentDiff = activity.getIntent().getStringExtra("DIFFICULTY");
        if (currentDiff != null) {
            editor.putString("normal_swipe_saved_difficulty", currentDiff);
        }
        editor.apply();

        // Automatisches Backup im Hintergrund ausführen
        AutoBackupManager.performAutoBackup(activity);
    }
}

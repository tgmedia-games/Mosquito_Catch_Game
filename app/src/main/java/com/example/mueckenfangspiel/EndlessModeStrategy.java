package com.example.mueckenfangspiel;

import android.content.Context;
import android.content.SharedPreferences;

public class EndlessModeStrategy implements GameModeStrategy {
    @Override
    public void onRoundStart(GameActivity activity) {
        PowerUpSpawnManager.getInstance().configureForMode(PowerUpSpawnManager.GameMode.ENDLESS);
    }

    @Override
    public void onTick(GameActivity activity, float deltaFactor) {
        // Endlos-Timer hält sicher an
    }

    @Override
    public void onMosquitoCaught(GameActivity activity, int points) {
        // Allzeit-Endlos-Punkte in StatsPrefs aktualisieren
    }

    @Override
    public void onAntHit(GameActivity activity, int penalty) {
        // Keine Ameisen-Aktion im Endlos-Modus
        activity.setCurrentScore(Math.max(0, activity.getCurrentScore() - penalty));
        activity.setTotalRunScore(Math.max(0, activity.getTotalRunScore() - penalty));
    }

    @Override
    public void startEndlessGameplay(GameActivity activity) {
        activity.setBaseSpeed(4.5f);
        activity.setMaxMosquitos(5); // Standardmäßig exakt 5 Mücken zu Beginn

        activity.incrementStat("endless_max_level", activity.getCurrentLevelNum());

        activity.setupLevel();

        // Timer und Zeitbalken im Endlos-Modus ausblenden
        if (activity.getProgressTime() != null) {
            activity.getProgressTime().setVisibility(android.view.View.GONE);
        }
        if (activity.getTvTimeDisplay() != null) {
            activity.getTvTimeDisplay().setVisibility(android.view.View.GONE);
        }

        // Fortschrittsbalken im Endlos-Modus wegen des dicken Rahmens nach oben versetzen
        if (activity.getProgressLevel() != null) {
            android.view.ViewGroup.MarginLayoutParams params = (android.view.ViewGroup.MarginLayoutParams) activity.getProgressLevel().getLayoutParams();
            params.bottomMargin = (int) (24 * activity.getResources().getDisplayMetrics().density); // 24dp Abstand zum unteren Rand
            activity.getProgressLevel().setLayoutParams(params);
        }

        // Spielfeld bereinigen und Mücken starten
        activity.setCountdownActive(false);
        if (activity.getGamePlayArea() != null) {
            activity.getGamePlayArea().removeAllViews();
        }
        activity.getActiveMosquitos().clear();
        activity.getActivePowerUps().clear();

        if (activity.isSwipeMode()) {
            activity.ensureSwipeTrailOverlay();
        }

        for (int i = 0; i < activity.getMaxMosquitos(); i++) {
            activity.spawnMuecke();
        }

        // Highscore für Endlos-Modus initialisieren
        SharedPreferences prefsEndless = activity.getSharedPreferences("HighscorePrefs", Context.MODE_PRIVATE);
        activity.setCurrentPersonalBest(prefsEndless.getInt("highscore_endless", 0));
        activity.setHasTriggeredNewHighscore(false);

        activity.setLastFrameTimeNanos(0);
        activity.setFpsCounter(0);

        android.view.Choreographer.getInstance().removeFrameCallback(activity.getFrameCallback());
        android.view.Choreographer.getInstance().postFrameCallback(activity.getFrameCallback());

        activity.startTimer(); // Greift im Endlos-Modus und hält den Timer sicher an
    }

    @Override
    public boolean checkLevelUp(GameActivity activity) {
        return activity.getCurrentScore() >= activity.getTargetScore();
    }

    @Override
    public boolean checkGameOver(GameActivity activity) {
        return false; // Im Endlos-Modus kann man nicht verlieren
    }

    @Override
    public void onGameOver(GameActivity activity) {
        // Endlos-Modus Speicherstand bleibt erhalten
    }

    @Override
    public void saveProgress(GameActivity activity) {
        SharedPreferences prefs = activity.getSharedPreferences("EndlessSavePrefs", Context.MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putInt("endless_saved_level", activity.getCurrentLevelNum());
        editor.putInt("endless_saved_score", activity.getCurrentScore());
        editor.putInt("endless_saved_target", activity.getTargetScore());
        editor.putInt("endless_saved_total", activity.getTotalRunScore());

        // Multiplikator-Zustand abspeichern
        MultiplierManager mm = activity.getMultiplierManager();
        if (mm != null) {
            editor.putInt("endless_saved_multiplier_tier", mm.getTier());
            editor.putInt("endless_saved_multiplier_progress", mm.getProgress());
            editor.putBoolean("endless_saved_multiplier_overcharging", mm.isOvercharging());
            editor.putInt("endless_saved_multiplier_misses", mm.getConsecutiveMisses());
        }

        editor.apply();

        // Allzeit-Endlos-Gesamtpunkte in StatsPrefs aktualisieren
        SharedPreferences stats = activity.getSharedPreferences("StatsPrefs", Context.MODE_PRIVATE);
        int currentMaxEndless = stats.getInt("total_endless_points", 0);
        if (activity.getTotalRunScore() > currentMaxEndless) {
            stats.edit().putInt("total_endless_points", activity.getTotalRunScore()).apply();
        }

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
        activity.setCurrentLevelNum(activity.getCurrentLevelNum() + 1);

        // Maximales Level für den traditionellen Endlos-Modus in StatsPrefs aktualisieren
        SharedPreferences stats = activity.getSharedPreferences("StatsPrefs", Context.MODE_PRIVATE);
        int currentMaxLevel = stats.getInt("endless_max_level", 1);
        if (activity.getCurrentLevelNum() > currentMaxLevel) {
            stats.edit().putInt("endless_max_level", activity.getCurrentLevelNum()).apply();
        }

        int newTarget = activity.getCurrentLevelNum() * 50;
        activity.setTargetScore(newTarget);
        activity.setCurrentScore(0);
        activity.updateScoreDisplay();

        if (activity.getTvScore() != null) {
            activity.getTvScore().setText(activity.getString(R.string.hud_score, 0));
        }

        String deMsg = "♾️ ENDLOS-MODUS! Level " + activity.getCurrentLevelNum() + " | Ziel: " + newTarget;
        String enMsg = "♾️ ENDLESS MODE! Level " + activity.getCurrentLevelNum() + " | Target: " + newTarget;
        activity.showToast(deMsg, enMsg);

        // Mückenanzahl fest auf 5 belassen, damit bei jedem Levelaufstieg exakt 5 Mücken spawnen
        activity.setMaxMosquitos(5);

        // Feste Geschwindigkeit von exakt 1.5f für jedes Level im Endlos-Modus (wird nicht überschrieben)
        activity.setBaseSpeed(4.5f);

        GameModeManager.getInstance().saveProgress(activity);
        activity.setupLevel();
        activity.startLevelGameplay();
    }
}

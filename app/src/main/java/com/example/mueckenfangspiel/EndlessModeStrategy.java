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
        activity.setBaseSpeed(6.0f);
        activity.setMaxMosquitos(4);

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
        if (activity.getGamePlayArea() != null) {
            activity.getGamePlayArea().removeAllViews();
        }
        activity.getActiveMosquitos().clear();
        activity.getActivePowerUps().clear();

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

        int newTarget = (int) Math.round(10.0 * Math.pow(1.08, activity.getCurrentLevelNum()));
        activity.setTargetScore(newTarget);
        activity.setCurrentScore(0);
        activity.updateScoreDisplay();

        if (activity.getTvScore() != null) {
            activity.getTvScore().setText(activity.getString(R.string.hud_score, 0));
        }

        String deMsg = "♾️ ENDLOS-MODUS! Level " + activity.getCurrentLevelNum() + " | Ziel: " + newTarget;
        String enMsg = "♾️ ENDLESS MODE! Level " + activity.getCurrentLevelNum() + " | Target: " + newTarget;
        activity.showToast(deMsg, enMsg);

        String difficulty = activity.getIntent().getStringExtra("DIFFICULTY");
        boolean isEasy = "Anfänger".equals(difficulty);
        boolean isProfi = "Profi".equals(difficulty);

        if (activity.getCurrentLevelNum() <= 5) {
            int inc = isEasy ? 1 : (isProfi ? 2 : 1);
            activity.setMaxMosquitos(activity.getMaxMosquitos() + inc);
        }

        float startSpeed = isEasy ? 4.0f : (isProfi ? 9.0f : 5.5f);
        float maxSpeed = startSpeed * 2.2f;
        float newSpeed = activity.getBaseSpeed() * 1.02f;
        activity.setBaseSpeed(Math.min(newSpeed, maxSpeed));

        GameModeManager.getInstance().saveProgress(activity);
        activity.setupLevel();
        activity.startLevelGameplay();
    }
}

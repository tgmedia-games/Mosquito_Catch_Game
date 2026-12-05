package com.example.mueckenfangspiel;

public class GameModeManager {

    private static GameModeManager instance;
    private GameModeStrategy activeStrategy;

    private GameModeManager() {
        // Standardmäßig Normal-Modus
        this.activeStrategy = new NormalModeStrategy();
    }

    public static synchronized GameModeManager getInstance() {
        if (instance == null) {
            instance = new GameModeManager();
        }
        return instance;
    }

    public void setMode(GameModeStrategy strategy) {
        this.activeStrategy = strategy;
    }

    public GameModeStrategy getActiveStrategy() {
        return activeStrategy;
    }

    public void onRoundStart(GameActivity activity) {
        if (activeStrategy != null) {
            activeStrategy.onRoundStart(activity);
        }
    }

    public void onTick(GameActivity activity, float deltaFactor) {
        if (activeStrategy != null) {
            activeStrategy.onTick(activity, deltaFactor);
        }
    }

    public void onMosquitoCaught(GameActivity activity, int points) {
        if (activeStrategy != null) {
            activeStrategy.onMosquitoCaught(activity, points);
        }
    }

    public void onAntHit(GameActivity activity, int penalty) {
        if (activeStrategy != null) {
            activeStrategy.onAntHit(activity, penalty);
        }
    }

    public boolean checkLevelUp(GameActivity activity) {
        return activeStrategy != null && activeStrategy.checkLevelUp(activity);
    }

    public boolean checkGameOver(GameActivity activity) {
        return activeStrategy != null && activeStrategy.checkGameOver(activity);
    }

    public void onGameOver(GameActivity activity) {
        if (activeStrategy != null) {
            activeStrategy.onGameOver(activity);
        }
    }

    public void saveProgress(GameActivity activity) {
        if (activeStrategy != null) {
            activeStrategy.saveProgress(activity);
        }
    }
}

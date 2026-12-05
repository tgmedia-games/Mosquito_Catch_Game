package com.example.mueckenfangspiel;

public interface GameModeStrategy {
    default void onRoundStart(GameActivity activity) {

    }

    default void onTick(GameActivity activity, float deltaFactor) {

    }
    default void onMosquitoCaught(GameActivity activity, int points) {

    }
    default void onAntHit(GameActivity activity, int penalty) {

    }
    default boolean checkLevelUp(GameActivity activity) {
        return false;
    }
    default boolean checkGameOver(GameActivity activity) {
        return false;
    }
    default void onGameOver(GameActivity activity) {

    }
    default void saveProgress(GameActivity activity) {

    }
    default void startEndlessGameplay(GameActivity activity) {

    }
    default void startTimer(GameActivity activity) {

    }
    default void proceedToNextLevel(GameActivity activity) {

    }
    default PowerUpSpawnManager.GameMode getPowerUpSpawnMode() {
        return PowerUpSpawnManager.GameMode.NORMAL;
    }
}
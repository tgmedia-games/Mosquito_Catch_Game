package com.example.mueckenfangspiel;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class PowerUpSpawnManager {

    public enum GameMode {
        NORMAL,
        BLITZ,
        ENDLESS,
        SANDBOX,
    }

    private static PowerUpSpawnManager instance;
    private final Random random = new Random();

    private float timerTicks = 0f;
    private float spawnIntervalTicks = 500f; // Standard-Intervall (~8,3 Sekunden bei 60 FPS)
    private int maxPowerUpsOnField = 2;

    private PowerUpSpawnManager() {}

    public static synchronized PowerUpSpawnManager getInstance() {
        if (instance == null) {
            instance = new PowerUpSpawnManager();
        }
        return instance;
    }

    // Konfiguiert die Regelsätze je nach Modus
    public void configureForMode(GameMode mode) {
        this.timerTicks = 0f;
        switch (mode) {
            case BLITZ:
                this.spawnIntervalTicks = GameProbabilities.POWERUP_SPAWN_INTERVAL_BLITZ;
                this.maxPowerUpsOnField = GameProbabilities.POWERUP_MAX_FIELD_BLITZ;
                break;
            case SANDBOX:
                this.spawnIntervalTicks = GameProbabilities.POWERUP_SPAWN_INTERVAL_SANDBOX;
                this.maxPowerUpsOnField = GameProbabilities.POWERUP_MAX_FIELD_SANDBOX;
                break;
            case NORMAL:
            case ENDLESS:
            default:
                this.spawnIntervalTicks = GameProbabilities.POWERUP_SPAWN_INTERVAL_NORMAL;
                this.maxPowerUpsOnField = GameProbabilities.POWERUP_MAX_FIELD_NORMAL;
                break;
        }
    }

    // Prüft im Render-Loop, ob ein Spawn fällig ist
    public boolean shouldSpawn(float deltaFactor, int activePowerUpCount, GameMode mode) {
        if (activePowerUpCount >= maxPowerUpsOnField) {
            return false;
        }
        timerTicks += deltaFactor;
        if (timerTicks >= spawnIntervalTicks) {
            timerTicks = 0f;
            return true;
        }
        return false;
    }

    // Ermittelt den nächsten PowerUpType basierend auf Modus-Regeln
    public PowerUpType getRandomPowerUpForMode(GameMode mode) {
        List<PowerUpType> pool = getAvailableTypesForMode(mode);
        if (pool.isEmpty()) {
            return PowerUpType.MAGNET;
        }
        return pool.get(random.nextInt(pool.size()));
    }

    // Zulässige Power-Ups je Spielmodus definieren
    public List<PowerUpType> getAvailableTypesForMode(GameMode mode) {
        List<PowerUpType> list = new ArrayList<>();
        if (mode == GameMode.BLITZ) {
            // Im Blitz-Modus spawnen alle Typen außer Slow und Freeze
            for (PowerUpType t : PowerUpType.values()) {
                if (t != PowerUpType.SLOW && t != PowerUpType.FREEZE) {
                    list.add(t);
                }
            }
        } else if (mode == GameMode.SANDBOX) {
            for (PowerUpType t : PowerUpType.values()) {
                list.add(t);
            }
        } else {
            // für Normal- und Endlos-Modus
            list.add(PowerUpType.MAGNET);
            list.add(PowerUpType.BOMB);
            list.add(PowerUpType.BLACK_HOLE);
            list.add(PowerUpType.CHAIN_LIGHTNING);
            list.add(PowerUpType.FREEZE);
        }
        return list;
    }

    // Entwickler-/Sandbox-Hilfsmethoden
    public void setSpawnIntervalTicks(float ticks) {
        this.spawnIntervalTicks = ticks;
    }

    public void resetTimer() {
        this.timerTicks = 0f;
    }
}
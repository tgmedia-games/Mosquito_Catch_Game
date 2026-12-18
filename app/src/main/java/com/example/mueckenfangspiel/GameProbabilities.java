package com.example.mueckenfangspiel;

public final class GameProbabilities {

    private GameProbabilities() {
        // Rein statische Klasse - verhindert Instanziierung
    }

    // Kritische Treffer & Entitäten-Spawnchancen
    public static final float CRIT_HIT_CHANCE = 0.10f;
    public static final float SUPER_RAINBOW_SPAWN_CHANCE = 0.002f;

    // Insekten- & Ameisen-Spawn-Schwellenwerte
    public static final float SPAWN_THRESHOLD_GOLDEN_LARGE = 0.007f;
    public static final float SPAWN_THRESHOLD_GOLDEN_NORMAL = 0.017f;
    public static final float SPAWN_THRESHOLD_ZIGZAG = 0.165f;
    public static final float SPAWN_THRESHOLD_GIANT_ANT = 0.185f;
    public static final float SPAWN_THRESHOLD_ANT = 0.485f;
    public static final float ENDLESS_ANT_REROUTE_VALUE = 0.70f;
    public static final float LARGE_STANDARD_MOSQUITO_CHANCE = 0.10f;

    // Goldene Mücken Basispunkte
    public static final int GOLDEN_MOSQUITO_POINTS_NORMAL = 5;
    public static final int GOLDEN_MOSQUITO_POINTS_LARGE = 10;

    // Boss-Königin Zufallswerte
    public static final int BOSS_MIN_POINTS_REWARD = 15;
    public static final int BOSS_RANDOM_POINTS_RANGE = 16;
    public static final int BOSS_RANDOM_HP_BONUS_RANGE = 8;
    public static final float BOSS_SPEED_MIN_MULTIPLIER = 0.4f;
    public static final float BOSS_SPEED_RANDOM_RANGE = 0.8f;

    // Power-Up & Mystery Zufallswerte
    public static final int MYSTERY_POWERUP_MAX_TYPES_BLITZ = 9;
    public static final int MYSTERY_POWERUP_MAX_TYPES_NORMAL = 6;

    // PowerUpSpawnManager Ticks & Limits
    public static final float POWERUP_SPAWN_INTERVAL_NORMAL = 500f; // ~8.33 Sekunden bei 60 FPS
    public static final int POWERUP_MAX_FIELD_NORMAL = 2;

    public static final float POWERUP_SPAWN_INTERVAL_BLITZ = 200f; // ~3.33 Sekunden bei 60 FPS
    public static final int POWERUP_MAX_FIELD_BLITZ = 4;

    public static final float POWERUP_SPAWN_INTERVAL_SANDBOX = 150f; // ~2.5 Sekunden bei 60 FPS
    public static final int POWERUP_MAX_FIELD_SANDBOX = 10;

    // Mücken-Spawn-Intervalle
    public static final int SPAWN_BASE_TICKS_NORMAL = 100;
    public static final int SPAWN_BASE_TICKS_SWIPE = 90;
    public static final int SPAWN_BASE_TICKS_ENDLESS = 160;
    public static final int SPAWN_BASE_TICKS_BLITZ = 45;
    public static final int SPAWN_ACCELERATION_MIN_TICKS = 25;

    // Normal-Modus Level-Ziel Parameter (50 Startziel, 1.08f Wachstum)
    public static final int NORMAL_MODE_BASE_TARGET = 50;
    public static final float NORMAL_MODE_TARGET_GROWTH = 1.08f;

    // Audio-Mikro-Tonverzerrung Zufallswerte
    public static final float AUDIO_PITCH_MIN = 0.95f;
    public static final float AUDIO_PITCH_RANGE = 0.10f;
}

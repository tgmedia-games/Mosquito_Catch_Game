package com.example.mueckenfangspiel;

public enum PowerUpType {
    SLOW(1, R.drawable.verlangsamung_powerup, false),
    TIME_BONUS(2, R.drawable.zeit_powerup, false),
    DOUBLE_SCORE(3, R.drawable.punkte_powerup, false),
    SHOCK_DEBUFF(4, R.drawable.schock_debuff, true),
    NO_SCORE_DEBUFF(5, R.drawable.keine_punkte_debuff, true),
    LIGHTS_OUT_DEBUFF(6, R.drawable.licht_aus_debuff, true),
    BLITZ_SPEED(7, R.drawable.verschnellerung_blitz_powerup, false),
    BLITZ_SPAWN_RATE(8, R.drawable.spawnrate_powerup, false),
    BLITZ_SPAWN_LIMIT(9, R.drawable.spawnlimit_powerup, false),
    MYSTERY(10, R.drawable.mystery_powerup, false),
    MAGNET(11, R.drawable.magnet_powerup, false),
    BOMB(12, R.drawable.bomb_powerup, false),
    BLACK_HOLE(13, R.drawable.blackhole_powerup, false),
    CHAIN_LIGHTNING(14, R.drawable.chain_lightning_powerup, false),
    FREEZE(15, R.drawable.freeze_powerup, false);

    private final int id;
    private final int drawableResId;
    private final boolean isDebuff;

    PowerUpType(int id, int drawableResId, boolean isDebuff) {
        this.id = id;
        this.drawableResId = drawableResId;
        this.isDebuff = isDebuff;
    }

    public int getId() {
        return id;
    }

    public int getDrawableResId() {
        return drawableResId;
    }

    public boolean isDebuff() {
        return isDebuff;
    }

    public static PowerUpType fromId(int id) {
        for (PowerUpType type : values()) {
            if (type.id == id) {
                return type;
            }
        }
        return MYSTERY;
    }
}

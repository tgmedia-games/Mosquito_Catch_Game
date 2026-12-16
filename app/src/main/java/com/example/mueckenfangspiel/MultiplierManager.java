package com.example.mueckenfangspiel;

public class MultiplierManager {
    private int tier = 1; // Stufe von 1 bis 10 (x1 bis x10)
    private int progress = 0; // Aktueller Fortschritt in der Multiplikator-Anzeige
    private boolean isOvercharging = false; // Phase 2: Regenbogen-Überladung aktiv
    private boolean isOverchargeReady = false; // Regenbogen-Mücke bereit zum Spawnen
    private int consecutiveMisses = 0; // Zähler für aufeinanderfolgende Fehlklicks

    public int getTier() {
        return tier;
    }

    public void setTier(int tier) {
        this.tier = Math.max(1, Math.min(10, tier));
    }

    public int getProgress() {
        return progress;
    }

    public void setProgress(int progress) {
        this.progress = Math.max(0, progress);
    }

    public boolean isOvercharging() {
        return isOvercharging;
    }

    public void setOvercharging(boolean overcharging) {
        this.isOvercharging = overcharging;
    }

    public int getConsecutiveMisses() {
        return consecutiveMisses;
    }

    public void setConsecutiveMisses(int misses) {
        this.consecutiveMisses = Math.max(0, misses);
    }

    public boolean isOverchargeReady() {
        return isOverchargeReady;
    }

    public int getMaxProgressForCurrentTier() {
        if (tier == 1) {
            return 5;
        }
        if (tier == 2) {
            return 7;
        }
        return 10; // x3 bis x10 benötigen jeweils 10 Mücken
    }

    // Multipliziert die Basispunkte mit dem aktuellen Multiplikator
    public int applyMultiplier(int basePoints) {
        return basePoints * tier;
    }

    // Fängt eine Mücke: Erhöht Fortschritt und gegebenenfalls Stufe/Phase
    public int onMosquitoCaught() {
        consecutiveMisses = 0; // Fehlklick-Kette bei Treffer zurücksetzen
        isOverchargeReady = false;

        if (tier >= 10) {
            progress++;
            if (!isOvercharging) {
                // Phase 1: Goldener x10-Ring füllt sich von 0 bis 10
                if (progress >= 10) {
                    progress = 0;
                    isOvercharging = true; // Phase 2 (Regenbogen-Überladung) startet!
                }
            } else {
                // Phase 2: Regenbogen-Überladungsring füllt sich von 0 bis 10
                if (progress >= 10) {
                    progress = 0;
                    isOvercharging = false; // Zurück zu Phase 1 (Gold)
                    isOverchargeReady = true; // Regenbogen-Mücke spawnen!
                }
            }
            return 0;
        }

        progress++;
        int maxProg = getMaxProgressForCurrentTier();
        if (progress >= maxProg) {
            progress = 0;
            tier = Math.min(10, tier + 1);
            if (tier == 10) {
                isOvercharging = false; // Bei Aufstieg auf x10 startet Phase 1 (Gold)
            }
            return tier;
        }
        return 0;
    }

    // Behandelt Fehlklicks:
    // 1. Fehlklick: Setzt Fortschritt auf 0 zurück
    // 2. Fehlklick bei 0 Fortschritt: Verlässt Overcharge oder senkt Multiplikator um 1 Stufe (min. x1)
    public boolean onMissClicked() {
        if (progress > 0) {
            progress = 0;
            consecutiveMisses = 0;
            return false;
        } else {
            consecutiveMisses++;
            if (isOvercharging) {
                // Verlässt die Regenbogen-Überladung zurück zur goldenen Phase 1
                isOvercharging = false;
                progress = 0;
                consecutiveMisses = 0;
                return false;
            } else if (consecutiveMisses >= 1 && tier > 1) {
                tier = Math.max(1, tier - 1);
                consecutiveMisses = 0;
                progress = 0;
                isOvercharging = false;
                return true; // Stufenabstieg erfolgt
            }
        }
        return false;
    }

    // Reset nur bei echtem Spielstart oder Game Over
    public void reset() {
        tier = 1;
        progress = 0;
        isOvercharging = false;
        isOverchargeReady = false;
        consecutiveMisses = 0;
    }
}

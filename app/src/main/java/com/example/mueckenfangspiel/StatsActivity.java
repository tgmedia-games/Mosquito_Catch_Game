package com.example.mueckenfangspiel;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class StatsActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_stats);
        View bgRed = findViewById(R.id.bg_red);
        View bgCyan = findViewById(R.id.bg_cyan);
        SharedPreferences settingsPrefs = getSharedPreferences("SettingsPrefs", MODE_PRIVATE);
        if (settingsPrefs.getBoolean("background_effect_enabled", true)) {
            Background3DHelper.startPrismChromaticAberration(bgRed, bgCyan);
        } else {
            Background3DHelper.stopSwayAnimation(bgRed);
            Background3DHelper.stopSwayAnimation(bgCyan);
        }

        //Views binden
        TextView tvMosquitos = findViewById(R.id.tv_stat_mosquitos);
        TextView tvLargeStandard = findViewById(R.id.tv_stat_large_standard);
        TextView tvZigzag = findViewById(R.id.tv_stat_zigzag);
        TextView tvPanzer = findViewById(R.id.tv_stat_panzer);
        TextView tvGolden = findViewById(R.id.tv_stat_golden);
        TextView tvRainbow = findViewById(R.id.tv_stat_rainbow);
        TextView tvSuperRainbow = findViewById(R.id.tv_stat_super_rainbow);
        TextView tvHighestCombo = findViewById(R.id.tv_stat_highest_combo);
        TextView tvAnts = findViewById(R.id.tv_stat_ants);
        TextView tvGiantAnts = findViewById(R.id.tv_stat_giant_ants);

        TextView tvBosses = findViewById(R.id.tv_stat_bosses);
        TextView tvMutatedBosses = findViewById(R.id.tv_stat_mutated_bosses);
        TextView tvGames = findViewById(R.id.tv_stat_games);
        TextView tvSlow = findViewById(R.id.tv_stat_slow);
        TextView tvTime = findViewById(R.id.tv_stat_time);
        TextView tvDoubleScore = findViewById(R.id.tv_stat_double_score);
        TextView tvShock = findViewById(R.id.tv_stat_shock);
        TextView tvNoScore = findViewById(R.id.tv_stat_no_score);
        TextView tvDarkness = findViewById(R.id.tv_stat_darkness);
        TextView tvMystery = findViewById(R.id.tv_stat_mystery);
        TextView tvBlackHoles = findViewById(R.id.tv_stat_black_holes);
        TextView tvFreeze = findViewById(R.id.tv_stat_freeze);
        TextView tvBombs = findViewById(R.id.tv_stat_bombs);
        TextView tvMagnets = findViewById(R.id.tv_stat_magnets);
        TextView tvChainLightning = findViewById(R.id.tv_stat_chain_lightning);
        TextView tvTotalTime = findViewById(R.id.tv_stat_total_time);
        TextView tvMaxTime = findViewById(R.id.tv_stat_max_time);
        TextView tvHighestLevel = findViewById(R.id.tv_stat_highest_level);
        TextView tvTotalEndless = findViewById(R.id.tv_stat_total_endless_points);
        TextView tvTotalEndlessSwipe = findViewById(R.id.tv_stat_total_endless_swipe_points);
        TextView tvTotalNormal = findViewById(R.id.tv_stat_total_normal_points);
        TextView tvTotalNormalSwipe = findViewById(R.id.tv_stat_total_normal_swipe_points);
        TextView tvTotalBlitz = findViewById(R.id.tv_stat_total_blitz_points);

        Button btnBack = findViewById(R.id.btn_back_stats);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        // Statistik-Daten laden
        SharedPreferences prefs = getSharedPreferences("StatsPrefs", MODE_PRIVATE);
        int mosquitos = prefs.getInt("total_mosquitos_caught", 0);
        int totalLargeStandard = prefs.getInt("total_large_standard_caught", 0);
        int totalZigzag = prefs.getInt("total_zigzag_caught", 0);
        int totalPanzer = prefs.getInt("total_panzer_caught", 0);
        int totalGolden = prefs.getInt("total_golden_caught", 0);
        int totalRainbow = prefs.getInt("total_rainbow_caught", 0);
        int totalSuperRainbow = prefs.getInt("total_super_rainbow_caught", 0);
        int highestCombo = getSafeInt(prefs,"highest_combo_reached", 0);
        int ants = prefs.getInt("total_ants_caught", 0);
        int giantAnts = prefs.getInt("total_giant_ants_caught", 0);
        int bosses = prefs.getInt("total_bosses_defeated", 0);
        int mutatedBosses = prefs.getInt("total_mutated_bosses_defeated", 0);
        int games = prefs.getInt("total_games_played", 0);
        int slow = prefs.getInt("total_powerup_slow", 0);
        int time = prefs.getInt("total_powerup_time", 0);
        int doubleScore = prefs.getInt("total_powerup_double_score", 0);
        int shock = prefs.getInt("total_debuff_shock", 0);
        int noScore = prefs.getInt("total_debuff_no_score", 0);
        int darkness = prefs.getInt("total_debuff_darkness", 0);
        int mystery = prefs.getInt("total_powerup_mystery", 0);
        int blackHoles = prefs.getInt("total_powerup_black_hole", 0);
        int freezes = prefs.getInt("total_powerup_freeze", 0);
        int bombs = prefs.getInt("total_powerup_bomb", 0);
        int magnets = prefs.getInt("total_powerup_magnet", 0);
        int chainLightnings = prefs.getInt("total_powerup_chain_lightning", 0);
        int totalTimeSec = getSafeInt(prefs, "total_playtime_seconds", 0);
        int maxTimeSec = getSafeInt(prefs, "max_playtime_seconds", 0);
        int highestLevel = getSafeInt(prefs, "highest_level_reached", 0);
        int totalEndless = getSafeInt(prefs, "total_endless_points", 0);
        int totalEndlessSwipe = getSafeInt(prefs, "total_endless_swipe_points", 0);
        int totalNormal = getSafeInt(prefs, "total_normal_points", 0);
        int totalNormalSwipe = getSafeInt(prefs, "total_normal_swipe_points", 0);
        int totalBlitz = getSafeInt(prefs, "total_blitz_points", 0);

        // Texte füllen
        if (tvMosquitos != null) {
            tvMosquitos.setText(getString(R.string.stat_mosquitos, mosquitos));
        }
        if (tvLargeStandard != null) {
            tvLargeStandard.setText(getString(R.string.stat_large_standard, totalLargeStandard));
        }
        if (tvZigzag != null) {
            tvZigzag.setText(getString(R.string.stat_zigzag, totalZigzag));
        }
        if (tvPanzer != null) {
            tvPanzer.setText(getString(R.string.stat_panzer, totalPanzer));
        }
        if (tvGolden != null) {
            tvGolden.setText(getString(R.string.stat_golden, totalGolden));
        }
        if (tvRainbow != null) {
            tvRainbow.setText(getString(R.string.stat_rainbow, totalRainbow));
        }
        if (tvSuperRainbow != null) {
            tvSuperRainbow.setText(getString(R.string.stat_super_rainbow, totalSuperRainbow));
        }
        if (tvHighestCombo != null) {
            tvHighestCombo.setText(getString(R.string.stat_highest_combo, highestCombo));
        }
        if (tvAnts != null) {
            tvAnts.setText(getString(R.string.stat_ants, ants));
        }
        if (tvGiantAnts != null) {
            tvGiantAnts.setText(getString(R.string.stat_giant_ants, giantAnts));
        }
        if (tvBosses != null) {
            tvBosses.setText(getString(R.string.stat_bosses, bosses));
        }
        if (tvMutatedBosses != null) {
            tvMutatedBosses.setText(getString(R.string.stat_mutated_bosses, mutatedBosses));
        }
        if (tvGames != null) {
            tvGames.setText(getString(R.string.stat_games, games));
        }
        if (tvSlow != null) {
            tvSlow.setText(getString(R.string.stat_slow, slow));
        }
        if (tvTime != null) {
            tvTime.setText(getString(R.string.stat_time, time));
        }
        if (tvDoubleScore != null) {
            tvDoubleScore.setText(getString(R.string.stat_double_score, doubleScore));
        }
        if (tvShock != null) {
            tvShock.setText(getString(R.string.stat_shock, shock));
        }
        if (tvNoScore != null) {
            tvNoScore.setText(getString(R.string.stat_no_score, noScore));
        }
        if (tvDarkness != null) {
            tvDarkness.setText(getString(R.string.stat_darkness, darkness));
        }
        if (tvMystery != null) {
            tvMystery.setText(getString(R.string.stat_mystery, mystery));
        }
        if (tvBlackHoles != null) {
            tvBlackHoles.setText(getString(R.string.stat_black_holes, blackHoles));
        }
        if (tvFreeze != null) {
            tvFreeze.setText(getString(R.string.stat_freeze, freezes));
        }
        if (tvBombs != null) {
            tvBombs.setText(getString(R.string.stat_bombs, bombs));
        }
        if (tvMagnets != null) {
            tvMagnets.setText(getString(R.string.stat_magnets, magnets));
        }
        if (tvChainLightning != null) {
            tvChainLightning.setText(getString(R.string.stat_chain_lightning, chainLightnings));
        }
        if (tvTotalTime != null) {
            tvTotalTime.setText(getString(R.string.stat_total_time, formatTime(totalTimeSec)));
        }
        if (tvMaxTime != null) {
            tvMaxTime.setText(getString(R.string.stat_max_time, formatTime(maxTimeSec)));
        }
        if (tvHighestLevel != null) {
            tvHighestLevel.setText(getString(R.string.stat_highest_level, highestLevel));
        }
        if (tvTotalEndless != null) {
            tvTotalEndless.setText(getString(R.string.stat_total_endless_points, totalEndless));
        }
        if (tvTotalEndlessSwipe != null) {
            tvTotalEndlessSwipe.setText(getString(R.string.stat_total_endless_swipe_points, totalEndlessSwipe));
        }
        if (tvTotalNormal != null) {
            tvTotalNormal.setText(getString(R.string.stat_total_normal_points, totalNormal));
        }
        if (tvTotalNormalSwipe != null) {
            tvTotalNormalSwipe.setText(getString(R.string.stat_total_normal_swipe_points, totalNormalSwipe));
        }
        if (tvTotalBlitz != null) {
            tvTotalBlitz.setText(getString(R.string.stat_total_blitz_points, totalBlitz));
        }
        UIHelper.setupGlobalButtonAnimations(this);
    }

    // Hilfsmethode um Sekunden in Minuten und Sekunden zu formatieren
    private String formatTime(int totalSeconds) {
        int hours = totalSeconds / 3600;
        int minutes = (totalSeconds % 3600) / 60;
        int seconds = totalSeconds % 60;

        if (hours > 0) {
            return getString(R.string.stat_time_hours_mins_secs, hours, minutes, seconds);
        } else {
            return getString(R.string.stat_time_mins_secs, minutes, seconds);
        }
    }

    // Hilfsmethode um float als auch int für Statistik zu initialisieren
    private int getSafeInt(SharedPreferences prefs, String key, int defaultValue) {
        try {
            return prefs.getInt(key, defaultValue);
        } catch (ClassCastException e) {
            try {
                return (int) prefs.getFloat(key, defaultValue);
            } catch (Exception ex) {
                return defaultValue;
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        MenuMusicManager.startMusic(this);
        Background3DHelper.applyBackgroundEffect(this);
    }

    @Override
    protected void onPause() {
        super.onPause();
        MenuMusicManager.pauseMusic();
    }
}
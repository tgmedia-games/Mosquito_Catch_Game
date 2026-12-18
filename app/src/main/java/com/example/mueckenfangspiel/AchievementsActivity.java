package com.example.mueckenfangspiel;

import android.annotation.SuppressLint;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class AchievementsActivity extends AppCompatActivity {
    private static final int FILTER_ALL = 0;
    private static final int FILTER_IN_PROGRESS = 1;
    private static final int FILTER_COMPLETED = 2;

    private int currentFilter = FILTER_ALL;
    private int totalAchievementsCount = 0;
    private int unlockedAchievementsCount = 0;

    private final List<AchievementItem> allAchievements = new ArrayList<>();

    private Button btnFilterAll;
    private Button btnFilterInProgress;
    private Button btnFilterCompleted;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        UIHelper.enableImmersiveMode(this);
        setContentView(R.layout.activity_achievements);

        View bgRed = findViewById(R.id.bg_red);
        View bgCyan = findViewById(R.id.bg_cyan);
        SharedPreferences prefs = getSharedPreferences("SettingsPrefs", MODE_PRIVATE);
        if (prefs.getBoolean("background_effect_enabled", true)) {
            Background3DHelper.startPrismChromaticAberration(bgRed, bgCyan);
        } else {
            Background3DHelper.stopSwayAnimation(bgRed);
            Background3DHelper.stopSwayAnimation(bgCyan);
        }

        Button btnBack = findViewById(R.id.btn_back_achievements);

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        btnFilterAll = findViewById(R.id.btn_filter_all);
        btnFilterInProgress = findViewById(R.id.btn_filter_in_progress);
        btnFilterCompleted = findViewById(R.id.btn_filter_completed);

        if (btnFilterAll != null) {
            btnFilterAll.setOnClickListener(v -> {
                currentFilter = FILTER_ALL;
                updateFilterButtonStyles();
                applyFilterAndRender();
            });
        }

        if (btnFilterInProgress != null) {
            btnFilterInProgress.setOnClickListener(v -> {
                currentFilter = FILTER_IN_PROGRESS;
                updateFilterButtonStyles();
                applyFilterAndRender();
            });
        }

        if (btnFilterCompleted != null) {
            btnFilterCompleted.setOnClickListener(v -> {
                currentFilter = FILTER_COMPLETED;
                updateFilterButtonStyles();
                applyFilterAndRender();
            });
        }

        loadAchievements();
        UIHelper.setupGlobalButtonAnimations(this);
    }

    @SuppressLint("SuspiciousIndentation")
    private void loadAchievements() {
        totalAchievementsCount = 0;
        unlockedAchievementsCount = 0;
        allAchievements.clear();

        LinearLayout container = findViewById(R.id.container_achievements);
        if (container == null)
            return;
            container.removeAllViews();

            // Statistiken auslesen
            SharedPreferences stats = getSharedPreferences("StatsPrefs", MODE_PRIVATE);
            int totalMosquitos = stats.getInt("total_mosquitos_caught", 0);
            int totalLargeStandard = stats.getInt("total_large_standard_caught", 0);
            int totalZigZag = stats.getInt("total_zigzag_caught", 0);
            int totalPanzer = stats.getInt("total_panzer_caught", 0);
            int totalRainbow = stats.getInt("total_rainbow_caught", 0);
            int totalSuperRainbow = stats.getInt("total_super_rainbow_caught", 0);
            int totalAnts = stats.getInt("total_ants_caught", 0);
            int totalGiantAnts = stats.getInt("total_giant_ants_caught", 0);
            int totalBosses = stats.getInt("total_bosses_defeated", 0);
            int totalMutatedBosses = stats.getInt("total_mutated_bosses_defeated", 0);
            int totalGames = stats.getInt("total_games_played", 0);
            int totalPlayTime = stats.getInt("total_playtime_seconds", 0);
            int totalGolden = stats.getInt("total_golden_caught", 0);
            int totalSlow = stats.getInt("total_powerup_slow", 0);
            int totalTimeBonus = stats.getInt("total_powerup_time", 0);
            int totalDoubleScore = stats.getInt("total_powerup_double_score", 0);
            int totalShock = stats.getInt("total_debuff_shock", 0);
            int totalNoScore = stats.getInt("total_debuff_no_score", 0);
            int totalDarkness = stats.getInt("total_debuff_darkness", 0);
            int totalMystery = stats.getInt("total_powerup_mystery", 0);
            int totalBlackHoles = stats.getInt("total_powerup_black_hole", 0);
            int totalFreeze = stats.getInt("total_powerup_freeze", 0);
            int totalBombs = stats.getInt("total_powerup_bomb", 0);
            int totalMagnets = stats.getInt("total_powerup_magnet", 0);
            int totalChainLightning = stats.getInt("total_powerup_chain_lightning", 0);
            int totalNormalPoints = stats.getInt("total_normal_points", 0);
            int totalEndlessPoints = stats.getInt("total_endless_points", 0);
            int totalBlitzPoints = stats.getInt("total_blitz_points", 0);
            int endlessMaxLevel = stats.getInt("endless_max_level", 1);
            int endlessSwipeMaxLevel = stats.getInt("endless_swipe_max_level", 1);

            // Highscores laden
            SharedPreferences highscores = getSharedPreferences("HighscorePrefs", MODE_PRIVATE);
            int normalHighscore = highscores.getInt("highscore", 0);
            int blitzHighscore = highscores.getInt("blitz_highscore", 0);

            boolean isEn = "en".equals(getResources().getConfiguration().locale.getLanguage());

            // Erfolge definieren & prüfen

            // Mücken-Erfolge
            addAchievementView(container, isEn ? "First Sting 🦟" : "Erster Stich 🦟", isEn ? "Catch your first mosquito" : "Fange deine erste Mücke", totalMosquitos, 1);
            addAchievementView(container, isEn ? "Getting Better 🦟" : "Es wird schon besser 🦟", isEn ? "Catch 5 mosquitoes in total" : "Fange insgesamt 5 Mücken", totalMosquitos, 5);
            addAchievementView(container, isEn ? "Sting Resistant 🦟" : "Stechresistent 🦟", isEn ? "Catch 10 mosquitoes in total" : "Fange insgesamt 10 Mücken", totalMosquitos, 10);
            addAchievementView(container, isEn ? "Mosquito Swarm 🦟" : "Mückenschwarm 🦟", isEn ? "Catch 50 mosquitoes in total" : "Fange insgesamt 50 Mücken", totalMosquitos, 50);
            addAchievementView(container, isEn ? "Exterminator I 🥇" : "Kammerjäger I 🥇", isEn ? "Catch 100 mosquitoes in total" : "Fange insgesamt 100 Mücken", totalMosquitos, 100);
            addAchievementView(container, isEn ? "Exterminator II 🥇" : "Kammerjäger II 🥇", isEn ? "Catch 500 mosquitoes in total" : "Fange insgesamt 500 Mücken", totalMosquitos, 500);
            addAchievementView(container, isEn ? "Mosquito Eradicator I 💥" : "Mücken-Vernichter I 💥", isEn ? "Catch 1,000 mosquitoes in total" : "Fange insgesamt 1.000 Mücken", totalMosquitos, 1000);
            addAchievementView(container, isEn ? "Mosquito Eradicator II 💥" : "Mücken-Vernichter II 💥", isEn ? "Catch 5,000 mosquitoes in total" : "Fange insgesamt 5.000 Mücken", totalMosquitos, 5000);
            addAchievementView(container, isEn ? "Mosquito Titan 👑" : "Mücken-Titan 👑", isEn ? "Catch 10,000 mosquitoes in total" : "Fange insgesamt 10.000 Mücken", totalMosquitos, 10000);
            addAchievementView(container, isEn ? "Mosquito God I ⚡" : "Mücken-Gott I ⚡", isEn ? "Catch 50,000 mosquitoes in total" : "Fange insgesamt 50.000 Mücken", totalMosquitos, 50000);
            addAchievementView(container, isEn ? "Mosquito God II ⚡" : "Mücken-Gott II ⚡", isEn ? "Catch 100,000 mosquitoes in total" : "Fange insgesamt 100.000 Mücken", totalMosquitos, 100000);

            // Größe-Standardmücken-Erfolge
            addAchievementView(container, isEn ? "Large Standard Hunter I 🦟" : "Große-Standard-Jäger I 🦟", isEn ? "Catch 1 large standard mosquito" : "Fange 1 große Standardmücke", totalLargeStandard, 1);
            addAchievementView(container, isEn ? "Large Standard Hunter II 🦟" : "Große-Standard-Jäger II 🦟", isEn ? "Catch 5 large standard mosquitoes" : "Fange 5 große Standardmücken", totalLargeStandard, 5);
            addAchievementView(container, isEn ? "Large Standard Hunter III 🦟" : "Große-Standard-Jäger III 🦟", isEn ? "Catch 10 large standard mosquitoes" : "Fange 10 große Standardmücken", totalLargeStandard, 10);
            addAchievementView(container, isEn ? "Large Standard Collector I 🦟" : "Große-Standard-Sammler I 🦟", isEn ? "Catch 50 large standard mosquitoes" : "Fange 50 große Standardmücken", totalLargeStandard, 50);
            addAchievementView(container, isEn ? "Large Standard Collector II 🦟" : "Große-Standard-Sammler II 🦟", isEn ? "Catch 100 large standard mosquitoes" : "Fange 100 große Standardmücken", totalLargeStandard, 100);
            addAchievementView(container, isEn ? "Large Standard Master I 🦟" : "Große-Standard-Meister I 🦟", isEn ? "Catch 500 large standard mosquitoes" : "Fange 500 große Standardmücken", totalLargeStandard, 500);
            addAchievementView(container, isEn ? "Large Standard Master II 🦟" : "Große-Standard-Meister II 🦟", isEn ? "Catch 1,000 large standard mosquitoes" : "Fange 1.000 große Standardmücken", totalLargeStandard, 1000);
            addAchievementView(container, isEn ? "Large Standard Conqueror 🦟" : "Große-Standard-Bezwinger 🦟", isEn ? "Catch 5,000 large standard mosquitoes" : "Fange 5.000 große Standardmücken", totalLargeStandard, 5000);
            addAchievementView(container, isEn ? "Large Standard Titan 🦟" : "Große-Standard-Titan 🦟", isEn ? "Catch 10,000 large standard mosquitoes" : "Fange 10.000 große Standardmücken", totalLargeStandard, 10000);
            addAchievementView(container, isEn ? "Large Standard God I 🦟" : "Große-Standard-Gott I 🦟", isEn ? "Catch 50,000 large standard mosquitoes" : "Fange 50.000 große Standardmücken", totalLargeStandard, 50000);
            addAchievementView(container, isEn ? "Large Standard God II 🦟" : "Große-Standard-Gott II 🦟", isEn ? "Catch 100,000 large standard mosquitoes" : "Fange 100.000 große Standardmücken", totalLargeStandard, 100000);

            // Zickzack-Mücken-Erfolge
            addAchievementView(container, isEn ? "Zigzag Terror I ⚡" : "Zickzack-Schreck I ⚡", isEn ? "Catch 1 zigzag mosquito" : "Fange eine Zickzack-Mücke", totalZigZag, 1);
            addAchievementView(container, isEn ? "Zigzag Terror II ⚡" : "Zickzack-Schreck II ⚡", isEn ? "Catch 5 zigzag mosquitoes" : "Fange 5 Zickzack-Mücken", totalZigZag, 5);
            addAchievementView(container, isEn ? "Zigzag Terror III ⚡" : "Zickzack-Schreck III ⚡", isEn ? "Catch 10 zigzag mosquitoes" : "Fange 10 Zickzack-Mücken", totalZigZag, 10);
            addAchievementView(container, isEn ? "Zigzag Hunter I ⚡" : "Zickzack-Jäger I ⚡", isEn ? "Catch 50 zigzag mosquitoes" : "Fange 50 Zickzack-Mücken", totalZigZag, 50);
            addAchievementView(container, isEn ? "Zigzag Hunter II ⚡" : "Zickzack-Jäger II ⚡", isEn ? "Catch 100 zigzag mosquitoes" : "Fange 100 Zickzack-Mücken", totalZigZag, 100);
            addAchievementView(container, isEn ? "Zigzag Master I ⚡" : "Zickzack-Meister I ⚡", isEn ? "Catch 500 zigzag mosquitoes" : "Fange 500 Zickzack-Mücken", totalZigZag,500);
            addAchievementView(container, isEn ? "Zigzag Master II ⚡" : "Zickzack-Meister II ⚡", isEn ? "Catch 1,000 zigzag mosquitoes" : "Fange 1.000 Zickzack-Mücken", totalZigZag, 1000);
            addAchievementView(container, isEn ? "Zigzag Conqueror ⚡" : "Zickzack-Bezwinger ⚡", isEn ? "Catch 5,000 zigzag mosquitoes" : "Fange 5.000 Zickzack-Mücken", totalZigZag, 5000);
            addAchievementView(container, isEn ? "Zigzag Titan ⚡" : "Zickzack-Titan ⚡", isEn ? "Catch 10,000 zigzag mosquitoes" : "Fange 10.000 Zickzack-Mücken", totalZigZag, 10000);
            addAchievementView(container, isEn ? "Zigzag God I ⚡" : "Zickzack-Gott I ⚡", isEn ? "Catch 50,000 zigzag mosquitoes" : "Fange 50.000 Zickzack-Mücken", totalZigZag, 50000);
            addAchievementView(container, isEn ? "Zigzag God II ⚡" : "Zickzack-Gott II ⚡", isEn ? "Catch 100,000 zigzag mosquitoes" : "Fange 100.000 Zickzack-Mücken", totalZigZag,100000);

            // Panzer-Mücken-Erfolge
            addAchievementView(container, isEn ? "Armor Breaker I 🛡️" : "Panzer-Knacker I 🛡️", isEn ? "Catch 1 armored mosquito" : "Fange ein Panzer-Mücke", totalPanzer, 1);
            addAchievementView(container, isEn ? "Armor Breaker II 🛡️" : "Panzer-Knacker II 🛡️", isEn ? "Catch 5 armored mosquitoes" : "Fange 5 Panzer-Mücken", totalPanzer, 5);
            addAchievementView(container, isEn ? "Armor Breaker III 🛡️" : "Panzer-Knacker III 🛡️", isEn ? "Catch 10 armored mosquitoes" : "Fange 10 Panzer-Mücken", totalPanzer, 10);
            addAchievementView(container, isEn ? "Armor Hunter I 🛡️" : "Panzer-Jäger I 🛡️", isEn ? "Catch 50 armored mosquitoes" : "Fange 50 Panzer-Mücken", totalPanzer, 50);
            addAchievementView(container, isEn ? "Armor Hunter II 🛡️" : "Panzer-Jäger II 🛡️", isEn ? "Catch 100 armored mosquitoes" : "Fange 100 Panzer-Mücken", totalPanzer, 100);
            addAchievementView(container, isEn ? "Armor Master I 🛡️" : "Panzer-Meister I 🛡️", isEn ? "Catch 500 armored mosquitoes" : "Fange 500 Panzer-Mücken", totalPanzer, 500);
            addAchievementView(container, isEn ? "Armor Master II 🛡️" : "Panzer-Meister II 🛡️", isEn ? "Catch 1,000 armored mosquitoes" : "Fange 1.000 Panzer-Mücken", totalPanzer, 1000);
            addAchievementView(container, isEn ? "Armor Destroyer 🛡️" : "Panzer-Zerstörer 🛡️", isEn ? "Catch 5,000 armored mosquitoes" : "Fange 5.000 Panzer-Mücken", totalPanzer, 5000);
            addAchievementView(container, isEn ? "Armor Titan 🛡️" : "Panzer-Titan 🛡️", isEn ? "Catch 10,000 armored mosquitoes" : "Fange 10.000 Panzer-Mücken", totalPanzer, 10000);
            addAchievementView(container, isEn ? "Armor God I 🛡️" : "Panzer-Gott I 🛡️", isEn ? "Catch 50,000 armored mosquitoes" : "Fange 50.000 Panzer-Mücken", totalPanzer, 50000);
            addAchievementView(container, isEn ? "Armor God II 🛡️" : "Panzer-Gott II 🛡️", isEn ? "Catch 100,000 armored mosquitoes" : "Fange 100.000 Panzer-Mücken", totalPanzer, 100000);

            // Königinnen-Erfolge
            addAchievementView(container, isEn ? "Queen Slayer I 👑" : "Königinnenmörder I 👑", isEn ? "Defeat 1 boss queen" : "Besiege 1 Boss-Königin", totalBosses, 1);
            addAchievementView(container, isEn ? "Queen Slayer II 👑" : "Königinnenmörder II 👑", isEn ? "Defeat 5 boss queens" : "Besiege 5 Boss-Königinnen", totalBosses, 5);
            addAchievementView(container, isEn ? "Queen Slayer III 👑" : "Königinnenmörder III 👑", isEn ? "Defeat 10 boss queens" : "Besiege 10 Boss-Königinnen", totalBosses, 10);
            addAchievementView(container, isEn ? "Monarch Downfall 👑" : "Monrach-Sturz 👑", isEn ? "Defeat 50 boss queens" : "Besiege 50 Boss-Königinnen", totalBosses, 50);
            addAchievementView(container, isEn ? "Kingdom Nightmare 🏰" : "Königreichs-Albtraum 🏰", isEn ? "Defeat 100 boss queens" : "Besiege 100 Boss-Königinnen", totalBosses, 100);
            addAchievementView(container, isEn ? "Empress Conqueror 🔱" : "Kaiserinnen-Bezwinger 🔱", isEn ? "Defeat 500 boss queens" : "Besiege 500 Boss-Königinnen", totalBosses, 500);
            addAchievementView(container, isEn ? "Throne Destroyer 💥" : "Thron-Zerstörer 💥", isEn ? "Defeat 1,000 boss queens" : "Besiege 1.000 Boss-Königinnen", totalBosses, 1000);
            addAchievementView(container, isEn ? "Ruler Conqueror 🔱" : "Herrscher-Bezwinger 🔱", isEn ? "Defeat 5,000 boss queens" : "Besiege 5.000 Boss-Königinnen", totalBosses, 5000);
            addAchievementView(container, isEn ? "Queen God I 🌌" : "Königinnen-Gott I 🌌", isEn ? "Defeat 10,000 boss queens" : "Besiege 10.000 Boss-Königinnen", totalBosses, 10000);
            addAchievementView(container, isEn ? "Queen God II 🌌" : "Königinnen-Gott II 🌌", isEn ? "Defeat 50.000 boss queens" : "Besiege 50.000 Boss-Königinnen", totalBosses, 50000);
            addAchievementView(container, isEn ? "Queen Legend 🌟" : "Königinnen-Legende 🌟", isEn ? "Defeat 100,000 boss queens" : "Besiege 100.000 Boss-Königinnen", totalBosses, 100000);

            // Goldene-Mücken-Erfolge
            addAchievementView(container, isEn ? "Lucky One I ⭐" : "Glückspilz I ⭐", isEn ? "Catch 7 golden mosquitoes" : "Fange 7 goldene Mücken", totalGolden,7);
            addAchievementView(container, isEn ? "Lucky One II ⭐" : "Glückspilz II ⭐", isEn ? "Catch 77 golden mosquitoes" : "Fange 77 goldene Mücken", totalGolden, 77);
            addAchievementView(container, isEn ? "Gold Digger 🌟" : "Goldsucher 🌟", isEn ? "Catch 777 golden mosquitoes" : "Fange 777 goldene Mücken", totalGolden, 777);
            addAchievementView(container, isEn ? "Gold Rush 💰" : "Goldrausch 💰", isEn ? "Catch 7,777 golden mosquitoes" : "Fange 7.777 goldene Mücken", totalGolden, 7777);
            addAchievementView(container, isEn ? "Midas Touch 👑" : "Midas-Hand 👑", isEn ? "Catch 77,777 golden mosquitoes" : "Fange 77.777 goldene Mücken", totalGolden, 77777);

            // Regenbogen-Mücken-Erfolge
            addAchievementView(container, isEn ? "Rainbow Hunter I 🌈" : "Regenbogen-Jäger I 🌈", isEn ? "Catch 1 rainbow mosquito" : "Fange 1 Regenbogen-Mücke", totalRainbow, 1);
            addAchievementView(container, isEn ? "Rainbow Hunter II 🌈" : "Regenbogen-Jäger II 🌈", isEn ? "Catch 5 rainbow mosquitoes" : "Fange 5 Regenbogen-Mücken", totalRainbow, 5);
            addAchievementView(container, isEn ? "Rainbow Hunter III 🌈" : "Regenbogen-Jäger III 🌈", isEn ? "Catch 10 rainbow mosquitoes" : "Fange 10 Regenbogen-Mücken", totalRainbow, 10);
            addAchievementView(container, isEn ? "Rainbow Collector I 🌈" : "Regenbogen-Sammler I 🌈", isEn ? "Catch 50 rainbow mosquitoes" : "Fange 50 Regenbogen-Mücken", totalRainbow, 50);
            addAchievementView(container, isEn ? "Rainbow Collector II 🌈" : "Regenbogen-Sammler II 🌈", isEn ? "Catch 100 rainbow mosquitoes" : "Fange 100 Regenbogen-Mücken", totalRainbow, 100);
            addAchievementView(container, isEn ? "Rainbow Master I 🌈" : "Regenbogen-Meister I 🌈", isEn ? "Catch 500 rainbow mosquitoes" : "Fange 500 Regenbogen-Mücken", totalRainbow, 500);
            addAchievementView(container, isEn ? "Rainbow Master II 🌈" : "Regenbogen-Meister II 🌈", isEn ? "Catch 1,000 rainbow mosquitoes" : "Fange 1.000 Regenbogen-Mücken", totalRainbow, 1000);
            addAchievementView(container, isEn ? "Rainbow Conqueror 🌈" : "Regenbogen-Bezwinger 🌈", isEn ? "Catch 5,000 rainbow mosquitoes" : "Fange 5.000 Regenbogen-Mücken", totalRainbow, 5000);
            addAchievementView(container, isEn ? "Rainbow Titan 🌈" : "Regenbogen-Titan 🌈", isEn ? "Catch 10,000 rainbow mosquitoes" : "Fange 10.000 Regenbogen-Mücken", totalRainbow, 10000);
            addAchievementView(container, isEn ? "Rainbow God I 🌈" : "Regenbogen-Gott I 🌈", isEn ? "Catch 50,000 rainbow mosquitoes" : "Fange 50.000 Regenbogen-Mücken", totalRainbow, 50000);
            addAchievementView(container, isEn ? "Rainbow God II 🌈" : "Regenbogen-Gott II 🌈", isEn ? "Catch 100,000 rainbow mosquitoes" : "Fange 100.000 Regenbogen-Mücken", totalRainbow, 100000);

            // Gesamtspielzeit-Erfolge
            addAchievementView(container, isEn ? "Endurance Runner ⏱️" : "Ausdauer-Läufer ⏱️", isEn ? "Reach 1 hour playtime" : "Erreiche 1 Stunde Spielzeit", totalPlayTime, 3600); // 1 Stunde
            addAchievementView(container, isEn ? "Night Shift 🌙" : "Nachtschicht 🌙", isEn ? "Reach 12 hours playtime" : "Erreiche 12 Stunden Spielzeit", totalPlayTime,43200); // 12 Stunden
            addAchievementView(container, isEn ? "Day's Work ☀️" : "Tageswerk ☀️", isEn ? "Reach 1 day playtime" : "Erreiche 1 Tag Spielzeit", totalPlayTime, 86400); // 24 Stunden
            addAchievementView(container, isEn ? "Weekly Hero 📅" : "Wochen-Hero 📅", isEn ? "Reach 7 days playtime" : "Erreiche 7 Tage Spielzeit", totalPlayTime, 604800); // 168 Stunden
            addAchievementView(container, isEn ? "Monthly Master 🗓️" : "Monats-Meister 🗓️", isEn ? "Reach 1 month playtime" : "Erreiche 1 Monat Spielzeit", totalPlayTime, 2678400); // 744 Stunden
            addAchievementView(container, isEn ? "Yearly Legend 🏆" : "Jahres-Legende 🏆", isEn ? "Reach 1 year playtime" : "Erreiche 1 Jahr Spielzeit", totalPlayTime, 31536000); // 8.760 Stunden

            // Groß-Regenbogen-Mücken-Erfolge
            addAchievementView(container, isEn ? "Ultra Rainbow Hunter I ✨" : "Ultra-Regenbogen-Jäger I ✨", isEn ? "Catch 1 ultra rainbow mosquito" : "Fange 1 Ultra-Regenbogen-Mücke", totalSuperRainbow, 1);
            addAchievementView(container, isEn ? "Ultra Rainbow Hunter II ✨" : "Ultra-Regenbogen-Jäger II ✨", isEn ? "Catch 5 ultra rainbow mosquitoes" : "Fange 5 Ultra-Regenbogen-Mücken", totalSuperRainbow, 5);
            addAchievementView(container, isEn ? "Ultra Rainbow Hunter III ✨" : "Ultra-Regenbogen-Jäger III ✨", isEn ? "Catch 10 ultra rainbow mosquitoes" : "Fange 10 Ultra-Regenbogen-Mücken", totalSuperRainbow, 10);
            addAchievementView(container, isEn ? "Ultra Rainbow Collector I ✨" : "Ultra-Regenbogen-Sammler I ✨", isEn ? "Catch 50 ultra rainbow mosquitoes" : "Fange 50 Ultra-Regenbogen-Mücken", totalSuperRainbow, 50);
            addAchievementView(container, isEn ? "Ultra Rainbow Collector II ✨" : "Ultra-Regenbogen-Sammler II ✨", isEn ? "Catch 100 ultra rainbow mosquitoes" : "Fange 100 Ultra-Regenbogen-Mücken", totalSuperRainbow, 100);
            addAchievementView(container, isEn ? "Ultra Rainbow Master I ✨" : "Ultra-Regenbogen-Meister I ✨", isEn ? "Catch 500 ultra rainbow mosquitoes" : "Fange 500 Ultra-Regenbogen-Mücken", totalSuperRainbow, 500);
            addAchievementView(container, isEn ? "Ultra Rainbow Master II ✨" : "Ultra-Regenbogen-Meister II ✨", isEn ? "Catch 1,000 ultra rainbow mosquitoes" : "Fange 1.000 Ultra-Regenbogen-Mücken", totalSuperRainbow, 1000);
            addAchievementView(container, isEn ? "Ultra Rainbow Conqueror ✨" : "Ultra-Regenbogen-Bezwinger ✨", isEn ? "Catch 5,000 ultra rainbow mosquitoes" : "Fange 5.000 Ultra-Regenbogen-Mücken", totalSuperRainbow, 5000);
            addAchievementView(container, isEn ? "Ultra Rainbow Titan ✨" : "Ultra-Regenbogen-Titan ✨", isEn ? "Catch 10,000 ultra rainbow mosquitoes" : "Fange 10.000 Ultra-Regenbogen-Mücken", totalSuperRainbow, 10000);
            addAchievementView(container, isEn ? "Ultra Rainbow God I ✨" : "Ultra-Regenbogen-Gott I ✨", isEn ? "Catch 50,000 ultra rainbow mosquitoes" : "Fange 50.000 Ultra-Regenbogen-Mücken", totalSuperRainbow, 50000);
            addAchievementView(container, isEn ? "Ultra Rainbow God II ✨" : "Ultra-Regenbogen-Gott II ✨", isEn ? "Catch 100,000 ultra rainbow mosquitoes" : "Fange 100.000 Ultra-Regenbogen-Mücken", totalSuperRainbow, 100000);

            // Ameisen-Erfolge
            addAchievementView(container, isEn ? "Ant Terror I 🐜" : "Ameisen-Schreck I 🐜", isEn ? "Hit 1 ant" : "Erwische eine Ameise", totalAnts, 1);
            addAchievementView(container, isEn ? "Ant Terror II 🐜" : "Ameisen-Schreck II 🐜", isEn ? "Hit 5 ants" : "Erwische 5 Ameisen", totalAnts, 5);
            addAchievementView(container, isEn ? "Ant Terror III 🐜" : "Ameisen-Schreck III 🐜", isEn ? "Hit 10 ants" : "Erwische 10 Ameisen", totalAnts, 10);
            addAchievementView(container, isEn ? "Ant Tamer I 🐜" : "Ameisenbändiger I 🐜", isEn ? "Hit 50 ants" : "Erwische 50 Ameisen", totalAnts, 50);
            addAchievementView(container, isEn ? "Ant Tamer II 🐜" : "Ameisenbändiger II 🐜", isEn ? "Hit 100 ants" : "Erwische 100 Ameisen", totalAnts, 100);
            addAchievementView(container, isEn ? "Formicarium Terror I 🐜" : "Formicarium-Schreck I 🐜", isEn ? "Hit 500 ants" : "Erwische 500 Ameisen", totalAnts, 500);
            addAchievementView(container, isEn ? "Formicarium Terror II 🐜" : "Formicarium-Schreck II 🐜", isEn ? "Hit 1,000 ants" : "Erwische 1.000 Ameisen", totalAnts, 1000);
            addAchievementView(container, isEn ? "Ant Destroyer 🐜" : "Ameisen-Zerstörer 🐜", isEn ? "Hit 5,000 ants" : "Erwische 5.000 Ameisen", totalAnts, 5000);
            addAchievementView(container, isEn ? "Ant Titan 🐜" : "Ameisen-Titan 🐜", isEn ? "Hit 10,000 ants" : "Erwische 10.000 Ameisen", totalAnts,10000);
            addAchievementView(container, isEn ? "Ant God I 🐜" : "Ameisen-Gott I 🐜", isEn ? "Hit 50,000 ants" : "Erwische 50.000 Ameisen", totalAnts, 50000);
            addAchievementView(container, isEn ? "Ant God II 🐜" : "Ameisen-Gott II 🐜", isEn ? "Hit 100,000 ants" : "Erwische 100.000 Ameisen", totalAnts, 100000);

            // Großameisen-Erfolge
            addAchievementView(container, isEn ? "Giant Ant First Contact 💥" : "Großameisen-Erstkontakt 💥", isEn ? "Hit 1 giant ant" : "Erwische eine Großameise", totalGiantAnts, 1);
            addAchievementView(container, isEn ? "Giant Ant Hunter I 💥" : "Großameisen-Jäger I 💥", isEn ? "Hit 5 giant ants" : "Erwische 5 Großameisen", totalGiantAnts, 5);
            addAchievementView(container, isEn ? "Giant Ant Hunter II 💥" : "Großameisen-Jäger II 💥", isEn ? "Hit 10 giant ants" : "Erwische 10 Großameisen", totalGiantAnts, 10);
            addAchievementView(container, isEn ? "Giant Ant Tamer 💥" : "Großameisen-Bändiger 💥", isEn ? "Hit 50 giant ants" : "Erwische 50 Großameisen", totalGiantAnts, 50);
            addAchievementView(container, isEn ? "Giant Ant Master 💥" : "Großameisen-Meister 💥", isEn ? "Hit 100 giant ants" : "Erwische 100 Großameisen", totalGiantAnts, 100);
            addAchievementView(container, isEn ? "Giant Ant Exterminator 💥" : "Großameisen-Exterminator 💥", isEn ? "Hit 500 giant ants" : "Erwische 500 Großameisen", totalGiantAnts, 500);
            addAchievementView(container, isEn ? "Giant Ant Terror 💥" : "Großameisen-Schreck 💥", isEn ? "Hit 1,000 giant ants" : "Erwische 1.000 Großameisen", totalGiantAnts, 1000);
            addAchievementView(container, isEn ? "Giant Ant Eradicator 💥" : "Großameisen-Vernichter 💥", isEn ? "Hit 5,000 giant ants" : "Erwische 5.000 Großameisen", totalGiantAnts, 5000);
            addAchievementView(container, isEn ? "Giant Ant Conqueror 💥" : "Großameisen-Bezwinger 💥", isEn ? "Hit 10,000 giant ants" : "Erwische 10.000 Großameisen", totalGiantAnts, 10000);
            addAchievementView(container, isEn ? "Giant Ant Giant 💥" : "Großameisen-Gigant 💥", isEn ? "Hit 50,000 giant ants" : "Erwische 50.000 Großameisen", totalGiantAnts, 50000);
            addAchievementView(container, isEn ? "Giant Ant Legend 💥" : "Großameisen-Legende 💥", isEn ? "Hit 100,000 giant ants" : "Erwische 100.000 Großameisen", totalGiantAnts, 100000);

            // Gespielte-Runden-Erfolge
            addAchievementView(container, isEn ? "First Round 🎮" : "Erste Runde 🎮", isEn ? "Play your first round" : "Spiele deine erste Runde", totalGames, 1);
            addAchievementView(container, isEn ? "Warmed Up 🎮" : "Warmgespielt 🎮", isEn ? "Play 5 rounds" : "Spiele 5 Runden", totalGames, 5);
            addAchievementView(container, isEn ? "Regular I 🎮" : "Stammgast I 🎮", isEn ? "Play 10 rounds" : "Spiele 10 Runden", totalGames, 10);
            addAchievementView(container, isEn ? "Regular II 🎮" : "Stammgast II 🎮", isEn ? "Play 50 rounds" : "Spiele 50 Runden", totalGames, 50);
            addAchievementView(container, isEn ? "Regular III 🎮" : "Stammgast III 🎮", isEn ? "Play 100 rounds" : "Spiele 100 Runden", totalGames, 100);
            addAchievementView(container, isEn ? "Frequent Player I 🎮" : "Dauerspieler I 🎮", isEn ? "Play 500 rounds" : "Spiele 500 Runden", totalGames, 500);
            addAchievementView(container, isEn ? "Frequent Player II 🎮" : "Dauerspieler II 🎮", isEn ? "Play 1,000 rounds" : "Spiele 1.000 Runden", totalGames, 1000);
            addAchievementView(container, isEn ? "Addicted 🎮" : "Suchtgefahr 🎮", isEn ? "Play 5,000 rounds" : "Spiele 5.000 Runden", totalGames,5000);
            addAchievementView(container, isEn ? "Veteran Status 🎮" : "Veteran-Status 🎮", isEn ? "Play 10,000 rounds" : "Spiele 10.000 Runden", totalGames, 10000);
            addAchievementView(container, isEn ? "Game Legend I 🎮" : "Spiele-Legende I 🎮", isEn ? "Play 50,000 rounds" : "Spiele 50.000 Runden", totalGames,50000);
            addAchievementView(container, isEn ? "Game Legend II 🎮" : "Spiele-Legende II 🎮", isEn ? "Play 100.000 rounds" : "Spiele 100.000 Runden", totalGames, 100000);

            // Verlangsamung-Power-Up-Erfolge
            addAchievementView(container, isEn ? "Icicle I ❄️" : "Eiszapfen I ❄️", isEn ? "Collect 1 slow power-up" : "Sammle ein Verlangsamung-Power-Up", totalSlow, 1);
            addAchievementView(container, isEn ? "Icicle II ❄️" : "Eiszapfen II ❄️", isEn ? "Collect 5 slow power-ups" : "Sammle 5 Verlangsamung-Power-Ups", totalSlow, 5);
            addAchievementView(container, isEn ? "Icicle III ❄️" : "Eiszapfen III ❄️", isEn ? "Collect 10 slow power-ups" : "Sammle 10 Verlangsamung-Power-Ups", totalSlow, 10);
            addAchievementView(container, isEn ? "Frost Master I ❄️" : "Frost-Meister I ❄️", isEn ? "Collect 50 slow power-ups" : "Sammle 50 Verlangsamung-Power-Ups", totalSlow, 50);
            addAchievementView(container, isEn ? "Frost Master II ❄️" : "Frost-Meister II ❄️", isEn ? "Collect 100 slow power-ups" : "Sammle 100 Verlangsamung-Power-Ups", totalSlow, 100);
            addAchievementView(container, isEn ? "Ice Age King I ❄️" : "Eiszeit-König I ❄️", isEn ? "Collect 500 slow power-ups" : "Sammle 500 Verlangsamung-Power-Ups", totalSlow, 500);
            addAchievementView(container, isEn ? "Ice Age King II ❄️" : "Eiszeit-König II ❄️", isEn ? "Collect 1,000 slow power-ups" : "Sammle 1.000 Verlangsamung-Power-Ups", totalSlow, 1000);
            addAchievementView(container, isEn ? "Glacier God ❄️" : "Gletscher-Gott ❄️", isEn ? "Collect 5,000 slow power-ups" : "Sammle 5.000 Verlangsamung-Power-Ups", totalSlow, 5000);
            addAchievementView(container, isEn ? "Absolute Zero I ❄️" : "Absoluter Nullpunkt I ❄️", isEn ? "Collect 10,000 slow power-ups" : "Sammle 10.000 Verlangsamung-Power-Ups", totalSlow, 10000);
            addAchievementView(container, isEn ? "Absolute Zero II ❄️" : "Absoluter Nullpunkt II ❄️", isEn ? "Collect 50,000 slow power-ups" : "Sammle 50.000 Verlangsamung-Power-Ups", totalSlow, 50000);
            addAchievementView(container, isEn ? "Frost Legend ❄️" : "Frost-Legende ❄️", isEn ? "Collect 100,000 slow power-ups" : "Sammle 100.000 Verlangsamung-Power-Ups", totalSlow, 100000);

            // Zeit-Bonus-Power-Up-Erfolge
            addAchievementView(container, isEn ? "Time Gain I ⏱️" : "Zeitgewinn I ⏱️", isEn ? "Collect 1 time bonus power-up" : "Sammle ein Zeit-Bonus-Power-Up", totalTimeBonus, 1);
            addAchievementView(container, isEn ? "Time Gain II ⏱️" : "Zeitgewinn II ⏱️", isEn ? "Collect 5 time bonus power-ups" : "Sammle 5 Zeit-Bonus-Power-Ups", totalTimeBonus, 5);
            addAchievementView(container, isEn ? "Time Gain III ⏱️" : "Zeitgewinn III ⏱️", isEn ? "Collect 10 time bonus power-ups" : "Sammle 10 Zeit-Bonus-Power-Ups", totalTimeBonus, 10);
            addAchievementView(container, isEn ? "Clockmaker I ⏱️" : "Uhrmacher I ⏱️", isEn ? "Collect 50 time bonus power-ups" : "Sammle 50 Zeit-Bonus-Power-Ups", totalTimeBonus, 50);
            addAchievementView(container, isEn ? "Clockmaker II ⏱️" : "Uhrmacher II ⏱️", isEn ? "Collect 100 time bonus power-ups" : "Sammle 100 Zeit-Bonus-Power-Ups", totalTimeBonus, 100);
            addAchievementView(container, isEn ? "Time Guardian I ⏱️" : "Zeitwächter I ⏱️", isEn ? "Collect 500 time bonus power-ups" : "Sammle 500 Zeit-Bonus-Power-Ups", totalTimeBonus,500);
            addAchievementView(container, isEn ? "Time Guardian II ⏱️" : "Zeitwächter II ⏱️", isEn ? "Collect 1,000 time bonus power-ups" : "Sammle 1.000 Zeit-Bonus-Power-Ups", totalTimeBonus, 1000);
            addAchievementView(container, isEn ? "Chronos Conqueror ⏱️" : "Chronos-Bezwinger ⏱️", isEn ? "Collect 5,000 time bonus power-ups" : "Sammle 5.000 Zeit-Bonus-Power-Ups", totalTimeBonus, 5000);
            addAchievementView(container, isEn ? "Ruler of Time ⏱️" : "Zeit-Herrscher ⏱️", isEn ? "Collect 10,000 time bonus power-ups" : "Sammle 10.000 Zeit-Bonus-Power-Ups", totalTimeBonus, 10000);
            addAchievementView(container, isEn ? "Eternity I ⏱️" : "Ewigkeit I ⏱️", isEn ? "Collect 50,000 time bonus power-ups" : "Sammle 50.000 Zeit-Bonus-Power-Ups", totalTimeBonus, 50000);
            addAchievementView(container, isEn ? "Eternity II ⏱️" : "Ewigkeit II ⏱️", isEn ? "Collect 100,000 time bonus power-ups" : "Sammle 100.000 Zeit-Bonus-Power-Ups", totalTimeBonus, 100000);

            // Punkte-Doppler-Erfolge
            addAchievementView(container, isEn ? "Double Win I ⭐" : "Doppelter Gewinn I ⭐", isEn ? "Collect 1 score doubler power-up" : "Sammle ein Punkte-Doppler-Power-Up", totalDoubleScore, 1);
            addAchievementView(container, isEn ? "Double Win II ⭐" : "Doppelter Gewinn II ⭐", isEn ? "Collect 5 score doubler power-ups" : "Sammle 5 Punkte-Doppler-Power-Ups", totalDoubleScore, 5);
            addAchievementView(container, isEn ? "Double Win III ⭐" : "Doppelter Gewinn III ⭐", isEn ? "Collect 10 score doubler power-ups" : "Sammle 10 Punkte-Doppler-Power-Ups", totalDoubleScore, 10);
            addAchievementView(container, isEn ? "Point Collector I ⭐" : "Punkte-Sammler I ⭐", isEn ? "Collect 50 score doubler power-ups" : "Sammle 50 Punkte-Doppler-Power-Ups", totalDoubleScore, 50);
            addAchievementView(container, isEn ? "Point Collector II ⭐" : "Punkte-Sammler II ⭐", isEn ? "Collect 100 score doubler power-ups" : "Sammle 100 Punkte-Doppler-Power-Ups", totalDoubleScore, 100);
            addAchievementView(container, isEn ? "Point Tycoon I ⭐" : "Punkte-Magnat I ⭐", isEn ? "Collect 500 score doubler power-ups" : "Sammle 500 Punkte-Doppler-Power-Ups", totalDoubleScore, 500);
            addAchievementView(container, isEn ? "Point Tycoon II ⭐" : "Punkte-Magnat II ⭐", isEn ? "Collect 1,000 score doubler power-ups" : "Sammle 1.000 Punkte-Doppler-Power-Ups", totalDoubleScore, 1000);
            addAchievementView(container, isEn ? "Point Millionaire ⭐" : "Punkte-Millionär ⭐", isEn ? "Collect 5,000 score doubler power-ups" : "Sammle 5.000 Punkte-Doppler-Power-Ups", totalDoubleScore, 5000);
            addAchievementView(container, isEn ? "Point Titan ⭐" : "Punkte-Titan ⭐", isEn ? "Collect 10,000 score doubler power-ups" : "Sammle 10.000 Punkte-Doppler-Power-Ups", totalDoubleScore,10000);
            addAchievementView(container, isEn ? "Point God I ⭐" : "Punkte-Gott I ⭐", isEn ? "Collect 50,000 score doubler power-ups" : "Sammle 50.000 Punkte-Doppler-Power-Ups", totalDoubleScore, 50000);
            addAchievementView(container, isEn ? "Point God II ⭐" : "Punkte-Gott II ⭐", isEn ? "Collect 100,000 score doubler power-ups" : "Sammle 100.000 Punkte-Doppler-Power-Ups", totalDoubleScore, 100000);

            // Schock-Debuff-Erfolge
            addAchievementView(container, isEn ? "Electrified I ⚡" : "Unter Strom I ⚡", isEn ? "Survive 1 shock debuff" : "Überlebe einen Schock-Debuff", totalShock, 1);
            addAchievementView(container, isEn ? "Electrified II ⚡" : "Unter Strom II ⚡", isEn ? "Survive 5 shock debuffs" : "Überlebe 5 Schock-Debuffs", totalShock, 5);
            addAchievementView(container, isEn ? "Electrified III ⚡" : "Unter Strom III ⚡", isEn ? "Survive 10 shock debuffs" : "Überlebe 10 Schock-Debuffs", totalShock, 10);
            addAchievementView(container, isEn ? "Lightning Rod I ⚡" : "Blitzableiter I ⚡", isEn ? "Survive 50 shock debuffs" : "Überlebe 50 Schock-Debuffs", totalShock, 50);
            addAchievementView(container, isEn ? "Lightning Rod II ⚡" : "Blitzableiter II ⚡", isEn ? "Survive 100 shock debuffs" : "Überlebe 100 Schock-Debuffs", totalShock, 100);
            addAchievementView(container, isEn ? "High Voltage I ⚡" : "Hochspannung I ⚡", isEn ? "Survive 500 shock debuffs" : "Überlebe 500 Schock-Debuffs", totalShock, 500);
            addAchievementView(container, isEn ? "High Voltage II ⚡" : "Hochspannung II ⚡", isEn ? "Survive 1,000 shock debuffs" : "Überlebe 1.000 Schock-Debuffs", totalShock, 1000);
            addAchievementView(container, isEn ? "Electro Master ⚡" : "ELektro-Meister ⚡", isEn ? "Survive 5,000 shock debuffs" : "Überlebe 5.000 Schock-Debuffs", totalShock, 5000);
            addAchievementView(container, isEn ? "Storm Conqueror ⚡" : "Sturm-Bezwinger ⚡", isEn ? "Survive 10,000 shock debuffs" : "Überlebe 10.000 Schock-Debuffs", totalShock, 10000);
            addAchievementView(container, isEn ? "Thor Survivor I ⚡" : "Thor-Überlebender I ⚡", isEn ? "Survive 50,000 shock debuffs" : "Überlebe 50.000 Schock-Debuffs", totalShock, 50000);
            addAchievementView(container, isEn ? "Thor Survivor II ⚡" : "Thor-Überlebender II ⚡", isEn ? "Survive 100,000 shock debuffs" : "Überlebe 100.000 Schock-Debuffs", totalShock, 100000);

            // Keine-Punkte-Debuff-Erfolge
            addAchievementView(container, isEn ? "Zero Round I ❌" : "Nullrunde I ❌", isEn ? "Suffer 1 no-score debuff" : "Erleide ein Keine-Punkte-Debuff", totalNoScore, 1);
            addAchievementView(container, isEn ? "Zero Round II ❌" : "Nullrunde II ❌", isEn ? "Suffer 5 no-score debuffs" : "Erleide 5 Keine-Punkte-Debuffs", totalNoScore, 5);
            addAchievementView(container, isEn ? "Zero Round III ❌" : "Nullrunde III ❌", isEn ? "Suffer 10 no-score debuffs" : "Erleide 10 Keine-Punkte-Debuffs", totalNoScore, 10);
            addAchievementView(container, isEn ? "Unlucky One I ❌" : "Pechvogel I ❌", isEn ? "Suffer 50 no-score debuffs" : "Erleide 50 Keine-Punkte-Debuffs", totalNoScore, 50);
            addAchievementView(container, isEn ? "Unlucky One II ❌" : "Pechvogel II ❌", isEn ? "Suffer 100 no-score debuffs" : "Erleide 100 Keine-Punkte-Debuffs", totalNoScore, 100);
            addAchievementView(container, isEn ? "Stoic I ❌" : "Stoiker I ❌", isEn ? "Suffer 500 no-score debuffs" : "Erleide 500 Keine-Punkte-Debuffs", totalNoScore, 500);
            addAchievementView(container, isEn ? "Stoic II ❌" : "Stoiker II ❌", isEn ? "Suffer 1,000 no-score debuffs" : "Erleide 1.000 Keine-Punkte-Debuffs", totalNoScore, 1000);
            addAchievementView(container, isEn ? "Unimpressed ❌" : "Unbeeindruckt ❌", isEn ? "Suffer 5,000 no-score debuffs" : "Erleide 5.000 Keine-Punkte-Debuffs", totalNoScore, 5000);
            addAchievementView(container, isEn ? "Iron Will ❌" : "Eiserner Wille ❌", isEn ? "Suffer 10,000 no-score debuffs" : "Erleide 10.000 Keine-Punkte-Debuffs", totalNoScore, 10000);
            addAchievementView(container, isEn ? "Bad Luck Legend I ❌" : "Pech-Legende I ❌", isEn ? "Suffer 50,000 no-score debuffs" : "Erleide 50.000 Keine-Punkte-Debuffs", totalNoScore, 50000);
            addAchievementView(container, isEn ? "Bad Luck Legend II ❌" : "Pech-Legende II ❌", isEn ? "Suffer 100,000 no-score debuffs" : "Erleide 100.000 Keine-Punkte-Debuffs", totalNoScore, 100000);

            // Licht-Aus-Debuff-Erfolge
            addAchievementView(container, isEn ? "In the Dark I 🌑" : "Im Dunkeln I 🌑", isEn ? "Suffer 1 lights-out debuff" : "Erleide ein Licht-Aus-Debuff", totalDarkness, 1);
            addAchievementView(container, isEn ? "In the Dark II 🌑" : "Im Dunkeln II 🌑", isEn ? "Suffer 5 lights-out debuffs" : "Erleide 5 Licht-Aus-Debuffs", totalDarkness, 5);
            addAchievementView(container, isEn ? "In the Dark III 🌑" : "Im Dunkeln III 🌑", isEn ? "Suffer 10 lights-out debuffs" : "Erleide 10 Licht-Aus-Debuffs", totalDarkness, 10);
            addAchievementView(container, isEn ? "Night Watchman I 🌑" : "Nachtwächter I 🌑", isEn ? "Suffer 50 lights-out debuffs" : "Erleide 50 Licht-Aus-Debuffs", totalDarkness, 50);
            addAchievementView(container, isEn ? "Night Watchman II 🌑" : "Nachtwächter II 🌑", isEn ? "Suffer 100 lights-out debuffs" : "Erleide 100 Licht-Aus-Debuffs", totalDarkness, 100);
            addAchievementView(container, isEn ? "Shadow Runner I 🌑" : "Schattenläufer I 🌑", isEn ? "Suffer 500 lights-out debuffs" : "Erleide 500 Licht-Aus-Debuffs", totalDarkness, 500);
            addAchievementView(container, isEn ? "Shadow Runner II 🌑" : "Schattenläufer II 🌑", isEn ? "Suffer 1,000 lights-out debuffs" : "Erleide 1.000 Licht-Aus-Debuffs", totalDarkness, 1000);
            addAchievementView(container, isEn ? "Darkness Master 🌑" : "Finsternis-Meister 🌑", isEn ? "Suffer 5,000 lights-out debuffs" : "Erleide 5.000 Licht-Aus-Debuffs", totalDarkness, 5000);
            addAchievementView(container, isEn ? "Night King 🌑" : "Nacht-König 🌑", isEn ? "Suffer 10,000 lights-out debuffs" : "Erleide 10.000 Licht-Aus-Debuffs", totalDarkness, 10000);
            addAchievementView(container, isEn ? "Darkness God I 🌑" : "Finsternis-Gott I 🌑", isEn ? "Suffer 50,000 lights-out debuffs" : "Erleide 50.000 Licht-Aus-Debuffs", totalDarkness, 50000);
            addAchievementView(container, isEn ? "Darkness God II 🌑" : "Finsternis-Gott II 🌑", isEn ? "Suffer 100,000 lights-out debuffs" : "Erleide 100.000 Licht-Aus-Debuffs", totalDarkness, 100000);

            // Mystery-Power-Up-Erfolge
            addAchievementView(container, isEn ? "Mystery Bag I ❓" : "Wundertüte I ❓", isEn ? "Collect 1 mystery power-up" : "Sammle ein Mystery-Power-Up", totalMystery, 1);
            addAchievementView(container, isEn ? "Mystery Bag II ❓" : "Wundertüte II ❓", isEn ? "Collect 5 mystery power-ups" : "Sammle 5 Mystery-Power-Ups", totalMystery, 5);
            addAchievementView(container, isEn ? "Mystery Bag III ❓" : "Wundertüte III ❓", isEn ? "Collect 10 mystery power-ups" : "Sammle 10 Mystery-Power-Ups", totalMystery, 10);
            addAchievementView(container, isEn ? "Wonder Finder I ❓" : "Wunder-Finder I ❓", isEn ? "Collect 50 mystery power-ups" : "Sammle 50 Mystery-Power-Ups", totalMystery, 50);
            addAchievementView(container, isEn ? "Wonder Finder II ❓" : "Wunder-Finder II ❓", isEn ? "Collect 100 mystery power-ups" : "Sammle 100 Mystery-Power-Ups", totalMystery, 100);
            addAchievementView(container, isEn ? "Mystery Master I ❓" : "Mystery-Meister I ❓", isEn ? "Collect 500 mystery power-ups" : "Sammle 500 Mystery-Power-Ups", totalMystery, 500);
            addAchievementView(container, isEn ? "Mystery Master II ❓" : "Mystery-Meister II ❓", isEn ? "Collect 1,000 mystery power-ups" : "Sammle 1.000 Mystery-Power-Ups", totalMystery, 1000);
            addAchievementView(container, isEn ? "Wonder Conqueror ❓" : "Wunder-Bezwinger ❓", isEn ? "Collect 5,000 mystery power-ups" : "Sammle 5.000 Mystery-Power-Ups", totalMystery, 5000);
            addAchievementView(container, isEn ? "Mystery Titan ❓" : "Mystery-Titan ❓", isEn ? "Collect 10,000 mystery power-ups" : "Sammle 10.000 Mystery-Power-Ups", totalMystery, 10000);
            addAchievementView(container, isEn ? "Mystery God ❓" : "Mystery-Gott ❓", isEn ? "Collect 50,000 mystery power-ups" : "Sammle 50.000 Mystery-Power-Ups", totalMystery, 50000);
            addAchievementView(container, isEn ? "Mystery Legend ❓" : "Mystery-Legende ❓", isEn ? "Collect 100,000 mystery power-ups" : "Sammle 100.000 Mystery-Power-Ups", totalMystery, 100000);

            // Schwarzes-Loch-Erfolge
            addAchievementView(container, isEn ? "Event Horizon 🌌" : "Ereignishorizont 🌌", isEn ? "Collect 1 black hole" : "Sammele 1 Schwarzes Loch", totalBlackHoles, 1);
            addAchievementView(container, isEn ? "Gravity Wave 🌌" : "Gravitationswelle 🌌", isEn ? "Collect 5 black holes" : "Sammele 5 Schwarze Löcher", totalBlackHoles, 5);
            addAchievementView(container, isEn ? "Spacetime Curvature 🌌" : "Raumzeit-Krümmung 🌌", isEn ? "Collect 10 black holes" : "Sammele 10 Schwarze Löcher", totalBlackHoles, 10);
            addAchievementView(container, isEn ? "Wormhole 🌌" : "Wurmloch 🌌", isEn ? "Collect 50 black holes" : "Sammele 50 Schwarze Löcher", totalBlackHoles, 50);
            addAchievementView(container, isEn ? "Singularity 🌌" : "Singularität 🌌", isEn ? "Collect 100 black holes" : "Sammele 100 Schwarze Löcher", totalBlackHoles, 100);
            addAchievementView(container, isEn ? "Cosmic Vortex 🌌" : "Kosmischer Wirbel 🌌", isEn ? "Collect 500 black holes" : "Sammele 500 Schwarze Löcher", totalBlackHoles, 500);
            addAchievementView(container, isEn ? "Supermassive 🌌" : "Supermassereich 🌌", isEn ? "Collect 1,000 black holes" : "Sammele 1.000 Schwarze Löcher", totalBlackHoles, 1000);
            addAchievementView(container, isEn ? "Cosmic Maw 🌌" : "Kosmischer Schlund 🌌", isEn ? "Collect 5,000 black holes" : "Sammele 5.000 Schwarze Löcher", totalBlackHoles, 5000);
            addAchievementView(container, isEn ? "Galaxy Devourer 🌌" : "Galaxien-Verschlinger 🌌", isEn ? "Collect 10,000 black holes" : "Sammele 10.000 Schwarze Löcher", totalBlackHoles, 10000);
            addAchievementView(container, isEn ? "Big Bang Pull 🌌" : "Urknall-Sog 🌌", isEn ? "Collect 50,000 black holes" : "Sammele 50.000 Schwarze Löcher", totalBlackHoles, 50000);
            addAchievementView(container, isEn ? "Master of Dark Matter 🌌" : "Herr der Dunklen Materie 🌌", isEn ? "Collect 100,000 black holes" : "Sammele 100.000 Schwarze Löcher", totalBlackHoles, 100000);

            // Mückeneinfrierer-Erfolge
            addAchievementView(container, isEn ? "Frost Touch ❄️" : "Frosthauch ❄️", isEn ? "Collect 1 freeze" : "Sammele 1 Mückeneinfrierer", totalFreeze, 1);
            addAchievementView(container, isEn ? "Ice Crystal ❄️" : "Eiskristall ❄️", isEn ? "Collect 5 freezes" : "Sammele 5 Mückeneinfrierer", totalFreeze, 5);
            addAchievementView(container, isEn ? "Cold Wave ❄️" : "Kältewelle ❄️", isEn ? "Collect 10 freezes" : "Sammele 10 Mückeneinfrierer", totalFreeze, 10);
            addAchievementView(container, isEn ? "Ice Age ❄️" : "Eiszeit ❄️", isEn ? "Collect 50 freezes" : "Sammele 50 Mückeneinfrierer", totalFreeze, 50);
            addAchievementView(container, isEn ? "Frost Master ❄️" : "Frost-Meister ❄️", isEn ? "Collect 100 freezes" : "Sammele 100 Mückeneinfrierer", totalFreeze, 100);
            addAchievementView(container, isEn ? "Glacier Storm ❄️" : "Gletschersturm ❄️", isEn ? "Collect 500 freezes" : "Sammele 500 Mückeneinfrierer", totalFreeze, 500);
            addAchievementView(container, isEn ? "Permafrost King ❄️" : "Permafrost-König ❄️", isEn ? "Collect 1,000 freezes" : "Sammele 1.000 Mückeneinfrierer", totalFreeze, 1000);
            addAchievementView(container, isEn ? "Arctic Maw ❄️" : "Arktischer Schlund ❄️", isEn ? "Collect 5,000 freezes" : "Sammele 5.000 Mückeneinfrierer", totalFreeze, 5000);
            addAchievementView(container, isEn ? "Frost Titan ❄️" : "Frost-Titan ❄️", isEn ? "Collect 10,000 freezes" : "Sammele 10.000 Mückeneinfrierer", totalFreeze, 10000);
            addAchievementView(container, isEn ? "Ice God ❄️" : "Eis-Gott ❄️", isEn ? "Collect 50,000 freezes" : "Sammele 50.000 Mückeneinfrierer", totalFreeze, 50000);
            addAchievementView(container, isEn ? "Master of Absolute Zero ❄️" : "Herr des Absoluten Nullpunkts ❄️", isEn ? "Collect 100,000 freezes" : "Sammele 100.000 Mückeneinfrierer", totalFreeze, 100000);

            // Bomben-Erfolge
            addAchievementView(container, isEn ? "First Bang 💣" : "Erster Knall 💣", isEn ? "Collect 1 bomb" : "Sammele 1 Bombe", totalBombs, 1);
            addAchievementView(container, isEn ? "Small Blast 💣" : "Kleinsprengung 💣", isEn ? "Collect 5 bombs" : "Sammele 5 Bomben", totalBombs, 5);
            addAchievementView(container, isEn ? "Shockwave 💣" : "Druckwelle 💣", isEn ? "Collect 10 bombs" : "Sammele 10 Bomben", totalBombs, 10);
            addAchievementView(container, isEn ? "Detonation 💣" : "Detonation 💣", isEn ? "Collect 50 bombs" : "Sammele 50 Bomben", totalBombs, 50);
            addAchievementView(container, isEn ? "Blast Master 💣" : "Sprengmeister 💣", isEn ? "Collect 100 bombs" : "Sammele 100 Bomben", totalBombs, 100);
            addAchievementView(container, isEn ? "Explosive Force 💣" : "Sprengkraft 💣", isEn ? "Collect 500 bombs" : "Sammele 500 Bomben", totalBombs, 500);
            addAchievementView(container, isEn ? "Chain Reaction 💣" : "Kettenreaktion 💣", isEn ? "Collect 1,000 bombs" : "Sammele 1.000 Bomben", totalBombs, 1000);
            addAchievementView(container, isEn ? "Megaton 💣" : "Megatanne 💣", isEn ? "Collect 5,000 bombs" : "Sammele 5.000 Bomben", totalBombs, 5000);
            addAchievementView(container, isEn ? "Nuclear Strike 💣" : "Nuklear-Schlag 💣", isEn ? "Collect 10,000 bombs" : "Sammele 10.000 Bomben", totalBombs, 10000);
            addAchievementView(container, isEn ? "Supernova 💣" : "Supernova 💣", isEn ? "Collect 50,000 bombs" : "Sammele 50.000 Bomben", totalBombs, 50000);
            addAchievementView(container, isEn ? "Exterminator Apocalypse 💣" : "Kammerjäger-Apokalypse 💣", isEn ? "Collect 100,000 bombs" : "Sammele 100.000 Bomben", totalBombs, 100000);

            // Magnet-Erfolge
            addAchievementView(container, isEn ? "Attraction 🧲" : "Anziehungskraft 🧲", isEn ? "Collect 1 magnet" : "Sammele 1 Magnet", totalMagnets, 1);
            addAchievementView(container, isEn ? "Magnetic Field 🧲" : "Magnetfeld 🧲", isEn ? "Collect 5 magnets" : "Sammele 5 Magnete", totalMagnets, 5);
            addAchievementView(container, isEn ? "North Pole 🧲" : "Nordpol 🧲", isEn ? "Collect 10 magnets" : "Sammele 10 Magnete", totalMagnets, 10);
            addAchievementView(container, isEn ? "Magnetic Pull 🧲" : "Magnetischer Sog 🧲", isEn ? "Collect 50 magnets" : "Sammele 50 Magnete", totalMagnets, 50);
            addAchievementView(container, isEn ? "Electromagnet 🧲" : "Elektromagnet 🧲", isEn ? "Collect 100 magnets" : "Sammele 100 Magnete", totalMagnets, 100);
            addAchievementView(container, isEn ? "Neodymium Pull 🧲" : "Neodym-Sog 🧲", isEn ? "Collect 500 magnets" : "Sammele 500 Magnete", totalMagnets, 500);
            addAchievementView(container, isEn ? "Magnet Tycoon 🧲" : "Magnet-Tycoon 🧲", isEn ? "Collect 1,000 magnets" : "Sammele 1.000 Magnete", totalMagnets, 1000);
            addAchievementView(container, isEn ? "Gravity Magnet 🧲" : "Gravitations-Magnet 🧲", isEn ? "Collect 5,000 magnets" : "Sammele 5.000 Magnete", totalMagnets, 5000);
            addAchievementView(container, isEn ? "Magnet Titan 🧲" : "Magnet-Titan 🧲", isEn ? "Collect 10,000 magnets" : "Sammele 10.000 Magnete", totalMagnets, 10000);
            addAchievementView(container, isEn ? "Magnet God 🧲" : "Magnet-Gott 🧲", isEn ? "Collect 50,000 magnets" : "Sammele 50.000 Magnete", totalMagnets, 50000);
            addAchievementView(container, isEn ? "Master of Magnetism 🧲" : "Herr des Magnetismus 🧲", isEn ? "Collect 100,000 magnets" : "Sammele 100.000 Magnete", totalMagnets, 100000);

            // Kettenblitz-Erfolge
            addAchievementView(container, isEn ? "Spark ⚡" : "Funke ⚡", isEn ? "Collect 1 chain lightning" : "Sammele 1 Kettenblitz", totalChainLightning, 1);
            addAchievementView(container, isEn ? "Plasma Flash ⚡" : "Plasmablitz ⚡", isEn ? "Collect 5 chain lightnings" : "Sammele 5 Kettenblitze", totalChainLightning, 5);
            addAchievementView(container, isEn ? "High Voltage ⚡" : "Hochspannung ⚡", isEn ? "Collect 10 chain lightnings" : "Sammele 10 Kettenblitze", totalChainLightning, 10);
            addAchievementView(container, isEn ? "Thunderstorm ⚡" : "Gewittersturm ⚡", isEn ? "Collect 50 chain lightnings" : "Sammele 50 Kettenblitze", totalChainLightning, 50);
            addAchievementView(container, isEn ? "Chain Reaction ⚡" : "Kettenreaktion ⚡", isEn ? "Collect 100 chain lightnings" : "Sammele 100 Kettenblitze", totalChainLightning, 100);
            addAchievementView(container, isEn ? "Lightning Storm ⚡" : "Blitzgewitter ⚡", isEn ? "Collect 500 chain lightnings" : "Sammele 500 Kettenblitze", totalChainLightning, 500);
            addAchievementView(container, isEn ? "Plasma Tycoon ⚡" : "Plasmablitz-Tycoon ⚡", isEn ? "Collect 1,000 chain lightnings" : "Sammele 1.000 Kettenblitze", totalChainLightning, 1000);
            addAchievementView(container, isEn ? "Mega Chain Lightning ⚡" : "Mega-Kettenblitz ⚡", isEn ? "Collect 5,000 chain lightnings" : "Sammele 5.000 Kettenblitze", totalChainLightning, 5000);
            addAchievementView(container, isEn ? "Lightning Titan ⚡" : "Blitz-Titan ⚡", isEn ? "Collect 10,000 chain lightnings" : "Sammele 10.000 Kettenblitze", totalChainLightning, 10000);
            addAchievementView(container, isEn ? "Lightning God ⚡" : "Blitz-Gott ⚡", isEn ? "Collect 50,000 chain lightnings" : "Sammele 50.000 Kettenblitze", totalChainLightning, 50000);
            addAchievementView(container, isEn ? "Master of Electricity ⚡" : "Meister der Elektrizität ⚡", isEn ? "Collect 100,000 chain lightnings" : "Sammele 100.000 Kettenblitze", totalChainLightning, 100000);

            // Normal-Modus-Punkte-Erfolge
            addAchievementView(container, isEn ? "Normal Pioneer I 🏆" : "Normal-Pionier I 🏆", isEn ? "Reach 1 point in Normal Mode" : "Erreiche einen Punkt im Normal-Modus", normalHighscore, 1);
            addAchievementView(container, isEn ? "Normal Pioneer II 🏆" : "Normal-Pionier II 🏆", isEn ? "Reach 5 points in Normal Mode" : "Erreiche 5 Punkte im Normal-Modus", normalHighscore, 5);
            addAchievementView(container, isEn ? "Normal Pioneer III 🏆" : "Normal-Pionier III 🏆", isEn ? "Reach 10 points in Normal Mode" : "Erreiche 10 Punkte im Normal-Modus", normalHighscore, 10);
            addAchievementView(container, isEn ? "Normal Hunter I 🏆" : "Normal-Jäger I 🏆", isEn ? "Reach 50 points in Normal Mode" : "Erreiche 50 Punkte im Normal-Modus", normalHighscore, 50);
            addAchievementView(container, isEn ? "Normal Hunter II 🏆" : "Normal-Jäger II 🏆", isEn ? "Reach 100 points in Normal Mode" : "Erreiche 100 Punkte im Normal-Modus", normalHighscore,100);
            addAchievementView(container, isEn ? "Normal Master 🏆" : "Normal-Meister 🏆", isEn ? "Reach 500 points in Normal Mode" : "Erreiche 500 Punkte im Normal-Modus", normalHighscore, 500);
            addAchievementView(container, isEn ? "Normal Legend 🏆" : "Normal-Legende 🏆", isEn ? "Reach 1,000 points in Normal Mode" : "Erreiche 1.000 Punkte im Normal-Modus", normalHighscore, 1000);

            // Blitz-Modus-Punkte-Erfolge
            addAchievementView(container, isEn ? "Blitz Starter I ⚡" : "Blitz-Starter I ⚡", isEn ? "Reach 1 point in Blitz Mode" : "Erreiche einen Punkt im Blitz-Modus", blitzHighscore,1);
            addAchievementView(container, isEn ? "Blitz Starter II ⚡" : "Blitz-Starter II ⚡", isEn ? "Reach 5 points in Blitz Mode" : "Erreiche 5 Punkte im Blitz-Modus", blitzHighscore, 5);
            addAchievementView(container, isEn ? "Blitz Starter III ⚡" : "Blitz-Starter III ⚡", isEn ? "Reach 10 points in Blitz Mode" : "Erreiche 10 Punkte im Blitz-Modus", blitzHighscore, 10);
            addAchievementView(container, isEn ? "Blitz Racer I ⚡" : "Blitz-Racer I ⚡", isEn ? "Reach 50 points in Blitz Mode" : "Erreiche 50 Punkte im Blitz-Modus", blitzHighscore, 50);
            addAchievementView(container, isEn ? "Blitz Racer II ⚡" : "Blitz-Racer II ⚡", isEn ? "Reach 100 points in Blitz Mode" : "Erreiche 100 Punkte im Blitz-Modus", blitzHighscore, 100);
            addAchievementView(container, isEn ? "Blitz Master 🏆" : "Blitz-Meister 🏆", isEn ? "Reach 500 points in Blitz Mode" : "Erreiche 500 Punkte im Blitz-Modus", blitzHighscore, 500);
            addAchievementView(container, isEn ? "Blitz Legend 🏆" : "Blitz-Legende 🏆", isEn ? "Reach 1,000 points in Blitz Mode" : "Erreiche 1.000 Punkte im Blitz-Modus", blitzHighscore, 1000);

            // Normal-Modus-Gesamtpunkte-Erfolge
            addAchievementView(container, isEn ? "Normal Points I 🏆" : "Normal-Punkte I 🏆", isEn ? "Collect 1 point in total in Normal Mode" : "Sammle insgesamt einen Punkt im Normal-Modus", totalNormalPoints, 1);
            addAchievementView(container, isEn ? "Normal Points II 🏆" : "Normal-Punkte II 🏆", isEn ? "Collect 5 points in total in Normal Mode" : "Sammle insgesamt 5 Punkte im Normal-Modus", totalNormalPoints, 5);
            addAchievementView(container, isEn ? "Normal Points III 🏆" : "Normal-Punkte III 🏆", isEn ? "Collect 10 points in total in Normal Mode" : "Sammle insgesamt 10 Punkte im Normal-Modus", totalNormalPoints, 10);
            addAchievementView(container, isEn ? "Normal Points IV 🏆" : "Normal-Punkte IV 🏆", isEn ? "Collect 50 points in total in Normal Mode" : "Sammle insgesamt 50 Punkte im Normal-Modus", totalNormalPoints, 50);
            addAchievementView(container, isEn ? "Normal Collector I 🏆" : "Normal-Sammler I 🏆", isEn ? "Collect 100 points in total in Normal Mode" : "Sammle insgesamt 100 Punkte im Normal-Modus", totalNormalPoints, 100);
            addAchievementView(container, isEn ? "Normal Collector II 🏆" : "Normal-Sammler II 🏆", isEn ? "Collect 500 points in total in Normal Mode" : "Sammle insgesamt 500 Punkte im Normal-Modus", totalNormalPoints, 500);
            addAchievementView(container, isEn ? "Normal Treasurer I 🏆" : "Normal-Schatzmeister I 🏆", isEn ? "Collect 1,000 points in total in Normal Mode" : "Sammle insgesamt 1.000 Punkte im Normal-Modus", totalNormalPoints, 1000);
            addAchievementView(container, isEn ? "Normal Treasurer II 🏆" : "Normal-Schatzmeister II 🏆", isEn ? "Collect 5,000 points in total in Normal Mode" : "Sammle insgesamt 5.000 Punkte im Normal-Modus", totalNormalPoints, 5000);
            addAchievementView(container, isEn ? "Normal Mogul I 🏆" : "Normal-Mogul I 🏆", isEn ? "Collect 10,000 points in total in Normal Mode" : "Sammle insgesamt 10.000 Punkte im Normal-Modus", totalNormalPoints, 10000);
            addAchievementView(container, isEn ? "Normal Mogul II 🏆" : "Normal-Mogul II 🏆", isEn ? "Collect 50,000 points in total in Normal Mode" : "Sammle insgesamt 50.000 Punkte im Normal-Modus", totalNormalPoints, 50000);
            addAchievementView(container, isEn ? "Normal Legend 🏆" : "Normal-Legende 🏆", isEn ? "Collect 100,000 points in total in Normal Mode" : "Sammle insgesamt 100.000 Punkte im Normal-Modus", totalNormalPoints, 100000);

            // Endlos-Modus-Gesamtpunkte-Erfolge
            addAchievementView(container, isEn ? "Endless Points I 🏰" : "Endlos-Punkte I 🏰", isEn ? "Collect 1 point in total in Endless Mode" : "Sammle insgesamt einen Punkt im Endlos-Modus", totalEndlessPoints, 1);
            addAchievementView(container, isEn ? "Endless Points II 🏰" : "Endlos-Punkte II 🏰", isEn ? "Collect 5 points in total in Endless Mode" : "Sammle insgesamt 5 Punkte im Endlos-Modus", totalEndlessPoints, 5);
            addAchievementView(container, isEn ? "Endless Points III 🏰" : "Endlos-Punkte III 🏰", isEn ? "Collect 10 points in total in Endless Mode" : "Sammle insgesamt 10 Punkte im Endlos-Modus", totalEndlessPoints, 10);
            addAchievementView(container, isEn ? "Endless Points IV 🏰" : "Endlos-Punkte IV 🏰", isEn ? "Collect 50 points in total in Endless Mode" : "Sammle insgesamt 50 Punkte im Endlos-Modus", totalEndlessPoints, 50);
            addAchievementView(container, isEn ? "Endless Collector I 🏰" : "Endlos-Sammler I 🏰", isEn ? "Collect 100 points in total in Endless Mode" : "Sammle insgesamt 100 Punkte im Endlos-Modus", totalEndlessPoints, 100);
            addAchievementView(container, isEn ? "Endless Collector II 🏰" : "Endlos-Sammler II 🏰", isEn ? "Collect 500 points in total in Endless Mode" : "Sammle insgesamt 500 Punkte im Endlos-Modus", totalEndlessPoints, 500);
            addAchievementView(container, isEn ? "Endless Treasurer I 🏰" : "Endlos-Schatzmeister I 🏰", isEn ? "Collect 1,000 points in total in Endless Mode" : "Sammle insgesamt 1.000 Punkte im Endlos-Modus", totalEndlessPoints, 1000);
            addAchievementView(container, isEn ? "Endless Treasurer II 🏰" : "Endlos-Schatzmeister II 🏰", isEn ? "Collect 5,000 points in total in Endless Mode" : "Sammle insgesamt 5.000 Punkte im Endlos-Modus", totalEndlessPoints, 5000);
            addAchievementView(container, isEn ? "Endless Mogul I 🏰" : "Endlos-Mogul I 🏰", isEn ? "Collect 10,000 points in total in Endless Mode" : "Sammle insgesamt 10.000 Punkte im Endlos-Modus", totalEndlessPoints, 10000);
            addAchievementView(container, isEn ? "Endless Mogul II 🏰" : "Endlos-Mogul II 🏰", isEn ? "Collect 50,000 points in total in Endless Mode" : "Sammle insgesamt 50.000 Punkte im Endlos-Modus", totalEndlessPoints, 50000);
            addAchievementView(container, isEn ? "Endless Legend 🏰" : "Endlos-Legende 🏰", isEn ? "Collect 100,000 points in total in Endless Mode" : "Sammle insgesamt 100.000 Punkte im Endlos-Modus", totalEndlessPoints, 100000);
            addAchievementView(container, isEn ? "Endless Millionaire 🌌" : "Endlos-Millionär 🌌", isEn ? "Collect 1,000,000 total points in Endless Mode" : "Sammle insgesamt 1.000.000 Endlos-Gesamtpunkte", totalEndlessPoints, 1000000);
            addAchievementView(container, isEn ? "Endless Multi-Millionaire 🌌" : "Endlos-Multi-Millionär 🌌", isEn ? "Reach 5,000,000 total points in Endless Mode" : "Sammle insgesamt 5.000.000 Endlos-Gesamtpunkte", totalEndlessPoints, 5000000);
            addAchievementView(container, isEn ? "Endless Overlord 🌌" : "Endlos-Titan 🌌", isEn ? "Collect 10,000,000 total points in Endless Mode" : "Sammle insgesamt 10.000.000 Endlos-Gesamtpunkte", totalEndlessPoints, 10000000);
            addAchievementView(container, isEn ? "Endless Supreme 🌌" : "Endlos-König 🌌", isEn ? "Collect 50,000,000 total points in Endless Mode" : "Sammle insgesamt 50.000.000 Endlos-Gesamtpunkte", totalEndlessPoints, 50000000);
            addAchievementView(container, isEn ? "Endless Transcendent 🌌" : "Endlos-Gott 🌌", isEn ? "Collect 100,000,000 total points in Endless Mode" : "Sammle insgesamt 100.000.000 Endlos-Gesamtpunkte", totalEndlessPoints, 100000000);

            // Endlos-Modus-Level-Erfolge
            addAchievementView(container, isEn ? "Endless Pioneer I ♾️" : "Endlos-Pionier I ♾️", isEn ? "Reach level 1 in Endless Mode" : "Erreiche Level 1 im Endlos-Modus", endlessMaxLevel, 1);
            addAchievementView(container, isEn ? "Endless Pioneer II ♾️" : "Endlos-Pionier II ♾️", isEn ? "Reach level 5 in Endless Mode" : "Erreiche Level 5 im Endlos-Modus", endlessMaxLevel, 5);
            addAchievementView(container, isEn ? "Endless Explorer I ♾️" : "Endlos-Entdecker I ♾️", isEn ? "Reach level 10 in Endless Mode" : "Erreiche Level 10 im Endlos-Modus", endlessMaxLevel, 10);
            addAchievementView(container, isEn ? "Endless Explorer II ♾️" : "Endlos-Entdecker II ♾️", isEn ? "Reach level 25 in Endless Mode" : "Erreiche Level 25 im Endlos-Modus", endlessMaxLevel, 25);
            addAchievementView(container, isEn ? "Endless Challenger I ♾️" : "Endlos-Herausforderer I ♾️", isEn ? "Reach level 50 in Endless Mode" : "Erreiche Level 50 im Endlos-Modus", endlessMaxLevel, 50);
            addAchievementView(container, isEn ? "Endless Challenger II ♾️" : "Endlos-Herausforderer II ♾️", isEn ? "Reach level 75 in Endless Mode" : "Erreiche Level 75 im Endlos-Modus", endlessMaxLevel, 75);
            addAchievementView(container, isEn ? "Endless Master I ♾️" : "Endlos-Meister I ♾️", isEn ? "Reach level 100 in Endless Mode" : "Erreiche Level 100 im Endlos-Modus", endlessMaxLevel, 100);
            addAchievementView(container, isEn ? "Endless Master II ♾️" : "Endlos-Meister II ♾️", isEn ? "Reach level 250 in Endless Mode" : "Erreiche Level 250 im Endlos-Modus", endlessMaxLevel, 250);
            addAchievementView(container, isEn ? "Endless Legend ♾️" : "Endlos-Legende ♾️", isEn ? "Reach level 500 in Endless Mode" : "Erreiche Level 500 im Endlos-Modus", endlessMaxLevel, 500);
            addAchievementView(container, isEn ? "Endless Titan ♾️" : "Endlos-Titan ♾️", isEn ? "Reach level 750 in Endless Mode" : "Erreiche Level 750 im Endlos-Modus", endlessMaxLevel, 750);
            addAchievementView(container, isEn ? "Endless God ♾️" : "Endlos-Gott ♾️", isEn ? "Reach level 1,000 in Endless Mode" : "Erreiche Level 1.000 im Endlos-Modus", endlessMaxLevel, 1000);

            // Endlos – Swipe-Modus Level-Erfolge
            addAchievementView(container, isEn ? "Swipe Endless Pioneer I 🌀" : "Endlos-Swipe-Pionier I 🌀", isEn ? "Reach level 1 in Endless Swipe Mode" : "Erreiche Level 1 im Endlos-Swipe-Modus", endlessSwipeMaxLevel, 1);
            addAchievementView(container, isEn ? "Swipe Endless Pioneer II 🌀" : "Endlos-Swipe-Pionier II 🌀", isEn ? "Reach level 5 in Endless Swipe Mode" : "Erreiche Level 5 im Endlos-Swipe-Modus", endlessSwipeMaxLevel, 5);
            addAchievementView(container, isEn ? "Swipe Endless Explorer I 🌀" : "Endlos-Swipe-Entdecker I 🌀", isEn ? "Reach level 10 in Endless Swipe Mode" : "Erreiche Level 10 im Endlos-Swipe-Modus", endlessSwipeMaxLevel, 10);
            addAchievementView(container, isEn ? "Swipe Endless Explorer II 🌀" : "Endlos-Swipe-Entdecker II 🌀", isEn ? "Reach level 25 in Endless Swipe Mode" : "Erreiche Level 25 im Endlos-Swipe-Modus", endlessSwipeMaxLevel, 25);
            addAchievementView(container, isEn ? "Swipe Endless Challenger I 🌀" : "Endlos-Swipe-Herausforderer I 🌀", isEn ? "Reach level 50 in Endless Swipe Mode" : "Erreiche Level 50 im Endlos-Swipe-Modus", endlessSwipeMaxLevel, 50);
            addAchievementView(container, isEn ? "Swipe Endless Challenger II 🌀" : "Endlos-Swipe-Herausforderer II 🌀", isEn ? "Reach level 75 in Endless Swipe Mode" : "Erreiche Level 75 im Endlos-Swipe-Modus", endlessSwipeMaxLevel, 75);
            addAchievementView(container, isEn ? "Swipe Endless Master I 🌀" : "Endlos-Swipe-Meister I 🌀", isEn ? "Reach level 100 in Endless Swipe Mode" : "Erreiche Level 100 im Endlos-Swipe-Modus", endlessSwipeMaxLevel, 100);
            addAchievementView(container, isEn ? "Swipe Endless Master II 🌀" : "Endlos-Swipe-Meister II 🌀", isEn ? "Reach level 250 in Endless Swipe Mode" : "Erreiche Level 250 im Endlos-Swipe-Modus", endlessSwipeMaxLevel, 250);
            addAchievementView(container, isEn ? "Swipe Endless Legend 🌀" : "Endlos-Swipe-Legende 🌀", isEn ? "Reach level 500 in Endless Swipe Mode" : "Erreiche Level 500 im Endlos-Swipe-Modus", endlessSwipeMaxLevel, 500);
            addAchievementView(container, isEn ? "Swipe Endless Titan 🌀" : "Endlos-Swipe-Titan 🌀", isEn ? "Reach level 750 in Endless Swipe Mode" : "Erreiche Level 750 im Endlos-Swipe-Modus", endlessSwipeMaxLevel, 750);
            addAchievementView(container, isEn ? "Swipe Endless God 🌀" : "Endlos-Swipe-Gott 🌀", isEn ? "Reach level 1,000 in Endless Swipe Mode" : "Erreiche Level 1.000 im Endlos-Swipe-Modus", endlessSwipeMaxLevel, 1000);

            // Blitz-Modus-Gesamtpunkte-Erfolge
            addAchievementView(container, isEn ? "Blitz Points I ⚡" : "Blitz-Punkte I ⚡", isEn ? "Collect 1 point in total in Blitz Mode" : "Sammle insgesamt einen Punkt im Blitz-Modus", totalBlitzPoints, 1);
            addAchievementView(container, isEn ? "Blitz Points II ⚡" : "Blitz-Punkte II ⚡", isEn ? "Collect 5 points in total in Blitz Mode" : "Sammle insgesamt 5 Punkte im Blitz-Modus", totalBlitzPoints, 5);
            addAchievementView(container, isEn ? "Blitz Points III ⚡" : "Blitz-Punkte III ⚡", isEn ? "Collect 10 points in total in Blitz Mode" : "Sammle insgesamt 10 Punkte im Blitz-Modus", totalBlitzPoints, 10);
            addAchievementView(container, isEn ? "Blitz Points IV ⚡" : "Blitz-Punkte IV ⚡", isEn ? "Collect 50 points in total in Blitz Mode" : "Sammle insgesamt 50 Punkte im Blitz-Modus", totalBlitzPoints, 50);
            addAchievementView(container, isEn ? "Blitz Collector I ⚡" : "Blitz-Sammler I ⚡", isEn ? "Collect 100 points in total in Blitz Mode" : "Sammle insgesamt 100 Punkte im Blitz-Modus", totalBlitzPoints, 100);
            addAchievementView(container, isEn ? "Blitz Collector II ⚡" : "Blitz-Sammler II ⚡", isEn ? "Collect 500 points in total in Blitz Mode" : "Sammle insgesamt 500 Punkte im Blitz-Modus", totalBlitzPoints, 500);
            addAchievementView(container, isEn ? "Blitz Treasurer I ⚡" : "Blitz-Schatzmeister I ⚡", isEn ? "Collect 1,000 points in total in Blitz Mode" : "Sammle insgesamt 1.000 Punkte im Blitz-Modus", totalBlitzPoints, 1000);
            addAchievementView(container, isEn ? "Blitz Treasurer II ⚡" : "Blitz-Schatzmeister II ⚡", isEn ? "Collect 5,000 points in total in Blitz Mode" : "Sammle insgesamt 5.000 Punkte im Blitz-Modus", totalBlitzPoints, 5000);
            addAchievementView(container, isEn ? "Blitz Mogul I ⚡" : "Blitz-Mogul I ⚡", isEn ? "Collect 10,000 points in total in Blitz Mode" : "Sammle insgesamt 10.000 Punkte im Blitz-Modus", totalBlitzPoints, 10000);
            addAchievementView(container, isEn ? "Blitz Mogul II ⚡" : "Blitz-Mogul II ⚡", isEn ? "Collect 50,000 points in total in Blitz Mode" : "Sammle insgesamt 50.000 Punkte im Blitz-Modus", totalBlitzPoints, 50000);
            addAchievementView(container, isEn ? "Blitz Legend ⚡" : "Blitz-Legende ⚡", isEn ? "Collect 100,000 points in total in Blitz Mode" : "Sammle insgesamt 100.000 Punkte im Blitz-Modus", totalBlitzPoints, 100000);

            // Mutation-Erfolge

            // Mutierte-Königinnen-Erfolge
            addAchievementView(container, isEn ? "Mutant Hunter I 🌟" : "Mutanten-Jäger I 🌟", isEn ? "Defeat 1 mutated queen" : "Besiege eine mutierte Königin", totalMutatedBosses,1);
            addAchievementView(container, isEn ? "Mutant Hunter II 🌟" : "Mutanten-Jäger II 🌟", isEn ? "Defeat 5 mutated queens" : "Besiege 5 mutierte Königinnen", totalMutatedBosses, 5);
            addAchievementView(container, isEn ? "Mutant Hunter III 🌟" : "Mutanten-Jäger III 🌟", isEn ? "Defeat 10 mutated queens" : "Besiege 10 mutierte Königinnen", totalMutatedBosses, 10);
            addAchievementView(container, isEn ? "Genetics Terror I 🌟" : "Genetik-Schreck I 🌟", isEn ? "Defeat 50 mutated queens" : "Besiege 50 mutierte Königinnen", totalMutatedBosses, 50);
            addAchievementView(container, isEn ? "Genetics Terror II 🌟" : "Genetik-Schreck II 🌟", isEn ? "Defeat 100 mutated queens" : "Besiege 100 mutierte Königinnen", totalMutatedBosses, 100);
            addAchievementView(container, isEn ? "Mutation Master I 🌟" : "Mutationen-Meister I 🌟", isEn ? "Defeat 500 mutated queens" : "Besiege 500 mutierte Königinnen", totalMutatedBosses, 500);
            addAchievementView(container, isEn ? "Mutation Master II 🌟" : "Mutationen-Meister II 🌟", isEn ? "Defeat 1.000 mutated queens" : "Besiege 1.000 mutierte Königinnen", totalMutatedBosses,1000);
            addAchievementView(container, isEn ? "Lab Nightmare 🌟" : "Labor-Albtraum 🌟", isEn ? "Defeat 5.000 mutated queens" : "Besiege 5.000 mutierte Königinnen", totalMutatedBosses, 5000);
            addAchievementView(container, isEn ? "Mutant Titan 🌟" : "Mutanten-Titan 🌟", isEn ? "Defeat 10.000 mutated queens" : "Besiege 10.000 mutierte Königinnen", totalMutatedBosses, 10000);
            addAchievementView(container, isEn ? "Mutant God I 🌟" : "Mutanten-Gott I 🌟", isEn ? "Defeat 50.000 mutated queens" : "Besiege 50.000 mutierte Königinnen", totalMutatedBosses, 50000);
            addAchievementView(container, isEn ? "Mutant God II 🌟" : "Mutanten-Gott II 🌟", isEn ? "Defeat 100.000 mutated queens" : "Besiege 100.000 mutierte Königinnen", totalMutatedBosses, 100000);

            totalAchievementsCount = allAchievements.size();
            TextView tvSummary = findViewById(R.id.tv_achievements_summary);

        if (tvSummary != null && totalAchievementsCount > 0) {
            int percentage = (int) ((unlockedAchievementsCount / (float) totalAchievementsCount) * 100);
            tvSummary.setText(getString(R.string.achievements_summary, unlockedAchievementsCount, totalAchievementsCount, percentage));
        }

        updateFilterButtonStyles();
        applyFilterAndRender();
    }

    // Registrierungs-Hilfsmethode für Erfolge
    private void addAchievementView(LinearLayout dummyContainer, String title, String description, int currentVal, int targetVal) {
        AchievementItem item = new AchievementItem(allAchievements.size(), title, description, currentVal, targetVal);
        allAchievements.add(item);
        if (item.isUnlocked) {
            unlockedAchievementsCount++;
        }
    }

    private void addAchievementView(LinearLayout dummyContainer, String title, String description, boolean isUnlocked, int currentVal, int targetVal) {
        addAchievementView(dummyContainer, title, description, currentVal, targetVal);
    }

    // Aktualisiert die Button-Texte (mit Zählern) und Hervorhebung
    private void updateFilterButtonStyles() {
        boolean isEn = "en".equals(getResources().getConfiguration().locale.getLanguage());
        int inProgressCount = totalAchievementsCount - unlockedAchievementsCount;

        if (btnFilterAll != null) {
            btnFilterAll.setText(isEn ? "All (" + totalAchievementsCount + ")" : "Alle (" + totalAchievementsCount + ")");
            setButtonStyle(btnFilterAll, currentFilter == FILTER_ALL);
        }
        if (btnFilterInProgress != null) {
            btnFilterInProgress.setText(isEn ? "In Progress (" + inProgressCount + ")" : "In Arbeit (" + inProgressCount + ")");
            setButtonStyle(btnFilterInProgress, currentFilter == FILTER_IN_PROGRESS);
        }
        if (btnFilterCompleted != null) {
            btnFilterCompleted.setText(isEn ? "Completed (" + unlockedAchievementsCount + ")" : "Erreicht (" + unlockedAchievementsCount + ")");
            setButtonStyle(btnFilterCompleted, currentFilter == FILTER_COMPLETED);
        }
    }

    private void setButtonStyle(Button button, boolean isActive) {
        if (isActive) {
            button.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));
            button.setTextColor(Color.WHITE);
            button.setTypeface(null, Typeface.BOLD);
        } else {
            button.setBackgroundTintList(ColorStateList.valueOf(Color.parseColor("#E0E0E0")));
            button.setTextColor(Color.parseColor("#333333"));
            button.setTypeface(null, Typeface.NORMAL);
        }
    }

    // Filtert und sortiert die Erfolgsliste dynamisch
    private void applyFilterAndRender() {
        LinearLayout container = findViewById(R.id.container_achievements);
        if (container == null) {
            return;
        }
        container.removeAllViews();

        List<AchievementItem> filteredList = new ArrayList<>();

        for (AchievementItem item : allAchievements) {
            if (currentFilter == FILTER_ALL) {
                filteredList.add(item);
            } else if (currentFilter == FILTER_IN_PROGRESS && !item.isUnlocked) {
                filteredList.add(item);
            } else if (currentFilter == FILTER_COMPLETED && item.isUnlocked) {
                filteredList.add(item);
            }
        }

        // Bei "In Arbeit": Absteigend nach Prozent-Fortschritt sortieren (höchste Prozentzahl zuerst)
        if (currentFilter == FILTER_IN_PROGRESS) {
            Collections.sort(filteredList, (a, b) -> {
                int cmp = Float.compare(b.progressPercent, a.progressPercent);
                if (cmp != 0) {
                    return cmp;
                }
                return Integer.compare(a.originalOrder, b.originalOrder);
            });
        }

        // Rendert die ersten 25 Elemente sofort und lädt den Rest flüssig in Chunks nach
        renderBatch(container, filteredList, 0, 25);
    }

    // Hilfsmethode für flüssiges Chunked-Batch-Rendering ohne UI-Blockierung
    private void renderBatch(LinearLayout container, List<AchievementItem> list, int startIndex, int batchSize) {
        if (container == null || list == null) return;
        int endIndex = Math.min(startIndex + batchSize, list.size());
        for (int i = startIndex; i < endIndex; i++) {
            renderAchievementItemView(container, list.get(i));
        }

        if (endIndex < list.size()) {
            container.post(() -> renderBatch(container, list, endIndex, batchSize));
        }
    }

    private void renderAchievementItemView(LinearLayout container, AchievementItem item) {
        // Äußerer Container für das Erfolgelement
        LinearLayout itemLayout = new LinearLayout(this);
        itemLayout.setOrientation(LinearLayout.VERTICAL);
        itemLayout.setPadding(16, 12, 16, 12);

        // CheckBox mit Titel & Beschreibung
        CheckBox checkBox = new CheckBox(this);
        checkBox.setText(item.title + "\n" + item.description);
        checkBox.setChecked(item.isUnlocked);
        checkBox.setEnabled(false);
        checkBox.setTextSize(16f);
        checkBox.setTextColor(Color.BLACK);

        if (item.isUnlocked) {
            checkBox.setButtonTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));
        }

        itemLayout.addView(checkBox);

        // Fortschrittsbalken & Zähler (Nur anzeigen, wenn noch gesperrt und ein Zielwert > 0 existiert)
        if (!item.isUnlocked && item.targetVal > 0) {
            LinearLayout progressLayout = new LinearLayout(this);
            progressLayout.setLayoutParams(new LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.MATCH_PARENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
            ));
            progressLayout.setPadding(48, 6, 16, 4);
            progressLayout.setGravity(Gravity.CENTER_VERTICAL);

            FrameLayout progressFrame = new FrameLayout(this);
            LinearLayout.LayoutParams frameParams = new LinearLayout.LayoutParams(0, (int) (18 * getResources().getDisplayMetrics().density), 1.0f);
            progressFrame.setLayoutParams(frameParams);

            ProgressBar progressBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
            FrameLayout.LayoutParams progressParams = new FrameLayout.LayoutParams(
                    FrameLayout.LayoutParams.MATCH_PARENT,
                    FrameLayout.LayoutParams.MATCH_PARENT
            );
            progressBar.setLayoutParams(progressParams);
            progressBar.setMax(item.targetVal);
            progressBar.setProgress(Math.min(item.currentVal, item.targetVal));
            progressBar.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));

            int percent = (int) item.progressPercent;
            TextView tvPercent = new TextView(this);
            tvPercent.setText(percent + " %");
            tvPercent.setTextSize(11f);
            tvPercent.setTypeface(null, Typeface.BOLD);
            tvPercent.setTextColor(Color.WHITE);
            tvPercent.setShadowLayer(3f, 1f, 1f, Color.BLACK);

            FrameLayout.LayoutParams percentParams = new FrameLayout.LayoutParams(FrameLayout.LayoutParams.WRAP_CONTENT, FrameLayout.LayoutParams.WRAP_CONTENT);
            percentParams.gravity = Gravity.CENTER;
            tvPercent.setLayoutParams(percentParams);

            progressFrame.addView(progressBar);
            progressFrame.addView(tvPercent);

            TextView tvProgress = new TextView(this);
            tvProgress.setText(" (" + item.currentVal + " / " + item.targetVal + ")");
            tvProgress.setTextSize(13f);
            tvProgress.setTextColor(Color.DKGRAY);
            tvProgress.setPadding(12, 0, 0, 0);

            progressLayout.addView(progressFrame);
            progressLayout.addView(tvProgress);
            itemLayout.addView(progressLayout);
        }

        container.addView(itemLayout);
    }

    // Daten-Modell für ein Erfolgselement
    private static class AchievementItem {
        final int originalOrder;
        final String title;
        final String description;
        final boolean isUnlocked;
        final int currentVal;
        final int targetVal;
        final float progressPercent;

        public AchievementItem(int originalOrder, String title, String description, int currentVal, int targetVal) {
            this.originalOrder = originalOrder;
            this.title = title;
            this.description = description;
            this.currentVal = currentVal;
            this.targetVal = targetVal;
            this.isUnlocked = targetVal > 0 ? currentVal >= targetVal : currentVal > 0;
            if (isUnlocked) {
                this.progressPercent = 100f;
            } else if (targetVal > 0) {
                this.progressPercent = Math.min(100f, Math.max(0f, (currentVal * 100f) / (float) targetVal));
            } else {
                this.progressPercent = 0f;
            }
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        MenuMusicManager.startMusic(this);
        Background3DHelper.applyBackgroundEffect(this);
        loadAchievements();
    }

    @Override
    protected void onPause() {
        super.onPause();
        MenuMusicManager.pauseMusic();
    }
}
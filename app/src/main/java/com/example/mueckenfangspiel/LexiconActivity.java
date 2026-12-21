package com.example.mueckenfangspiel;

import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;

import androidx.appcompat.app.AppCompatActivity;

public class LexiconActivity extends AppCompatActivity {

    private static final int FILTER_ALL = 0;
    private static final int FILTER_INSECTS = 1;
    private static final int FILTER_POWERUPS = 2;
    private static final int FILTER_DEBUFFS = 3;
    private static final int FILTER_MECHANICS = 4;

    private int currentFilter = FILTER_ALL;

    private Button btnFilterAll;
    private Button btnFilterInsects;
    private Button btnFilterPowerups;
    private Button btnFilterDebuffs;
    private Button btnFilterMechanics;

    private View containerInsects;
    private View containerPowerups;
    private View containerDebuffs;
    private View containerMechanics;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        UIHelper.enableImmersiveMode(this);
        setContentView(R.layout.activity_lexicon);

        View bgRed = findViewById(R.id.bg_red);
        View bgCyan = findViewById(R.id.bg_cyan);
        SharedPreferences prefs = getSharedPreferences("SettingsPrefs", MODE_PRIVATE);
        if (prefs.getBoolean("background_effect_enabled", true)) {
            Background3DHelper.startPrismChromaticAberration(bgRed, bgCyan);
        } else {
            Background3DHelper.stopSwayAnimation(bgRed);
            Background3DHelper.stopSwayAnimation(bgCyan);
        }

        Button btnBack = findViewById(R.id.btn_back_lexicon);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        containerInsects = findViewById(R.id.container_insects);
        containerPowerups = findViewById(R.id.container_powerups);
        containerDebuffs = findViewById(R.id.container_debuffs);
        containerMechanics = findViewById(R.id.container_mechanics);

        btnFilterAll = findViewById(R.id.btn_filter_all);
        btnFilterInsects = findViewById(R.id.btn_filter_insects);
        btnFilterPowerups = findViewById(R.id.btn_filter_powerups);
        btnFilterDebuffs = findViewById(R.id.btn_filter_debuffs);
        btnFilterMechanics = findViewById(R.id.btn_filter_mechanics);

        if (btnFilterAll != null) {
            btnFilterAll.setOnClickListener(v -> {
                currentFilter = FILTER_ALL;
                updateFilterButtonStyles();
                applyFilter();
            });
        }
        if (btnFilterInsects != null) {
            btnFilterInsects.setOnClickListener(v -> {
                currentFilter = FILTER_INSECTS;
                updateFilterButtonStyles();
                applyFilter();
            });
        }
        if (btnFilterPowerups != null) {
            btnFilterPowerups.setOnClickListener(v -> {
                currentFilter = FILTER_POWERUPS;
                updateFilterButtonStyles();
                applyFilter();
            });
        }
        if (btnFilterDebuffs != null) {
            btnFilterDebuffs.setOnClickListener(v -> {
                currentFilter = FILTER_DEBUFFS;
                updateFilterButtonStyles();
                applyFilter();
            });
        }
        if (btnFilterMechanics != null) {
            btnFilterMechanics.setOnClickListener(v -> {
                currentFilter = FILTER_MECHANICS;
                updateFilterButtonStyles();
                applyFilter();
            });
        }

        updateFilterButtonStyles();
        applyFilter();

        UIHelper.setupGlobalButtonAnimations(this);
    }

    private void updateFilterButtonStyles() {
        boolean isEn = "en".equals(getResources().getConfiguration().locale.getLanguage());

        if (btnFilterAll != null) {
            btnFilterAll.setText(isEn ? "All" : "Alle");
            setButtonStyle(btnFilterAll, currentFilter == FILTER_ALL);
        }
        if (btnFilterInsects != null) {
            btnFilterInsects.setText(isEn ? "\uD83E\uDD9F Insects" : "\uD83E\uDD9F Insekten");
            setButtonStyle(btnFilterInsects, currentFilter == FILTER_INSECTS);
        }
        if (btnFilterPowerups != null) {
            btnFilterPowerups.setText(isEn ? "✨ Power-Ups" : "✨ Power-Ups");
            setButtonStyle(btnFilterPowerups, currentFilter == FILTER_POWERUPS);
        }
        if (btnFilterDebuffs != null) {
            btnFilterDebuffs.setText(isEn ? "❌ Debuffs" : "❌ Debuffs");
            setButtonStyle(btnFilterDebuffs, currentFilter == FILTER_DEBUFFS);
        }
        if (btnFilterMechanics != null) {
            btnFilterMechanics.setText(isEn ? "⚡ Mechanics" : "⚡ Spielmechaniken");
            setButtonStyle(btnFilterMechanics, currentFilter == FILTER_MECHANICS);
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

    private void applyFilter() {
        if (containerInsects != null) {
            containerInsects.setVisibility(currentFilter == FILTER_ALL || currentFilter == FILTER_INSECTS ? View.VISIBLE : View.GONE);
        }
        if (containerPowerups != null) {
            containerPowerups.setVisibility(currentFilter == FILTER_ALL || currentFilter == FILTER_POWERUPS ? View.VISIBLE : View.GONE);
        }
        if (containerDebuffs != null) {
            containerDebuffs.setVisibility(currentFilter == FILTER_ALL || currentFilter == FILTER_DEBUFFS ? View.VISIBLE : View.GONE);
        } if (containerMechanics != null) {
            containerMechanics.setVisibility(currentFilter == FILTER_ALL || currentFilter == FILTER_MECHANICS ? View.VISIBLE : View.GONE);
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

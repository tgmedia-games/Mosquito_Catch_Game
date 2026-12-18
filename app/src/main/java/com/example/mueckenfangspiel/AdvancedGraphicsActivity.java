package com.example.mueckenfangspiel;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.Display;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.Switch;

import androidx.appcompat.app.AppCompatActivity;

public class AdvancedGraphicsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        UIHelper.enableImmersiveMode(this);
        setContentView(R.layout.dialog_advanced_graphics);

        View bgRed = findViewById(R.id.dialog_bg_red);
        View bgCyan = findViewById(R.id.dialog_bg_cyan);
        SharedPreferences prefs = getSharedPreferences("SettingsPrefs", MODE_PRIVATE);

        if (prefs.getBoolean("background_effect_enabled", true)) {
            Background3DHelper.startPrismChromaticAberration(bgRed, bgCyan);
        } else {
            Background3DHelper.stopSwayAnimation(bgRed);
            Background3DHelper.stopSwayAnimation(bgCyan);
        }

        Switch switchBgEffect = findViewById(R.id.switch_gfx_bg_effect);
        RadioButton radio30 = findViewById(R.id.radio_30fps);
        RadioButton radio60 = findViewById(R.id.radio_60fps);
        RadioButton radio120 = findViewById(R.id.radio_120fps);

        // Display Refresh Rate-Check für 120Hz
        float maxRefreshRate = 60f;
        Display display = getWindowManager().getDefaultDisplay();
        if (display != null) {
            for (Display.Mode mode : display.getSupportedModes()) {
                if (mode.getRefreshRate() > maxRefreshRate) {
                    maxRefreshRate = mode.getRefreshRate();
                }
            }
        }
        if (maxRefreshRate < 115f && radio120 != null) {
            radio120.setVisibility(View.GONE);
        }

        Switch switchNotifications = findViewById(R.id.switch_gfx_notifications);
        Switch switchShowFps = findViewById(R.id.switch_gfx_show_fps);
        Switch switchWaveAnim = findViewById(R.id.switch_gfx_wave_anim);
        Switch switchBorders = findViewById(R.id.switch_gfx_borders);
        Switch switchCombo = findViewById(R.id.switch_gfx_combo);
        Switch switchLightning = findViewById(R.id.switch_gfx_lightning);
        Switch switchFloating = findViewById(R.id.switch_gfx_floating);
        Switch switchSplash = findViewById(R.id.switch_gfx_splash_effects);
        Switch switchCatchAnim = findViewById(R.id.switch_gfx_catch_anim);
        Switch switchBuffBorders = findViewById(R.id.switch_gfx_buff_borders);
        Switch switchSpecialAnims = findViewById(R.id.switch_gfx_special_powerup_anims);
        Switch switchSnowfall = findViewById(R.id.switch_gfx_snowfall_effects);
        Switch switchHyperBorder = findViewById(R.id.switch_gfx_hyper_border);
        Switch switchCameraShake = findViewById(R.id.switch_gfx_camera_shake);
        Switch switchScoreAnim = findViewById(R.id.switch_gfx_score_anim);

        Button btnBack = findViewById(R.id.btn_back_advanced_gfx);

        // Werte laden
        boolean bgEffectEnabled = prefs.getBoolean("background_effect_enabled", true);
        int targetFps = prefs.getInt("target_fps", 60);
        boolean notifEnabled = prefs.getBoolean("gfx_notifications", true);
        boolean showFpsEnabled = prefs.getBoolean("gfx_show_fps", true);
        boolean waveAnimEnabled = prefs.getBoolean("gfx_wave_animation", true);
        boolean bordersEnabled = prefs.getBoolean("gfx_borders", true);
        boolean comboEnabled = prefs.getBoolean("gfx_combo", true);
        boolean lightningEnabled = prefs.getBoolean("gfx_lightning", true);
        boolean floatingEnabled = prefs.getBoolean("gfx_floating", true);
        boolean splashEnabled = prefs.getBoolean("gfx_splash_effects", true);
        boolean catchAnimated = prefs.getBoolean("gfx_catch_anim", true);
        boolean buffBordersEnabled = prefs.getBoolean("gfx_buff_borders", true);
        boolean specialAnimsEnabled = prefs.getBoolean("gfx_special_powerup_anims", true);
        boolean snowfallEnabled = prefs.getBoolean("gfx_snowfall_effects", true);
        boolean hyperBorderEnabled = prefs.getBoolean("gfx_hyper_border", true);
        boolean cameraShakeEnabled = prefs.getBoolean("gfx_camera_shake", true);
        boolean scoreAnimEnabled = prefs.getBoolean("gfx_score_anim", true);

        if (switchBgEffect != null) {
            switchBgEffect.setChecked(bgEffectEnabled);
            switchBgEffect.setOnCheckedChangeListener((buttonView, isChecked) -> {
                prefs.edit().putBoolean("background_effect_enabled", isChecked).apply();
                if (isChecked) {
                    Background3DHelper.startPrismChromaticAberration(bgRed, bgCyan);
                } else {
                    Background3DHelper.stopSwayAnimation(bgRed);
                    Background3DHelper.stopSwayAnimation(bgCyan);
                }
            });
        }

        if (targetFps == 30 && radio30 != null) {
            radio30.setChecked(true);
        } else if (targetFps == 120 && radio120 != null) {
            radio120.setChecked(true);
        } else if (radio60 != null) {
            radio60.setChecked(true);
        }

        if (switchNotifications != null) {
            switchNotifications.setChecked(notifEnabled);
            switchNotifications.setOnCheckedChangeListener((b, val) -> {
                prefs.edit().putBoolean("gfx_notifications", val).apply();
            });
        }
        if (switchShowFps != null) {
            switchShowFps.setChecked(showFpsEnabled);
            switchShowFps.setOnCheckedChangeListener((b, val) -> prefs.edit().putBoolean("gfx_show_fps", val).apply());
        }
        if (switchWaveAnim != null) {
            switchWaveAnim.setChecked(waveAnimEnabled);
            switchWaveAnim.setOnCheckedChangeListener((b, val) -> prefs.edit().putBoolean("gfx_wave_animation", val).apply());
        }
        if (switchBorders != null) {
            switchBorders.setChecked(bordersEnabled);
            switchBorders.setOnCheckedChangeListener((b, val) -> {
                prefs.edit().putBoolean("gfx_borders", val).apply();
            });
        }
        if (switchCombo != null) {
            switchCombo.setChecked(comboEnabled);
            switchCombo.setOnCheckedChangeListener((b, val) -> {
                prefs.edit().putBoolean("gfx_combo", val).apply();
            });
        }
        if (switchLightning != null) {
            switchLightning.setChecked(lightningEnabled);
            switchLightning.setOnCheckedChangeListener((b, val) -> {
                prefs.edit().putBoolean("gfx_lightning", val).apply();
            });
        }
        if (switchFloating != null) {
            switchFloating.setChecked(floatingEnabled);
            switchFloating.setOnCheckedChangeListener((b, val) -> {
                prefs.edit().putBoolean("gfx_floating", val).apply();
            });
        }
        if (switchSplash != null) {
            switchSplash.setChecked(splashEnabled);
            switchSplash.setOnCheckedChangeListener((b, val) -> prefs.edit().putBoolean("gfx_splash_effects", val).apply());
        }
        if (switchCatchAnim != null) {
            switchCatchAnim.setChecked(catchAnimated);
            switchCatchAnim.setOnCheckedChangeListener((b, val) -> prefs.edit().putBoolean("gfx_catch_anim", val).apply());
        }
        if (switchBuffBorders != null) {
            switchBuffBorders.setChecked(buffBordersEnabled);
            switchBuffBorders.setOnCheckedChangeListener((b, val) -> prefs.edit().putBoolean("gfx_buff_borders", val).apply());
        }
        if (switchSpecialAnims != null) {
            switchSpecialAnims.setChecked(specialAnimsEnabled);
            switchSpecialAnims.setOnCheckedChangeListener((b, val) -> prefs.edit().putBoolean("gfx_special_powerup_anims", val).apply());
        }
        if (switchSnowfall != null) {
            switchSnowfall.setChecked(snowfallEnabled);
            switchSnowfall.setOnCheckedChangeListener((b, val) -> prefs.edit().putBoolean("gfx_snowfall_effects", val).apply());
        }
        if (switchHyperBorder != null) {
            switchHyperBorder.setChecked(hyperBorderEnabled);
            switchHyperBorder.setOnCheckedChangeListener((b, val) -> prefs.edit().putBoolean("gfx_hyper_border", val).apply());
        }
        if (switchCameraShake != null) {
            switchCameraShake.setChecked(cameraShakeEnabled);
            switchCameraShake.setOnCheckedChangeListener((b, val) -> prefs.edit().putBoolean("gfx_camera_shake", val).apply());
        }
        if (switchScoreAnim != null) {
            switchScoreAnim.setChecked(scoreAnimEnabled);
            switchScoreAnim.setOnCheckedChangeListener((b, val) -> prefs.edit().putBoolean("gfx_score_anim", val).apply());
        }

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> {
                int newFps = 60;
                if (radio30 != null && radio30.isChecked()) {
                    newFps = 30;
                } else if (radio120 != null && radio120.isChecked()) {
                    newFps = 120;
                }
                prefs.edit().putInt("target_fps", newFps).apply();
                finish();
            });
        }
        UIHelper.setupGlobalButtonAnimations(this);
    }

    @Override
    protected void onResume() {
        super.onResume();
        MenuMusicManager.startMusic(this);
        Background3DHelper.applyDialogBackgroundEffect(this);
    }

    @Override
    protected void onPause() {
        super.onPause();
        MenuMusicManager.pauseMusic();
    }
}

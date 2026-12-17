package com.example.mueckenfangspiel;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class AdvancedAudioActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        UIHelper.enableImmersiveMode(this);
        setContentView(R.layout.dialog_advanced_audio); // Nutzt Ihr erstelltes Layout

        // 3D-Hintergrundanimation starten
        View bgRed = findViewById(R.id.dialog_bg_red);
        View bgCyan = findViewById(R.id.dialog_bg_cyan);
        SharedPreferences prefs = getSharedPreferences("SettingsPrefs", MODE_PRIVATE);
        if (prefs.getBoolean("background_effect_enabled", true)) {
            Background3DHelper.startPrismChromaticAberration(bgRed, bgCyan);
        } else {
            Background3DHelper.stopSwayAnimation(bgRed);
            Background3DHelper.stopSwayAnimation(bgCyan);
        }

        TextView tvAnimals = findViewById(R.id.tv_animals_label);
        SeekBar seekAnimals = findViewById(R.id.seek_animals);

        TextView tvPowerUps = findViewById(R.id.tv_powerups_label);
        SeekBar seekPowerUps = findViewById(R.id.seek_powerups);

        TextView tvPops = findViewById(R.id.tv_pops_label);
        SeekBar seekPops = findViewById(R.id.seek_pops);

        TextView tvCombos = findViewById(R.id.tv_combos_label);
        SeekBar seekCombos = findViewById(R.id.seek_combos);

        Button btnBackAdvanced = findViewById(R.id.btn_back_advanced);
        Switch switchButtonClick = findViewById(R.id.switch_button_click_sound);

        int savedAnimals = prefs.getInt("vol_animals", 100);
        int savedPowerUps = prefs.getInt("vol_powerups", 100);
        int savedPops = prefs.getInt("vol_pops", 100);
        int savedCombos = prefs.getInt("vol_combos", 100);
        boolean buttonClickEnabled = prefs.getBoolean("button_click_sound_enabled", true);

        if (switchButtonClick != null) {
            switchButtonClick.setChecked(buttonClickEnabled);
            switchButtonClick.setOnCheckedChangeListener((buttonView, isChecked) ->
                prefs.edit().putBoolean("button_click_sound_enabled", isChecked).apply());
            }

        if (tvAnimals != null) tvAnimals.setText(getString(R.string.advanced_audio_animals, savedAnimals));
        if (seekAnimals != null) {
            seekAnimals.setProgress(savedAnimals);
            seekAnimals.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    if (tvAnimals != null)
                        tvAnimals.setText(getString(R.string.advanced_audio_animals, progress));
                    if (fromUser) prefs.edit().putInt("vol_animals", progress).apply();
                }

                @Override
                public void onStartTrackingTouch(SeekBar seekBar) {
                }

                @Override
                public void onStopTrackingTouch(SeekBar seekBar) {
                }
            });
        }

        if (tvPowerUps != null)
            tvPowerUps.setText(getString(R.string.advanced_audio_powerups, savedPowerUps));
        if (seekPowerUps != null) {
            seekPowerUps.setProgress(savedPowerUps);
            seekPowerUps.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    if (tvPowerUps != null)
                        tvPowerUps.setText(getString(R.string.advanced_audio_powerups, progress));
                    if (fromUser) prefs.edit().putInt("vol_powerups", progress).apply();
                }

                @Override
                public void onStartTrackingTouch(SeekBar seekBar) {
                }

                @Override
                public void onStopTrackingTouch(SeekBar seekBar) {
                }
            });
        }

        if (tvPops != null) tvPops.setText(getString(R.string.advanced_audio_effects, savedPops));
        if (seekPops != null) {
            seekPops.setProgress(savedPops);
            seekPops.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    if (tvPops != null) tvPops.setText(getString(R.string.advanced_audio_effects, progress));
                    if (fromUser) prefs.edit().putInt("vol_pops", progress).apply();
                }

                @Override
                public void onStartTrackingTouch(SeekBar seekBar) {
                }

                @Override
                public void onStopTrackingTouch(SeekBar seekBar) {
                }
            });
        }

        if (tvCombos != null) {
            tvCombos.setText(getString(R.string.advanced_audio_combos, savedCombos));
            seekCombos.setProgress(savedCombos);
            seekCombos.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    if (tvCombos != null) {
                        tvCombos.setText(getString(R.string.advanced_audio_combos, progress));
                    }
                    if (fromUser) {
                        prefs.edit().putInt("vol_combos", progress).apply();
                    }
                }

                @Override
                public void onStartTrackingTouch(SeekBar seekBar) {

                }

                @Override
                public void onStopTrackingTouch(SeekBar seekBar) {

                }
            });
        }

        if (btnBackAdvanced != null) {
            btnBackAdvanced.setOnClickListener(v -> finish()); // Schließt die Activity und geht zurück zu Settings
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
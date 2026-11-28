package com.example.mueckenfangspiel;

import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.view.Display;
import android.view.View;
import android.widget.Button;
import android.widget.RadioButton;
import android.widget.SeekBar;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;

import org.json.JSONObject;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.Map;

public class SettingsActivity extends AppCompatActivity {

    // Klassenvariablen für die Ergebnis-Launcher
    private ActivityResultLauncher<Intent> exportLauncher;
    private ActivityResultLauncher<Intent> importLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_settings);

        // Export Launcher initialisieren
        exportLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                Uri uri = result.getData().getData();
                if (uri != null) {
                    writeBackupForUri(uri);
                }
            }
        });

        // Import Launcher initialisieren
        importLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                Uri uri = result.getData().getData();
                if (uri != null) {
                    readBackupForUri(uri);
                }
            }
        });

        // SharedPreferences initialisieren
        SharedPreferences prefs = getSharedPreferences("SettingsPrefs", MODE_PRIVATE);

        View bgRed = findViewById(R.id.bg_red);
        View bgCyan = findViewById(R.id.bg_cyan);
        boolean backgroundEffectEnabled = prefs.getBoolean("background_effect_enabled", true);
        if (backgroundEffectEnabled) {
            Background3DHelper.startPrismChromaticAberration(bgRed, bgCyan);
        } else {
            Background3DHelper.stopSwayAnimation(bgRed);
            Background3DHelper.stopSwayAnimation(bgCyan);
        }

        TextView tvSound = findViewById(R.id.tv_sound_label);
        SeekBar seekSound = findViewById(R.id.seekbar_sound);

        TextView tvMusic = findViewById(R.id.tv_music_label);
        SeekBar seekMusic = findViewById(R.id.seekbar_music);

        Switch switchAmbiance = findViewById(R.id.switch_ambiance);

        Switch switchVib = findViewById(R.id.switch_vibration);
        Switch switchBackgroundEffect = findViewById(R.id.switch_background_effect);
        if (switchBackgroundEffect != null) {
            switchBackgroundEffect.setChecked(backgroundEffectEnabled);
            switchBackgroundEffect.setOnCheckedChangeListener((buttonView, isChecked) -> {
                prefs.edit().putBoolean("background_effect_enabled", isChecked).apply();
                if (isChecked) {
                    Background3DHelper.startPrismChromaticAberration(bgRed, bgCyan);
                } else {
                    Background3DHelper.stopSwayAnimation(bgRed);
                    Background3DHelper.stopSwayAnimation(bgCyan);
                }
            });
        }

        TextView textVib = findViewById(R.id.tv_vibration_label);
        SeekBar seekVib = findViewById(R.id.seekbar_vibration);

        RadioButton radio30 = findViewById(R.id.radio_30fps);
        RadioButton radio60 = findViewById(R.id.radio_60fps);
        RadioButton radio120 = findViewById(R.id.radio_120fps);

        // Maximale Hardware-Refresh-Rate des Displays ermitteln
        float maxRefreshRate = 60f;
        Display display = getWindowManager().getDefaultDisplay();
        if (display != null) {
            for (Display.Mode mode : display.getSupportedModes()) {
                if (mode.getRefreshRate() > maxRefreshRate) {
                    maxRefreshRate = mode.getRefreshRate();
                }
            }
        }

        // 120 FPS Option dynamisch ausblenden, wenn das Display kein 120Hz unterstützt (z.B. auf 60Hz oder 90Hz Geräten)
        if (maxRefreshRate < 115f && radio120 != null) {
            radio120.setVisibility(View.GONE);
        }

        Button btnSave = findViewById(R.id.btn_save_settings);

        // "weitere Soundeinstellungen" Button
        Button btnAdvancedAudio = findViewById(R.id.btn_advanced_audio);
        if (btnAdvancedAudio != null) {
            btnAdvancedAudio.setOnClickListener(v -> {
                Intent intent = new Intent(SettingsActivity.this, AdvancedAudioActivity.class);
                startActivity(intent);
            });
        }

        // "Spielstand exportieren" Button
        Button btnExport = findViewById(R.id.btn_export_backup);
        if (btnExport != null) {
            btnExport.setOnClickListener(v -> exportSaveGame());
        }

        // "Spielstand importieren" Button
        Button btnImport = findViewById(R.id.btn_import_backup);
        if (btnImport != null) {
            btnImport.setOnClickListener(v -> importSaveGame());
        }

        //Gespeicherte Einstellungswerte laden
        int savedSound = prefs.getInt("sound_volume", 100);
        int savedMusic = prefs.getInt("music_volume", 100);
        boolean vibEnabled = prefs.getBoolean("vibration_enabled", true);
        int vibStrength = prefs.getInt("vibration_strength", 50);
        int targetFps = prefs.getInt("target_fps", 60);

        boolean ambianceEnabled = prefs.getBoolean("ambiance_enabled", true);
        if (switchAmbiance != null) {
            switchAmbiance.setChecked(ambianceEnabled);
        }

        if (switchVib != null) {
            switchVib.setChecked(vibEnabled);
        }
        if (textVib != null) {
            textVib.setText(getString(R.string.settings_vibration_strength_value, vibStrength));
        }
        if (seekVib != null) {
            seekVib.setProgress(vibStrength);
            seekVib.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    if (textVib != null) textVib.setText(getString(R.string.settings_vibration_strength_value, progress));
                }

                @Override
                public void onStartTrackingTouch(SeekBar seekBar) {

                }

                @Override
                public void onStopTrackingTouch(SeekBar seekBar) {

                }
            });
        }

        if (targetFps == 30) {
            if (radio30 != null) {
                radio30.setChecked(true);
            }
        } else if (targetFps == 120) {
            if (radio120 != null) {
                radio120.setChecked(true);
            }
        } else {
            if (radio60 != null) {
                radio60.setChecked(true);
            }
        }

        if (tvSound != null) {
            tvSound.setText(getString(R.string.settings_sound_volume_value, savedSound));
        }
        if (seekSound != null) {
            seekSound.setProgress(savedSound);
            seekSound.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    if (tvSound != null) {
                        tvSound.setText(getString(R.string.settings_sound_volume_value, progress));
                    }
                    if (fromUser) {
                        prefs.edit().putInt("sound_volume", progress).apply();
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

        if (tvMusic != null) {
            tvMusic.setText(getString(R.string.settings_music_volume_value, savedMusic));
        }
        if (seekMusic != null) {
            seekMusic.setProgress(savedMusic);
            seekMusic.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    if (tvMusic != null) {
                        tvMusic.setText(getString(R.string.settings_music_volume_value, progress));
                    }
                    if (fromUser) {
                        prefs.edit().putInt("music_volume", progress).apply();

                        // Menü-Musik in Echtzeit anpassen
                        MenuMusicManager.updateVolume(SettingsActivity.this);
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

        if (btnSave != null) {
            btnSave.setOnClickListener(v -> {
                int newSound = seekSound != null ? seekSound.getProgress() : 100;
                int newMusic = seekMusic != null ? seekMusic.getProgress() : 100;

                boolean newVibEnabled = switchVib != null && switchVib.isChecked();
                boolean newAmbianceEnabled = switchAmbiance != null && switchAmbiance.isChecked();
                int newVibStrength = seekVib != null ? seekVib.getProgress() : 50;

                boolean newBackgroundEffectEnabled = switchBackgroundEffect != null && switchBackgroundEffect.isChecked();

                int newFps = 60;
                if (radio30 != null && radio30.isChecked()) {
                    newFps = 30;
                } else if (radio120 != null && radio120.isChecked()) {
                    newFps = 120;
                }

                // Werte dauerhaft speichern
                prefs.edit()
                        .putInt("sound_volume", newSound)
                        .putInt("music_volume", newMusic)
                        .putBoolean("ambiance_enabled", newAmbianceEnabled)
                        .putBoolean("vibration_enabled", newVibEnabled)
                        .putBoolean("background_effect_enabled", newBackgroundEffectEnabled)
                        .putInt("vibration_strength", newVibStrength)
                        .putInt("target_fps", newFps)
                        .apply();

                finish(); // Zurück ins Hauptmenü
            });
        }
        UIHelper.setupGlobalButtonAnimations(this);
    }

    // Export in JSON
    private void exportSaveGame() {
        Intent intent = new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/json");
        intent.putExtra(Intent.EXTRA_TITLE, "mueckenfangspiel_backup.json");
        exportLauncher.launch(intent);
    }

    private void importSaveGame() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/json");
        importLauncher.launch(intent);
    }

    // Export in JSON (delegiert an den AutoBackupManager)
    private void writeBackupForUri(Uri uri) {
        try (OutputStream os = getContentResolver().openOutputStream(uri)) {
            if (os != null && AutoBackupManager.exportToStream(this, os)) {
                Toast.makeText(this, "Spielstand-Backup erfolgreich exportiert", Toast.LENGTH_SHORT).show();
            }
        } catch (Exception e) {
            Toast.makeText(this, "Fehler beim Export:" + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    // Import aus JSON (delegiert an den AutoBackupManager)
    private void readBackupForUri(Uri uri) {
        try (InputStream is = getContentResolver().openInputStream(uri)) {
            if (is != null && AutoBackupManager.importFromStream(this, is)) {
                Toast.makeText(this, "Spielstand erfolgreich wiederhergestellt", Toast.LENGTH_SHORT).show();
                recreate(); // Activity neu laden, um Werte sofort im UI anzuzeigen
            }
        } catch (Exception e) {
            Toast.makeText(this, "Fehler beim Import: " + e.getMessage(), Toast.LENGTH_LONG).show();
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        MenuMusicManager.startMusic(this);
    }

    @Override
    protected void onPause() {
        super.onPause();
        MenuMusicManager.pauseMusic();
    }
}

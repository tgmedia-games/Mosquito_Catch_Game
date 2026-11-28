package com.example.mueckenfangspiel;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.ImageView;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;

public class ModeSelectionActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        UIHelper.enableImmersiveMode(this);
        setContentView(R.layout.activity_mode_selection);

        // 3D-Hintergrundeffekt laden
        View bgRed = findViewById(R.id.bg_red);
        View bgCyan = findViewById(R.id.bg_cyan);
        SharedPreferences prefs = getSharedPreferences("SettingsPrefs", MODE_PRIVATE);
        if (prefs.getBoolean("background_effect_enabled", true)) {
            Background3DHelper.startPrismChromaticAberration(bgRed, bgCyan);
        } else {
            Background3DHelper.stopSwayAnimation(bgRed);
            Background3DHelper.stopSwayAnimation(bgCyan);
        }

        // Animierte Schwebelogo (oben und unten) starten
        ImageView imgLeft = findViewById(R.id.image_muecke_left);
        ImageView imgRight = findViewById(R.id.image_muecke_right);
        ImageView imgBottomLeft = findViewById(R.id.image_muecke_bottom_left);
        ImageView imgBottomRight = findViewById(R.id.image_muecke_bottom_right);

        if (imgLeft != null) {
            Background3DHelper.startLogoFloatingAnimation(imgLeft);
        }
        if (imgRight != null) {
            Background3DHelper.startLogoFloatingAnimation(imgRight);
        }
        if (imgBottomLeft != null) {
            Background3DHelper.startLogoFloatingAnimation(imgBottomLeft);
        }
        if (imgBottomRight != null) {
            Background3DHelper.startLogoFloatingAnimation(imgBottomRight);
        }

        Spinner spinnerMode = findViewById(R.id.spinner_mode);
        Button btnConfirm = findViewById(R.id.btn_confirm_mode);
        Button btnBack = findViewById(R.id.btn_back_mode);

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        // Dropdown mit Spielmodi füllen
        String[] modes = getResources().getStringArray(R.array.mode_options);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.spinner_item, modes);
        adapter.setDropDownViewResource(R.layout.spinner_item);
        if (spinnerMode != null) {
            spinnerMode.setAdapter(adapter);
        }

        if (btnConfirm != null) {
            btnConfirm.setOnClickListener(v -> {
                int selectedPosition = spinnerMode != null ? spinnerMode.getSelectedItemPosition() : 0;

                if (selectedPosition == 0) {
                    // Normal-Modus = Öffnet zuerst die Schwierigkeitsgrad-Auswahl
                    Intent intent = new Intent(ModeSelectionActivity.this, NormalSaveActivity.class);
                    startActivity(intent);
                } else if (selectedPosition == 1) {
                    // Blitz-Modus = Startet das Blitz-Spiel
                    Intent intent = new Intent(ModeSelectionActivity.this, GameActivity.class);
                    intent.putExtra("MODE", "BLITZ");
                    startActivity(intent);
                } else {
                    // Endlos-Modus = Startet das Endlos-Spiel direkt und lädt den festen Spielstand
                    Intent intent = new Intent(ModeSelectionActivity.this, GameActivity.class);
                    intent.putExtra("MODE", "ENDLESS");
                    intent.putExtra("ENDLESS_ACTION", "RESUME");
                    startActivity(intent);
                }
            });
        }
        UIHelper.setupGlobalButtonAnimations(this);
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

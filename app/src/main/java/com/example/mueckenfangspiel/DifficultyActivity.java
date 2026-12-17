package com.example.mueckenfangspiel;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.Spinner;

import androidx.appcompat.app.AppCompatActivity;

public class DifficultyActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        UIHelper.enableImmersiveMode(this);
        setContentView(R.layout.activity_difficulty);

        View bgRed = findViewById(R.id.bg_red);
        View bgCyan = findViewById(R.id.bg_cyan);
        SharedPreferences prefs = getSharedPreferences("SettingsPrefs", MODE_PRIVATE);
        if (prefs.getBoolean("background_effect_enabled", true)) {
            Background3DHelper.startPrismChromaticAberration(bgRed, bgCyan);
        } else {
            Background3DHelper.stopSwayAnimation(bgRed);
            Background3DHelper.stopSwayAnimation(bgCyan);
        }

        Spinner spinner = findViewById(R.id.spinner_difficulty);
        Button btnStart = findViewById(R.id.btn_start_game);
        Button btnBack = findViewById(R.id.btn_back_main);

        // Dropdown mit Optionen füllen
        String[] difficultyDisplay = getResources().getStringArray(R.array.difficulty_options);
        // Nutzt nun das eigene Layout mit erzwungenem dunklen Text für geschlossenes und geöffnetes Menü
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, R.layout.spinner_item, difficultyDisplay);
        adapter.setDropDownViewResource(R.layout.spinner_item);
        if (spinner != null) {
            spinner.setAdapter(adapter);
            spinner.setSelection(1); // Standardmäßig auf "Fortgeschritten"
        }

        String mode = getIntent().getStringExtra("MODE");

        // Spiel mit gewähltem Schwierigkeitsgrad starten
        if (btnStart != null) {
            btnStart.setOnClickListener(v -> {
                int selectedPos = spinner != null ? spinner.getSelectedItemPosition() : 1;
                String[] difficultyInternal = {"Anfänger", "Fortgeschritten", "Profi"};
                String chosenDifficulty = (selectedPos >= 0 && selectedPos < difficultyInternal.length) ? difficultyInternal[selectedPos] : "Fortgeschritten";
                Intent intent = new Intent(DifficultyActivity.this, GameActivity.class);
                if (mode != null) {
                    intent.putExtra("MODE", mode);
                }
                intent.putExtra("DIFFICULTY", chosenDifficulty);
                startActivity(intent);
                finish();
            });
        }

        // Zurück ins Hauptmenü
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }
        UIHelper.setupGlobalButtonAnimations(this);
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

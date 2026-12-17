package com.example.mueckenfangspiel;

import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;

public class ChangelogsActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        UIHelper.enableImmersiveMode(this);
        setContentView(R.layout.activity_changelogs);

        // 3D-Hintergrundeffekt (Prismatische chromatische Aberration)
        View bgRed = findViewById(R.id.bg_red);
        View bgCyan = findViewById(R.id.bg_cyan);
        SharedPreferences prefs = getSharedPreferences("SettingsPrefs", MODE_PRIVATE);
        if (prefs.getBoolean("background_effect_enabled", true)) {
            Background3DHelper.startPrismChromaticAberration(bgRed, bgCyan);
        } else {
            Background3DHelper.stopSwayAnimation(bgRed);
            Background3DHelper.stopSwayAnimation(bgCyan);
        }

        // Zurück-Button Logik
        Button btnBack = findViewById(R.id.btn_back_main);
        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        // Automatische Sprach-Erkennung (Deutsch / Englisch) & Asset-Loading
        TextView tvContent = findViewById(R.id.tv_changelog_content);
        if (tvContent != null) {
            boolean isEn = "en".equals(getResources().getConfiguration().locale.getLanguage());
            String assetFile = isEn ? "changelog_en.txt" : "changelog.txt";

            StringBuilder sb = new StringBuilder();
            try (BufferedReader reader = new BufferedReader(new InputStreamReader(getAssets().open(assetFile), StandardCharsets.UTF_8))) {
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line).append("\n");
                }
            } catch (IOException e) {
                sb.append(isEn ? "Failed to load changelog." : "Changelog konnte nicht geladen werden.");
            }
            tvContent.setText(sb.toString());
        }

        // Globale Button-Animationen aktivieren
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
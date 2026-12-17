package com.example.mueckenfangspiel;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class EndlessSaveActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        UIHelper.enableImmersiveMode(this);
        setContentView(R.layout.activity_endless_save);

        // 3D-Hintergrundeffekt starten
        View bgRed = findViewById(R.id.bg_red);
        View bgCyan = findViewById(R.id.bg_cyan);
        SharedPreferences settingsPrefs = getSharedPreferences("SettingsPrefs", MODE_PRIVATE);
        if (settingsPrefs.getBoolean("background_effect_enabled", true)) {
            Background3DHelper.startPrismChromaticAberration(bgRed, bgCyan);
        } else {
            Background3DHelper.stopSwayAnimation(bgRed);
            Background3DHelper.stopSwayAnimation(bgCyan);
        }

        String mode = getIntent().getStringExtra("MODE");
        boolean isEndlessSwipe = "ENDLESS_SWIPE".equals(mode);

        TextView tvTitle = findViewById(R.id.tv_endless_title);
        if (tvTitle != null) {
            tvTitle.setText(isEndlessSwipe ? R.string.endless_swipe_title : R.string.endless_title);
        }

        TextView tvInfo = findViewById(R.id.tv_endless_save_info);
        Button btnResume = findViewById(R.id.btn_endless_resume);
        Button btnNew = findViewById(R.id.btn_endless_new);
        Button btnBack = findViewById(R.id.btn_back_endless);

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        String prefsName = isEndlessSwipe ? "EndlessSwipeSavePrefs" : "EndlessSavePrefs";
        String prefix = isEndlessSwipe ? "endless_swipe_saved_" : "endless_saved_";

        SharedPreferences prefs = getSharedPreferences(prefsName, MODE_PRIVATE);
        int savedLevel = prefs.getInt(prefix + "level", 0);
        int savedScore = prefs.getInt(prefix + "score", -1);

        boolean hasSave = prefs.contains(prefix + "level") || savedLevel > 0 || savedScore >= 0;

        if (hasSave) {
            tvInfo.setText(getString(R.string.endless_current_save, savedLevel, savedScore));
            btnResume.setText(R.string.normal_resume);
        } else {
            tvInfo.setText(R.string.endless_save_none);
            btnResume.setText(R.string.endless_start);
        }
        btnResume.setVisibility(View.VISIBLE);

        if (btnNew != null) {
            btnNew.setVisibility(View.GONE); // Im Endlos-Modus gibt es keinen "Neu beginnen"-Button
        }

        btnResume.setOnClickListener(v -> {
            Intent intent = new Intent(EndlessSaveActivity.this, GameActivity.class);
            intent.putExtra("MODE", isEndlessSwipe ? "ENDLESS_SWIPE" : "ENDLESS");
            intent.putExtra("ENDLESS_ACTION", hasSave ? "RESUME" : "NEW");
            startActivity(intent);
            finish();
        });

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

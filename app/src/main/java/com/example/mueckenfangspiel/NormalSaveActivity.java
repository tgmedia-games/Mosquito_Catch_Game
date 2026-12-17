package com.example.mueckenfangspiel;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class NormalSaveActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_normal_save);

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
        boolean isNormalSwipe = "NORMAL_SWIPE".equals(mode);

        TextView tvTitle = findViewById(R.id.tv_normal_title);
        if (tvTitle != null) {
            tvTitle.setText(isNormalSwipe ? R.string.normal_swipe_title : R.string.normal_title);
        }

        TextView tvInfo = findViewById(R.id.tv_normal_save_info);
        Button btnResume = findViewById(R.id.btn_normal_resume);
        Button btnNew = findViewById(R.id.btn_normal_new);
        Button btnBack = findViewById(R.id.btn_back_normal);

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        String prefsName = isNormalSwipe ? "NormalSwipeSavePrefs" : "NormalSavePrefs";
        String prefix = isNormalSwipe ? "normal_swipe_saved_" : "normal_saved_";

        SharedPreferences prefs = getSharedPreferences(prefsName, MODE_PRIVATE);
        int savedLevel = prefs.getInt(prefix + "level", 0);
        int savedScore = prefs.getInt(prefix + "score", -1);

        boolean hasSave = savedLevel > 0 || savedScore > 0;

        if (hasSave) {
            if (tvInfo != null) {
                tvInfo.setText(getString(R.string.normal_save_found, savedLevel, savedScore));
            }
            if (btnResume != null) {
                btnResume.setVisibility(View.VISIBLE);
            }
        } else {
            if (tvInfo != null) {
                tvInfo.setText(getString(R.string.normal_save_none));
            }
            if (btnNew != null) {
                btnNew.setText(getString(R.string.normal_start));
            }
        }

        if (btnResume != null) {
            btnResume.setOnClickListener(v -> {
                Intent intent = new Intent(NormalSaveActivity.this, GameActivity.class);
                intent.putExtra("MODE", isNormalSwipe ? "NORMAL_SWIPE" : "NORMAL");
                intent.putExtra("NORMAL_ACTION", "RESUME");
                startActivity(intent);
                finish();
            });
        }

        if (btnNew != null) {
            btnNew.setOnClickListener(v -> {
                if (hasSave) {
                    new androidx.appcompat.app.AlertDialog.Builder(NormalSaveActivity.this)
                            .setTitle(R.string.save_overwrite_title)
                            .setMessage(R.string.save_overwrite_msg)
                            .setPositiveButton(R.string.save_overwrite_confirm, (dialog, which) -> {
                                prefs.edit().clear().apply(); // Erst beim echten Bestätigen löschen!
                                Intent intent = new Intent(NormalSaveActivity.this, DifficultyActivity.class);
                                intent.putExtra("MODE", isNormalSwipe ? "NORMAL_SWIPE" : "NORMAL");
                                startActivity(intent);
                                finish();
                            })
                            .setNegativeButton(android.R.string.cancel, null)
                            .show();
                } else {
                    prefs.edit().clear().apply();
                    Intent intent = new Intent(NormalSaveActivity.this, DifficultyActivity.class);
                    intent.putExtra("MODE", isNormalSwipe ? "NORMAL_SWIPE" : "NORMAL");
                    startActivity(intent);
                    finish();
                }
            });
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

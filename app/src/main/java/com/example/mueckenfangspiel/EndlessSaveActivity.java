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

        TextView tvInfo = findViewById(R.id.tv_endless_save_info);
        Button btnResume = findViewById(R.id.btn_endless_resume);
        Button btnNew = findViewById(R.id.btn_endless_new);
        Button btnBack = findViewById(R.id.btn_back_endless);

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        SharedPreferences prefs = getSharedPreferences("EndlessSavePrefs", MODE_PRIVATE);
        int savedLevel = prefs.getInt("endless_saved_level", 0);
        int savedScore = prefs.getInt("endless_saved_score", -1);

        boolean hasSave = savedLevel > 1 || savedScore > 0;

        if (hasSave) {
            tvInfo.setText(getString(R.string.endless_save_found, savedLevel, savedScore));
            btnResume.setVisibility(View.VISIBLE);
        } else {
            tvInfo.setText(R.string.endless_save_none);
            btnNew.setText(R.string.endless_start);
        }

        btnResume.setOnClickListener(v -> {
            Intent intent = new Intent(EndlessSaveActivity.this, GameActivity.class);
            intent.putExtra("MODE", "ENDLESS");
            intent.putExtra("ENDLESS_ACTION", "RESUME");
            startActivity(intent);
            finish();
        });



        btnNew.setOnClickListener(v -> {
            if (hasSave) {
                new androidx.appcompat.app.AlertDialog.Builder(EndlessSaveActivity.this)
                        .setTitle(R.string.save_overwrite_title)
                        .setMessage(R.string.save_overwrite_msg)
                        .setPositiveButton(R.string.save_overwrite_confirm, (dialog, which) -> {
                            prefs.edit().clear().apply(); // Erst beim echten Bestätigen löschen!
                            Intent intent = new Intent(EndlessSaveActivity.this, GameActivity.class);
                            intent.putExtra("MODE", "ENDLESS");
                            intent.putExtra("ENDLESS_ACTION", "NEW");
                            startActivity(intent);
                            finish();
                        })
                        .setNegativeButton(android.R.string.cancel, null)
                        .show();
            } else {
                prefs.edit().clear().apply();
                Intent intent = new Intent(EndlessSaveActivity.this, GameActivity.class);
                intent.putExtra("MODE", "ENDLESS");
                intent.putExtra("ENDLESS_ACTION", "NEW");
                startActivity(intent);
                finish();
            }
        });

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

package com.example.mueckenfangspiel;

import android.content.SharedPreferences;
import android.graphics.Color;
import android.graphics.Typeface;
import android.os.Bundle;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.TableLayout;
import android.widget.TableRow;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class HighscoreActivity extends AppCompatActivity {

    private int currentMode = 0; // 0 = Normal, 1 = Normal Swipe, 2 = Swipe, 3 = Blitz
    private TextView tvTitle;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        UIHelper.enableImmersiveMode(this);
        setContentView(R.layout.activity_highscore);

        View bgRed = findViewById(R.id.bg_red);
        View bgCyan = findViewById(R.id.bg_cyan);
        SharedPreferences prefs = getSharedPreferences("SettingsPrefs", MODE_PRIVATE);
        if (prefs.getBoolean("background_effect_enabled", true)) {
            Background3DHelper.startPrismChromaticAberration(bgRed, bgCyan);
        } else {
            Background3DHelper.stopSwayAnimation(bgRed);
            Background3DHelper.stopSwayAnimation(bgCyan);
        }

        tvTitle = findViewById(R.id.tv_highscore_title);
        Button btnBack = findViewById(R.id.btn_back_main);

        if (btnBack != null) {
            btnBack.setOnClickListener(v -> finish());
        }

        currentMode = 0;
        if (tvTitle != null) {
            tvTitle.setText(R.string.highscore_title_normal);
        }

        Button btnNormal = findViewById(R.id.btn_mode_normal);
        Button btnNormalSwipe = findViewById(R.id.btn_mode_normal_swipe);
        Button btnSwipe = findViewById(R.id.btn_mode_swipe);
        Button btnBlitz = findViewById(R.id.btn_mode_blitz);

        Runnable updateButtonStyles = () -> {
            setButtonStyle(btnNormal, currentMode == 0);
            setButtonStyle(btnNormalSwipe, currentMode == 1);
            setButtonStyle(btnSwipe, currentMode == 2);
            setButtonStyle(btnBlitz, currentMode == 3);
        };

        if (btnNormal != null) {
            btnNormal.setOnClickListener(v -> {
                currentMode = 0;
                tvTitle.setText(R.string.highscore_title_normal);
                updateButtonStyles.run();
                buildHighscoreTable();
            });
        }
        if (btnNormalSwipe != null) {
            btnNormalSwipe.setOnClickListener(v -> {
                currentMode = 1;
                tvTitle.setText(R.string.highscore_title_normal_swipe);
                updateButtonStyles.run();
                buildHighscoreTable();
            });
        }
        if (btnSwipe != null) {
            btnSwipe.setOnClickListener(v -> {
                currentMode = 2;
                tvTitle.setText(R.string.highscore_title_swipe);
                updateButtonStyles.run();
                buildHighscoreTable();
            });
        }
        if (btnBlitz != null) {
            btnBlitz.setOnClickListener(v -> {
                currentMode = 3;
                tvTitle.setText(R.string.highscore_title_blitz);
                updateButtonStyles.run();
                buildHighscoreTable();
            });
        }

        updateButtonStyles.run();
        buildHighscoreTable();
        UIHelper.setupGlobalButtonAnimations(this);
    }

    private void setButtonStyle(Button button, boolean isActive) {
        if (button == null) return;
        if (isActive) {
            button.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#4CAF50")));
            button.setTextColor(Color.WHITE);
            button.setTypeface(null, Typeface.BOLD);
        } else {
            button.setBackgroundTintList(android.content.res.ColorStateList.valueOf(Color.parseColor("#E0E0E0")));
            button.setTextColor(Color.parseColor("#333333"));
            button.setTypeface(null, Typeface.NORMAL);
        }
    }

    private void buildHighscoreTable() {
        TableLayout table = findViewById(R.id.table_highscores);
        if (table == null) return;
        table.removeAllViews();

        TableRow headerRow = new TableRow(this);
        headerRow.setPadding(0, 0, 0, 16);
        headerRow.addView(createCell(getString(R.string.highscore_rank), true));
        headerRow.addView(createCell(getString(R.string.highscore_mode), true));
        headerRow.addView(createCell(getString(R.string.highscore_score), true));
        table.addView(headerRow);

        View line = new View(this);
        line.setLayoutParams(new TableRow.LayoutParams(TableRow.LayoutParams.MATCH_PARENT, 3));
        line.setBackgroundColor(Color.GRAY);
        table.addView(line);

        SharedPreferences prefs = getSharedPreferences("HighscorePrefs", MODE_PRIVATE);
        String scoreKey;
        String listKey;
        String modeName;

        switch (currentMode) {
            case 1:
                scoreKey = "highscore_normal_swipe";
                listKey = "highscore_normal_swipe_list";
                modeName = getString(R.string.highscore_mode_normal_swipe);
                break;
            case 2:
                scoreKey = "highscore_swipe";
                listKey = "highscore_swipe_list";
                modeName = getString(R.string.highscore_mode_swipe);
                break;
            case 3:
                scoreKey = "highscore_blitz";
                listKey = "highscore_blitz_list";
                modeName = getString(R.string.highscore_mode_blitz);
                break;
            case 0:
            default:
                scoreKey = "highscore";
                listKey = "highscore_list";
                modeName = getString(R.string.highscore_mode_normal);
                break;
        }

        List<Integer> highscores = new ArrayList<>();
        String savedString = prefs.getString(listKey, "");

        if (!savedString.isEmpty()) {
            String[] parts = savedString.split(",");
            for (String part : parts) {
                try {
                    highscores.add(Integer.parseInt(part.trim()));
                } catch (NumberFormatException ignored) {}
            }
        } else {
            int oldSingleScore = prefs.getInt(scoreKey, 0);
            if (oldSingleScore > 0) {
                highscores.add(oldSingleScore);
            }
        }

        if (!highscores.isEmpty()) {
            for (int i = 0; i < highscores.size(); i++) {
                int score = highscores.get(i);
                int rank = i + 1;

                String rankDisplay;
                if (rank == 1) rankDisplay = "🥇 1.";
                else if (rank == 2) rankDisplay = "🥈 2.";
                else if (rank == 3) rankDisplay = "🥉 3.";
                else rankDisplay = rank + ".";

                TableRow row = new TableRow(this);
                row.setPadding(0, 12, 0, 12);
                row.addView(createCell(rankDisplay, false));
                row.addView(createCell(modeName, false));
                row.addView(createCell(getString(R.string.highscore_points, score), false));
                table.addView(row);
            }
        } else {
            TableRow emptyRow = new TableRow(this);
            emptyRow.setPadding(0, 12, 0, 12);
            emptyRow.addView(createCell("-", false));
            emptyRow.addView(createCell(getString(R.string.highscore_empty), false));
            emptyRow.addView(createCell(getString(R.string.highscore_points, 0), false));
            table.addView(emptyRow);
        }
    }
    private TextView createCell(String text, boolean isHeader) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setPadding(12,8,12,8);
        tv.setTextSize(isHeader ? 18f : 16f);

        // Gleiche Spaltenbreite für zentrale Ausrichtung
        TableRow.LayoutParams params = new TableRow.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1.0f);
        tv.setLayoutParams(params);

        if (isHeader) {
            tv.setTypeface(null, Typeface.BOLD);
            tv.setTextColor(Color.BLACK);
        } else {
            tv.setTextColor(Color.DKGRAY);
        }
        return tv;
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
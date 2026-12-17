package com.example.mueckenfangspiel;

import android.content.Context;
import android.content.SharedPreferences;

public class SwipeModeStrategy extends BlitzModeStrategy {

    @Override
    public void onRoundStart(GameActivity activity) {
        super.onRoundStart(activity);
        activity.ensureSwipeTrailOverlay();
    }

    @Override
    public void onGameOver(GameActivity activity) {
        int scoreToRecord = activity.getTotalRunScore() > 0 ? activity.getTotalRunScore() : activity.getCurrentScore();
        activity.saveTop10Highscore("highscore_swipe", scoreToRecord);

        SharedPreferences stats = activity.getSharedPreferences("StatsPrefs", Context.MODE_PRIVATE);
        int currentTotal = stats.getInt("total_swipe_points", 0);
        stats.edit().putInt("total_swipe_points", currentTotal + scoreToRecord).apply();

        activity.removeSwipeTrailOverlay();
    }
}
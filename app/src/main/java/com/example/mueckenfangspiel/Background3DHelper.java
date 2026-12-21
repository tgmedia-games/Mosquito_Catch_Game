package com.example.mueckenfangspiel;

import android.animation.Animator;
import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.PorterDuff;
import android.view.View;
import android.view.animation.AccelerateDecelerateInterpolator;
import android.widget.ImageView;

public class Background3DHelper {
    public static void startPrismChromaticAberration(View bgRed, View bgCyan) {
        if (bgRed == null || bgCyan == null) return;

        stopSwayAnimation(bgRed);
        stopSwayAnimation(bgCyan);

        bgRed.setVisibility(View.VISIBLE);
        bgCyan.setVisibility(View.VISIBLE);

        // Alpha-Transparenz setzen, damit sich Rot und Cyan aufeinander stapeln und durchscheinen!
        bgRed.setAlpha(0.55f);
        bgCyan.setAlpha(0.85f);

        if (bgRed instanceof ImageView) {
            ImageView imgRed = (ImageView) bgRed;
            imgRed.setImageTintList(ColorStateList.valueOf(Color.parseColor("#80FF0000")));
            imgRed.setImageTintMode(PorterDuff.Mode.SCREEN);
        }
        if (bgCyan instanceof ImageView) {
            ImageView imgCyan = (ImageView) bgCyan;
            imgCyan.setImageTintList(ColorStateList.valueOf(Color.parseColor("#8000FFFF")));
            imgCyan.setImageTintMode(PorterDuff.Mode.SCREEN);
        }

        // Rot/Gelb Kanal (Schwingt nach oben-links)
        bgRed.setScaleX(1.25f);
        bgRed.setScaleY(1.25f);

        ObjectAnimator redShiftX = ObjectAnimator.ofFloat(bgRed, "translationX", -40f, 40f);
        redShiftX.setDuration(4600);
        redShiftX.setRepeatCount(ValueAnimator.INFINITE);
        redShiftX.setRepeatMode(ValueAnimator.REVERSE);

        ObjectAnimator redShiftY = ObjectAnimator.ofFloat(bgRed, "translationY", -25f, 25f);
        redShiftY.setDuration(3600);
        redShiftY.setRepeatCount(ValueAnimator.INFINITE);
        redShiftY.setRepeatMode(ValueAnimator.REVERSE);

        ObjectAnimator redRot = ObjectAnimator.ofFloat(bgRed, "rotation", -2.5f, 2.5f);
        redRot.setDuration(5200);
        redRot.setRepeatCount(ValueAnimator.INFINITE);
        redRot.setRepeatMode(ValueAnimator.REVERSE);

        AnimatorSet redSet = new AnimatorSet();
        redSet.playTogether(redShiftX, redShiftY, redRot);
        bgRed.setTag(redSet);
        redSet.start();

        // Blau/Cyan-Kanal (Schwingt entgegengesetzt nach unten-rechts)
        bgCyan.setScaleX(1.25f);
        bgCyan.setScaleY(1.25f);

        ObjectAnimator cyanShiftX = ObjectAnimator.ofFloat(bgCyan, "translationX", 40f, -40f);
        cyanShiftX.setDuration(4600);
        cyanShiftX.setRepeatCount(ValueAnimator.INFINITE);
        cyanShiftX.setRepeatMode(ValueAnimator.REVERSE);

        ObjectAnimator cyanShiftY = ObjectAnimator.ofFloat(bgCyan, "translationY", 25f, -25f);
        cyanShiftY.setDuration(3600);
        cyanShiftY.setRepeatCount(ValueAnimator.INFINITE);
        cyanShiftY.setRepeatMode(ValueAnimator.REVERSE);

        ObjectAnimator cyanRot = ObjectAnimator.ofFloat(bgCyan, "rotation", 2.5f, -2.5f);
        cyanRot.setDuration(5200);
        cyanRot.setRepeatCount(ValueAnimator.INFINITE);
        cyanRot.setRepeatMode(ValueAnimator.REVERSE);

        AnimatorSet cyanSet = new AnimatorSet();
        cyanSet.playTogether(cyanShiftX, cyanShiftY, cyanRot);
        bgCyan.setTag(cyanSet);
        cyanSet.start();
    }

    public static void stopSwayAnimation(View backgroundView) {
        if (backgroundView == null) {
            return;
        }

        Object tag = backgroundView.getTag();
        if (tag instanceof AnimatorSet) {
            ((AnimatorSet) tag).cancel();
            backgroundView.setTag(null);
        }

        backgroundView.clearAnimation();
        backgroundView.animate().cancel();
        backgroundView.setTranslationX(0f);
        backgroundView.setTranslationY(0f);
        backgroundView.setScaleX(1.0f);
        backgroundView.setScaleY(1.0f);
        backgroundView.setRotation(0f);
        backgroundView.setAlpha(1.0f);

        // Wenn es bg_red ist, komplett ausblenden (kein roter Filter-Layer)
        if (backgroundView.getId() == R.id.bg_red || backgroundView.getId() == R.id.dialog_bg_red) {
            backgroundView.setVisibility(View.GONE);
        }

        // Wenn es bg_cyan ist, den Tint entfernen, damit das Originalbild normalfarbig erscheint
        if (backgroundView instanceof ImageView) {
            if (backgroundView.getId() == R.id.bg_cyan || backgroundView.getId() == R.id.dialog_bg_cyan) {
                ((ImageView) backgroundView).setImageTintList(null);
            }
        }
    }

    public static void startLogoFloatingAnimation(View logoView) {
        if (logoView == null) {
            return;
        }

        // Sanftes Links-Rechts-Schweben
        ObjectAnimator moveX = ObjectAnimator.ofFloat(logoView, "translationX", -30f, 30f);
        moveX.setDuration(2400); // 2,4 Sekunden
        moveX.setRepeatCount(ValueAnimator.INFINITE);
        moveX.setRepeatMode(ValueAnimator.REVERSE);
        moveX.setInterpolator(new AccelerateDecelerateInterpolator());

        // Leichtes Hoch-Runter-Schweben für realistisches Mücken-Fluggefühl
        ObjectAnimator moveY = ObjectAnimator.ofFloat(logoView, "translationY", -10f, 10f);
        moveY.setDuration(1800);
        moveY.setRepeatCount(ValueAnimator.INFINITE);
        moveY.setRepeatMode(ValueAnimator.REVERSE);
        moveY.setInterpolator(new AccelerateDecelerateInterpolator());

        // Leichtes Neigen/Kippen der Mücke beim Fliegen
        ObjectAnimator rotate = ObjectAnimator.ofFloat(logoView, "rotation", 3.25f, -80f);
        rotate.setDuration(2100);
        rotate.setRepeatCount(ValueAnimator.INFINITE);
        rotate.setRepeatMode(ValueAnimator.REVERSE);

        AnimatorSet set = new AnimatorSet();
        set.playTogether(moveX, moveY, rotate);
        set.start();
    }

    public static void applyGlowPulseAnimation(View view) {
        if (view == null) {
            return;
        }
        ObjectAnimator scaleX = ObjectAnimator.ofFloat(view, "scaleX", 1.0f, 1.25f, 1.0f);
        ObjectAnimator scaleY = ObjectAnimator.ofFloat(view, "scaleY", 1.0f, 1.25f, 1.0f);

        scaleX.setDuration(700); // 0,7 Sekunden pro Puls-Zyklus
        scaleY.setDuration(700);

        scaleX.setRepeatCount(ValueAnimator.INFINITE);
        scaleY.setRepeatCount(ValueAnimator.INFINITE);

        AnimatorSet set = new AnimatorSet();
        set.playTogether(scaleX, scaleY);
        set.start();
        cancelOnDetach(view, set);
    }

    // Beendet eine (endlose) Animation, sobald die View vom Spielfeld entfernt wird.
    // Ohne diesen Schritt laufen die Animatoren entfernter Insekten unsichtbar weiter.
    public static void cancelOnDetach(View view, Animator animator) {
        if (view == null || animator == null) {
            return;
        }
        view.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
                v.removeOnAttachStateChangeListener(this);
                animator.cancel();
            }
        });
    }

    public static void applyBackgroundEffect(android.app.Activity activity) {
        if (activity == null) return;
        View bgRed = activity.findViewById(R.id.bg_red);
        View bgCyan = activity.findViewById(R.id.bg_cyan);
        android.content.SharedPreferences prefs = activity.getSharedPreferences("SettingsPrefs", android.content.Context.MODE_PRIVATE);
        if (prefs.getBoolean("background_effect_enabled", true)) {
            startPrismChromaticAberration(bgRed, bgCyan);
        } else {
            stopSwayAnimation(bgRed);
            stopSwayAnimation(bgCyan);
        }
    }

    public static void applyDialogBackgroundEffect(android.app.Activity activity) {
        if (activity == null) return;
        View bgRed = activity.findViewById(R.id.dialog_bg_red);
        View bgCyan = activity.findViewById(R.id.dialog_bg_cyan);
        android.content.SharedPreferences prefs = activity.getSharedPreferences("SettingsPrefs", android.content.Context.MODE_PRIVATE);
        if (prefs.getBoolean("background_effect_enabled", true)) {
            startPrismChromaticAberration(bgRed, bgCyan);
        } else {
            stopSwayAnimation(bgRed);
            stopSwayAnimation(bgCyan);
        }
    }
}

package com.example.mueckenfangspiel;

import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PixelFormat;
import android.graphics.Rect;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.view.View;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;

public class MultiplierLightningDrawable extends Drawable {
    private int tier = 1;
    private boolean isOvercharging = false;

    private float customRingCenterX = -1f;
    private float customRingCenterY = -1f;
    private float customRingRadius = -1f;
    private float customTextCenterX = -1f;
    private float customTextCenterY = -1f;

    private final Paint outerGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint innerCorePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Random rand = new Random();

    private long lastGenTime = 0;
    private static final long INTERVAL_MS = 120L; // Schnelleres, flüssigeres Pulsieren für echtes Flammenspiel
    private final List<Path> cachedPaths = new ArrayList<>();
    private final float[] hsvValues = new float[3]; // Wiederverwendbares Array

    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable pulseRunnable = new Runnable() {
        @Override
        public void run() {
            if (tier >= 2) {
                invalidateSelf();
                handler.postDelayed(this, INTERVAL_MS);
            }
        }
    };

    public MultiplierLightningDrawable() {
        outerGlowPaint.setStyle(Paint.Style.STROKE);
        outerGlowPaint.setStrokeWidth(4.0f);
        outerGlowPaint.setStrokeCap(Paint.Cap.ROUND);
        outerGlowPaint.setStrokeJoin(Paint.Join.ROUND); // Weichere, organische Biegungen statt harter Ecken

        innerCorePaint.setStyle(Paint.Style.STROKE);
        innerCorePaint.setStrokeWidth(1.2f);
        innerCorePaint.setStrokeCap(Paint.Cap.ROUND);
        innerCorePaint.setStrokeJoin(Paint.Join.ROUND);
        innerCorePaint.setColor(Color.WHITE);
    }

    public void setMultiplierState(int tier, boolean isOvercharging) {
        if (this.tier != tier || this.isOvercharging != isOvercharging) {
            this.tier = tier;
            this.isOvercharging = isOvercharging;
            cachedPaths.clear();

            handler.removeCallbacks(pulseRunnable);
            if (tier >= 2) {
                handler.post(pulseRunnable);
            }
            invalidateSelf();
        }
    }

    public void setRingMetrics(float cx, float cy, float radius) {
        this.customRingCenterX = cx;
        this.customRingCenterY = cy;
        this.customRingRadius = radius;
        invalidateSelf();
    }

    public void setTextMetrics(float cx, float cy) {
        this.customTextCenterX = cx;
        this.customTextCenterY = cy;
        invalidateSelf();
    }

    @Override
    protected void onBoundsChange(@NonNull Rect bounds) {
        super.onBoundsChange(bounds);
        cachedPaths.clear();
    }

    @Override
    public void draw(@NonNull Canvas canvas) {
        if (getCallback() instanceof View) {
            android.content.Context ctx = ((View) getCallback()).getContext();
            android.content.SharedPreferences prefs = ctx.getSharedPreferences("SettingsPrefs", Context.MODE_PRIVATE);
            if (!prefs.getBoolean("gfx_lightning", true)) {
                return;
            }
        }
        if (tier <= 1) {
            return; // Bei Stufe x1 bleibt das Drawable ruhig
        }

        Rect bounds = getBounds();
        int width = bounds.width();
        int height = bounds.height();
        if (width <= 0 || height <= 0) {
            return;
        }

        // Farbe je nach Stufe / Overcharge
        int glowColor;
        if (isOvercharging) {
            hsvValues[0] = (System.currentTimeMillis() % 1500) * (360f / 1500f);
            hsvValues[1] = 1f;
            hsvValues[2] = 1f;
            glowColor = Color.HSVToColor(hsvValues);
        } else if (tier >= 8) {
            glowColor = Color.parseColor("#FFD700"); // Gold
        } else if (tier >= 5) {
            glowColor = Color.parseColor("#FF9800"); // Orange
        } else {
            glowColor = Color.parseColor("#00E5FF"); // Cyan
        }

        outerGlowPaint.setColor(glowColor);

        long now = System.currentTimeMillis();
        if (cachedPaths.isEmpty() || now - lastGenTime >= INTERVAL_MS) {
            lastGenTime = now;
            cachedPaths.clear();

            // 1. Text-Zone (linke Seite): Fließende, geschwungene Plasma-Blitze unter dem Text
            float textCenterX = (customTextCenterX >= 0) ? customTextCenterX : (width * 0.28f);
            float textCenterY = (customTextCenterY >= 0) ? customTextCenterY : (height * 0.55f);
            int textArcs = Math.min(3, tier / 2);
            for (int i = 0; i < textArcs; i++) {
                float startX = textCenterX + (rand.nextFloat() - 0.5f) * (width * 0.3f);
                float startY = textCenterY + (rand.nextFloat() - 0.5f) * (height * 0.3f);
                float endX = startX + (rand.nextFloat() - 0.5f) * 18f;
                float endY = startY + (rand.nextFloat() - 0.5f) * 12f;

                Path path = new Path();
                generateSmoothPlasmaPath(path, startX, startY, endX, endY, 4);
                cachedPaths.add(path);
            }

            // 2. Ring-Zone (rechte Seite): Symmetrisch kreiselnde, geschwungene Bogen-Blitze exakt um den Fortschrittskreis
            float ringCenterX = (customRingCenterX >= 0) ? customRingCenterX : (width * 0.75f);
            float ringCenterY = (customRingCenterY >= 0) ? customRingCenterY : (height * 0.5f);
            float ringRadius = (customRingRadius > 0) ? customRingRadius : (height * 0.42f);

            int ringArcs = Math.min(6, tier);
            for (int i = 0; i < ringArcs; i++) {
                float angle1 = rand.nextFloat() * (float) (2 * Math.PI);
                float angle2 = angle1 + (0.35f + rand.nextFloat() * 0.45f);

                Path path = new Path();
                int steps = 6;
                boolean first = true;
                for (int s = 0; s <= steps; s++) {
                    float t = (float) s / steps;
                    float angle = angle1 + (angle2 - angle1) * t;
                    // Organischer, fließender Radius-Versatz für echte flammende Plasmabögen
                    float r = ringRadius + (rand.nextFloat() - 0.5f) * 5f;
                    float px = ringCenterX + (float) Math.cos(angle) * r;
                    float py = ringCenterY + (float) Math.sin(angle) * r;

                    if (first) {
                        path.moveTo(px, py);
                        first = false;
                    } else {
                        path.lineTo(px, py);
                    }
                }
                cachedPaths.add(path);
            }
        }

        for (Path path : cachedPaths) {
            outerGlowPaint.setAlpha(220);
            canvas.drawPath(path, outerGlowPaint);
            canvas.drawPath(path, innerCorePaint);
        }
    }

    // Generator für geschwungene, organische Plasma-Linien mit weichen Biegungen
    private void generateSmoothPlasmaPath(Path path, float x1, float y1, float x2, float y2, int segments) {
        path.moveTo(x1, y1);
        float prevX = x1;
        float prevY = y1;

        for (int s = 1; s <= segments; s++) {
            float t = (float) s / segments;
            float targetX = x1 + (x2 - x1) * t;
            float targetY = y1 + (y2 - y1) * t;

            // Natürlicher, wellenförmiger Versatz für geschwungene Blitze
            float cx = (prevX + targetX) / 2f + (rand.nextFloat() - 0.5f) * 10f;
            float cy = (prevY + targetY) / 2f + (rand.nextFloat() - 0.5f) * 10f;

            path.quadTo(cx, cy, targetX, targetY);
            prevX = targetX;
            prevY = targetY;
        }
    }

    @Override
    public void setAlpha(int alpha) {
        outerGlowPaint.setAlpha(alpha);
        innerCorePaint.setAlpha(alpha);
    }

    @Override
    public void setColorFilter(@Nullable ColorFilter colorFilter) {
        outerGlowPaint.setColorFilter(colorFilter);
        innerCorePaint.setColorFilter(colorFilter);
    }

    @Override
    public int getOpacity() {
        return PixelFormat.TRANSLUCENT;
    }
}

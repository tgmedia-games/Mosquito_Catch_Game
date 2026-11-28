package com.example.mueckenfangspiel;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.util.AttributeSet;
import android.view.View;
import android.view.animation.LinearInterpolator;

import androidx.annotation.Nullable;

public class AnimatedBorderView extends View {
    private Paint paint;
    private Paint innerPaint; // Dünner weißer Kern für In-Depth Glanzeffekt
    private Path path;
    private float phase = 0f;
    private ValueAnimator animator;


    public AnimatedBorderView(Context context) {
        super(context);
        init();
    }

    public AnimatedBorderView(Context context, @Nullable AttributeSet attrs) {
        super(context, attrs);
        init();
    }

    public AnimatedBorderView(Context context, @Nullable AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
        init();
    }

    private void init() {
        setClickable(false);
        setFocusable(false);

        paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        paint.setStyle(Paint.Style.STROKE);
        paint.setStrokeWidth(28f);
        paint.setColor(Color.parseColor("#9C27B0")); // Schönes, kräftiges Lila
        paint.setStrokeCap(Paint.Cap.ROUND);
        paint.setStrokeJoin(Paint.Join.ROUND);

        // Weißer, dünner Glanz-Kern (In-Depth Highlight)
        innerPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        innerPaint.setStyle(Paint.Style.STROKE);
        innerPaint.setStrokeWidth(4f);
        innerPaint.setColor(Color.parseColor("#E0FFFFFF")); // Strahlendes Weiß mit leichter Weichheit
        innerPaint.setStrokeCap(Paint.Cap.ROUND);
        innerPaint.setStrokeJoin(Paint.Join.ROUND);

        path = new Path();

        // Animation nur zur Laufzeit auf dem Gerät starten, nicht im Editor
        if (isInEditMode()) {
            return;
        }

        // Endlos animierte Wellenbewegung (Phasenverschiebung)
        animator = ValueAnimator.ofFloat(0f, (float) (2 * Math.PI));
        animator.setDuration(3000);
        animator.setRepeatCount(ValueAnimator.INFINITE);
        animator.setInterpolator(new LinearInterpolator());
        animator.addUpdateListener(animation -> {
            phase = (float) animation.getAnimatedValue();
            invalidate();
        });
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        if (animator != null && !animator.isRunning()) {
            animator.start();
        }
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        if (animator != null) {
            animator.cancel();
        }
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        int w = getWidth();
        int h = getHeight();
        if (w <= 0 || h <= 0) {
            return;
        }
        path.reset();
        float margin = 8f; // Abstand zum absoluten Displayrand
        float amp = 7f; // Wellenamplitude (wie stark es schwingt)
        float freq = 0.04f; // Wellenfrequenz

        // Obere Kante (links nach rechts)
        path.moveTo(margin, margin + (float) Math.sin(phase) * amp);
        for (float x = margin; x <= w - margin; x += 12f) {
            float y = margin + (float) Math.sin(x * freq + phase) * amp;
            path.lineTo(x, y);
        }

        // Rechte Kante (oben nach unten)
        for (float y = margin; y <= h - margin; y += 12f) {
            float x = (w - margin) + (float) Math.cos(y * freq + phase) * amp;
            path.lineTo(x, y);
        }

        // Untere Kante (rechts nach links)
        for (float x = w - margin; x >= margin; x -= 12f) {
            float y = (h - margin) + (float) Math.sin(x * freq + phase) * amp;
            path.lineTo(x, y);
        }

        // Linke Kante (unten nach oben)
        for (float y = h - margin; y >= margin; y -= 12f) {
            float x = margin + (float) Math.cos(y * freq + phase) * amp;
            path.lineTo(x, y);
        }

        path.close();
        canvas.drawPath(path, paint); // Dicker Lila Außenstreifen
        canvas.drawPath(path, innerPaint); // Dpnner weißer In-Depth Glanzstreifen
    }
}
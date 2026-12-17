package com.example.mueckenfangspiel;

import android.annotation.SuppressLint;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.view.MotionEvent;
import android.view.View;

import java.util.ArrayList;
import java.util.List;

@SuppressLint("ViewConstructor")
public class SwipeTrailOverlayView extends View {
    private final GameActivity activity;
    private final List<PointFTime> points = new ArrayList<>();
    private final Paint trailPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path trailPath = new Path(); // Wiederverwendbares Instanzobjekt

    private float lastX = -1f, lastY = -1f;
    private int activePointerId = MotionEvent.INVALID_POINTER_ID;

    public static class PointFTime {
        float x, y;
        long time;
        PointFTime(float x, float y, long time) {
            this.x = x;
            this.y = y;
            this.time = time;
        }
    }

    public SwipeTrailOverlayView(GameActivity activity) {
        super(activity);
        this.activity = activity;

        trailPaint.setStyle(Paint.Style.STROKE);
        trailPaint.setStrokeCap(Paint.Cap.ROUND);
        trailPaint.setStrokeJoin(Paint.Join.ROUND);
        trailPaint.setColor(Color.parseColor("#00E5FF")); // Neon-Cyan

        glowPaint.setStyle(Paint.Style.STROKE);
        glowPaint.setStrokeCap(Paint.Cap.ROUND);
        glowPaint.setStrokeJoin(Paint.Join.ROUND);
        glowPaint.setColor(Color.parseColor("#8000FFFF"));
        glowPaint.setShadowLayer(8f, 0f, 0f, Color.CYAN);
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    public boolean onTouchEvent(MotionEvent event) {
        if (activity.isGameOver() || activity.isPaused() || activity.isCountdownActive()
                || activity.isManualDragDebugEnabled()) {
            return false;
        }

        int action = event.getActionMasked();

        switch (action) {
            case MotionEvent.ACTION_DOWN: {
                if (getParent() != null) {
                    getParent().requestDisallowInterceptTouchEvent(true);
                }
                activePointerId = event.getPointerId(0);
                float x = event.getX();
                float y = event.getY();
                lastX = x;
                lastY = y;
                activity.onSwipeStart();
                synchronized (points) {
                    points.clear();
                    points.add(new PointFTime(x, y, System.currentTimeMillis()));
                }
                invalidate();
                return true;
            }

            case MotionEvent.ACTION_POINTER_DOWN:
                return true;

            case MotionEvent.ACTION_MOVE: {
                int pointerIndex = event.findPointerIndex(activePointerId);
                if (pointerIndex < 0) {
                    pointerIndex = 0;
                    activePointerId = event.getPointerId(0);
                }

                long now = System.currentTimeMillis();
                int historySize = event.getHistorySize();
                for (int h = 0; h < historySize; h++) {
                    float hx = event.getHistoricalX(pointerIndex, h);
                    float hy = event.getHistoricalY(pointerIndex, h);
                    synchronized (points) {
                        points.add(new PointFTime(hx, hy, now));
                    }
                    if (lastX >= 0f && lastY >= 0f) {
                        activity.onSwipeMove(lastX, lastY, hx, hy);
                    }
                    lastX = hx;
                    lastY = hy;
                }

                float x = event.getX(pointerIndex);
                float y = event.getY(pointerIndex);
                synchronized (points) {
                    points.add(new PointFTime(x, y, now));
                }
                if (lastX >= 0f && lastY >= 0f) {
                    activity.onSwipeMove(lastX, lastY, x, y);
                }
                lastX = x;
                lastY = y;
                invalidate();
                return true;
            }

            case MotionEvent.ACTION_POINTER_UP: {
                int pointerIndex = event.getActionIndex();
                int pointerId = event.getPointerId(pointerIndex);
                if (pointerId == activePointerId) {
                    int newIndex = (pointerIndex == 0) ? 1 : 0;
                    if (newIndex < event.getPointerCount()) {
                        activePointerId = event.getPointerId(newIndex);
                        lastX = event.getX(newIndex);
                        lastY = event.getY(newIndex);
                    }
                }
                return true;
            }

            case MotionEvent.ACTION_UP: {
                int pointerIndex = event.findPointerIndex(activePointerId);
                if (pointerIndex >= 0 && lastX >= 0f && lastY >= 0f) {
                    float x = event.getX(pointerIndex);
                    float y = event.getY(pointerIndex);
                    if (x != lastX || y != lastY) {
                        activity.onSwipeMove(lastX, lastY, x, y);
                    }
                }
                activity.onSwipeUp();
                activePointerId = MotionEvent.INVALID_POINTER_ID;
                lastX = -1f;
                lastY = -1f;
                synchronized (points) {
                    points.clear();
                }
                invalidate();
                return true;
            }

            case MotionEvent.ACTION_CANCEL:
                activity.onSwipeUp();
                activePointerId = MotionEvent.INVALID_POINTER_ID;
                lastX = -1f;
                lastY = -1f;
                synchronized (points) {
                    points.clear();
                }
                invalidate();
                return true;
        }
        return super.onTouchEvent(event);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        long now = System.currentTimeMillis();

        synchronized (points) {
            points.removeIf(p -> now - p.time > 200L); // Verblasst nach 200ms
            if (points.size() < 2) return;

            trailPath.rewind(); // Pfad zurücksetzen statt neu zuweisen
            boolean first = true;
            for (PointFTime p : points) {
                if (first) {
                    trailPath.moveTo(p.x, p.y);
                    first = false;
                } else {
                    trailPath.lineTo(p.x, p.y);
                }
            }

            glowPaint.setStrokeWidth(12f);
            trailPaint.setStrokeWidth(5f);

            canvas.drawPath(trailPath, glowPaint);
            canvas.drawPath(trailPath, trailPaint);
        }

        if (!points.isEmpty()) {
            postInvalidateOnAnimation();
        }
    }
}
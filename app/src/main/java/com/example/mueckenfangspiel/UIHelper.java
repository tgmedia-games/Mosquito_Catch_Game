package com.example.mueckenfangspiel;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;

import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

public class UIHelper {

    public static void enableImmersiveMode(Activity activity) {
        if (activity == null ||activity.getWindow() == null) {
            return;
        }

        WindowCompat.setDecorFitsSystemWindows(activity.getWindow(), false);
        WindowInsetsControllerCompat controller = WindowCompat.getInsetsController(activity.getWindow(), activity.getWindow().getDecorView());
        if (controller != null) {
            // Blendet Status- und Navigationsleiste aus
            controller.hide(WindowInsetsCompat.Type.systemBars());
            // Bei Wisch vom Rand blenden die Leisten nur kurz transparent ein und verschwinden automatisch wieder
            controller.setSystemBarsBehavior(WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE);
        }
    }

    @SuppressLint("ClickableViewAccessibility")
    public static void applyButtonPressEffectRecursive(View view) {
        if (view instanceof ViewGroup) {
            ViewGroup group = (ViewGroup) view;
            for (int i = 0; i < group.getChildCount(); i++) {
                applyButtonPressEffectRecursive(group.getChildAt(i));
            }
        } else if (view instanceof Button || view instanceof ImageButton) {
            view.setOnTouchListener((v, event) -> {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        // Beim Drücken leicht verkleinern (93%)
                        v.animate()
                                .scaleX(0.93f)
                                .scaleY(0.93f)
                                .setDuration(100)
                                .start();
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        // Beim Loslassen zurück auf Originalgröße (100%)
                        v.animate()
                                .scaleX(1.0f)
                                .scaleY(1.0f)
                                .setDuration(150)
                                .start();
                        break;
                }
                return false; // Hier ein false, damit setOnClickListender() weiterhin auslöst
            });
        }
    }

    // Wendet die Animation auf das gesamte Layout der Activity an
    public static void setupGlobalButtonAnimations(Activity activity) {
        if (activity == null) {
            return;
        }
        View root = activity.findViewById(android.R.id.content);
        if (root != null) {
            applyButtonPressEffectRecursive(root);
        }
    }
}

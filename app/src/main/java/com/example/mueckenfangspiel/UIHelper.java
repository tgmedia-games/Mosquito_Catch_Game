package com.example.mueckenfangspiel;

import android.annotation.SuppressLint;
import android.app.Activity;
import android.content.Context;
import android.content.SharedPreferences;
import android.media.AudioAttributes;
import android.media.SoundPool;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.ImageButton;

import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.core.view.WindowInsetsControllerCompat;

public class UIHelper {
    private static SoundPool buttonClickSoundPool;
    private static int soundButtonClickId = 0;

    public static void initButtonClickSoundPool(Context context) {
        if (buttonClickSoundPool == null && context != null) {
            AudioAttributes audioAttributes = new AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_GAME)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .build();
            buttonClickSoundPool = new SoundPool.Builder()
                    .setMaxStreams(5)
                    .setAudioAttributes(audioAttributes)
                    .build();
            soundButtonClickId = buttonClickSoundPool.load(context.getApplicationContext(), R.raw.button_click_sound, 1);
        }
    }

    public static void playButtonClickSound(Context context) {
        if (context == null) {
            return;
        }
        SharedPreferences prefs = context.getSharedPreferences("SettingsPrefs", Context.MODE_PRIVATE);
        if (!prefs.getBoolean("button_click_sound_enabled", true)) {
            return;
        }

        int soundVolInt = prefs.getInt("sound_volume", 100);
        float soundVolume = soundVolInt / 100.0f;
        if (soundVolume <= 0f) {
            return;
        }

        if (buttonClickSoundPool == null) {
            initButtonClickSoundPool(context);
        }

        if (buttonClickSoundPool != null && soundButtonClickId != 0) {
            buttonClickSoundPool.play(soundButtonClickId, soundVolume, soundVolume, 1, 0, 1.0f);
        }
    }

    public static boolean isEnglish(Context context) {
        androidx.core.os.LocaleListCompat locales = androidx.appcompat.app.AppCompatDelegate.getApplicationLocales();
        if (!locales.isEmpty() && locales.get(0) != null) {
            return "en".equalsIgnoreCase(locales.get(0).getLanguage());
        }
        if (context != null && context.getResources() != null && context.getResources().getConfiguration() != null) {
            java.util.Locale locale = context.getResources().getConfiguration().getLocales().get(0);
            if (locale != null) {
                return "en".equalsIgnoreCase(locale.getLanguage());
            }
        }
        return "en".equalsIgnoreCase(java.util.Locale.getDefault().getLanguage());
    }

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
            // System-Standard-Klickton ausschalten, um Überlagerungen zu verhindern
            view.setSoundEffectsEnabled(false);

            view.setOnTouchListener((v, event) -> {
                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        // Eigenen latenzfreien Klicksound abspielen
                        playButtonClickSound(v.getContext());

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

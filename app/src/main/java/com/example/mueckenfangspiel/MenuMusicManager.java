package com.example.mueckenfangspiel;

import android.content.Context;
import android.content.SharedPreferences;
import android.media.MediaPlayer;

public class MenuMusicManager {

    private static MediaPlayer menuMusic;

    // Startet oder setzt die Menü-Musik fort
    public static void startMusic(Context context) {
        SharedPreferences prefs = context.getSharedPreferences("SettingsPrefs", Context.MODE_PRIVATE);
        int musicVolInt = prefs.getInt("music_volume", 100);
        float musicVolume = musicVolInt / 100.0f;

        if (musicVolume > 0f) {
            if (menuMusic == null) {
                menuMusic = MediaPlayer.create(context.getApplicationContext(), R.raw.menu_music);
                if (menuMusic != null) {
                    menuMusic.setLooping(true); // Endlos-Schleife
                    menuMusic.setVolume(musicVolume, musicVolume);
                }
            }
            if (menuMusic != null && !menuMusic.isPlaying()) {
                menuMusic.start();
            }
        }
    }

    // Aktualisiert die Lautstärke der laufenden Menü-Musik in Echtzeit
    public static void updateVolume(Context context) {
        if (menuMusic != null) {
            SharedPreferences prefs = context.getSharedPreferences("SettingsPrefs", Context.MODE_PRIVATE);
            int musicVolInt = prefs.getInt("music_volume", 100);
            float musicVolume = musicVolInt / 100.0f;

            menuMusic.setVolume(musicVolume, musicVolume); // Echtzeit-Aktualisierung

            if (musicVolume <= 0f && menuMusic.isPlaying()) {
                menuMusic.pause();
            } else if (musicVolume > 0f && !menuMusic.isPlaying()) {
                menuMusic.start();
            }
        } else {
            startMusic(context); // Falls sie bisher stumm war und aufgedreht wird
        }
    }

    // Stoppt die Menü-Musik komplett beim Spiel starten
    public static void stopMusic() {
        if (menuMusic != null) {
            if (menuMusic.isPlaying()) {
                menuMusic.stop();
            }
            menuMusic.release();
            menuMusic = null;
        }
    }

    public static void pauseMusic() {
        if (menuMusic != null && menuMusic.isPlaying()) {
            menuMusic.pause();
        }
    }
}

package com.example.mueckenfangspiel;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.Environment;
import android.provider.MediaStore;

import org.json.JSONObject;

import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.Map;

public class AutoBackupManager {
    private static final String FOLDER_NAME = "Mueckenfangspiel";
    private static final String FILE_NAME = "savegame.json";
    private static final String[] PREFS_FILES = {"SettingsPrefs", "HighscorePrefs", "StatsPrefs", "NormalSavePrefs", "NormalSwipeSavePrefs", "EndlessSavePrefs", "EndlessSwipeSavePrefs", "AchievementPrefs"};    public static boolean exportToStream(Context context, OutputStream os) {
        try {
            JSONObject root = new JSONObject();
            for (String name : PREFS_FILES) {
                SharedPreferences sp = context.getSharedPreferences(name, Context.MODE_PRIVATE);
                JSONObject prefObj = new JSONObject();
                for (Map.Entry<String, ?> entry : sp.getAll().entrySet()) {
                    prefObj.put(entry.getKey(), entry.getValue());
                }
                root.put(name, prefObj);
            }
            os.write(root.toString(4).getBytes(StandardCharsets.UTF_8));

            // Backup-Status in SharedPreferences hinterlegen
            SharedPreferences sp = context.getSharedPreferences("SettingsPrefs", Context.MODE_PRIVATE);
            sp.edit()
                    .putLong("last_backup_time", System.currentTimeMillis())
                    .putBoolean("last_backup_success", true)
                    .apply();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    public static boolean importFromStream(Context context, InputStream is) {
        try {
            byte[] buffer = new byte[is.available()];
            is.read(buffer);
            String jsonStr = new String(buffer, StandardCharsets.UTF_8);

            JSONObject root = new JSONObject(jsonStr);
            Iterator<String> keys = root.keys();
            while (keys.hasNext()) {
                String prefsName = keys.next();
                JSONObject prefObj = root.getJSONObject(prefsName);
                SharedPreferences sp = context.getSharedPreferences(prefsName, Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = sp.edit();
                editor.clear();

                Iterator<String> prefKeys = prefObj.keys();
                while (prefKeys.hasNext()) {
                    String key = prefKeys.next();
                    Object val = prefObj.get(key);
                    if (val instanceof Boolean) {
                        editor.putBoolean(key, (Boolean) val);
                    } else if (val instanceof Integer) {
                        editor.putInt(key, (Integer) val);
                    } else if (val instanceof Long) {
                        editor.putLong(key, (Long) val);
                    } else if (val instanceof Float) {
                        editor.putFloat(key, (Float) val);
                    } else if (val instanceof String) {
                        editor.putString(key, (String) val);
                    }
                }
                editor.apply();
            }
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Sichert alle Einstellungen (SharedPreferences) automatisch als JSON im öffentlichen Dokumenten-Ordner
    public static void performAutoBackup(Context context) {
        try {
            ContentResolver resolver = context.getContentResolver();
            Uri targetUri = null;

            // Prüfen, ob die Datei im MediaStore bereits existiert
            Uri collectionUri = MediaStore.Files.getContentUri("external");
            String selection = MediaStore.MediaColumns.DISPLAY_NAME + "=? AND " + MediaStore.MediaColumns.RELATIVE_PATH + "=?";
            String[] selectionArgs = new String[]{FILE_NAME, Environment.DIRECTORY_DOCUMENTS + "/" + FOLDER_NAME + "/"};

            try (Cursor cursor = resolver.query(collectionUri, new String[]{MediaStore.MediaColumns._ID}, selection, selectionArgs, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    long id = cursor.getLong(0);
                    targetUri = Uri.withAppendedPath(collectionUri, String.valueOf(id));
                }
            }

            // Falls nicht vorhanden, neue Mediendatei anlegen
            if (targetUri == null) {
                ContentValues values = new ContentValues();
                values.put(MediaStore.MediaColumns.DISPLAY_NAME, FILE_NAME);
                values.put(MediaStore.MediaColumns.MIME_TYPE, "application/json");
                values.put(MediaStore.MediaColumns.RELATIVE_PATH, Environment.DIRECTORY_DOCUMENTS + "/" + FOLDER_NAME);
                targetUri = resolver.insert(collectionUri, values);
            }

            // JSON in den Stream schreiben
            if (targetUri != null) {
                try (OutputStream os = resolver.openOutputStream(targetUri, "w")) {
                    if (os != null) {
                        exportToStream(context, os);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Prüft, ob lokal keinerlei Spieldaten vorhanden sind (z.B. nach einer Neuinstallation)
    public static boolean isLocalSaveEmpty(Context context) {
        SharedPreferences stats = context.getSharedPreferences("StatsPrefs", Context.MODE_PRIVATE);
        SharedPreferences highscores = context.getSharedPreferences("HighscorePrefs", Context.MODE_PRIVATE);
        int gamesPlayed = stats.getInt("total_games_played", 0);
        int mosquitos = stats.getInt("total_mosquitos_caught", 0);
        return gamesPlayed == 0 && mosquitos == 0 && highscores.getAll().isEmpty();
    }

    // Prüft beim Start, ob ein automatisches Wiederherstellen aus dem Backup-Ordner möglich ist
    public static boolean restoreAutoBackupIfExists(Context context) {
        if (!isLocalSaveEmpty(context)) {
            return false; // Es sind bereits lokale Daten da = kein Wiederherstellen nötig
        }

        try {
            ContentResolver resolver = context.getContentResolver();
            Uri collectionUri = MediaStore.Files.getContentUri("external");
            String selection = MediaStore.MediaColumns.DISPLAY_NAME + "=? AND " + MediaStore.MediaColumns.RELATIVE_PATH + "=?";
            String[] selectionArgs = new String[]{FILE_NAME, Environment.DIRECTORY_DOCUMENTS + "/" + FOLDER_NAME + "/"};

            Uri sourceUri = null;
            try (Cursor cursor = resolver.query(collectionUri, new String[]{MediaStore.MediaColumns._ID}, selection, selectionArgs, null)) {
                if (cursor != null && cursor.moveToFirst()) {
                    long id = cursor.getLong(0);
                    sourceUri = Uri.withAppendedPath(collectionUri, String.valueOf(id));
                }
            }

            if (sourceUri != null) {
                try (InputStream is = resolver.openInputStream(sourceUri)) {
                    if (is != null) {
                        return importFromStream(context, is);
                    }
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
        return false;
    }

    public static boolean hasValidBackup(Context context) {
        SharedPreferences sp = context.getSharedPreferences("SettingsPrefs", Context.MODE_PRIVATE);
        return sp.getBoolean("last_backup_success", false);
    }

    public static long getLastBackupTime(Context context) {
        SharedPreferences sp = context.getSharedPreferences("SettingsPrefs", Context.MODE_PRIVATE);
        return sp.getLong("last_backup_time", 0L);
    }
}

package com.example.mueckenfangspiel;

import android.content.ContentResolver;
import android.content.ContentValues;
import android.content.Context;
import android.content.SharedPreferences;
import android.database.Cursor;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.charset.StandardCharsets;
import java.util.Iterator;
import java.util.Map;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;

public class AutoBackupManager {
    private static final String FOLDER_NAME = "Mueckenfangspiel";
    private static final String FILE_NAME = "savegame.json";
    private static final String[] PREFS_FILES = {"SettingsPrefs", "HighscorePrefs", "StatsPrefs", "NormalSavePrefs", "NormalSwipeSavePrefs", "EndlessSavePrefs", "EndlessSwipeSavePrefs", "AchievementPrefs"};
    private static final String KEY_BACKUP_TIME = "last_backup_time";
    private static final String KEY_BACKUP_SUCCESS = "last_backup_success";
    private static final int MAX_IMPORT_NUMBER = 1000000000; // Lässt Reserve, damit Summen nicht überlaufen
    private static final int MAX_IMPORT_BYTES = 5 * 1024 * 1024; // Ein echter Spielstand ist nur wenige KB groß

    // Ein einzelner Hintergrund-Thread: Backups laufen nacheinander und blockieren nie die Oberfläche
    private static final ExecutorService BACKUP_EXECUTOR = Executors.newSingleThreadExecutor();
    private static final AtomicBoolean backupQueued = new AtomicBoolean(false);

    // Reine Statuswerte des Backups (keine Spieleinstellungen)
    public static boolean isBackupStatusKey(String key) {
        return KEY_BACKUP_TIME.equals(key) || KEY_BACKUP_SUCCESS.equals(key);
    }

    public static boolean exportToStream(Context context, OutputStream os) {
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
                    .putLong(KEY_BACKUP_TIME, System.currentTimeMillis())
                    .putBoolean(KEY_BACKUP_SUCCESS, true)
                    .apply();
            return true;
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    // Liest den Stream vollständig ein (available() liefert nicht zuverlässig die Dateigröße)
    private static byte[] readFully(InputStream is) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        byte[] chunk = new byte[8192];
        int read;
        while ((read = is.read(chunk)) != -1) {
            out.write(chunk, 0, read);
            if (out.size() > MAX_IMPORT_BYTES) {
                throw new IOException("Backup-Datei ist zu groß");
            }
        }
        return out.toByteArray();
    }

    // Prüft einen Wert aus der Backup-Datei auf Typ und Wertebereich. Ein falscher Typ würde das Spiel bei
    // jedem Start abstürzen lassen; null = Wert auslassen, dann gilt der Standardwert.
    private static Object sanitizeValue(String prefsName, String key, Object val) {
        switch (prefsName) {
            case "SettingsPrefs":
                if (KEY_BACKUP_TIME.equals(key)) {
                    return val instanceof Number ? (Object) ((Number) val).longValue() : null;
                }
                if ("target_fps".equals(key)) {
                    return toIntInRange(val, 30, 120);
                }
                if (key.startsWith("vol_") || key.endsWith("_volume") || "vibration_strength".equals(key)) {
                    return toIntInRange(val, 0, 100);
                }
                return val instanceof Boolean ? val : null;
            case "HighscorePrefs":
                if (key.endsWith("_list")) {
                    return val instanceof String && ((String) val).matches("[0-9, ]{0,200}") ? val : null;
                }
                return toIntInRange(val, 0, MAX_IMPORT_NUMBER);
            case "StatsPrefs":
                if (key.startsWith("ach_notified_")) {
                    return val instanceof Boolean ? val : null;
                }
                return toIntInRange(val, 0, MAX_IMPORT_NUMBER);
            case "AchievementPrefs":
                return val instanceof Boolean ? val : toIntInRange(val, 0, MAX_IMPORT_NUMBER);
            default: // Spielstände der Normal- und Endlos-Modi
                if (key.endsWith("_difficulty")) {
                    return val instanceof String && ((String) val).length() <= 50 ? val : null;
                }
                if (key.endsWith("_overcharging")) {
                    return val instanceof Boolean ? val : null;
                }
                if (key.endsWith("_level")) {
                    return toIntInRange(val, 1, 100000);
                }
                return toIntInRange(val, key.endsWith("_target") ? 1 : 0, MAX_IMPORT_NUMBER); // Ziel 0 = Division durch 0
        }
    }

    // Ältere Versionen haben manche Werte als Kommazahl gespeichert, daher jede Zahl annehmen
    private static Integer toIntInRange(Object val, int min, int max) {
        if (!(val instanceof Number)) {
            return null;
        }
        return (int) Math.max(min, Math.min(max, ((Number) val).longValue()));
    }

    public static boolean importFromStream(Context context, InputStream is) {
        try {
            String jsonStr = new String(readFully(is), StandardCharsets.UTF_8);

            JSONObject root = new JSONObject(jsonStr);

            // Erst den Aufbau prüfen, dann schreiben: eine falsche Datei darf den Spielstand nicht halb löschen
            boolean hasKnownData = false;
            for (String name : PREFS_FILES) {
                hasKnownData |= root.has(name);
            }
            if (!hasKnownData) {
                return false;
            }
            Iterator<String> checkKeys = root.keys();
            while (checkKeys.hasNext()) {
                root.getJSONObject(checkKeys.next());
            }

            // Nur die eigenen Dateien des Spiels schreiben, unbekannte Namen werden ignoriert
            for (String prefsName : PREFS_FILES) {
                if (!root.has(prefsName)) {
                    continue;
                }
                JSONObject prefObj = root.getJSONObject(prefsName);
                SharedPreferences sp = context.getSharedPreferences(prefsName, Context.MODE_PRIVATE);
                SharedPreferences.Editor editor = sp.edit();
                editor.clear();

                Iterator<String> prefKeys = prefObj.keys();
                while (prefKeys.hasNext()) {
                    String key = prefKeys.next();
                    Object val = sanitizeValue(prefsName, key, prefObj.get(key));
                    if (val instanceof Boolean) {
                        editor.putBoolean(key, (Boolean) val);
                    } else if (val instanceof Integer) {
                        editor.putInt(key, (Integer) val);
                    } else if (val instanceof Long) {
                        editor.putLong(key, (Long) val);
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
    // Läuft im Hintergrund; mehrere Aufrufe kurz hintereinander werden zu einem Backup zusammengefasst
    public static void performAutoBackup(Context context) {
        Context appContext = context.getApplicationContext();
        if (!backupQueued.compareAndSet(false, true)) {
            return; // Das bereits eingeplante Backup liest ohnehin die neuesten Werte
        }
        BACKUP_EXECUTOR.execute(() -> {
            backupQueued.set(false);
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                writeBackupToMediaStore(appContext);
            } else {
                writeBackupToLegacyFile(appContext);
            }
        });
    }

    // Führt eine Aktion im Hauptthread aus, sobald alle eingeplanten Backups fertig sind
    public static void runAfterPendingBackup(Runnable action) {
        BACKUP_EXECUTOR.execute(() -> new Handler(Looper.getMainLooper()).post(action));
    }

    // Wartet kurz auf ein laufendes Backup, bevor der Prozess beendet wird
    public static void awaitPendingBackup(long timeoutMs) {
        try {
            BACKUP_EXECUTOR.submit(() -> { }).get(timeoutMs, TimeUnit.MILLISECONDS);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Android 7 bis 9: MediaStore kennt dort noch keinen RELATIVE_PATH, daher direkter Dateizugriff
    @SuppressWarnings("deprecation")
    private static File getLegacyBackupFile() {
        File documents = Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOCUMENTS);
        return new File(new File(documents, FOLDER_NAME), FILE_NAME);
    }

    private static void writeBackupToLegacyFile(Context context) {
        File target = getLegacyBackupFile();
        File folder = target.getParentFile();
        if (folder == null || (!folder.isDirectory() && !folder.mkdirs())) {
            return; // Speicher-Berechtigung fehlt oder Speicher nicht verfügbar
        }
        try (OutputStream os = new FileOutputStream(target)) {
            exportToStream(context, os);
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static void writeBackupToMediaStore(Context context) {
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
                try (OutputStream os = resolver.openOutputStream(targetUri, "wt")) {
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

        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            File legacyFile = getLegacyBackupFile();
            if (!legacyFile.canRead()) {
                return false;
            }
            try (InputStream is = new FileInputStream(legacyFile)) {
                return importFromStream(context, is);
            } catch (Exception e) {
                e.printStackTrace();
                return false;
            }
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
        return sp.getBoolean(KEY_BACKUP_SUCCESS, false);
    }

    public static long getLastBackupTime(Context context) {
        SharedPreferences sp = context.getSharedPreferences("SettingsPrefs", Context.MODE_PRIVATE);
        return sp.getLong(KEY_BACKUP_TIME, 0L);
    }
}

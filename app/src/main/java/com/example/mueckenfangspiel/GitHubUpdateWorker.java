package com.example.mueckenfangspiel;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;

import androidx.annotation.NonNull;
import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.work.Worker;
import androidx.work.WorkerParameters;

import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.net.HttpURLConnection;
import java.net.URL;

public class GitHubUpdateWorker extends Worker {

    private static final String GITHUB_REPO = "tgmedia-games/Mosquito_Catch_Game";
    private static final String GITHUB_API_URL = "https://api.github.com/repos/" + GITHUB_REPO + "/releases/latest";
    private static final String GITHUB_RELEASE_PAGE_URL = "https://github.com/" + GITHUB_REPO + "/releases/latest";
    private static final String CHANNEL_ID = "github_update_channel";

    public GitHubUpdateWorker(@NonNull Context context, @NonNull WorkerParameters workerParams) {
        super(context, workerParams);
    }

    @NonNull
    @Override
    public Result doWork() {
        try {
            URL url = new URL(GITHUB_API_URL);
            HttpURLConnection conn = (HttpURLConnection) url.openConnection();
            conn.setRequestMethod("GET");
            conn.setRequestProperty("User-Agent", "Mueckenfangspiel-Android-App");
            conn.setRequestProperty("Accept", "application/vnd.github.v3+json");
            conn.setConnectTimeout(5000);
            conn.setReadTimeout(5000);

            if (conn.getResponseCode() == 200) {
                BufferedReader reader = new BufferedReader(new InputStreamReader(conn.getInputStream()));
                StringBuilder sb = new StringBuilder();
                String line;
                while ((line = reader.readLine()) != null) {
                    sb.append(line);
                }
                reader.close();

                JSONObject releaseJson = new JSONObject(sb.toString());
                String latestVersion = releaseJson.optString("tag_name", "");
                String releaseNotes = releaseJson.optString("body", "");
                String currentVersion = BuildConfig.VERSION_NAME;

                String apkDownloadUrl = null;
                org.json.JSONArray assets = releaseJson.optJSONArray("assets");
                if (assets != null) {
                    for (int i = 0; i < assets.length(); i++) {
                        JSONObject asset = assets.getJSONObject(i);
                        String name = asset.optString("name", "");
                        String downloadUrl = asset.optString("browser_download_url", "");
                        if (name.endsWith(".apk") || downloadUrl.endsWith(".apk")) {
                            apkDownloadUrl = downloadUrl;
                            break;
                        }
                    }
                }

                // Prüfen, ob eine neuere Version existiert
                if (isNewerVersion(latestVersion, currentVersion)) {
                    SharedPreferences prefs = getApplicationContext().getSharedPreferences("SettingsPrefs", Context.MODE_PRIVATE);
                    String lastNotifiedVersion = prefs.getString("notified_github_release_version", "");

                    if (!latestVersion.equalsIgnoreCase(lastNotifiedVersion)) {
                        UpdateManager.showUpdateNotification(getApplicationContext(), latestVersion, releaseNotes, apkDownloadUrl);

                        // Gemeldete Version in SharedPreferences speichern
                        prefs.edit().putString("notified_github_release_version", latestVersion).apply();
                    }
                }
            }
            return Result.success();
        } catch (Exception e) {
            e.printStackTrace();
            return Result.retry();
        }
    }

    private static boolean isNewerVersion(String latestVersion, String currentVersion) {
        if (latestVersion == null || currentVersion == null) {
            return false;
        }
        try {
            String latestClean = latestVersion.trim().toLowerCase(java.util.Locale.ROOT).replaceAll("^v", "");
            String currentClean = currentVersion.trim().toLowerCase(java.util.Locale.ROOT).replaceAll("^v", "");

            String[] latestSplit = latestClean.split("-", 2);
            String[] currentSplit = currentClean.split("-", 2);

            String[] latestParts = latestSplit[0].split("\\.");
            String[] currentParts = currentSplit[0].split("\\.");

            int maxLength = Math.max(latestParts.length, currentParts.length);
            for (int i = 0; i < maxLength; i++) {
                int latestNum = i < latestParts.length ? parseNumber(latestParts[i]) : 0;
                int currentNum = i < currentParts.length ? parseNumber(currentParts[i]) : 0;

                if (latestNum > currentNum) {
                    return true;
                }
                if (latestNum < currentNum) {
                    return false;
                }
            }

            int latestBuild = latestSplit.length > 1 ? parseNumber(latestSplit[1]) : 0;
            int currentBuild = currentSplit.length > 1 ? parseNumber(currentSplit[1]) : 0;

            return latestBuild > currentBuild;
        } catch (Exception e) {
            return false;
        }
    }

    private static int parseNumber(String s) {
        String digits = s.replaceAll("[^0-9]", "");
        return digits.isEmpty() ? 0 : Integer.parseInt(digits);
    }

    private void sendUpdateNotification(String version) {
        Context context = getApplicationContext();

        // Notification Channel für Android 8.0+ erstellen
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, "Github Release Updates", NotificationManager.IMPORTANCE_DEFAULT);
            channel.setDescription("Benachrichtungen über neue Versionen auf GitHub");
            NotificationManager manager = context.getSystemService(NotificationManager.class);
            if (manager != null) {
                manager.createNotificationChannel(channel);
            }
        }

        // Intent zum Öffnen der GitHub-Release-Seite im Browser
        Intent browserIntent = new Intent(Intent.ACTION_VIEW, Uri.parse(GITHUB_RELEASE_PAGE_URL));
        PendingIntent pendingIntent = PendingIntent.getActivity(context, 0, browserIntent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        // Systembenachrichtigung erstellen
        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.mueckeicon)
                .setContentTitle("\uD83D\uDE80 Neues Mückenfangspiel Update (" + version + ")")
                .setContentText("Eine neue Version steht bereit! Tippen zum Herunterladen.")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        // Benachrichtigung absenden (prüft Berechtigung ab Android 13+)
        NotificationManagerCompat managerCompat = NotificationManagerCompat.from(context);
        try {
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
                managerCompat.notify(2002, builder.build());
            }
        } catch (SecurityException e) {
            e.printStackTrace();
        }
    }

}

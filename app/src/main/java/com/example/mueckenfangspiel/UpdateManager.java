package com.example.mueckenfangspiel;

import android.Manifest;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.DownloadManager;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.IntentFilter;
import android.content.pm.PackageInfo;
import android.content.pm.PackageManager;
import android.net.Uri;
import android.os.Build;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.Settings;
import android.widget.Toast;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.Arrays;
import java.util.HashSet;

public class UpdateManager {
    private static final String GITHUB_REPO = "tgmedia-games/Mosquito_Catch_Game";
    private static final String GITHUB_API_URL = "https://api.github.com/repos/" + GITHUB_REPO + "/releases/latest";

    public static void checkForUpdates(Activity activity) {
        checkForUpdates(activity, false);
    }
    public static void checkForUpdates(Activity activity, boolean isManualCheck) {
        if (isManualCheck) {
            Toast.makeText(activity, activity.getString(R.string.update_checking), Toast.LENGTH_SHORT).show();
        }
        new Thread(() -> {
            try {
                URL url = new URL(GITHUB_API_URL);
                HttpURLConnection conn = (HttpURLConnection) url.openConnection();
                conn.setRequestMethod("GET");
                conn.setRequestProperty("User-Agent", "Mueckenfangspiel-Android-App");
                conn.setRequestProperty("Accept", "application/vnd.github.v3+json");
                conn.setConnectTimeout(5000);
                conn.setReadTimeout(5000);

                int responseCode = conn.getResponseCode();
                if (responseCode == 200) {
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

                    // Suche nach der .apk Download-URL in den Release Assets
                    String apkDownloadUrl = null;
                    JSONArray assets = releaseJson.optJSONArray("assets");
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

                    // Versionsvergleich durchführen
                    String currentVersion = BuildConfig.VERSION_NAME;
                    if (isNewerVersion(latestVersion, currentVersion) && apkDownloadUrl != null) {
                        String finalApkUrl = apkDownloadUrl;
                        new Handler(Looper.getMainLooper()).post(() -> {
                            if (isManualCheck) {
                                showUpdateDialog(activity, latestVersion, releaseNotes, finalApkUrl);
                            } else {
                                showUpdateNotification(activity, latestVersion);
                            }
                        });
                    } else if (isManualCheck) {
                        // Feedback bei manueller Prüfung, wenn bereits neueste Version installiert ist
                        new Handler(Looper.getMainLooper()).post(() ->
                                Toast.makeText(activity, activity.getString(R.string.update_up_to_date, currentVersion), Toast.LENGTH_SHORT).show());
                    }
                } else if (isManualCheck) {
                    int code = responseCode;
                    new Handler(Looper.getMainLooper()).post(() ->
                            Toast.makeText(activity, activity.getString(R.string.update_error_http, code), Toast.LENGTH_SHORT).show());
                }
            } catch (Exception e) {
                // Bei Netzwerkfehlern oder fehlendem Repo geräuschlos abbrechen
                e.printStackTrace();
                if (isManualCheck) {
                    new Handler(Looper.getMainLooper()).post(() ->
                            Toast.makeText(activity, activity.getString(R.string.update_error_network), Toast.LENGTH_SHORT).show());
                }
            }
        }).start();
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

                if (latestNum > currentNum) return true;
                if (latestNum < currentNum) return false;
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

    private static void showUpdateDialog(Activity activity, String version, String notes, String apkUrl) {
        if (activity.isFinishing() || activity.isDestroyed()) {
            return;
        }
        String notesText = (notes == null || notes.trim().isEmpty()) ? activity.getString(R.string.update_dialog_default_notes) : notes;
        String dialogMsg = activity.getString(R.string.update_dialog_message, notesText);

        new AlertDialog.Builder(activity)
                .setTitle(activity.getString(R.string.update_dialog_title, version))
                .setMessage(dialogMsg)
                .setPositiveButton(activity.getString(R.string.update_dialog_btn_now), (dialog, which) -> downloadAndInstallApk(activity, apkUrl, version))
                .setNegativeButton(activity.getString(R.string.update_dialog_btn_later), null)
                .show();
    }

    private static final String CHANNEL_ID = "update_channel";

    public static void showUpdateNotification(Context context, String version) {
        // Notification Channel für Android 8.0+ erstellen
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            NotificationChannel channel = new NotificationChannel(CHANNEL_ID, "App Updates", NotificationManager.IMPORTANCE_DEFAULT);
            channel.setDescription("Benachrichtigungen über neue App-Versionen des Mückenfangspiels");
            NotificationManager notificationManager = context.getSystemService(NotificationManager.class);
            if (notificationManager != null) {
                notificationManager.createNotificationChannel(channel);
            }
        }

        // Intent beim Klick auf die Benachrichtigung (öffnet MainActivity und triggert den Update-Dialog)
        Intent intent = new Intent(context, MainActivity.class);
        intent.putExtra("show_update_dialog", true);
        intent.setFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP | Intent.FLAG_ACTIVITY_NEW_TASK);
        PendingIntent pendingIntent = PendingIntent.getActivity(context, 1001, intent, PendingIntent.FLAG_UPDATE_CURRENT | PendingIntent.FLAG_IMMUTABLE);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, CHANNEL_ID)
                .setSmallIcon(R.drawable.mueckeicon) // Nutzt das Mückenicon
                .setContentTitle("\uD83D\uDE80 Update verfügbar (" + version + ")")
                .setContentText("Eine neue Version des Mückenfangspiels ist da! Tippen zum Installieren.")
                .setPriority(NotificationCompat.PRIORITY_DEFAULT)
                .setContentIntent(pendingIntent)
                .setAutoCancel(true);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);
        try {
            // Ab Android 13 (API 33) wird POST_NOTIFICATIONS geprüft
            if (Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU || context.checkSelfPermission(Manifest.permission.POST_NOTIFICATIONS) == PackageManager.PERMISSION_GRANTED) {
                notificationManager.notify(1001, builder.build());
            }
        } catch (SecurityException e) {
            e.printStackTrace();
        }
    }

    private static void downloadAndInstallApk(Activity activity, String apkUrl, String version) {
        if (!isTrustedApkUrl(apkUrl)) {
            showUpdateRejected(activity);
            return;
        }
        File downloadDir = activity.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
        String safeVersion = version.replaceAll("[^A-Za-z0-9._-]", "_");
        File apkFile = new File(downloadDir, "Mueckenfangspiel_" + safeVersion + ".apk");

        if (apkFile.exists()) {
            apkFile.delete(); // Vorherige Instanz löschen
        }

        DownloadManager.Request request = new DownloadManager.Request(Uri.parse(apkUrl));
        request.setTitle(activity.getString(R.string.update_download_title, version));
        request.setDescription(activity.getString(R.string.update_download_description));
        request.setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED);
        request.setDestinationUri(Uri.fromFile(apkFile));

        DownloadManager dm = (DownloadManager) activity.getSystemService(Context.DOWNLOAD_SERVICE);
        long downloadId = dm.enqueue(request);

        // Receiver startet automatisch die Installation nach abgeschlossenem Download
        BroadcastReceiver onComplete = new BroadcastReceiver() {
            @Override
            public void onReceive(Context context, Intent intent) {
                long id = intent.getLongExtra(DownloadManager.EXTRA_DOWNLOAD_ID, -1);
                if (id == downloadId) {
                    try {
                        activity.unregisterReceiver(this);
                    } catch (Exception ignored) {}
                    verifyAndInstallApk(activity, apkFile);
                }
            }
        };

        ContextCompat.registerReceiver(activity, onComplete, new IntentFilter(DownloadManager.ACTION_DOWNLOAD_COMPLETE), ContextCompat.RECEIVER_EXPORTED);
    }

    // Nur APKs aus den Releases des eigenen GitHub-Repositorys zulassen
    private static boolean isTrustedApkUrl(String apkUrl) {
        if (apkUrl == null) {
            return false;
        }
        Uri uri = Uri.parse(apkUrl);
        String path = uri.getPath();
        return "https".equalsIgnoreCase(uri.getScheme())
                && "github.com".equalsIgnoreCase(uri.getAuthority())
                && path != null
                && path.startsWith("/" + GITHUB_REPO + "/releases/download/")
                && !path.contains("..");
    }

    // Kopiert die APK in den privaten App-Speicher (dort kann sie keine andere App austauschen),
    // prüft sie und startet erst danach die Installation
    private static void verifyAndInstallApk(Activity activity, File downloadedApk) {
        Context appContext = activity.getApplicationContext();
        new Thread(() -> {
            File verifiedApk = new File(new File(appContext.getCacheDir(), "updates"), "update.apk");
            boolean isDownloaded = downloadedApk.exists();
            boolean isGenuine = isDownloaded && copyFile(downloadedApk, verifiedApk) && isGenuineUpdate(appContext, verifiedApk);
            if (!isGenuine) {
                verifiedApk.delete();
                downloadedApk.delete();
            }
            new Handler(Looper.getMainLooper()).post(() -> {
                if (isGenuine) {
                    promptInstallApk(activity, verifiedApk);
                } else if (isDownloaded) {
                    showUpdateRejected(appContext);
                } else {
                    Toast.makeText(appContext, appContext.getString(R.string.update_error_network), Toast.LENGTH_LONG).show();
                }
            });
        }).start();
    }

    private static boolean copyFile(File source, File target) {
        File folder = target.getParentFile();
        if (folder == null || (!folder.isDirectory() && !folder.mkdirs())) {
            return false;
        }
        try (InputStream in = new FileInputStream(source); OutputStream out = new FileOutputStream(target)) {
            byte[] chunk = new byte[65536];
            int read;
            while ((read = in.read(chunk)) != -1) {
                out.write(chunk, 0, read);
            }
            return true;
        } catch (IOException e) {
            e.printStackTrace();
            return false;
        }
    }

    // Echtes Update: gleiches Paket, gleiche Signatur wie die installierte App und keine ältere Version
    @SuppressWarnings("deprecation")
    private static boolean isGenuineUpdate(Context context, File apkFile) {
        try {
            PackageManager pm = context.getPackageManager();
            PackageInfo update = pm.getPackageArchiveInfo(apkFile.getAbsolutePath(), PackageManager.GET_SIGNATURES);
            PackageInfo installed = pm.getPackageInfo(context.getPackageName(), PackageManager.GET_SIGNATURES);
            return update != null
                    && context.getPackageName().equals(update.packageName)
                    && update.versionCode >= installed.versionCode
                    && update.signatures != null && update.signatures.length > 0
                    && installed.signatures != null
                    && new HashSet<>(Arrays.asList(update.signatures)).equals(new HashSet<>(Arrays.asList(installed.signatures)));
        } catch (Exception e) {
            e.printStackTrace();
            return false;
        }
    }

    private static void showUpdateRejected(Context context) {
        Toast.makeText(context, context.getString(R.string.update_error_untrusted), Toast.LENGTH_LONG).show();
    }

    private static void promptInstallApk(Context context, File apkFile) {
        if (context == null || apkFile == null || !apkFile.exists()) {
            return;
        }

        // Auf Android 8.0+ prüfen, ob die Berechtigung für "Unbekannte Apps installieren" erteilt wurde
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            if (!context.getPackageManager().canRequestPackageInstalls()) {
                if (context instanceof Activity) {
                    Activity activity = (Activity) context;
                    if (!activity.isFinishing() && !activity.isDestroyed()) {
                        new AlertDialog.Builder(activity)
                                .setTitle(activity.getString(R.string.update_permission_title))
                                .setMessage(activity.getString(R.string.update_permission_message))
                                .setPositiveButton(activity.getString(R.string.update_permission_btn_settings), (dialog, which) -> {
                                    Intent settingIntent = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES);
                                    settingIntent.setData(Uri.parse("package:" + activity.getPackageName()));
                                    activity.startActivity(settingIntent);
                                })
                                .setNegativeButton(activity.getString(R.string.update_permission_btn_cancel), null)
                                .show();
                    }
                } else {
                    Intent settingIntent = new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES);
                    settingIntent.setData(Uri.parse("package:" + context.getPackageName()));
                    settingIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
                    context.startActivity(settingIntent);
                }
                return;
            }
        }

        // APK über FileProvider an den Android-Installer übergeben
        Uri apkUri = FileProvider.getUriForFile(context, context.getPackageName() + ".fileprovider", apkFile);
        Intent installIntent = new Intent(Intent.ACTION_VIEW);
        installIntent.setDataAndType(apkUri, "application/vnd.android.package-archive");
        installIntent.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION | Intent.FLAG_GRANT_WRITE_URI_PERMISSION);
        installIntent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK);
        context.startActivity(installIntent);
    }
}

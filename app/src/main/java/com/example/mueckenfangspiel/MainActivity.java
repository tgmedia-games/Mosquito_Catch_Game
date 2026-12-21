package com.example.mueckenfangspiel;

import android.Manifest;
import android.app.AlertDialog;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.graphics.Color;
import android.graphics.Typeface;
import android.media.MediaPlayer;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.provider.DocumentsContract;
import android.text.InputType;
import android.text.format.DateFormat;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import androidx.core.graphics.Insets;
import androidx.core.os.LocaleListCompat;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.work.Constraints;
import androidx.work.ExistingPeriodicWorkPolicy;
import androidx.work.NetworkType;
import androidx.work.OneTimeWorkRequest;
import androidx.work.PeriodicWorkRequest;
import androidx.work.WorkManager;

import java.io.InputStream;
import java.util.Date;
import java.util.Locale;
import java.util.Random;
import java.util.concurrent.TimeUnit;

public class MainActivity extends AppCompatActivity {

    private static final int REQUEST_STORAGE = 102;
    private static final String KEY_RESTORE_PROMPT_DONE = "restore_prompt_done";
    private static final String KEY_STORAGE_ASKED = "storage_permission_asked";

    private MediaPlayer menuMusic;
    private ActivityResultLauncher<Intent> restoreLauncher;

    // Entwickler-Modus-Variabel-Deklarationen
    private int devClickCount = 0;
    private long lastDevClickTime = 0;
    private Toast currentToast;

    private void showToast(String message) {
        if (currentToast != null) {
            currentToast.cancel();
        }
        currentToast = Toast.makeText(this, message, Toast.LENGTH_SHORT);
        currentToast.show();
    }

    private void showToast(String deMessage, String enMessage) {
        showToast(UIHelper.isEnglish(this) ? enMessage : deMessage);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Dark-Mode app-weit ausschalten
        AppCompatDelegate.setDefaultNightMode(AppCompatDelegate.MODE_NIGHT_NO);

        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_main);

        restoreLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == RESULT_OK && result.getData() != null && result.getData().getData() != null) {
                restoreFromUri(result.getData().getData());
            }
        });

        checkIntentForUpdate(getIntent());

        // Automatischer Check im Hintergrund beim Start
        UpdateManager.checkForUpdates(this, false);

        // Benachrichtigungs-Berechtigung für Android 13+ anfordern
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (checkSelfPermission(android.Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                requestPermissions(new String[]{Manifest.permission.POST_NOTIFICATIONS}, 101);
            }
        }

        // Regelmäßige Hintergrund-Prüfung alle 6 Stunden planen (nur bei bestehender Internetverbindung)
        Constraints constraints = new Constraints.Builder()
                .setRequiredNetworkType(NetworkType.CONNECTED)
                .build();

        PeriodicWorkRequest periodicWorkRequest = new PeriodicWorkRequest.Builder(GitHubUpdateWorker.class, 6, TimeUnit.HOURS)
                .setConstraints(constraints)
                .build();

        WorkManager.getInstance(this).enqueueUniquePeriodicWork("github_update_check_work", ExistingPeriodicWorkPolicy.KEEP, periodicWorkRequest);

        // Sofort-Test: Löst den Worker einmalig aus
        WorkManager.getInstance(this).enqueue(new OneTimeWorkRequest.Builder(GitHubUpdateWorker.class).build());

        // Manueller Update-Button oben rechts
        Button btnCheckUpdate = findViewById(R.id.btn_check_update);
        if (btnCheckUpdate != null) {
            btnCheckUpdate.setOnClickListener(v -> UpdateManager.checkForUpdates(MainActivity.this, true));
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        updateBackupStatusUi();

        if (AutoBackupManager.restoreAutoBackupIfExists(this)) {
            // Optional: Toast oder Dialog zeigen, dass der Spielstand wiederhergestellt wurde
            showToast("Spielstand aus Backup wiederhergestellt", "Save game restored from backup");
        } else {
            prepareBackupAccess();
        }

        // Mückenlogo im Hauptmenü
        ImageView imgMuecke = findViewById(R.id.imageMuecke);
        if (imgMuecke != null) {
            imgMuecke.setOnClickListener(v -> {
                // Array mit den 4 Buzz-Sound-Ressourcen
                int[] buzzSounds = {R.raw.buzz1, R.raw.buzz2, R.raw.buzz3, R.raw.buzz4};

                // Zufälligen Sound auswählen
                int randomSound = buzzSounds[new Random().nextInt(buzzSounds.length)];

                // Sound abspielen
                MediaPlayer buzzPlayer = MediaPlayer.create(MainActivity.this, randomSound);
                buzzPlayer.setOnCompletionListener(mp -> {
                    mp.release();
                });
                buzzPlayer.start();

                // Toast mit "BUZZ!" anzeigen
                showToast("BUZZ!");
            });
        }
        Background3DHelper.startLogoFloatingAnimation(imgMuecke);

        // Dynamische Versionsnummer aus BuildConfig anzeigen
        TextView txtVersion = findViewById(R.id.text_version);
        if (txtVersion != null) {
            txtVersion.setText(BuildConfig.VERSION_NAME);
            txtVersion.setOnClickListener(v -> {
                long now = System.currentTimeMillis();
                if (now - lastDevClickTime > 2000) {
                    devClickCount = 0; // Zähler bei mehr als 2 Sekunden Pause zurücksetzen
                }
                lastDevClickTime = now;
                devClickCount++;

                SharedPreferences prefs = getSharedPreferences("SettingsPrefs", MODE_PRIVATE);
                boolean isDevEnabled = prefs.getBoolean("dev_mode_enabled", false);

                int remaining = 5 - devClickCount;

                if (isDevEnabled) {
                    if (remaining > 0) {
                        showToast("Entwickler-Modus aktiv. Noch " + remaining + " Klicks zum Deaktivieren",
                                "Developer mode active. " + remaining + " clicks left to disable");
                    } else {
                        prefs.edit().putBoolean("dev_mode_enabled", false).apply();
                        showToast("🔒 Entwickler-Modus deaktiviert", "🔒 Developer mode disabled");
                        devClickCount = 0;
                        recreate(); // Menü aktualisieren
                    }
                } else {
                    if (remaining > 0) {
                        showToast("Du bist noch " + remaining + "-mal vom Entwickler-Modus entfernt",
                                "You are " + remaining + " clicks away from developer mode");
                    } else {
                        prefs.edit().putBoolean("dev_mode_enabled", true).apply();
                        showToast("🎉 Entwickler-Modus freigeschaltet", "🎉 Developer mode unlocked");
                        devClickCount = 0;
                        recreate(); // Menü aktualisieren
                    }
                }
            });
        }


        // Aktualisiert den Hintergrundeffekt basierend auf den Einstellungen
        updateBackgroundEffect();

        // "Spiel starten" Button
        Button btnStart = findViewById(R.id.button);
        btnStart.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, ModeSelectionActivity.class);
            startActivity(intent);
        });

        // "Highscores" Button
        Button btnHighscore = findViewById(R.id.button2);
        btnHighscore.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, HighscoreActivity.class);
            startActivity(intent);
                });

        // "Spiel beenden" Button
        Button btnExit = findViewById(R.id.button3);
        if (btnExit != null) {
            btnExit.setOnClickListener(v -> {
                MenuMusicManager.stopMusic(); // Musik stoppen
                AutoBackupManager.awaitPendingBackup(1000); // Laufendes Backup nicht mittendrin abbrechen
                finishAffinity(); // Anwendung beenden
                System.exit(0); // Anwendung beenden
            });
        }

        // "Einstellungen" Button
        Button btnSettings = findViewById(R.id.button4);
        btnSettings.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, SettingsActivity.class);
            startActivity(intent);
        });


        // "Sprache / Language" Button
        Button btnLanguage = findViewById(R.id.btn_language);
        if (btnLanguage != null) {
            btnLanguage.setOnClickListener(v -> {
                String[] languages = {"Deutsch 🇩🇪", "English 🇺🇸"};

                new AlertDialog.Builder(MainActivity.this)
                        .setTitle(R.string.lang_dialog_title)
                        .setItems(languages, (dialog, which) -> AppCompatDelegate.setApplicationLocales(
                                LocaleListCompat.forLanguageTags(which == 0 ? "de" : "en")
                        ))
                        .show();
            });
        }

        // "Statistik" Button
        Button btnStats = findViewById(R.id.button7);
        if (btnStats != null) {
            btnStats.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, StatsActivity.class);
                startActivity(intent);
            });
        }

        // "Erfolge" Button
        Button btnAchievements = findViewById(R.id.button_achievements);
        if (btnAchievements != null) {
            btnAchievements.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, AchievementsActivity.class);
                startActivity(intent);
            });
        }

        // "Insekten-Lexikon" Button
        Button btnLexicon = findViewById(R.id.button_lexicon);
        if (btnLexicon != null) {
            btnLexicon.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, LexiconActivity.class);
                startActivity(intent);
            });
        }

        // "Tutorial" Button
        Button btnTutorial = findViewById(R.id.button_tutorial);
        if (btnTutorial != null) {
            btnTutorial.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, TutorialActivity.class);
                startActivity(intent);
            });
        }

        // "Changelog" Button
        Button btnChangelog = findViewById(R.id.btn_changelog);
        if (btnChangelog != null) {
            btnChangelog.setOnClickListener(v -> {
                Intent intent = new Intent(MainActivity.this, ChangelogsActivity.class);
                startActivity(intent);
            });
        }
        UIHelper.setupGlobalButtonAnimations(this);

        // Easter-Egg
        View easterEggTrigger = findViewById(R.id.easter_egg_top_right);
        if (easterEggTrigger != null) {
            easterEggTrigger.setOnClickListener(v -> showEasterEggDialog());
        }
    }

    private void updateBackgroundEffect() {
        View bgRed = findViewById(R.id.bg_red);
        View bgCyan = findViewById(R.id.bg_cyan);
        SharedPreferences prefs = getSharedPreferences("SettingsPrefs", MODE_PRIVATE);
        boolean backgroundEffectEnabled = prefs.getBoolean("background_effect_enabled", true);

        if (backgroundEffectEnabled) {
            Background3DHelper.startPrismChromaticAberration(bgRed, bgCyan);
        } else {
            if (bgRed != null) {
                Background3DHelper.stopSwayAnimation(bgRed);
            }
            if (bgCyan != null) {
                Background3DHelper.stopSwayAnimation(bgCyan);
            }
        }
    }

    private void showEasterEggDialog() {
        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setPadding(48,32,48,16);
        layout.setGravity(Gravity.CENTER);

        TextView tvQuestion = new TextView(this);
        tvQuestion.setText("❓");
        tvQuestion.setTextSize(36f);
        layout.addView(tvQuestion);

        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_TEXT);
        // Absichtlich kein setHint()
        layout.addView(input);

        new AlertDialog.Builder(this)
                .setView(layout)
                .setPositiveButton(getString(R.string.easter_egg_submit), (dialog, which) -> {
                    String answer = input.getText().toString().trim().toLowerCase(Locale.ROOT);
                    if ("bug".equals(answer)) {
                        showBuggedEasterEggAnimation();
                    }
                })
                .setNegativeButton(getString(R.string.easter_egg_cancel), null)
                .show();
    }

    private void showBuggedEasterEggAnimation() {
        LinearLayout contentLayout = new LinearLayout(this);
        contentLayout.setOrientation(LinearLayout.VERTICAL);
        contentLayout.setGravity(Gravity.CENTER);
        contentLayout.setPadding(64, 48, 64, 48);

        ImageView imgBug = new ImageView(this);
        imgBug.setImageResource(R.drawable.mueckeicon);
        LinearLayout.LayoutParams imgParams = new LinearLayout.LayoutParams(250, 250);
        imgBug.setLayoutParams(imgParams);
        contentLayout.addView(imgBug);

        TextView tvMessage = new TextView(this);
        tvMessage.setText(getString(R.string.easter_egg_message));
        tvMessage.setTextColor(Color.BLACK);
        tvMessage.setTextSize(22f);
        tvMessage.setTypeface(null, Typeface.BOLD);
        tvMessage.setGravity(Gravity.CENTER);
        tvMessage.setPadding(0, 32, 0, 0);
        contentLayout.addView(tvMessage);

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setView(contentLayout)
                .setCancelable(false)
                .create();

        dialog.show();

        contentLayout.setScaleX(0f);
        contentLayout.setScaleY(0f);
        contentLayout.animate()
                .scaleX(1.0f)
                .scaleY(1.0f)
                .setDuration(500)
                .withEndAction(() -> {
                    new Handler(Looper.getMainLooper()).postDelayed(() -> {
                        dialog.dismiss();
                    }, 2500);
                })
                .start();
    }

    // Android 7 bis 9: Speicher-Berechtigung anfragen. Ab Android 10 darf die App nach einer
    // Neuinstallation ihre alte Backup-Datei nicht mehr selbst öffnen, daher einmalig nachfragen.
    private void prepareBackupAccess() {
        SharedPreferences prefs = getSharedPreferences("SettingsPrefs", MODE_PRIVATE);
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.Q) {
            if (checkSelfPermission(Manifest.permission.WRITE_EXTERNAL_STORAGE) != PackageManager.PERMISSION_GRANTED
                    && !prefs.getBoolean(KEY_STORAGE_ASKED, false)) {
                prefs.edit().putBoolean(KEY_STORAGE_ASKED, true).apply(); // Nur einmal fragen
                requestPermissions(new String[]{Manifest.permission.WRITE_EXTERNAL_STORAGE}, REQUEST_STORAGE);
            }
            return;
        }

        if (!AutoBackupManager.isLocalSaveEmpty(this) || prefs.getBoolean(KEY_RESTORE_PROMPT_DONE, false)) {
            return;
        }
        new AlertDialog.Builder(this)
                .setTitle(R.string.restore_prompt_title)
                .setMessage(R.string.restore_prompt_msg)
                .setPositiveButton(R.string.restore_prompt_choose, (dialog, which) -> {
                    prefs.edit().putBoolean(KEY_RESTORE_PROMPT_DONE, true).apply();
                    openRestoreFilePicker();
                })
                .setNegativeButton(R.string.restore_prompt_skip, (dialog, which) ->
                        prefs.edit().putBoolean(KEY_RESTORE_PROMPT_DONE, true).apply())
                .show();
    }

    private void openRestoreFilePicker() {
        Intent intent = new Intent(Intent.ACTION_OPEN_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/json");
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            // Dateiauswahl direkt im Backup-Ordner öffnen
            intent.putExtra(DocumentsContract.EXTRA_INITIAL_URI, DocumentsContract.buildDocumentUri(
                    "com.android.externalstorage.documents", "primary:Documents/Mueckenfangspiel"));
        }
        try {
            restoreLauncher.launch(intent);
        } catch (android.content.ActivityNotFoundException e) {
            Toast.makeText(this, R.string.backup_import_failed, Toast.LENGTH_LONG).show();
        }
    }

    private void restoreFromUri(Uri uri) {
        boolean restored = false;
        try (InputStream is = getContentResolver().openInputStream(uri)) {
            restored = is != null && AutoBackupManager.importFromStream(this, is);
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (restored) {
            showToast("Spielstand aus Backup wiederhergestellt", "Save game restored from backup");
            recreate();
        } else {
            Toast.makeText(this, R.string.backup_import_failed, Toast.LENGTH_LONG).show();
        }
    }

    @Override
    public void onRequestPermissionsResult(int requestCode, @NonNull String[] permissions, @NonNull int[] grantResults) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults);
        if (requestCode == REQUEST_STORAGE && grantResults.length > 0 && grantResults[0] == PackageManager.PERMISSION_GRANTED
                && AutoBackupManager.restoreAutoBackupIfExists(this)) {
            showToast("Spielstand aus Backup wiederhergestellt", "Save game restored from backup");
            recreate();
        }
    }

    private void updateBackupStatusUi() {
        TextView tvStatus = findViewById(R.id.tv_backup_status);
        if (tvStatus != null) {
            boolean hasBackup = AutoBackupManager.hasValidBackup(this);
            tvStatus.setText(hasBackup ? "☁\uFE0F" : "⚠\uFE0F");

            tvStatus.setOnClickListener(v -> {
                boolean isEn = UIHelper.isEnglish(MainActivity.this);
                if (hasBackup) {
                    long time = AutoBackupManager.getLastBackupTime(this);
                    if (time <= 0) {
                        String msg = isEn ? "No automatic backup created yet" : "Noch kein automatisches Backup erstellt";
                        showToast(msg);
                    } else {
                        String dateStr = DateFormat.format("dd.MM.yyyy HH:mm", new Date(time)).toString();
                        String msg = isEn ? "Savegame successfully backed up (" + dateStr + ")" : "Spielstand erfolgreich gesichert (" + dateStr + ")";
                        showToast(msg);
                    }
                } else {
                    String msg = isEn ? "No automatic backup created yet" : "Noch kein automatisches Backup erstellt";
                    showToast(msg);
                }
            });
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Musik starten/fortsetzen, wenn das Hauptmenü sichtbar ist
        MenuMusicManager.startMusic(this);
        updateBackgroundEffect();
        updateBackupStatusUi();
        // Nach einem Spiel kann das Backup noch laufen: Anzeige danach erneut aktualisieren
        AutoBackupManager.runAfterPendingBackup(() -> {
            if (!isDestroyed()) {
                updateBackupStatusUi();
            }
        });
    }

    @Override
    protected void onPause() {
        super.onPause();
        // Musik stoppen/pausieren, wenn das Hauptmenü nicht sichtbar ist
        MenuMusicManager.pauseMusic();
    }

    @Override
    protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        checkIntentForUpdate(intent);
    }

    private void checkIntentForUpdate(Intent intent) {
        if (intent != null && intent.getBooleanExtra("show_update_dialog", false)) {
            String version = intent.getStringExtra("update_version");
            String notes = intent.getStringExtra("update_notes");
            String apkUrl = intent.getStringExtra("update_apk_url");
            intent.removeExtra("show_update_dialog");
            if (apkUrl != null && !apkUrl.isEmpty()) {
                UpdateManager.showUpdateDialog(this, version, notes, apkUrl);
            }
        }
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        // Speicher sauber freigeben
        if (menuMusic != null) {
            if (menuMusic.isPlaying()) {
                menuMusic.stop();
            }
            menuMusic.release();
            menuMusic = null;
        }
    }
}
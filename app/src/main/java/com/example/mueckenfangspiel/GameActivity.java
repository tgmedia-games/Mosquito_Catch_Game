package com.example.mueckenfangspiel;

import android.animation.AnimatorSet;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.annotation.SuppressLint;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.res.ColorStateList;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.LinearGradient;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.PorterDuffColorFilter;
import android.graphics.RadialGradient;
import android.graphics.Shader;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.media.AudioAttributes;
import android.media.MediaPlayer;
import android.media.SoundPool;
import android.os.Build;
import android.os.Bundle;
import android.os.CountDownTimer;
import android.os.Handler;
import android.os.Looper;
import android.os.SystemClock;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.text.InputType;
import android.view.Choreographer;
import android.view.Display;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import android.view.WindowManager;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.LinearInterpolator;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageButton;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ListView;
import android.widget.ProgressBar;
import android.widget.SeekBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.constraintlayout.widget.ConstraintLayout;
import androidx.activity.OnBackPressedCallback;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;
import java.util.Random;

public class GameActivity extends AppCompatActivity {

    private ConstraintLayout mainLayout;
    private ConstraintLayout gamePlayArea;
    private ConstraintLayout layoutGameOver;
    private TextView tvScore, tvLevel, tvTarget, tvFinalScore, tvFps;
    private ProgressBar progressLevel, progressTime;
    private TextView tvProgressPercentage;
    private TextView tvTimeDisplay;
    private LinearLayout containerBossHp;
    private TextView tvBossHpTitle;
    private ProgressBar progressBossHp;
    private Button btnRestart;
    private ConstraintLayout layoutPause;
    private View overlayDarkness;
    private SoundPool soundPool;
    private MediaPlayer backgroundAmbiance;
    private MediaPlayer gameModeMusicPlayer; // MediaPlayer für die jeweilige Spielmodus-Musik
    private SharedPreferences.OnSharedPreferenceChangeListener preferenceChangeListener;
    private Toast currentToast;

    // Debug-Modus-Variablendeklaration
    private boolean isHitboxDebugEnabled = false;
    private HitboxDebugOverlayView hitboxOverlayView;
    private boolean isManualDragDebugEnabled = false; // Flag für manuelles Verschieben
    private boolean isTouchPositionDebugEnabled = false; // Flag für Touch/Maus-Position
    private float debugCurrentTouchX = 0f;
    private float debugCurrentTouchY = 0f;
    private float debugLastClickX = 0f;
    private float debugLastClickY = 0f;
    private TextView tvDebugCoordsHud;
    private MediaPlayer testMenuPlayer;
    private MediaPlayer testNormalPlayer;
    private MediaPlayer testBlitzPlayer;
    private MediaPlayer testEndlessPlayer;
    // Mini-Musikplayer HUD im Debug-Modus
    private LinearLayout hugDebugMusicPlayer;
    private TextView tvDebugMusicName;
    private ImageButton btnDebugMusicPrev;
    private ImageButton btnDebugMusicPlayPause;
    private ImageButton btnDebugMusicSkip;
    private ImageButton btnDebugMusicLoop;
    private SeekBar seekBarDebugVolume;
    private TextView tvDebugVolumePercent;
    private boolean isDebugMusicLoopEnabled = true;
    private int currentDebugTrackIndex = 0; // 0 = Normal, 1 = Blitz, 2 = Endlos, 3 = Menü, usw.
    // Zeitleiste & Timer für Mini-Musikplayer
    private SeekBar seekBarDebugMusic;
    private TextView tvDebugMusicCurrentTime;
    private TextView tvDebugMusicTotalTime;
    private Handler musicSeekHandler = new Handler(Looper.getMainLooper());
    private Runnable musicSeekRunnable;
    private boolean isUserSeeking;

    private int soundPopMuecke;
    private int soundBossMuecke; // Standard-Königin (Level 5)
    private int soundBossMueckeMutated; // mutierte Königin (Level 10)
    private int soundLevelUp;
    private int soundPowerUp;
    private int soundDebuff;
    private int soundGameOver;
    private int soundMysteryPowerUp;

    // Regenbogenmücken-Sounds
    private int soundRainbowSpawn;
    private int soundRainbowCollect;
    private int soundSuperRainbowSpawn;
    private int soundSuperRainbowCollect;

    private int soundAnt;
    private int soundGoldenMuecke; // für goldene Mücke Variante 1
    private int soundGoldenMuecke2; // für goldene Mücke Variante 2
    private int soundCameraShake; // Sound für Bildschirm-Wackeln
    private int soundCombo1, soundCombo2, soundCombo3, soundCombo4, soundCombo5, soundComboFinished;
    private int soundHyperCombo1, soundHyperCombo2, soundHyperCombo3;
    private int lastHyperComboTierReached = 0;
    private float comboVolumeFactor = 1.0f;
    private int soundCriticalHit; // Sound für kritische Treffer
    private int soundCountdown1;
    private int soundCountdown2;
    private int soundCountdown3;
    private int soundCountdownTick;
    private int soundNewHighscore = 0;

    // Multiplikator Sounds
    private int soundMultiplierProgress;
    private int soundMultiplierUp1;
    private int soundMultiplierUp2;
    private int soundMultiplierUp3;
    private int soundMultiplierUp4;
    private int soundMultiplierDown;

    // Sound-IDs für Bombe & Magnet
    private int soundBombSpawn;
    private int soundBombActivate;
    private int soundMagnetSpawn;
    private int soundMagnetActivate;

    // Magnet-Effekt Variablen
    private boolean isMagnetActive = false;
    private float magnetDurationTicks = 0f;
    private float magnetTargetX = 0f;
    private float magnetTargetY = 0f;

    // Schwarzes Loch Power-Up Variablen
    private int soundBlackHoleSpawn;
    private int soundBlackHoleActivate;
    private boolean isBlackHoleActive = false;
    private float blackHoleDurationTicks = 0f;
    private View blackHoleView = null;

    // Kettenblitz Power-Up Variablen
    private int soundChainLightningSpawn;
    private int soundChainLightningActivate;
    private boolean isChainLightningActive = false;
    private float chainLightningDurationTicks = 0f;

    // Freeze Power-Up Variablen
    private int soundFreezeSpawn;
    private int soundFreezeActivate;
    private boolean isFreezeActive;
    private float freezeDurationTicks = 0f;
    private View snowfallOverlayView = null;
    private long lastTouchTapTimeMs = 0L; // Debounce-Sperre gegen Mehrfachtreffer bei überlappenden Mücken

    private TextView tvNewHighscore;
    private int currentPersonalBest = 0;
    private boolean hasTriggeredNewHighscore = false;
    private int lastWarningSecond = -1; // Speichert die letzte Sekunde, in der gewarnt wurde
    private boolean isCountdownSoundLoaded = false;
    private boolean isCountdownActive = false;
    private FrameLayout activeCountdownOverlay = null;
    private int soundGo;

    private int lastDebugSoundStreamId = 0; // Tracking für Debug-Soundtests (verhindert Überlappung)
    private int goldenMueckeStreamId = 0;
    private int rainbowMueckeStreamId = 0;
    private int blackHoleStreamId = 0;
    private int chainLightningStreamId = 0;
    private int magnetStreamId = 0;
    private int freezeStreamId = 0;
    private int bombStreamId = 0;
    private final java.util.Set<Integer> activeRainbowStreamIds = java.util.Collections.synchronizedSet(new java.util.HashSet<>());
    private final java.util.Set<Integer> allActiveEffectStreamIds = java.util.Collections.synchronizedSet(new java.util.HashSet<>());
    private final Handler chainLightningHandler = new Handler(Looper.getMainLooper());
    private final Handler powerUpHandler = new Handler(Looper.getMainLooper());

    private boolean isPaused = false;
    private int currentScore = 0;
    private int displayedScore = 0; // für die flüssige Punktzahl-Animation
    private int displayedTotalScore = 0; // für die flüssige Gesamtpunktzahl-Animation
    private ValueAnimator scoreAnimator = null;
    private ValueAnimator totalScoreAnimator = null;
    private ValueAnimator bossHpAnimator = null; // Referenz für sauberes Abbrechen
    private TextView tvAntsCounter;
    private int currentLevelAntHits = 0;
    private int scoreMultiplier = 1; // Standardmäßig bei 1 (globaler Standardfaktor für Mücken)

    // Exklusive Variablen für Blitz-Modus
    private int blitzMosquitoBonusPoints = 0; // Extra Punkte pro Mücke im Blitz-Modus
    private float blitzSpawnRateMultiplier = 1.0f; // Erhöht die Spawn-Geschwindigkeit im Blitz-Modus
    private float blitzMaxMosquitosLimit = 15.0f; // Anzahl an Mücken im Blitz-Modus

    // Multiplikator-Anzeige Variablen
    private MultiplierLightningDrawable multiplierLightningDrawable = new MultiplierLightningDrawable();
    private MultiplierManager multiplierManager = new MultiplierManager();
    private TextView tvMultiplierDisplay;
    private ProgressBar progressMultiplier;
    private View containerMultiplierDisplay;
    private ValueAnimator multiplierRainbowAnimator = null;
    private ValueAnimator multiplierEnergyAnimator = null;

    private LinearLayout containerCompactCombo;
    private TextView tvCompactCombo;
    private ProgressBar progressCompactCombo;
    private LinearLayout containerActivePowerUpBadges;
    // Zeitstempel für präzise Restzeit-Badges
    private long doubleScoreEndTimeMs = 0L;
    private long magnetEndTimeMs = 0L;
    private long freezeEndTimeMs = 0L;
    private long blackHoleEndTimeMs = 0L;
    private long chainLightningEndTimeMs = 0L;
    private long slowdownEndTimeMs = 0L;
    private long shockEndTimeMs = 0L;
    private long scoreBlockEndTimeMs = 0L;
    private long lightsOutEndTimeMs = 0L;

    private int currentLevelNum = 1;
    private int targetScore = GameProbabilities.NORMAL_MODE_BASE_TARGET;
    private int totalRunScore = 0; // gesammelte Gesamtpunktzahl
    private TextView tvTotalScore;
    private int maxMosquitos = 3;
    private long lastSpawnTimeMs = 0; // Instanzfeld für Spawn-Ratenbegrenzung
    private float soundVolume = 1.0f; // Lautstärke für Soundeffekte
    private float musicVolume = 1.0f; // Lautstärke für Hintergrundmusik
    private int targetFps = 60; // Gecachte FPS-Einstellung
    private float baseSpeed = 6.0f;
    private long lastFrameTimeNanos = 0;
    private long timeLimitInMs = 60000; // 60 Sekunden fest
    private float spawnTimerTicks = 0f;
    private float bossSpawnTimerTicks = 0f;
    private long lastCatchTimeMs = 0; // Zeitstempel des letzten erfolgreichen Treffers
    private long pauseStartTimeMs = 0; // Startzeitpunkt des Pausierens
    private int comboCount = 0; // Aktuelle Combo-Zählung
    private TextView tvComboCount;
    private TextView tvComboTime;
    private ProgressBar progressComboTime;
    private ValueAnimator rainbowAnimator = null;
    private float currentRainbowTranslate = 0f;
    private final Matrix shaderMatrix = new Matrix();

    // Runden-Statistik Variablen
    private int runMosquitos = 0;
    private int runAnts = 0;
    private int runGiantAnts = 0;
    private int runBosses = 0;
    private int runMutatedBosses = 0;
    private int runGolden = 0;
    private int runZigzag = 0;
    private int runPanzer = 0;
    private int runHighestCombo = 0;
    private int runPowerUps = 0;
    private int runDebuffs = 0;
    private int runMysteryPowerUps = 0;
    private final List<MueckeData> activeMosquitos = new ArrayList<>();
    private final Random random = new Random();
    private CountDownTimer countDownTimer;
    private int areaWidth = 0;
    private int areaHeight = 0;
    private boolean isGameOver = false;
    private boolean isLevelUpInProgress = false;
    private boolean isEndlessMode = false;
    private boolean isDebugSandbox = false; // Steuert den manuellen Test-Modus
    private boolean isBlitzMode = false;
    private boolean isSwipeMode = false;
    private SwipeTrailOverlayView swipeTrailView = null;
    private boolean isBlitzCountdownRunning = false;
    private static final String STATE_RUN_ACTIVE = "run_active";
    private static final String STATE_ROUND_COUNTED = "round_counted";
    private boolean isRunLoaded = false; // Endlos-Spielstand wurde geladen
    private boolean isRoundCounted = false; // Lauf ist in der Statistik bereits gezählt
    private Runnable pendingRoundStart = null; // Rundenstart, der noch auf den Countdown wartet
    private final Handler countdownHandler = new Handler(Looper.getMainLooper());
    private boolean isTimeFrozen = false; // Steuert das Einfrieren der Spielzeit
    private float currentRunTimeSeconds = 0f; // Spielzeit der aktuellen Runde in Sekunden
    private float runTimeTicks = 0f; // Zähler für Sekunden
    private int fpsCounter = 0;
    private long lastFpsTime = System.currentTimeMillis();
    private boolean isDebugForceCrit = false; // Test-Schalter für 100% kritische Treffer

    private boolean checkIsCrit() {
        return isDebugForceCrit || (random != null && random.nextFloat() < GameProbabilities.CRIT_HIT_CHANCE);
    }

    private HyperVignetteBorderView hyperBorderView = null;
    private boolean isHyperBorderFadingOut = false;

    private static class PowerUpData {
        public TextView debugArrowView; // Entwickler-Pfeil für Power-Ups & Debuffs
        ImageView view;
        float x, y;
        int type; // 1 - Verlangsamung, 2 = Zeit-Bonus, 3 = Punkte-Doppler, etc.
        float ageTicks = 0f;
        int maxLifeTicks = 300; // 5 Sekunden Lebensdauer
        boolean isCollected = false;
    }

    private final List<PowerUpData> activePowerUps = new ArrayList<>();
    private float powerUpTimerTicks = 0f;

    private static class MueckeData {
        ImageView view;
        TextView debugArrowView; // Debug Entwickler-Pfeil
        float x, y;
        float vx, vy;
        boolean isAnt;
        boolean isGiantAnt;
        int goldenVariant; // 0 - keine, 1 = goldene Mücke, 2 = Große goldene Mücke
        boolean isBoss = false; // Ist es die Königin?
        boolean isMutatedBoss = false;
        String bossTitle = null;
        boolean isZigZag = false; // Flag für Zickzack-Mücke
        boolean isPanzer = false; // Flag für Panzer-Mücke
        int hp = 1; // Trefferpunkte (10 für den Boss bei Level 5)
        int maxHp = 10;
        float ageTicks = 0f; // Zähler für Alter der Mücke
        int maxLifeTicks = 300; // Maximale Alterzeit in Ticks (30 Sekunden)
        float zigzagTimer = 0f; // Zähler für Haken-Schlagen
        float rotation = 0.0f; // Aktueller Rotationswinkel in Grad
        float rotationSpeed = 0.0f; // Drehgeschwindigkeit (z.B. 4 Grad pro Frame)
        int pointsReward = 20; // Default: 20 Punkte für normale Königin
        float angleOffset = 0f;
        boolean isRainbow = false;
        boolean isSuperRainbow = false; // Flag für Groß-Regenbogen-Mücke
        boolean isLargeStandard = false; // Flag für größere Standardmücke (3 Punkte)
        boolean isCaught = false;
        long spawnTimeMs = System.currentTimeMillis();
        int soundStreamId = 0;
        ValueAnimator colorAnimator = null;
    }

    private MueckeData getActiveBoss() {
        for (MueckeData m : activeMosquitos) {
            if (m.isBoss) {
                return m; // Boss gefunden!
            }
        }
        return null; // Kein Boss aktiv
    }

    @SuppressLint("ClickableViewAccessibility")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        MenuMusicManager.stopMusic();
        UIHelper.enableImmersiveMode(this);
        setContentView(R.layout.game);

        String mode = getIntent().getStringExtra("MODE");
        if ("BLITZ".equals(mode)) {
            setContentView(R.layout.game_blitz);
            isBlitzMode = true; // Blitz-Modus aktiviert
            GameModeManager.getInstance().setMode(new BlitzModeStrategy());
        } else if ("ENDLESS".equals(mode)) {
            isEndlessMode = true;
            GameModeManager.getInstance().setMode(new EndlessModeStrategy());
        } else if ("ENDLESS_SWIPE".equals(mode)) {
            isEndlessMode = true;
            isSwipeMode = true;
            GameModeManager.getInstance().setMode(new EndlessSwipeModeStrategy());
        } else if ("SWIPE".equals(mode)) {
            setContentView(R.layout.game_blitz);
            isBlitzMode = true; // Nutzt Blitz-Basis (Timer & Limits)
            isSwipeMode = true;
            GameModeManager.getInstance().setMode(new SwipeModeStrategy());
        } else if ("NORMAL_SWIPE".equals(mode)) {
            isSwipeMode = true;
            GameModeManager.getInstance().setMode(new NormalSwipeModeStrategy());
        } else {
            GameModeManager.getInstance().setMode(new NormalModeStrategy());
        }

        applyBackgroundEffectSetting();

        // Neuaufbau durch Android (z. B. Tablet-Drehung, Schriftgröße, Prozessende): laufendes Spiel fortsetzen
        boolean isRunRestored = savedInstanceState != null && savedInstanceState.getBoolean(STATE_RUN_ACTIVE, false);
        if (isRunRestored && !isBlitzMode) {
            // Normal & Endlos haben ihren Spielstand bereits in onPause() gespeichert
            getIntent().putExtra(isEndlessMode ? "ENDLESS_ACTION" : "NORMAL_ACTION", "RESUME");
        }

        String normalAction = getIntent().getStringExtra("NORMAL_ACTION");
        boolean isNormalResume = !isBlitzMode && !isEndlessMode && "RESUME".equals(normalAction);
        int savedNormalTarget = 0;
        if (isNormalResume) {
            String prefsName = isSwipeMode ? "NormalSwipeSavePrefs" : "NormalSavePrefs";
            String prefix = isSwipeMode ? "normal_swipe_saved_" : "normal_saved_";
            SharedPreferences prefs = getSharedPreferences(prefsName, MODE_PRIVATE);
            currentLevelNum = prefs.getInt(prefix + "level", 1);
            currentScore = prefs.getInt(prefix + "score", 0);
            savedNormalTarget = prefs.getInt(prefix + "target", 0);
            totalRunScore = prefs.getInt(prefix + "total", 0);
            currentLevelAntHits = prefs.getInt(prefix + "ants", 0);

            // Multiplikator-Zustand wiederherstellen
            multiplierManager.setTier(prefs.getInt(prefix + "multiplier_tier", 1));
            multiplierManager.setProgress(prefs.getInt(prefix + "multiplier_progress", 0));
            multiplierManager.setOvercharging(prefs.getBoolean(prefix + "multiplier_overcharging", false));
            multiplierManager.setConsecutiveMisses(prefs.getInt(prefix + "multiplier_misses", 0));

            // Schwierigkeitsgrad laden und als Extra setzen
            String savedDiff = prefs.getString(prefix + "difficulty", "Fortgeschritten");
            getIntent().putExtra("DIFFICULTY", savedDiff);
        }

        // Alle View-Bindungen am Anfang
        mainLayout = findViewById(R.id.game_container);
        gamePlayArea = findViewById(R.id.game_play_area);
        tvScore = findViewById(R.id.tv_score);
        tvNewHighscore = findViewById(R.id.tv_new_highscore);
        tvTotalScore = findViewById(R.id.tv_total_score);
        tvComboCount = findViewById(R.id.tv_combo_count);
        progressComboTime = findViewById(R.id.progress_combo_time);
        tvComboTime = findViewById(R.id.tv_combo_time);

        containerMultiplierDisplay = findViewById(R.id.container_multiplier_display);
        View lightningOverlay = findViewById(R.id.view_lightning_overlay);
        if (lightningOverlay != null) {
            lightningOverlay.setBackground(multiplierLightningDrawable);
        }
        if (containerMultiplierDisplay != null && containerMultiplierDisplay.getParent() instanceof ViewGroup) {
            ViewGroup parent = (ViewGroup) containerMultiplierDisplay.getParent();
            parent.setClipChildren(false);
            parent.setClipToPadding(false);

            containerMultiplierDisplay.post(() -> {
                if (progressMultiplier != null && tvMultiplierDisplay != null && multiplierLightningDrawable != null) {
                    float ringCx = progressMultiplier.getX() + progressMultiplier.getWidth() / 2f;
                    float ringCy = progressMultiplier.getY() + progressMultiplier.getHeight() / 2f;
                    float ringRadius = (progressMultiplier.getWidth() / 2f) + (3f * getResources().getDisplayMetrics().density);
                    multiplierLightningDrawable.setRingMetrics(ringCx, ringCy, ringRadius);

                    float textCx = tvMultiplierDisplay.getX() + tvMultiplierDisplay.getWidth() / 2f;
                    float textCy = tvMultiplierDisplay.getY() + tvMultiplierDisplay.getHeight() / 2f;
                    multiplierLightningDrawable.setTextMetrics(textCx, textCy);
                }
            });
        }

        tvLevel = findViewById(R.id.tv_level);
        tvTarget = findViewById(R.id.tv_target);
        tvAntsCounter = findViewById(R.id.tv_ants_counter);
        tvFps = findViewById(R.id.tv_fps);
        progressLevel = findViewById(R.id.progress_level);
        tvProgressPercentage = findViewById(R.id.tv_progress_percentage);
        progressTime = findViewById(R.id.progress_time);
        tvTimeDisplay = findViewById(R.id.tv_time_display);
        layoutGameOver = findViewById(R.id.layout_game_over);
        overlayDarkness = findViewById(R.id.overlay_darkness);
        tvFinalScore = findViewById(R.id.tv_final_score);
        btnRestart = findViewById(R.id.btn_restart);
        layoutPause = findViewById(R.id.layout_pause);
        tvDebugCoordsHud = findViewById(R.id.tv_debug_coords_hud);
        containerBossHp = findViewById(R.id.container_boss_hp);
        tvBossHpTitle = findViewById(R.id.tv_boss_hp_title);
        progressBossHp = findViewById(R.id.progress_boss_hp);
        containerCompactCombo = findViewById(R.id.container_compact_combo);
        tvCompactCombo = findViewById(R.id.tv_compact_combo);
        progressCompactCombo = findViewById(R.id.progress_compact_combo);
        containerActivePowerUpBadges = findViewById(R.id.container_active_powerup_badges);

        Button btnPause = findViewById(R.id.btn_pause);
        Button btnResume = findViewById(R.id.btn_resume);
        Button btnPauseRestart = findViewById(R.id.btn_pause_restart);
        if (btnPauseRestart != null) {
            btnPauseRestart.setVisibility(isEndlessMode ? View.GONE : View.VISIBLE);
        }
        Button btnPauseMenu = findViewById(R.id.btn_pause_menu);
        Button btnPauseSettings = findViewById(R.id.btn_pause_settings);

        // Anbindungen für Mini-Musikplayer im Debug-Modus
        hugDebugMusicPlayer = findViewById(R.id.hud_debug_music_player);
        tvDebugMusicName = findViewById(R.id.tv_debug_music_name);
        if (tvDebugMusicName != null) {
            tvDebugMusicName.setText(UIHelper.isEnglish(this) ? "🎵 Normal Music" : "🎵 Normal-Musik");
        }
        btnDebugMusicPrev = findViewById(R.id.btn_debug_music_prev);
        btnDebugMusicPlayPause = findViewById(R.id.btn_debug_music_play_pause);
        btnDebugMusicSkip = findViewById(R.id.btn_debug_music_skip);
        btnDebugMusicLoop = findViewById(R.id.btn_debug_music_loop);
        seekBarDebugVolume = findViewById(R.id.seekbar_debug_volume);
        tvDebugVolumePercent = findViewById(R.id.tv_debug_volume_percent);
        seekBarDebugMusic = findViewById(R.id.seekbar_debug_music);
        tvDebugMusicCurrentTime = findViewById(R.id.tv_debug_music_current_time);
        tvDebugMusicTotalTime = findViewById(R.id.tv_debug_music_total_time);

        // Persönlichen Highscore des aktuellen Modus beim Start laden
        SharedPreferences prefsInit = getSharedPreferences("HighscorePrefs", MODE_PRIVATE);
        String initScoreKey = (isEndlessMode && isSwipeMode) ? "highscore_endless_swipe" : ((isBlitzMode && isSwipeMode) ? "highscore_swipe" : (isSwipeMode ? "highscore_normal_swipe" : (isBlitzMode ? "highscore_blitz" : (isEndlessMode ? "highscore_endless" : "highscore"))));
        currentPersonalBest = prefsInit.getInt(initScoreKey, 0);
        hasTriggeredNewHighscore = false;

        if (seekBarDebugVolume != null) {
            int currentVolumePercent = (int) (musicVolume * 100);
            seekBarDebugVolume.setProgress(currentVolumePercent);
            if (tvDebugVolumePercent != null) {
                tvDebugVolumePercent.setText(currentVolumePercent + "%");
            }

            seekBarDebugVolume.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    if (fromUser) {
                        musicVolume = progress / 100.0f;
                        if (tvDebugVolumePercent != null) {
                            tvDebugVolumePercent.setText(progress + "%");
                        }

                        // Lautstärke direkt auf alle aktiven Player anwenden
                        if (gameModeMusicPlayer != null) {
                            gameModeMusicPlayer.setVolume(musicVolume, musicVolume);
                        }
                        if (testNormalPlayer != null) {
                            testNormalPlayer.setVolume(musicVolume, musicVolume);
                        }
                        if (testBlitzPlayer != null) {
                            testBlitzPlayer.setVolume(musicVolume, musicVolume);
                        }
                        if (testEndlessPlayer != null) {
                            testEndlessPlayer.setVolume(musicVolume, musicVolume);
                        }
                        if (testMenuPlayer != null) {
                            testMenuPlayer.setVolume(musicVolume, musicVolume);
                        }

                        // In SharedPreferences dauerhaft sichern
                        SharedPreferences prefs = getSharedPreferences("SettingsPrefs", MODE_PRIVATE);
                        prefs.edit().putInt("music_volume", progress).apply();
                    }
                }

                @Override
                public void onStartTrackingTouch(SeekBar seekBar) {

                }

                @Override
                public void onStopTrackingTouch(SeekBar seekBar) {

                }
            });
        }

        // Manuelles Spulen auf der Zeitleiste
        if (seekBarDebugMusic != null) {
            seekBarDebugMusic.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
                @Override
                public void onProgressChanged(SeekBar seekBar, int progress, boolean fromUser) {
                    if (fromUser && tvDebugMusicCurrentTime != null) {
                        tvDebugMusicCurrentTime.setText(formatTimeMs(progress));
                    }
                }

                @Override
                public void onStartTrackingTouch(SeekBar seekBar) {
                    isUserSeeking = true; // Automatischen Zeitzähler kurz anhalten
                }

                @Override
                public void onStopTrackingTouch(SeekBar seekBar) {
                    isUserSeeking = false;
                    // Springt an die gezogene Stelle im Musikstück
                    if (gameModeMusicPlayer != null) {
                        gameModeMusicPlayer.seekTo(seekBar.getProgress());
                    }
                }
            });
        }

        // Automatische Aktualisierung der Zeitleiste (0,5 Sekunden)
        musicSeekRunnable = new Runnable() {
            @Override
            public void run() {
                if (gameModeMusicPlayer != null && gameModeMusicPlayer.isPlaying() && !isUserSeeking) {
                    int currentMs = gameModeMusicPlayer.getCurrentPosition();
                    int totalMs = gameModeMusicPlayer.getDuration();

                    if (seekBarDebugMusic != null) {
                        seekBarDebugMusic.setMax(totalMs);
                        seekBarDebugMusic.setProgress(currentMs);
                    }
                    if (tvDebugMusicCurrentTime != null) {
                        tvDebugMusicCurrentTime.setText(formatTimeMs(currentMs));
                    }
                    if (tvDebugMusicTotalTime != null) {
                        tvDebugMusicTotalTime.setText(formatTimeMs(totalMs));
                    }
                }
                musicSeekHandler.postDelayed(this, 500);
            }
        };
        musicSeekHandler.post(musicSeekRunnable);

        // Zurück Button
        if (btnDebugMusicPrev != null) {
            btnDebugMusicPrev.setOnClickListener(v -> {
                currentDebugTrackIndex = (currentDebugTrackIndex - 1 + 4) % 4; // Ändert rückwärts (0..3)
                switchDebugTrack(currentDebugTrackIndex);
            });
        }

        // Play/Pause Button im Mini-HUD
        if (btnDebugMusicPlayPause != null) {
            btnDebugMusicPlayPause.setOnClickListener(v -> {
                if (gameModeMusicPlayer != null) {
                    if (gameModeMusicPlayer.isPlaying()) {
                        gameModeMusicPlayer.pause();
                        btnDebugMusicPlayPause.setImageResource(android.R.drawable.ic_media_play);
                        btnDebugMusicPlayPause.setColorFilter(Color.parseColor("#333333"));
                        showToast("🎵 Debug-Musik Pausiert", "🎵 Debug Music Paused");
                    } else {
                        gameModeMusicPlayer.start();
                        btnDebugMusicPlayPause.setImageResource(android.R.drawable.ic_media_pause);
                        btnDebugMusicPlayPause.setColorFilter(Color.parseColor("#333333"));
                        showToast("🎵 Debug-Musik Wiedergabe", "🎵 Debug Music Playing");
                    }
                } else {
                    // Falls der Player noch nicht initialisiert war: Aktuellen Track sofort starten!
                    switchDebugTrack(currentDebugTrackIndex);
                }
            });
        }

        // Nächster Track Button im Mini-HUD
        if (btnDebugMusicSkip != null) {
            btnDebugMusicSkip.setOnClickListener(v -> {
                currentDebugTrackIndex = (currentDebugTrackIndex + 1) % 4; // Ändert vorwärts (0..3)
                switchDebugTrack(currentDebugTrackIndex);
            });
        }

        // Wiederholen Button (Endlosschleife schalten)
        if (btnDebugMusicLoop != null) {
            btnDebugMusicLoop.setOnClickListener(v -> {
                isDebugMusicLoopEnabled = !isDebugMusicLoopEnabled; // Boolean umschalten!
                if (gameModeMusicPlayer != null) {
                    gameModeMusicPlayer.setLooping(isDebugMusicLoopEnabled);
                }

                // Optisches Feedback: Schwarz (#333333) = Aktiv (AN), Hellgrau (#B0B0B0) = Aus (AUS)
                int tintColor = isDebugMusicLoopEnabled ? Color.parseColor("#333333") : Color.parseColor("#B0B0B0");
                btnDebugMusicLoop.setColorFilter(tintColor);

                showToast("🔄 Endlosschleife: " + (isDebugMusicLoopEnabled ? "EINGESCHALTET" : "AUSGESCHALTET"),
                        "🔄 Infinite loop: " + (isDebugMusicLoopEnabled ? "ENABLED" : "DISABLED"));
            });
        }

        applyButtonPressEffect(btnPause);
        applyButtonPressEffect(btnRestart);

        UIHelper.setupGlobalButtonAnimations(this);
        if (layoutPause != null) {
            UIHelper.applyButtonPressEffectRecursive(layoutPause);
        }
        if (layoutGameOver != null) {
            UIHelper.applyButtonPressEffectRecursive(layoutGameOver);
        }

        // Live-Mauszeiger-Hover-Listener für schwebende Mausteile ohne Klick
        View.OnHoverListener hoverListener = (v, event) -> {
            if (isTouchPositionDebugEnabled) {
                if (v == gamePlayArea && gamePlayArea != null) {
                    debugCurrentTouchX = gamePlayArea.getX() + event.getX();
                    debugCurrentTouchY = gamePlayArea.getY() + event.getY();
                } else {
                    debugCurrentTouchX = event.getX();
                    debugCurrentTouchY = event.getY();
                }
            }
            return false;
        };
        if (mainLayout != null) mainLayout.setOnHoverListener(hoverListener);
        if (gamePlayArea != null) {
            gamePlayArea.setOnHoverListener(hoverListener);
            gamePlayArea.setOnTouchListener((v, event) -> {
                if (isGameOver || isPaused || isSwipeMode) return false;

                if (event.getAction() == MotionEvent.ACTION_DOWN) {
                    long now = System.currentTimeMillis();
                    if (!isChainLightningActive && now - lastTouchTapTimeMs < 60) {
                        return true; // Debounce-Schutz: Verhindert Mehrfachtreffer bei überlappenden Mücken während Freeze
                    }
                    lastTouchTapTimeMs = now;

                    float clickX = event.getX();
                    float clickY = event.getY();
                    int bufferPx = 14; // 14 Pixel Hitbox-Puffer (im Bereich von 10 bis 15 Pixel)
                    boolean hitAny = false;

                    // 1. Power-Ups im erweiterten Bereich prüfen
                    for (int i = activePowerUps.size() - 1; i >= 0; i--) {
                        PowerUpData p = activePowerUps.get(i);
                        if (p != null && p.view != null) {
                            float x = p.view.getX();
                            float y = p.view.getY();
                            int w = p.view.getWidth();
                            int h = p.view.getHeight();
                            if (w <= 0) w = 110;
                            if (h <= 0) h = 110;

                            if (clickX >= x - bufferPx && clickX <= x + w + bufferPx &&
                                    clickY >= y - bufferPx && clickY <= y + h + bufferPx) {
                                p.view.performClick();
                                hitAny = true;
                                break;
                            }
                        }
                    }

                    // 2. Mücken / Insekten im erweiterten Bereich prüfen
                    if (!hitAny) {
                        for (int i = activeMosquitos.size() - 1; i >= 0; i--) {
                            MueckeData m = activeMosquitos.get(i);
                            if (m != null && m.view != null) {
                                float x = m.view.getX();
                                float y = m.view.getY();
                                int w = m.view.getWidth();
                                int h = m.view.getHeight();
                                if (w <= 0) w = 100;
                                if (h <= 0) h = 100;

                                if (clickX >= x - bufferPx && clickX <= x + w + bufferPx &&
                                        clickY >= y - bufferPx && clickY <= y + h + bufferPx) {
                                    m.view.performClick();
                                    hitAny = true;
                                    break; // Sofort nach dem ersten Treffer abbrechen
                                }
                            }
                        }
                    }

                    if (hitAny) {
                        return true; // Hitbox getroffen = Event konsumieren
                    } else {
                        // Fehlklick-Logik für den Multiplikator (Bejeweled Twist Stil)
                        boolean droppedTier = multiplierManager.onMissClicked();
                        if (droppedTier) {
                            playSound(soundMultiplierDown);
                            if (tvMultiplierDisplay != null) {
                                tvMultiplierDisplay.animate().cancel();
                                tvMultiplierDisplay.setRotation(0f);
                                tvMultiplierDisplay.setScaleX(1.0f);
                                tvMultiplierDisplay.setScaleY(1.0f);
                                tvMultiplierDisplay.animate().rotationBy(12f).setDuration(100).withEndAction(() -> {
                                    if (tvMultiplierDisplay != null) {
                                        tvMultiplierDisplay.animate().cancel();
                                        tvMultiplierDisplay.animate().rotationBy(-12f).setDuration(100).withEndAction(() -> {
                                            if (tvMultiplierDisplay != null) {
                                                tvMultiplierDisplay.animate().cancel();
                                                tvMultiplierDisplay.setRotation(0f);
                                                tvMultiplierDisplay.setScaleX(1.0f);
                                                tvMultiplierDisplay.setScaleY(1.0f);
                                            }
                                        }).start();
                                    }
                                }).start();
                            }
                        }
                        updateMultiplierHud();

                        resetCombo();
                        return false;
                    }
                }

                return false;
            });

            gamePlayArea.setOnClickListener(v -> {
                if (isGameOver || isSwipeMode) {
                    return;
                }
               resetCombo();
            });
        }

        if (isBlitzMode) {
            if (tvLevel != null) {
                tvLevel.setVisibility(View.GONE);
            }
            if (tvTarget != null) {
                tvTarget.setVisibility(View.GONE);
            }
            if (progressLevel != null) {
                progressLevel.setVisibility(View.GONE);
            }
        }

        // Pause-Menü während des Spielens anzeigen
        if (btnPauseSettings != null) {
            btnPauseSettings.setOnClickListener(v -> {
                Intent intent = new Intent(GameActivity.this, SettingsActivity.class);
                startActivity(intent);
            });
        }

        if (btnPause != null) {
            btnPause.setOnClickListener(v -> pauseGame());
        }
        if (btnResume != null) {
            btnResume.setOnClickListener(v -> resumeGame());
        }
        if (btnPauseRestart != null) {
            btnPauseRestart.setOnClickListener(v -> {
                resumeGame();
                restartGame();
            });
        }
        // Pause-Menü: Button "Hauptmenü / Verlassen" mit Bestätigungsdialog verbinden
        if (btnPauseMenu != null) {
            btnPauseMenu.setOnClickListener(v -> showExitConfirmationDialog());
        }

        // Android-Zurück-Taste / Geste abfangen und Bestätigungsdialog anzeigen
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override
            public void handleOnBackPressed() {
                showExitConfirmationDialog();
            }
        });

        // Entwickler-Modus-Status aus den Einstellungen auslesen
        SharedPreferences settingsPrefs = getSharedPreferences("SettingsPrefs", MODE_PRIVATE);
        boolean isDevMode = settingsPrefs.getBoolean("dev_mode_enabled", false);

        // Entwickler-Button im Pause-Menü nur im Entwicklermodus anzeigen
        Button btnDebug = findViewById(R.id.btn_debug_menu);
        if (btnDebug != null) {
            btnDebug.setVisibility(isDevMode ? View.VISIBLE : View.GONE);
            btnDebug.setOnClickListener(v -> showDebugMenu());
        }

        if (btnRestart != null) {
            btnRestart.setOnClickListener(v -> restartGame());
        }

        Button btnMenu = findViewById(R.id.button5);
        if (btnMenu != null) {
            btnMenu.setOnClickListener(v -> returnToMainMenu());
            applyButtonPressEffect(btnMenu);
        }

        Button btnDebugContinue = findViewById(R.id.btn_debug_continue_game_over);
        if (btnDebugContinue != null) {
            btnDebugContinue.setOnClickListener(v -> continueFromGameOver());
            applyButtonPressEffect(btnDebugContinue);
        }

        TextView tvGameOverTitle = findViewById(R.id.tv_game_over_title);
        if (tvGameOverTitle != null) {
            tvGameOverTitle.setOnClickListener(v -> {
                if (isDebugSandbox) {
                    continueFromGameOver();
                }
            });
        }

        // Lautstärke aus den Einstellungen laden
        loadSettings();

        // SoundPool (Soundeffektensystem) initialisieren
        AudioAttributes audioAttributes = new AudioAttributes.Builder()
                .setUsage(AudioAttributes.USAGE_GAME)
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .build();

        soundPool = new SoundPool.Builder()
                .setMaxStreams(20)
                .setAudioAttributes(audioAttributes)
                .build();

        soundPool.setOnLoadCompleteListener((sp, sampleId, status) -> {
            if (status == 0 && sampleId == soundCountdown1) {
                isCountdownSoundLoaded = true;
            }
        });

        // Sounds laden
        soundCountdown1 = soundPool.load(this, R.raw.countdown_sound, 1);
        soundCountdown2 = soundPool.load(this, R.raw.countdown_sound, 1);
        soundCountdown3 = soundPool.load(this, R.raw.countdown_sound, 1);
        soundCountdownTick = soundPool.load(this, R.raw.countdown_tick_sound, 1);
        soundGo = soundPool.load(this, R.raw.go_sound, 1);
        soundPopMuecke = soundPool.load(this, R.raw.pop_sound_muecke, 1);
        soundBossMuecke = soundPool.load(this, R.raw.boss_muecke_sound, 1);
        soundBossMueckeMutated = soundPool.load(this, R.raw.boss_muecke_mutated_sound, 1);
        soundGoldenMuecke = soundPool.load(this, R.raw.golden_muecke_sound, 1);
        soundGoldenMuecke2 = soundPool.load(this, R.raw.golden_muecke2_sound, 1);
        soundRainbowSpawn = soundPool.load(this, R.raw.rainbow_muecke_spawn_sound, 1);
        soundRainbowCollect = soundPool.load(this, R.raw.rainbow_muecke_collect_sound, 1);
        soundSuperRainbowSpawn = soundPool.load(this, R.raw.ultra_rainbow_muecke_spawn_sound, 1);
        soundSuperRainbowCollect = soundPool.load(this, R.raw.ultra_rainbow_muecke_collect_sound, 1);
        soundLevelUp = soundPool.load(this, R.raw.levelup_sound, 1);
        soundPowerUp = soundPool.load(this, R.raw.powerup_sound, 1);
        soundGameOver = soundPool.load(this, R.raw.game_over_sound, 1);
        soundMysteryPowerUp = soundPool.load(this, R.raw.mystery_powerup_sound, 1);
        soundDebuff = soundPool.load(this, R.raw.debuff_sound, 1);
        soundAnt = soundPool.load(this, R.raw.ant_sound, 1);
        soundCombo1 = soundPool.load(this, R.raw.combo1_sound, 1);
        soundCombo2 = soundPool.load(this, R.raw.combo2_sound, 1);
        soundCombo3 = soundPool.load(this, R.raw.combo3_sound, 1);
        soundCombo4 = soundPool.load(this, R.raw.combo4_sound, 1);
        soundCombo5 = soundPool.load(this, R.raw.combo5_sound, 1);
        soundCriticalHit = soundPool.load(this, R.raw.critical_hit_sound, 1);
        soundComboFinished = soundPool.load(this, R.raw.combo_finished_sound, 1);
        soundHyperCombo1 = soundPool.load(this, R.raw.hyper_combo_sound1, 1);
        soundHyperCombo2 = soundPool.load(this, R.raw.hyper_combo_sound2, 1);
        soundHyperCombo3 = soundPool.load(this, R.raw.hyper_combo_sound3, 1);
        soundCameraShake = soundPool.load(this, R.raw.camera_shake_sound, 1);
        soundNewHighscore = soundPool.load(this, R.raw.new_highscore_sound, 1);
        soundBombSpawn = soundPool.load(this, R.raw.bomb_powerup_spawn_sound, 1);
        soundBombActivate = soundPool.load(this, R.raw.bomb_powerup_activate_sound, 1);
        soundMagnetSpawn = soundPool.load(this, R.raw.magnet_powerup_spawn_sound, 1);
        soundMagnetActivate = soundPool.load(this, R.raw.magnet_powerup_activate_sound, 1);
        soundBlackHoleSpawn = soundPool.load(this, R.raw.blackhole_powerup_spawn_sound, 1);
        soundBlackHoleActivate = soundPool.load(this, R.raw.blackhole_powerup_activate_sound, 1);
        soundChainLightningSpawn = soundPool.load(this, R.raw.chain_lightning_powerup_spawn_sound, 1);
        soundChainLightningActivate = soundPool.load(this, R.raw.chain_lightning_powerup_activate_sound, 1);
        soundFreezeSpawn = soundPool.load(this, R.raw.freeze_powerup_spawn_sound, 1);
        soundFreezeActivate = soundPool.load(this, R.raw.freeze_powerup_activate_sound, 1);
        soundMultiplierProgress = soundPool.load(this, R.raw.multiplier_progress_sound, 1);
        soundMultiplierUp1 = soundPool.load(this, R.raw.multiplier_up_sound1, 1);
        soundMultiplierUp2 = soundPool.load(this, R.raw.multiplier_up_sound2, 1);
        soundMultiplierUp3 = soundPool.load(this, R.raw.multiplier_up_sound3, 1);
        soundMultiplierUp4 = soundPool.load(this, R.raw.multiplier_up_sound4, 1);
        soundMultiplierDown = soundPool.load(this, R.raw.multiplier_down_sound, 1);

        tvMultiplierDisplay = findViewById(R.id.tv_multiplier_display);
        progressMultiplier = findViewById(R.id.progress_multiplier);
        updateMultiplierHud();

        startBackgroundAmbiance();

        SharedPreferences prefs = getSharedPreferences("SettingsPrefs", MODE_PRIVATE);
        // Registiert den Listener für Echtzeit-Aktualisierungen
        preferenceChangeListener = (sharedPrefs, key) -> {
            if (AutoBackupManager.isBackupStatusKey(key)) {
                return; // Backup-Status ist keine Spieleinstellung
            }
            // Werte sofort neu laden
            loadSettings();
            applyFpsSettings();

            boolean ambianceEnabled = prefs.getBoolean("ambiance_enabled", true);
            if (backgroundAmbiance != null) {
                if (musicVolume > 0f && ambianceEnabled) {
                    backgroundAmbiance.setVolume(musicVolume, musicVolume); // Lautstärke anpassen
                    if (!backgroundAmbiance.isPlaying() && !isPaused && !isGameOver) {
                        backgroundAmbiance.start();
                    }
                } else {
                    if (backgroundAmbiance.isPlaying()) {
                        backgroundAmbiance.pause();
                    }
                }
            }
        };
        prefs.registerOnSharedPreferenceChangeListener(preferenceChangeListener);

        String difficulty = getIntent().getStringExtra("DIFFICULTY");
        if (difficulty == null) {
            difficulty = "Fortgeschritten";
        }

        switch (difficulty) {
            case "Anfänger":
                baseSpeed = 4.0f; // Langsamere Mücken
                timeLimitInMs = 60000;
                targetScore = 8;
                maxMosquitos = 3;
                break;
            case "Profi":
                baseSpeed = 9.0f; // Schnelle Mücken
                timeLimitInMs = 60000;
                targetScore = 12;
                maxMosquitos = 4;
                break;
            case "Fortgeschritten":
            default:
                baseSpeed = 6.5f; // Ausgewogene Geschwindigkeit
                timeLimitInMs = 60000;
                targetScore = GameProbabilities.NORMAL_MODE_BASE_TARGET;
                maxMosquitos = 3;
                break;
        }

        // Feinabstimmung für Blitz-, Endlos- und Normal-Swipe-Modus
        if (isBlitzMode) {
            baseSpeed = 6.0f; // Angenehme, balancierte Geschwindigkeit für den Blitz-Modus
        } else if (isEndlessMode) {
            baseSpeed = 5.5f; // Balancierter Start für den Endlos-Modus
        } else if (isSwipeMode) {
            maxMosquitos += 2; // Im Normal – Swipe-Modus +2 Mücken pro Welle für flüssiges Wischen
        }

        // Beim Fortsetzen im Normal-Modus Ziel & Mückenanzahl des gespeicherten Levels wiederherstellen
        if (isNormalResume) {
            targetScore = savedNormalTarget > 0 ? savedNormalTarget : targetScore;
            int levelUps = Math.min(currentLevelNum, 5) - 1;
            maxMosquitos += Math.max(0, levelUps) * ("Profi".equals(difficulty) ? 2 : 1);
        }

        if (isRunRestored) {
            restoreRunState(savedInstanceState);
        }

        // Spielfeld starten – nach erstem Layout-Pass, damit areaWidth/areaHeight korrekt sind
        if (gamePlayArea != null) {
            gamePlayArea.post(() -> {
                isCountdownActive = true;
                areaWidth = gamePlayArea.getWidth();
                areaHeight = gamePlayArea.getHeight();
                if (areaWidth <= 0) areaWidth = getResources().getDisplayMetrics().widthPixels;
                if (areaHeight <= 0) areaHeight = getResources().getDisplayMetrics().heightPixels;

                applyFpsSettings();

                if (isEndlessMode) {
                    String action = getIntent().getStringExtra("ENDLESS_ACTION");
                    if ("RESUME".equals(action)) {
                        String prefsName = isSwipeMode ? "EndlessSwipeSavePrefs" : "EndlessSavePrefs";
                        String prefix = isSwipeMode ? "endless_swipe_saved_" : "endless_saved_";
                        SharedPreferences endlessPrefs = getSharedPreferences(prefsName, MODE_PRIVATE);
                        currentLevelNum = endlessPrefs.getInt(prefix + "level", 1);
                        currentScore = endlessPrefs.getInt(prefix + "score", 0);
                        targetScore = endlessPrefs.getInt(prefix + "target", currentLevelNum * 50);
                        totalRunScore = endlessPrefs.getInt(prefix + "total", 0);

                        // Multiplikator-Zustand wiederherstellen
                        multiplierManager.setTier(endlessPrefs.getInt(prefix + "multiplier_tier", 1));
                        multiplierManager.setProgress(endlessPrefs.getInt(prefix + "multiplier_progress", 0));
                        multiplierManager.setOvercharging(endlessPrefs.getBoolean(prefix + "multiplier_overcharging", false));
                        multiplierManager.setConsecutiveMisses(endlessPrefs.getInt(prefix + "multiplier_misses", 0));
                    } else {
                        currentLevelNum = 1;
                        targetScore = 50;
                        currentScore = 0;
                        totalRunScore = 0;
                        multiplierManager.reset();
                    }
                    isRunLoaded = true;
                    startRoundAfterCountdown(() -> GameModeManager.getInstance().getActiveStrategy().startEndlessGameplay(this));
                } else if (isBlitzMode) {
                    int savedAntHits = currentLevelAntHits;
                    setupLevel();
                    if (isRunRestored) {
                        // setupLevel() geht von einer neuen Runde aus: Ameisen-Zähler & Restzeit wieder einsetzen
                        currentLevelAntHits = savedAntHits;
                        updateAntsCounterDisplay();
                        if (progressTime != null) {
                            progressTime.setMax(60000);
                            progressTime.setProgress((int) timeLimitInMs);
                        }
                        if (tvTimeDisplay != null) {
                            tvTimeDisplay.setText(formatTimeMs((int) timeLimitInMs));
                        }
                    }
                    isBlitzCountdownRunning = true;
                    startRoundAfterCountdown(() -> {
                        isBlitzCountdownRunning = false;
                        startLevelGameplay();
                    });
                } else {
                    // setupLevel() setzt den Ameisen-Zähler auf 0 - beim Fortsetzen den gespeicherten Stand behalten
                    int savedAntHits = currentLevelAntHits;
                    setupLevel();
                    currentLevelAntHits = savedAntHits;
                    updateAntsCounterDisplay();
                    startRoundAfterCountdown(this::startLevelGameplay);
                }
            });
        }
    }

    // Speichert den Fortschritt erst, wenn der Spielstand geladen ist (sonst würde er mit Level 1 überschrieben)
    private void saveProgressIfLoaded() {
        if (!isEndlessMode || isRunLoaded) {
            GameModeManager.getInstance().saveProgress(this);
        }
    }

    @Override
    protected void onSaveInstanceState(@androidx.annotation.NonNull Bundle outState) {
        super.onSaveInstanceState(outState);
        boolean isRunActive = !isGameOver && !isDebugSandbox && (!isEndlessMode || isRunLoaded);
        outState.putBoolean(STATE_RUN_ACTIVE, isRunActive);
        if (!isRunActive) {
            return;
        }
        outState.putBoolean(STATE_ROUND_COUNTED, isRoundCounted);
        outState.putBoolean("hasTriggeredNewHighscore", hasTriggeredNewHighscore);
        outState.putInt("runMosquitos", runMosquitos);
        outState.putInt("runAnts", runAnts);
        outState.putInt("runGiantAnts", runGiantAnts);
        outState.putInt("runBosses", runBosses);
        outState.putInt("runMutatedBosses", runMutatedBosses);
        outState.putInt("runGolden", runGolden);
        outState.putInt("runZigzag", runZigzag);
        outState.putInt("runPanzer", runPanzer);
        outState.putInt("runHighestCombo", runHighestCombo);
        outState.putInt("runPowerUps", runPowerUps);
        outState.putInt("runDebuffs", runDebuffs);
        outState.putInt("runMysteryPowerUps", runMysteryPowerUps);
        if (isBlitzMode) {
            // Blitz-Runden werden nirgends dauerhaft gespeichert
            outState.putInt("currentLevelNum", currentLevelNum);
            outState.putInt("currentScore", currentScore);
            outState.putInt("targetScore", targetScore);
            outState.putInt("totalRunScore", totalRunScore);
            outState.putInt("currentLevelAntHits", currentLevelAntHits);
            outState.putInt("blitzMosquitoBonusPoints", blitzMosquitoBonusPoints);
            outState.putFloat("blitzSpawnRateMultiplier", blitzSpawnRateMultiplier);
            outState.putFloat("blitzMaxMosquitosLimit", blitzMaxMosquitosLimit);
            outState.putFloat("baseSpeed", baseSpeed);
            outState.putLong("timeLimitInMs", timeLimitInMs);
            outState.putInt("multiplierTier", multiplierManager.getTier());
            outState.putInt("multiplierProgress", multiplierManager.getProgress());
            outState.putBoolean("multiplierOvercharging", multiplierManager.isOvercharging());
            outState.putInt("multiplierConsecutiveMisses", multiplierManager.getConsecutiveMisses());
        }
    }

    private void restoreRunState(Bundle state) {
        isRoundCounted = state.getBoolean(STATE_ROUND_COUNTED);
        hasTriggeredNewHighscore = state.getBoolean("hasTriggeredNewHighscore");
        runMosquitos = state.getInt("runMosquitos");
        runAnts = state.getInt("runAnts");
        runGiantAnts = state.getInt("runGiantAnts");
        runBosses = state.getInt("runBosses");
        runMutatedBosses = state.getInt("runMutatedBosses");
        runGolden = state.getInt("runGolden");
        runZigzag = state.getInt("runZigzag");
        runPanzer = state.getInt("runPanzer");
        runHighestCombo = state.getInt("runHighestCombo");
        runPowerUps = state.getInt("runPowerUps");
        runDebuffs = state.getInt("runDebuffs");
        runMysteryPowerUps = state.getInt("runMysteryPowerUps");
        if (isBlitzMode) {
            currentLevelNum = state.getInt("currentLevelNum", currentLevelNum);
            currentScore = state.getInt("currentScore", currentScore);
            targetScore = state.getInt("targetScore", targetScore);
            totalRunScore = state.getInt("totalRunScore", totalRunScore);
            currentLevelAntHits = state.getInt("currentLevelAntHits", currentLevelAntHits);
            blitzMosquitoBonusPoints = state.getInt("blitzMosquitoBonusPoints", blitzMosquitoBonusPoints);
            blitzSpawnRateMultiplier = state.getFloat("blitzSpawnRateMultiplier", blitzSpawnRateMultiplier);
            blitzMaxMosquitosLimit = state.getFloat("blitzMaxMosquitosLimit", blitzMaxMosquitosLimit);
            baseSpeed = state.getFloat("baseSpeed", baseSpeed);
            timeLimitInMs = state.getLong("timeLimitInMs", timeLimitInMs);
            multiplierManager.setTier(state.getInt("multiplierTier"));
            multiplierManager.setProgress(state.getInt("multiplierProgress"));
            multiplierManager.setOvercharging(state.getBoolean("multiplierOvercharging"));
            multiplierManager.setConsecutiveMisses(state.getInt("multiplierConsecutiveMisses"));
        }
    }

    public void resetCombo() {
        if (isFreezeActive) {
            return; // Frier-Effekt bietet Schonfrist vor Combo-Reset
        }
        if (comboCount > 1) {
            playComboSound(soundComboFinished);
        }
        comboCount = 0;
        lastCatchTimeMs = 0;
        lastHyperComboTierReached = 0;
        hideHyperBorderEffect();
        if (tvComboCount != null) {
            tvComboCount.setText("Combo: 0");
            tvComboCount.setTextColor(Color.parseColor("#FF9800"));
        }
        if (progressComboTime != null) {
            progressComboTime.setProgress(0);
        }
        if (tvComboTime != null) {
            tvComboTime.setText("0.0s");
        }
    }

    private void trackStream(int streamId) {
        if (streamId > 0) {
            synchronized (allActiveEffectStreamIds) {
                allActiveEffectStreamIds.add(streamId);
                if (allActiveEffectStreamIds.size() > 60) {
                    java.util.Iterator<Integer> it = allActiveEffectStreamIds.iterator();
                    if (it.hasNext()) {
                        it.next();
                        it.remove();
                    }
                }
            }
        }
    }

    public void stopAllSpecialSoundsAndHandlers() {
        if (chainLightningHandler != null) {
            chainLightningHandler.removeCallbacksAndMessages(null);
        }
        if (powerUpHandler != null) {
            powerUpHandler.removeCallbacksAndMessages(null);
        }

        // Restzeit-Endzeitstempel der Power-Ups & Debuffs vollständig zurücksetzen
        doubleScoreEndTimeMs = 0L;
        magnetEndTimeMs = 0L;
        freezeEndTimeMs = 0L;
        blackHoleEndTimeMs = 0L;
        chainLightningEndTimeMs = 0L;
        slowdownEndTimeMs = 0L;
        shockEndTimeMs = 0L;
        scoreBlockEndTimeMs = 0L;
        lightsOutEndTimeMs = 0L;

        cancelAllActiveAnimators();

        scoreMultiplier = 1;
        if (overlayDarkness != null) {
            overlayDarkness.setVisibility(View.GONE);
        }

        if (soundPool != null) {
            if (goldenMueckeStreamId != 0) {
                soundPool.stop(goldenMueckeStreamId);
                goldenMueckeStreamId = 0;
            }
            if (blackHoleStreamId != 0) {
                soundPool.stop(blackHoleStreamId);
                blackHoleStreamId = 0;
            }
            if (chainLightningStreamId != 0) {
                soundPool.stop(chainLightningStreamId);
                chainLightningStreamId = 0;
            }
            if (magnetStreamId != 0) {
                soundPool.stop(magnetStreamId);
                magnetStreamId = 0;
            }
            if (freezeStreamId != 0) {
                soundPool.stop(freezeStreamId);
                freezeStreamId = 0;
            }
            if (bombStreamId != 0) {
                soundPool.stop(bombStreamId);
                bombStreamId = 0;
            }
            synchronized (activeRainbowStreamIds) {
                for (int streamId : activeRainbowStreamIds) {
                    soundPool.stop(streamId);
                }
                activeRainbowStreamIds.clear();
            }
            synchronized (allActiveEffectStreamIds) {
                for (int streamId : allActiveEffectStreamIds) {
                    soundPool.stop(streamId);
                }
                allActiveEffectStreamIds.clear();
            }
        }

        isMagnetActive = false;
        magnetDurationTicks = 0f;

        stopFreezeEffect();
        stopBlackHoleEffect();
    }

    private void cancelAllActiveAnimators() {
        if (scoreAnimator != null && scoreAnimator.isRunning()) {
            scoreAnimator.cancel();
        }
        if (totalScoreAnimator != null && totalScoreAnimator.isRunning()) {
            totalScoreAnimator.cancel();
        }
        if (bossHpAnimator != null && bossHpAnimator.isRunning()) {
            bossHpAnimator.cancel();
        }
        if (multiplierRainbowAnimator != null && multiplierRainbowAnimator.isRunning()) {
            multiplierRainbowAnimator.cancel();
        }
        if (multiplierEnergyAnimator != null && multiplierEnergyAnimator.isRunning()) {
            multiplierEnergyAnimator.cancel();
        }
        if (rainbowAnimator != null && rainbowAnimator.isRunning()) {
            rainbowAnimator.cancel();
        }
        if (activeMosquitos != null) {
            for (MueckeData m : new ArrayList<>(activeMosquitos)) {
                if (m != null && m.colorAnimator != null) {
                    m.colorAnimator.cancel();
                    m.colorAnimator = null;
                }
            }
        }
    }

    public void setupLevel() {
        stopAllSpecialSoundsAndHandlers();
        if (borderHandler != null) {
            borderHandler.removeCallbacksAndMessages(null);
        }
        if (countdownHandler != null) {
            countdownHandler.removeCallbacksAndMessages(null);
        }

        // Spielfeld vor dem Start / Countdown immer vollständig leeren
        if (gamePlayArea != null) {
            gamePlayArea.removeAllViews();
        }
        activeMosquitos.clear();
        activePowerUps.clear();

        if (isSwipeMode) {
            ensureSwipeTrailOverlay();
        }

        // Spawn-Timer & Power-Up-Effekte beim Levelaufstieg / Rundenstart zurücksetzen
        displayedScore = 0;
        displayedTotalScore = 0;
        spawnTimerTicks = 0f;
        bossSpawnTimerTicks = 0f;
        powerUpTimerTicks = 0f;
        isMagnetActive = false;
        magnetDurationTicks = 0f;
        stopBlackHoleEffect();
        stopFreezeEffect();
        isChainLightningActive = false;
        chainLightningDurationTicks = 0f;
        if (progressComboTime != null) {
            progressComboTime.setMax(5000);
            progressComboTime.setProgress(5000);
        }

        // GameModeManager Rundenstart aufrufen
        GameModeManager.getInstance().onRoundStart(this);

        currentLevelAntHits = 0; // Ameisen-Zähler für dieses Level zurücksetzen

        if (tvLevel != null) {
            tvLevel.setText(getString(R.string.hud_level, currentLevelNum));
        }
        if (containerBossHp != null) {
            containerBossHp.setVisibility(View.GONE);
        }
        if (tvTarget != null) {
            tvTarget.setText(getString(R.string.hud_target, targetScore));
        }

        // Ameisenanzeige aktualisieren
        updateAntsCounterDisplay();
        updateScoreDisplay();

        if (progressLevel != null) {
            progressLevel.setMax(targetScore);
            progressLevel.setProgress(currentScore);
        }

        if (isBlitzMode) {
            if (progressTime != null) {
                progressTime.setVisibility(View.VISIBLE);
                progressTime.setMax((int) timeLimitInMs);
                progressTime.setProgress((int) timeLimitInMs);
            }
            if (tvTimeDisplay != null) {
                tvTimeDisplay.setVisibility(View.VISIBLE);
            }
        } else {
            if (progressTime != null) {
                progressTime.setVisibility(View.GONE);
            }
            if (tvTimeDisplay != null) {
                tvTimeDisplay.setVisibility(View.GONE);
            }
        }

        // 3D-Level-Hintergrundwechselsystem für bg_cyan und bg_red
        ImageView bgCyan = findViewById(R.id.bg_cyan);
        ImageView bgRed = findViewById(R.id.bg_red);

        if (bgCyan != null && bgRed != null) {
            try {
                int bgResId;
                if (isBlitzMode) {
                    bgResId = R.drawable.mueckenstarthintergrund;
                } else {
                    switch (currentLevelNum) {
                        case 1:
                            bgResId = R.drawable.mueckenstarthintergrund;
                            break;
                        case 2:
                            bgResId = R.drawable.muecken_level_hintergrund2;
                            break;
                        case 3:
                            bgResId = R.drawable.muecken_level_hintergrund3;
                            break;
                        case 4:
                            bgResId = R.drawable.muecken_level_hintergrund4;
                            break;
                        case 5:
                        default:
                            bgResId = R.drawable.muecken_level_hintergrund5;
                            break;
                    }
                }

                bgCyan.setImageResource(bgResId);
                bgRed.setImageResource(bgResId);
            } catch (Exception e) {
                // Fängt unerwartete Ressourcenfehler ab
            }
        }
    }

    // Startet eine neue Runde nach dem Countdown. Wird der Countdown durch eine Pause unterbrochen,
    // bleibt der Rundenstart gemerkt und wird von resumeGame() nachgeholt.
    private void startRoundAfterCountdown(Runnable roundStart) {
        pendingRoundStart = roundStart;
        if (isPaused) {
            isCountdownActive = false;
            return;
        }
        waitForSoundAndStart(() -> startCountdownAndRun(this::runPendingRoundStart));
    }

    private void runPendingRoundStart() {
        Runnable roundStart = pendingRoundStart;
        pendingRoundStart = null;
        if (roundStart != null) {
            roundStart.run();
        }
    }

    // Bricht einen laufenden Countdown ab, ohne dessen Aktion auszuführen
    private void interruptCountdown() {
        countdownHandler.removeCallbacksAndMessages(null);
        if (activeCountdownOverlay != null && mainLayout != null) {
            mainLayout.removeView(activeCountdownOverlay);
        }
        activeCountdownOverlay = null;
        isCountdownActive = false;
    }

    // Wartet bei Bedarf kurz, bis der SoundPool-Audiobuffer fertig geladen ist
    private void waitForSoundAndStart(Runnable action) {
        if (isCountdownSoundLoaded) {
            action.run();
        } else {
            // Wartet 500ms, damit der Audiotreiber soundCountdown1 garantiert im Speicher hat
            countdownHandler.postDelayed(action, 500);
        }
    }

    // Zeigt einen präzisen 1-Sekunden-Takt Countdown (3, 2, 1, LOS!) an und sperrt das Spielfeld
    private void startCountdownAndRun(Runnable onFinished) {
        // Alte Countdown-Callbacks und ein eventuell noch offenes Overlay IMMER zuerst entfernen!
        countdownHandler.removeCallbacksAndMessages(null);
        if (activeCountdownOverlay != null && mainLayout != null) {
            mainLayout.removeView(activeCountdownOverlay);
            activeCountdownOverlay = null;
        }

        if (mainLayout == null || isGameOver || isDestroyed()) {
            isCountdownActive = false;
            return;
        }
        if (isDebugSandbox && !isCountdownActive) {
            if (onFinished != null) {
                onFinished.run();
            }
            return;
        }
        isCountdownActive = true;

        // Vollflächiger Klickschutz: Verhindert jedes Antippen von Mücken während des Zählens!
        FrameLayout countdownOverlay = new FrameLayout(this);
        countdownOverlay.setLayoutParams(new ViewGroup.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT
        ));
        countdownOverlay.setClickable(true);
        countdownOverlay.setFocusable(true);
        countdownOverlay.setElevation(40f);

        TextView tvCountdown = new TextView(this);
        tvCountdown.setTextSize(85f);
        tvCountdown.setTypeface(null, Typeface.BOLD);
        tvCountdown.setTextColor(Color.parseColor("#FFD700"));
        tvCountdown.setShadowLayer(25f, 0f, 0f, Color.parseColor("#9C27B0"));

        FrameLayout.LayoutParams textParams = new FrameLayout.LayoutParams(
                FrameLayout.LayoutParams.WRAP_CONTENT,
                FrameLayout.LayoutParams.WRAP_CONTENT
        );
        textParams.gravity = android.view.Gravity.CENTER;
        tvCountdown.setLayoutParams(textParams);

        countdownOverlay.addView(tvCountdown);
        mainLayout.addView(countdownOverlay);
        activeCountdownOverlay = countdownOverlay;

        final String[] steps = {"3", "2", "1", getString(R.string.countdown_go)};

        Runnable countdownStep = new Runnable() {
            int stepIndex = 0;

            @Override
            public void run() {
                if (isGameOver || mainLayout == null) {
                    if (mainLayout != null) {
                        mainLayout.removeView(countdownOverlay);
                    }
                    if (activeCountdownOverlay == countdownOverlay) {
                        activeCountdownOverlay = null;
                    }
                    isCountdownActive = false;
                    return;
                }

                if (stepIndex < steps.length) {
                    tvCountdown.setText(steps[stepIndex]);

                    switch (stepIndex) {
                        case 0: // 3
                            tvCountdown.setTextColor(Color.parseColor("#FFD700"));
                            if (soundPool != null && soundVolume > 0f) {
                                soundPool.play(soundCountdown1, soundVolume, soundVolume, 10, 0, 1.0f);
                            }
                            break;
                        case 1: // 2
                            tvCountdown.setTextColor(Color.parseColor("#FFD700"));
                            if (soundPool != null && soundVolume > 0f) {
                                soundPool.play(soundCountdown2, soundVolume, soundVolume, 10, 0, 1.0f);
                            }
                            break;
                        case 2: // 1
                            tvCountdown.setTextColor(Color.parseColor("#FFD700"));
                            if (soundPool != null && soundVolume > 0f) {
                                soundPool.play(soundCountdown3, soundVolume, soundVolume, 10, 0, 1.0f);
                            }
                            break;
                        case 3: // LOS!
                            tvCountdown.setTextColor(Color.parseColor("#4CAF50"));
                            if (soundPool != null && soundVolume > 0f) {
                                soundPool.play(soundGo, soundVolume, soundVolume, 10, 0, 1.0f);
                            }
                            break;
                    }

                    // Knackige Animation
                    tvCountdown.setScaleX(1.5f);
                    tvCountdown.setScaleY(1.5f);
                    tvCountdown.animate()
                            .scaleX(1.0f)
                            .scaleY(1.0f)
                            .setDuration(250)
                            .start();

                    stepIndex++;
                    countdownHandler.postDelayed(this, 1000L);
                } else {
                    mainLayout.removeView(countdownOverlay);
                    if (activeCountdownOverlay == countdownOverlay) {
                        activeCountdownOverlay = null;
                    }
                    isCountdownActive = false;
                    if (onFinished != null) {
                        onFinished.run();
                    }
                }
            }
        };

        countdownStep.run();
    }

    public void startLevelGameplay() {
        if (isDestroyed()) return;
        isLevelUpInProgress = false;
        isCountdownActive = false; // Countdown-Sperre für Gameplay zwingend aufheben!
        if (isBlitzMode && isBlitzCountdownRunning) return;
        if (currentLevelNum == 1 && !isRoundCounted) {
            isRoundCounted = true;
            incrementStat("total_games_played");
        }
        if (isGameOver) return;

        // Spielfeld vor dem Spawn sauber leeren
        if (gamePlayArea != null) {
            gamePlayArea.removeAllViews();
        }
        activeMosquitos.clear();
        activePowerUps.clear();

        if (isSwipeMode) {
            ensureSwipeTrailOverlay();
        }

        // Spawnt die Königin in jedem 5. Level (Level 5, 10, 15, 20, usw.)
        // im Sandbox-Modus bleibt das Feld nach dem Level-Up leer
        if (!isDebugSandbox) {
            if (currentLevelNum % 5 == 0) {
                if (currentLevelNum == 5) {
                    spawnBossMuecke(); // Standard-Königin in Level 5
                } else {
                    spawnMutatedBossQueen();
                }
            }

            for (int i = 0; i < maxMosquitos; i++) {
                spawnMuecke();
            }
        }

        lastFrameTimeNanos = 0; // Verhindert Zeitsprünge beim Levelwechsel
        fpsCounter = 0;

        Choreographer.getInstance().removeFrameCallback(frameCallback);
        Choreographer.getInstance().postFrameCallback(frameCallback);

        startTimer();
    }

    private final Choreographer.FrameCallback frameCallback = new Choreographer.FrameCallback() {
        @Override
        public void doFrame(long frameTimeNanos) {
            if (isDestroyed()) {
                return; // Activity ist beendet: Schleife nicht erneut anmelden
            }
            if (isGameOver || isPaused || isCountdownActive) {
                Choreographer.getInstance().postFrameCallback(this);
                return;
            }
            if (lastFrameTimeNanos == 0) {
                lastFrameTimeNanos = frameTimeNanos;
            }

            long elapsedNanos = frameTimeNanos - lastFrameTimeNanos;

            // Dynamische Drosselung für alle FPS-Limits
            // 10% Toleranz (0.90f), um Mikroruckler durch minimale VSync-Abweichungen zu verhindern
            long minFrameIntervalNanos = (long) ((1000000000L / (float) targetFps) * 0.90f);

            if (elapsedNanos < minFrameIntervalNanos) {
                // Frame kommt zu früh für das gewählte Limit = Frame überspringen
                Choreographer.getInstance().postFrameCallback(this);
                return; // Überspringe diesen Frame für stabile 60 FPS
            }

            float deltaSeconds = elapsedNanos / 1000000000f;
            lastFrameTimeNanos = frameTimeNanos;

            float deltaFactor = deltaSeconds * 60.0f;
            if (deltaFactor > 3.0f) {
                deltaFactor = 1.0f;
            }

            runGameLogic(deltaFactor);
            Choreographer.getInstance().postFrameCallback(this);
        }
    };

    private void runGameLogic(float deltaFactor) {
        long now = System.currentTimeMillis();
        if (scoreBlockEndTimeMs > now) {
            scoreMultiplier = 0;
        } else if (doubleScoreEndTimeMs > now) {
            scoreMultiplier = 2;
        } else {
            scoreMultiplier = 1;
        }

        updateProgressLevelGoldenPulse();
        updateMultiplierHud();
        updateActivePowerUpBadges();
        updateComboHud();
        updateAntsCounterDisplay();
        // FPS-Zähler im Spiel
        fpsCounter++;
        if (now - lastFpsTime >= 1000) {
            int currentFps = fpsCounter;
            fpsCounter = 0;
            lastFpsTime = now;
            if (tvFps != null) {
                boolean showFps = getSharedPreferences("SettingsPrefs", MODE_PRIVATE).getBoolean("gfx_show_fps", true);
                tvFps.setVisibility(showFps ? View.VISIBLE : View.GONE);
                if (showFps) {
                    tvFps.setText("FPS: " + currentFps);
                }
            }
        }

        // Mikro-Vibrations-Jitter für die Multiplikator-Anzeige je nach Stufe
        if (multiplierManager != null && tvMultiplierDisplay != null) {
            int tier = multiplierManager.getTier();
            if (tier >= 2 && tvMultiplierDisplay.animate().getDuration() <= 0) {
                float intensity = (tier - 1) * 0.35f; // 0.35px bei x2 bis 3.15x bei x10
                if (multiplierManager.isOvercharging()) {
                    intensity = 4.2f;
                }
                float jitterX = (random.nextFloat() - 0.5f) * intensity;
                float jitterY = (random.nextFloat() - 0.5f) * intensity;
                tvMultiplierDisplay.setTranslationX(jitterX);
                tvMultiplierDisplay.setTranslationY(jitterY);
            } else if (tvMultiplierDisplay != null) {
                tvMultiplierDisplay.setTranslationX(0f);
                tvMultiplierDisplay.setTranslationY(0f);
            }
        }

        if (!isDebugSandbox) {
            runTimeTicks += deltaFactor;
            if (runTimeTicks >= 60) {
                runTimeTicks -= 60;
                currentRunTimeSeconds++;
            }
        }

        List<MueckeData> toDespawn = new ArrayList<>();
        for (MueckeData muecke : activeMosquitos) {
            // Freeze stoppt das Altern/Despawnen aller Insekten (Mücken & Ameisen)
            if (isFreezeActive) {
                continue;
            }

            if (!isManualDragDebugEnabled && muecke.maxLifeTicks > 0) {
                muecke.ageTicks += deltaFactor;
                if (muecke.ageTicks >= muecke.maxLifeTicks) {
                    toDespawn.add(muecke);
                    continue;
                }
            }

            if (muecke.isBoss && muecke.view != null) {
                float pulse = 1.0f + 0.15f * (float) Math.sin(System.currentTimeMillis() / 200.0);
                muecke.view.setScaleX(pulse);
                muecke.view.setScaleY(pulse);
            }
        }

        for (MueckeData muecke : activeMosquitos) {
            if (isBlackHoleActive && !muecke.isAnt && !muecke.isGiantAnt) {
                continue;
            }

            // Freeze stoppt die Bewegung absolut aller Insekten (Mücken & Ameisen)
            if (isFreezeActive) {
                continue;
            }

            // Wenn manueller Drag-Modus aktiv ist, stehen alle Insekten still & behalten ihre manuelle Drehung
            if (!isManualDragDebugEnabled) {
                muecke.x += muecke.vx * deltaFactor;
                muecke.y += muecke.vy * deltaFactor;

                // Richtungs-Offset aus den individuellen Mücken-Daten verwenden
                float angleOffset = muecke.angleOffset;

                // Flugrichtung-Winkel aus Bewegungsvektor (vx, vy) berechnen
                float targetAngle = (float) Math.toDegrees(Math.atan2(muecke.vy, muecke.vx)) + angleOffset;

                // Kürzeste Differenz für geschmeidige 360°-Drehung berechnen (verhindert Ruckler)
                float diff = (targetAngle - muecke.rotation + 180f) % 360f - 180f;
                if (diff < -180f) {
                    diff += 360f;
                }

                // Drehanimation anwenden
                if (muecke.isZigZag) {
                    muecke.rotation += diff * Math.min(1.0f, 0.85f * deltaFactor); // Blitzschnelle Drehung bei Haken
                } else {
                    muecke.rotation += diff * Math.min(1.0f, 0.25f * deltaFactor); // Sanfte, natürliche Drehanimation
                }
            }

            if (muecke.isZigZag) {
                muecke.zigzagTimer += deltaFactor;
                if (muecke.zigzagTimer >= 20f) {
                    muecke.zigzagTimer = 0f;
                    float angle = random.nextFloat() * 2 * (float) Math.PI;
                    float currentSpeed = baseSpeed * 1.3f;
                    muecke.vx = (float) Math.cos(angle) * currentSpeed;
                    muecke.vy = (float) Math.sin(angle) * currentSpeed;
                }
            }

            // Rotation aktualisieren, falls Drehgeschwindigkeit gesetzt ist
            int validWidth = areaWidth > 120 ? areaWidth : gamePlayArea.getWidth();
            int validHeight = areaHeight > 120 ? areaHeight : gamePlayArea.getHeight();

            // Echte Größe der Mücke nutzen (Fallback 100px, falls noch nicht gemessen)
            int mueckeW = (muecke.view != null && muecke.view.getWidth() > 0) ? muecke.view.getWidth() : 100;
            int mueckeH = (muecke.view != null && muecke.view.getHeight() > 0) ? muecke.view.getHeight() : 100;

            // Linker & rechter Rand (inklusive Zurücksetzen auf die Kante!)
            if (muecke.x < 0) {
                muecke.x = 0;
                muecke.vx = Math.abs(muecke.vx); // Zwingt Bewegung nach rechts
            } else if (muecke.x > validWidth - mueckeW) {
                muecke.x = validWidth - mueckeW;
                muecke.vx = -Math.abs(muecke.vx); // Zwingt Bewegung nach links
            }

            // Oberer & unterer Rand (inklusive Zurücksetzen auf die Kante!)
            if (muecke.y < 0) {
                muecke.y = 0;
                muecke.vy = Math.abs(muecke.vy); // Zwingt Bewegung nach unten
            } else if (muecke.y > validHeight - mueckeH) {
                muecke.y = validHeight - mueckeH;
                muecke.vy = -Math.abs(muecke.vy); // Zwingt Bewegung nach oben
            }
            // Position und Drehung auf die View anwenden
            if (muecke.view != null) {
                // Drehung in die Mitte des Bildes setzen
                if (muecke.view.getWidth() > 0) {
                    muecke.view.setPivotX(muecke.view.getWidth() / 2f);
                    muecke.view.setPivotY(muecke.view.getHeight() / 2f);
                }
                muecke.view.setX(muecke.x);
                muecke.view.setY(muecke.y);
                muecke.view.setRotation(muecke.rotation);
            }
        }

        for (MueckeData despawned : toDespawn) {
            if (isFreezeActive && !despawned.isAnt && !despawned.isGiantAnt) {
                continue;
            }
            if (despawned.view != null && gamePlayArea != null) {
                gamePlayArea.removeView(despawned.view);
            }

            // Entwickler-Pfeil vom Spielfeld löschen
            if (despawned.debugArrowView != null && gamePlayArea != null) {
                gamePlayArea.removeView(despawned.debugArrowView);
                despawned.debugArrowView = null;
            }
            activeMosquitos.remove(despawned);

            if (!isDebugSandbox) {
                spawnMuecke();
            }
        }

        // Power-Ups & Debuffs nach 5 Sekunden despawnen
        List<PowerUpData> powerUpsToDespawn = new ArrayList<>();
        for (PowerUpData powerUp : activePowerUps) {
            // Kein Despawn für Power-Ups im Drag-Modus
            if (!isManualDragDebugEnabled) {
                powerUp.ageTicks += deltaFactor;
            }
            if (powerUp.ageTicks >= powerUp.maxLifeTicks) {
                powerUpsToDespawn.add(powerUp);
            }
        }
        for (PowerUpData despawned : powerUpsToDespawn) {
            if (despawned.view != null && gamePlayArea != null) {
                gamePlayArea.removeView(despawned.view);
            }
            // Gelben Pfeil beim Despawnen des Power-Ups entfernen
            if (despawned.debugArrowView != null && gamePlayArea != null) {
                gamePlayArea.removeView(despawned.debugArrowView);
                despawned.debugArrowView = null;
            }
            activePowerUps.remove(despawned);
        }

        // Dynamische Spawnrate je nach Multiplikator & Spielfeld-Belegung
        if (!isDebugSandbox && !(isBlitzMode && isBlitzCountdownRunning)) {
            spawnTimerTicks += deltaFactor;

            // Flottere Spawn-Intervalle im Normal-Modus
            int baseTicks = isBlitzMode ? GameProbabilities.SPAWN_BASE_TICKS_BLITZ : (isEndlessMode ? GameProbabilities.SPAWN_BASE_TICKS_ENDLESS : (isSwipeMode ? GameProbabilities.SPAWN_BASE_TICKS_SWIPE : GameProbabilities.SPAWN_BASE_TICKS_NORMAL));

            // Dynamische Beschleunigung: Wenn das Spielfeld leerer ist (< 50% Belegung), Spawn-Intervall halbieren
            if (activeMosquitos.size() < (maxMosquitos / 2)) {
                baseTicks = Math.max(GameProbabilities.SPAWN_ACCELERATION_MIN_TICKS, baseTicks / 2);
            }

            int spawnThreshold = Math.max(15, (int) (baseTicks / blitzSpawnRateMultiplier));

            if (spawnTimerTicks >= spawnThreshold) {
                spawnTimerTicks = 0f;

                if (isBlitzMode) {
                    if (getActiveFlyingMosquitosCount() < 5 || getActiveAntsCount() < 3) {
                        spawnMuecke();
                    }
                } else {
                    if (activeMosquitos.size() < maxMosquitos) {
                        spawnMuecke();
                    }
                }
            }

            // Dezentraler Aufruf über den PowerUpSpawnManager
            PowerUpSpawnManager.GameMode mode = isBlitzMode ? PowerUpSpawnManager.GameMode.BLITZ : (isEndlessMode ? PowerUpSpawnManager.GameMode.ENDLESS : PowerUpSpawnManager.GameMode.NORMAL);

            if (PowerUpSpawnManager.getInstance().shouldSpawn(deltaFactor, activePowerUps.size(), mode)) {
                PowerUpType type = PowerUpSpawnManager.getInstance().getRandomPowerUpForMode(mode);
                spawnPowerUpWithType(type);
            }

        }
        // Anziehen & Festhalten für 5 Sekunden
        if (isMagnetActive) {
            magnetDurationTicks -= deltaFactor;
            if (magnetDurationTicks <= 0) {
                // Freigabe nach Ablauf der 5 Sekunden
                isMagnetActive = false;
                if (magnetStreamId != 0 && soundPool != null) {
                    soundPool.stop(magnetStreamId);
                    magnetStreamId = 0;
                }
            } else {
                for (MueckeData m : activeMosquitos) {
                    if (m != null && m.view != null && !m.isAnt && !m.isGiantAnt) {
                        float dx = magnetTargetX - m.x;
                        float dy = magnetTargetY - m.y;
                        float dist = (float) Math.hypot(dx, dy);

                        if (dist <= 10f) {
                            // Mücke hat das Zentrum erreicht = Fixieren auf den Punkt
                            m.x = magnetTargetX;
                            m.y = magnetTargetY;
                            m.vx = 0f;
                            m.vy = 0f;
                        } else {
                            // Mücke fliegt direkt auf den Magnet-Zielpunkt zu
                            float pullSpeed = baseSpeed * 2.2f;
                            m.vx = (dx / dist) * pullSpeed;
                            m.vy = (dy / dist) * pullSpeed;
                        }
                    }
                }
            }
        } else {
            // Nach Ablauf des Magneten: Feststehende Mücken wieder freigeben
            for (MueckeData m : activeMosquitos) {
                if (m != null && !m.isAnt && !m.isGiantAnt && m.vx == 0f && m.vy == 0f) {
                    float angle = random.nextFloat() * 2 * (float) Math.PI;
                    float speed = baseSpeed;
                    m.vx = (float) Math.cos(angle) * speed;
                    m.vy = (float) Math.sin(angle) * speed;
                }
            }
        }

        MueckeData boss = getActiveBoss();
        if (boss != null && !isDebugSandbox) {
            bossSpawnTimerTicks += deltaFactor;
            if (bossSpawnTimerTicks >= 120f) { // alle 2 Sekunden
                bossSpawnTimerTicks = 0f;
                if (activeMosquitos.size() < 15) {
                    spawnMueckeFromBoss(boss);
                }
            }
        }

        if (isBlackHoleActive) {
            blackHoleDurationTicks -= deltaFactor;
            if (blackHoleDurationTicks <= 0 || (blackHoleEndTimeMs > 0 && System.currentTimeMillis() >= blackHoleEndTimeMs)) {
                stopBlackHoleEffect();
            } else {
                float centerX = gamePlayArea != null ? gamePlayArea.getWidth() / 2f : 500f;
                float centerY = gamePlayArea != null ? gamePlayArea.getHeight() / 2f : 500f;

                List<MueckeData> mosquitosCopy = new ArrayList<>(activeMosquitos);
                for (MueckeData m : mosquitosCopy) {
                    if (m != null && m.view != null) {
                        if (m.isAnt || m.isGiantAnt) {
                            continue; // Ameisen bleiben unberührt
                        }

                        float mCenterX = m.x + (m.view.getWidth() > 0 ? m.view.getWidth() / 2f : 500f);
                        float mCenterY = m.y + (m.view.getHeight() > 0 ? m.view.getHeight() / 2f : 500f);

                        float dx = centerX - mCenterX;
                        float dy = centerY - mCenterY;
                        float dist = (float) Math.hypot(dx, dy);

                        if (m.isBoss) {
                            if (dist <= 50f) {
                                m.hp -= 15;
                                triggerVibration(100);
                                if (m.hp <= 0) {
                                    gamePlayArea.removeView(m.view);
                                    activeMosquitos.remove(m);
                                    onBossDefeated(m.pointsReward > 0 ? m.pointsReward : 20);
                                } else {
                                    showToast("\uD83C\uDF0C Schwarzes Loch zieht Königin! Noch " + m.hp + " HP", "\uD83C\uDF0C Black Hole pulls queen! " + m.hp + " HP left");
                                }
                            } else {
                                float pullSpeed = baseSpeed * 2.0f;
                                m.vx = (dx / dist) * pullSpeed;
                                m.vy = (dy / dist) * pullSpeed;
                                m.x += m.vx * deltaFactor;
                                m.y += m.vy * deltaFactor;
                            }
                        } else {
                            if (dist <= 40f) {
                                if (m.debugArrowView != null && gamePlayArea != null) {
                                    gamePlayArea.removeView(m.debugArrowView);
                                    m.debugArrowView = null;
                                }
                                activeMosquitos.remove(m);
                                animateCatchAndRemove(m.view, () -> {
                                    handleMosquitoElimination(m);
                                });
                            } else {
                                float spiralAngle = (float) Math.atan2(dy, dx) + 0.4f;
                                float pullSpeed = baseSpeed * 3.8f;
                                m.vx = (float) Math.cos(spiralAngle) * pullSpeed;
                                m.vy = (float) Math.sin(spiralAngle) * pullSpeed;
                                m.x += m.vx * deltaFactor;
                                m.y += m.vy * deltaFactor;

                                float scale = Math.max(0.35f, dist / 350f);
                                m.view.setScaleX(scale);
                                m.view.setScaleY(scale);
                            }
                        }
                    }
                }
            }
        }

        if (isChainLightningActive) {
            chainLightningDurationTicks -= deltaFactor;
            if (chainLightningDurationTicks <= 0) {
                isChainLightningActive = false;
                chainLightningDurationTicks = 0f;
            }
        }

        if (isFreezeActive) {
            freezeDurationTicks -= deltaFactor;
            if (freezeDurationTicks <= 0 || (freezeEndTimeMs > 0 && System.currentTimeMillis() >= freezeEndTimeMs)) {
                stopFreezeEffect();
            }
        }

        if (isHitboxDebugEnabled || isTouchPositionDebugEnabled) {
            StringBuilder sb = new StringBuilder();

            if (isHitboxDebugEnabled) {
                if (hitboxOverlayView == null && gamePlayArea != null) {
                    hitboxOverlayView = new HitboxDebugOverlayView(this, activeMosquitos, activePowerUps, gamePlayArea);
                    hitboxOverlayView.setLayoutParams(new ViewGroup.LayoutParams(
                            ViewGroup.LayoutParams.MATCH_PARENT,
                            ViewGroup.LayoutParams.MATCH_PARENT
                    ));
                    hitboxOverlayView.setClickable(false);
                    hitboxOverlayView.setElevation(100f);
                    gamePlayArea.addView(hitboxOverlayView);
                }
                if (hitboxOverlayView != null) {
                    hitboxOverlayView.setVisibility(View.VISIBLE);
                    hitboxOverlayView.invalidate();
                }

                sb.append("🎯 DEBUG HITBOXEN: Aktiv | Tiere: ").append(activeMosquitos.size()).append("\n");

                for (int i = 0; i < activeMosquitos.size(); i++) {
                    MueckeData m = activeMosquitos.get(i);
                    if (m.view != null) {
                        // Entwickler-Pfeil direkt neben dem Tier-Icon verwalten
                        if (m.debugArrowView == null && gamePlayArea != null) {
                            TextView arrow = new TextView(this);
                            arrow.setText("➔"); // Grüner Richtungspfeil
                            arrow.setTextColor(Color.parseColor("#00FF00"));
                            arrow.setTextSize(16f);
                            arrow.setTypeface(null, Typeface.BOLD);
                            arrow.setClickable(false);

                            m.debugArrowView = arrow;
                            gamePlayArea.addView(arrow);
                        }

                        if (m.debugArrowView != null) {
                            // Bewegungsrichtung aus Vektor (vx, vy) oder aus manueller Drag-Rotation berechnen
                            float moveAngle = isManualDragDebugEnabled ? (m.rotation - m.angleOffset) : (float) Math.toDegrees(Math.atan2(m.vy, m.vx));

                            // Pfeil direkt rechts neben dem Insekt-Icon positionieren & drehen
                            float mueckeW = m.view.getWidth() > 0 ? m.view.getWidth() : 100f;
                            m.debugArrowView.setX(m.x + mueckeW + 4f);
                            m.debugArrowView.setY(m.y);
                            m.debugArrowView.setRotation(moveAngle);
                            m.debugArrowView.setVisibility(View.VISIBLE);
                        }
                    }

                    if (i < 3) { // Zeigt die ersten 3 Tiere mit exakten XYZ-Koordinaten im HUD an
                        sb.append("🦟 [#").append(i + 1).append("] X: ").append((int) m.x)
                                .append(" | Y: ").append((int) m.y)
                                .append(" | Rot: ").append((int) m.rotation)
                                .append("°\n");
                    }
                }

                for (PowerUpData p : activePowerUps) {
                    if (p.view != null) {
                        // Gelber Entwickler-Pfeil für Power-Ups & Debuffs
                        if (isManualDragDebugEnabled || isHitboxDebugEnabled) {
                            if (p.debugArrowView == null && gamePlayArea != null) {
                                TextView arrow = new TextView(this);
                                arrow.setText("➔");
                                arrow.setTextColor(Color.parseColor("#FFFF00")); // Gelber Pfeil
                                arrow.setTextSize(14f);
                                arrow.setTypeface(null, Typeface.BOLD);
                                p.debugArrowView = arrow;
                                gamePlayArea.addView(arrow);
                            }

                            if (p.debugArrowView != null) {
                                float pw = p.view.getWidth() > 0 ? p.view.getWidth() : 110f;
                                p.debugArrowView.setX(p.x + pw + 4f);
                                p.debugArrowView.setY(p.y);
                                p.debugArrowView.setVisibility(View.VISIBLE);
                            }
                        }
                    }
                }
            }

            // Live-Maus/Touch- & Klickpositionen anzeigen
            if (isTouchPositionDebugEnabled) {
                sb.append("👆 Live-Touch/Maus: X: ").append((int) debugCurrentTouchX)
                        .append(" | Y: ").append((int) debugCurrentTouchY).append("\n")
                        .append("💥 Letzter Klick: X: ").append((int) debugLastClickX)
                        .append(" | Y: ").append((int) debugLastClickY).append("\n");
            }

            if (tvDebugCoordsHud != null) {
                tvDebugCoordsHud.setVisibility(View.VISIBLE);
                tvDebugCoordsHud.setText(sb.toString().trim());
            }
        } else {
            // Hitbox-Hintergründe zurücksetzen, wenn Debug deaktiviert ist
            if (hitboxOverlayView != null && gamePlayArea != null) {
                gamePlayArea.removeView(hitboxOverlayView);
                hitboxOverlayView = null;
            }
            // Insekten-Pfeile ausblenden
            for (MueckeData m : activeMosquitos) {
                if (m.debugArrowView != null) {
                    m.debugArrowView.setVisibility(View.GONE);
                }
            }
            // Auch Power-Up- & Debuff-Pfeile ausblenden
            for (PowerUpData p : activePowerUps) {
                if (p.debugArrowView != null) {
                    p.debugArrowView.setVisibility(View.GONE);
                }
            }
            if (tvDebugCoordsHud != null) {
                tvDebugCoordsHud.setVisibility(View.GONE);
            }
        }

        // Mini-Musikplayer im Debug-Modus oben rechts anzeigen (nur wenn nicht, pausiert oder Game Over)
        if (hugDebugMusicPlayer != null) {
            boolean showDebugHud = isDebugSandbox;
            hugDebugMusicPlayer.setVisibility(showDebugHud ? View.VISIBLE : View.GONE);
        }
    }

    public void spawnMuecke() {
        if (isCountdownActive || (isBlitzMode && isBlitzCountdownRunning)) return;
        if (gamePlayArea == null || isGameOver || isFreezeActive || isBlackHoleActive || isLevelUpInProgress) {
            return;
        }

        if (!isDebugSandbox) {
            if (isBlitzMode) {
                if (getActiveFlyingMosquitosCount() >= 5 && getActiveAntsCount() >= 3) {
                    return;
                }
            } else if (activeMosquitos.size() >= maxMosquitos) {
                return;
            }
        }

        // Verwende feste, sichere Werte für die Mitte, falls das Layout noch nicht vermessen ist
        int validWidth = areaWidth > 120 ? areaWidth : 800;
        int validHeight = areaHeight > 120 ? areaHeight : 1200;

        ImageView insektView = new ImageView(this);
        ConstraintLayout.LayoutParams params = new ConstraintLayout.LayoutParams(100, 100);
        insektView.setLayoutParams(params);

        // Berechne die exakte Mitte
        float centerX = validWidth / 2f - 50f;
        float centerY = validHeight / 2f - 50f;

        // Absolut sichere mathematische Streuung ohne "Minus-Werte" im nextInt()
        // random.nextInt(60) generiert Werte von 0 bis 59. Danach ziehen wir erst 30 ab.
        float offsetX = random.nextInt(60) - 30;
        float offsetY = random.nextInt(60) - 30;

        float startX = centerX + offsetX;
        float startY = centerY + offsetY;

        insektView.setX(startX);
        insektView.setY(startY);

        MueckeData data = new MueckeData();
        data.view = insektView;
        data.x = startX;
        data.y = startY;

        // Bilder zuweisen mit try-catch-Schutz
        float chance = random.nextFloat();
        if (isEndlessMode) {
            if ((chance >= GameProbabilities.SPAWN_THRESHOLD_ZIGZAG && chance < (GameProbabilities.SPAWN_THRESHOLD_ZIGZAG + 0.030f)) 
                    || (chance >= (GameProbabilities.SPAWN_THRESHOLD_ZIGZAG + 0.100f) && chance < (GameProbabilities.SPAWN_THRESHOLD_ANT + 0.080f))) {
                chance = GameProbabilities.ENDLESS_ANT_REROUTE_VALUE; // Im Endlos-Modus Ameisen auf normale Mücke umleiten
            }
        }

        try {
            if (chance < GameProbabilities.SUPER_RAINBOW_SPAWN_CHANCE && multiplierManager != null && multiplierManager.getTier() >= 10) {
                // 0,2% Chance für die seltene Groß-Regenbogen-Mücke (strikt erst ab erreichtem x10-Multiplikator)
                data.isSuperRainbow = true;
                data.isRainbow = true;
                data.isAnt = false;
                data.isGiantAnt = false;
                data.goldenVariant = 0;
                data.maxLifeTicks = 450; // 7,5 Sekunden Lebensdauer
                data.angleOffset = 90f; // Drehung in Flugrichtung wie normale Mücken

                insektView.setImageResource(R.drawable.muecke);

                // Deutlich größere Skalierung (140x140 dp - ca. 1.4x der Standardgröße)
                params.width = 140;
                params.height = 140;
                insektView.setLayoutParams(params);

                // Leuchtender, pulsierender goldener Aura-Rahmen um Sprite
                GradientDrawable superGlow = new GradientDrawable();
                superGlow.setColor(Color.TRANSPARENT);
                superGlow.setStroke(8, Color.parseColor("#FFD700")); // 8px goldene Aura
                superGlow.setCornerRadius(90f);
                insektView.setBackground(superGlow);
                insektView.setPadding(10, 10, 10, 10);
                Background3DHelper.applyGlowPulseAnimation(insektView);
                if (soundPool != null && soundVolume > 0f) {
                    int streamId = soundPool.play(soundSuperRainbowSpawn, soundVolume, soundVolume, 1, 0, 1.0f);
                    if (streamId > 0) {
                        data.soundStreamId = streamId;
                        activeRainbowStreamIds.add(streamId);
                    }
                }

                // Regenbogen-Farblauf des Sprites
                float[] hsv = new float[]{0f, 1f, 1f};
                ValueAnimator colorAnim = ValueAnimator.ofFloat(0f, 360f);
                colorAnim.setDuration(1200);
                colorAnim.setRepeatCount(ValueAnimator.INFINITE);
                colorAnim.setInterpolator(new LinearInterpolator());
                colorAnim.addUpdateListener(animation -> {
                    hsv[0] = (float) animation.getAnimatedValue();
                    int color = Color.HSVToColor(hsv);
                    insektView.setColorFilter(new PorterDuffColorFilter(color, PorterDuff.Mode.SRC_IN));
                });
                colorAnim.start();
                data.colorAnimator = colorAnim;
                Background3DHelper.cancelOnDetach(insektView, colorAnim);

            } else if (chance < GameProbabilities.SUPER_RAINBOW_SPAWN_CHANCE) {
                // Falls Zufall < 0.002f, aber x10 noch nicht erreicht -> als normale Mücke spawnen
                data.goldenVariant = 0;
                data.isAnt = false;
                data.isGiantAnt = false;
                insektView.setImageResource(R.drawable.muecke);

            } else if (chance < GameProbabilities.SPAWN_THRESHOLD_GOLDEN_LARGE) {
                // 0,5% Chance (0,002 bis 0,007) für die große goldene Mücke (Variante 2)
                data.goldenVariant = 2;
                data.isAnt = false;
                data.isGiantAnt = false;
                insektView.setImageResource(R.drawable.goldene_muecke);

                // Goldener Pulsier-Glow-Effekt
                GradientDrawable goldGlow = new GradientDrawable();
                goldGlow.setColor(Color.parseColor("#AA8B6508"));
                goldGlow.setStroke(6, Color.parseColor("#FFD700"));
                goldGlow.setCornerRadius(80f);
                insektView.setBackground(goldGlow);
                insektView.setPadding(8, 8, 8, 8);
                Background3DHelper.applyGlowPulseAnimation(insektView);

                if (soundPool != null && soundVolume > 0f) {
                    if (goldenMueckeStreamId != 0) soundPool.stop(goldenMueckeStreamId);
                    goldenMueckeStreamId = soundPool.play(soundGoldenMuecke2, soundVolume, soundVolume, 1, 0, 1.0f);
                }

                // Größe auf 140x140 anpassen
                params.width = 140;
                params.height = 140;
                insektView.setLayoutParams(params);

            } else if (chance < GameProbabilities.SPAWN_THRESHOLD_GOLDEN_NORMAL) {
                // 1,0% Chance (0,007 bis 0,017) für die goldene Mücke (Variante 1)
                data.goldenVariant = 1;
                data.isAnt = false;
                data.isGiantAnt = false;
                insektView.setImageResource(R.drawable.goldene_muecke);

                // Goldener Pulsier-Glow-Effekt
                GradientDrawable goldGlow = new GradientDrawable();
                goldGlow.setColor(Color.parseColor("#AA8B6508"));
                goldGlow.setStroke(6, Color.parseColor("#FFD700"));
                goldGlow.setCornerRadius(80f);
                insektView.setBackground(goldGlow);
                insektView.setPadding(8, 8, 8, 8);
                Background3DHelper.applyGlowPulseAnimation(insektView);

                // Stream-ID beim Starten des Sounds speichern
                if (soundPool != null && soundVolume > 0f) {
                    if (goldenMueckeStreamId != 0) soundPool.stop(goldenMueckeStreamId);
                    goldenMueckeStreamId = soundPool.play(soundGoldenMuecke, soundVolume, soundVolume, 1, 0, 1.0f);
                }

                // Normale Größe (100x100)
                params.width = 100;
                params.height = 100;
                insektView.setLayoutParams(params);

            } else if (chance < GameProbabilities.SPAWN_THRESHOLD_ZIGZAG) {
                // 15% Chance für Zickzack-Mücke
                data.isZigZag = true;
                data.rotationSpeed = 8.0f; // Drehung um 8 Grad pro Frame im gameLoop
                data.hp = 1; // 1 Trefferpunkt
                data.isAnt = false;
                data.isGiantAnt = false;
                data.goldenVariant = 0;
                insektView.setImageResource(R.drawable.zickzack_muecke);

                GradientDrawable grayBorder = new GradientDrawable();
                grayBorder.setColor(Color.TRANSPARENT);
                grayBorder.setStroke(4, Color.GRAY); // 4 Pixel grauer Rand
                grayBorder.setCornerRadius(12f); // Abgerundete Ecken

                insektView.setBackground(grayBorder);
                insektView.setPadding(6, 6, 6, 6); // Innenabstand

            } else if (!isEndlessMode && chance < GameProbabilities.SPAWN_THRESHOLD_GIANT_ANT) {
                // FEINJUSTIERUNG: 2% Chance für Großameise (von 0.165 bis 0.185)
                if (isBlitzMode && getActiveAntsCount() >= 3) {
                    // Ameisen-Limit (3) voll = Auf normale Mücke umleiten (falls Mücken < 5)
                    data.goldenVariant = 0;
                    data.isAnt = false;
                    data.isGiantAnt = false;
                    insektView.setImageResource(R.drawable.muecke);
                } else {
                    data.goldenVariant = 0;
                    data.isAnt = false;
                    data.isGiantAnt = true;
                    insektView.setImageResource(R.drawable.ant);
                    params.width = 160;
                    params.height = 160;
                    insektView.setLayoutParams(params);

                    GradientDrawable redGlow = new GradientDrawable();
                    redGlow.setColor(Color.parseColor("#44FF0000"));
                    redGlow.setStroke(6, Color.RED);
                    redGlow.setCornerRadius(80f);
                    insektView.setBackground(redGlow);
                    insektView.setPadding(8, 8, 8, 8);
                    Background3DHelper.applyGlowPulseAnimation(insektView);
                }

            } else if (!isEndlessMode && chance < GameProbabilities.SPAWN_THRESHOLD_ANT) {
                // FEINJUSTIERUNG: Genau 30% Chance für normale Ameise (von 0.185 bis 0.485)
                if (isBlitzMode && getActiveAntsCount() >= 3) {
                    // Ameisen-Limit (3) voll = Auf normale Mücke umleiten (falls Mücken < 5)
                    data.goldenVariant = 0;
                    data.isAnt = false;
                    data.isGiantAnt = false;
                    insektView.setImageResource(R.drawable.muecke);
                } else {
                    data.goldenVariant = 0;
                    data.isAnt = true;
                    data.isGiantAnt = false;
                    insektView.setImageResource(R.drawable.ant);
                    params.width = 120;
                    params.height = 120;
                    insektView.setLayoutParams(params);
                }

            } else {
                // Restliche Chance für normale Mücke
                if (isBlitzMode && getActiveFlyingMosquitosCount() >= 5) {
                    if (getActiveAntsCount() < 3) {
                        data.goldenVariant = 0;
                        data.isAnt = true;
                        data.isGiantAnt = false;
                        insektView.setImageResource(R.drawable.ant);
                        params.width = 120;
                        params.height = 120;
                        insektView.setLayoutParams(params);
                    } else {
                        return;
                    }
                } else {
                    data.goldenVariant = 0;
                    data.isAnt = false;
                    data.isGiantAnt = false;

                    // ~10% Chance für eine größere Standardmücke (3 Basispunkte)
                    if (random.nextFloat() < GameProbabilities.LARGE_STANDARD_MOSQUITO_CHANCE) {
                        data.isLargeStandard = true;
                        params.width = 140; // 140x140 dp
                        params.height = 140;
                    } else {
                        data.isLargeStandard = false;
                        params.width = 100;
                        params.height = 100;
                    }
                    insektView.setImageResource(R.drawable.muecke);
                    insektView.setLayoutParams(params);
                    insektView.setColorFilter(null); // Normale Mückenfarbe

                    // Dynamischer Grau-Weiß-Welleneffekt (Exakt wie Regenbogenmücke mit SRC_IN und 1500ms, ohne Grafik-Switch-Sperre)
                    if (data.isLargeStandard) {
                        ValueAnimator greyWhiteAnim = ValueAnimator.ofArgb(Color.parseColor("#616161"), Color.WHITE, Color.parseColor("#616161"));
                        greyWhiteAnim.setDuration(1500);
                        greyWhiteAnim.setRepeatCount(ValueAnimator.INFINITE);
                        greyWhiteAnim.setInterpolator(new LinearInterpolator());
                        greyWhiteAnim.addUpdateListener(animation -> {
                            int col = (int) animation.getAnimatedValue();
                            insektView.setColorFilter(new PorterDuffColorFilter(col, PorterDuff.Mode.SRC_IN));
                        });
                        greyWhiteAnim.start();
                        data.colorAnimator = greyWhiteAnim;
                        Background3DHelper.cancelOnDetach(insektView, greyWhiteAnim);

                        Background3DHelper.applyGlowPulseAnimation(insektView);
                    }
                }
            }
        } catch (Exception e) { // Schutz gegen fehlende Ressourcen
        }

        if (isEndlessMode) {
            // Sicherstellen, dass im Endlos-Modus keine Ameisen spawnen
            data.isAnt = false;
            data.isGiantAnt = false;
        }

        // Individuelle Geschwindigkeitsfestlegung
        float speed = baseSpeed;
        if (data.goldenVariant > 0) {
            speed *= 1.5f;
        } else if (data.isZigZag) {
            speed *= 1.3f; // Angenehm schnell (30% schneller als normale Mücken)
        }

        if (data.isAnt || data.isGiantAnt) {
            data.angleOffset = 270f; // Offset Ameisen & Großameisen
        } else {
            data.angleOffset = 90f; // Offset normale Mücken, Panzer, Zickzack & goldene Mücken
        }

        // Drehgeschwindigkeit festlegen
        if (data.goldenVariant == 2) {
            data.rotationSpeed = 4.0f;
        }

        // Individuelle Lebensdauer für Mucken vor dem Despawn
        if (data.isAnt) {
            data.maxLifeTicks = 300; // 5 Sekunden für Ameisen
        } else if (data.goldenVariant > 0) {
            data.maxLifeTicks = 300; // 5 Sekunden für goldene Mücken
        } else if (data.isZigZag) {
            data.maxLifeTicks = 300; // 5 Sekunden für Zickzack-Mücken
        } else {
            data.maxLifeTicks = 300; // 5 Sekunden für normale Mücken
        }

        float angle = random.nextFloat() * 2 * (float) Math.PI;
        data.vx = (float) Math.cos(angle) * speed;
        data.vy = (float) Math.sin(angle) * speed;

        insektView.setOnClickListener(v -> {
            if (isGameOver) {
                return;
            }
            float w = insektView.getWidth() > 0 ? insektView.getWidth() : (data.isGiantAnt ? 160f : (data.isAnt ? 120f : 100f));
            float h = insektView.getHeight() > 0 ? insektView.getHeight() : (data.isGiantAnt ? 160f : (data.isAnt ? 120f : 100f));
            catchMosquitoOrAnt(data, data.x + w / 2f, data.y + h / 2f);
        });

        gamePlayArea.addView(insektView);
        activeMosquitos.add(data);

        // Beim Spawnen im Drag-Modus sofort anhalten
        if (isManualDragDebugEnabled) {
            data.vx = 0f;
            data.vy = 0f;
        }

        attachManualDragListener(insektView, data);

        if (isFreezeActive && !data.isAnt && !data.isGiantAnt) {
            data.vx = 0f;
            data.vy = 0f;
        }
    }

    // Zählt alle aktuell auf dem Spielfeld befindlichen Ameisen & Großameisen
    public int getActiveAntsCount() {
        int count = 0;
        if (activeMosquitos != null) {
            for (MueckeData m : activeMosquitos) {
                if (m != null && (m.isAnt || m.isGiantAnt)) {
                    count++;
                }
            }
        }
        return count;
    }

    // Zählt alle aktuell auf dem Spielfeld befindlichen fliegenden Mücken
    public int getActiveFlyingMosquitosCount() {
        int count = 0;
        for (MueckeData m : activeMosquitos) {
            if (m != null && !m.isAnt && !m.isGiantAnt) {
                count++;
            }
        }
        return count;
    }

    private void spawnPowerUpWithType(PowerUpType type) {
        if (isCountdownActive || (isBlitzMode && isBlitzCountdownRunning)) {
            return;
        }
        if (gamePlayArea == null || isGameOver) {
            return;
        }

        ImageView powerUpView = new ImageView(this);
        ConstraintLayout.LayoutParams params = new ConstraintLayout.LayoutParams(110, 110);
        powerUpView.setLayoutParams(params);

        GradientDrawable glowBackground = new GradientDrawable();
        glowBackground.setColor(Color.parseColor("#33FFFFFF"));
        glowBackground.setStroke(6, Color.YELLOW);
        glowBackground.setCornerRadius(50f);
        powerUpView.setBackground(glowBackground);
        powerUpView.setPadding(8, 8, 8, 8);

        // Zufällige Position auf dem Spielfeld berechnen (mit Sicherheitsabstand oben für das HUD)
        int validWidth = areaWidth > 120 ? areaWidth : 800;
        int validHeight = areaHeight > 120 ? areaHeight : 1200;
        int minTopMargin = 220;
        int maxX = Math.max(1, validWidth - 140);
        int maxY = Math.max(minTopMargin + 1, validHeight - 140);
        float startX = random.nextInt(maxX);
        float startY = minTopMargin + random.nextInt(Math.max(1, maxY - minTopMargin));

        powerUpView.setX(startX);
        powerUpView.setY(startY);

        PowerUpData powerUp = new PowerUpData();
        powerUp.view = powerUpView;
        powerUp.x = startX;
        powerUp.y = startY;
        powerUp.type = type.getId();

        powerUpView.setImageResource(type.getDrawableResId());

        // Spawn-Sounds abspielen
        if (type == PowerUpType.MAGNET) {
            playSound(soundMagnetSpawn);
        } else if (type == PowerUpType.BOMB) {
            playSound(soundBombSpawn);
        } else if (type == PowerUpType.BLACK_HOLE) {
            playSound(soundBlackHoleSpawn);
        } else if (type == PowerUpType.CHAIN_LIGHTNING) {
            playSound(soundChainLightningSpawn);
        } else if (type == PowerUpType.FREEZE) {
            playSound(soundFreezeSpawn);
        } else if (!isBlitzMode) {
            if (type == PowerUpType.MYSTERY) {
                playSound(soundMysteryPowerUp);
            } else if (type.isDebuff()) {
                playSound(soundDebuff);
            } else {
                playSound(soundPowerUp);
            }
        }

        powerUpView.setOnClickListener(v -> {
            if (isGameOver) {
                return;
            }
            float pw = powerUpView.getWidth() > 0 ? powerUpView.getWidth() : 110f;
            float ph = powerUpView.getHeight() > 0 ? powerUpView.getHeight() : 110f;
            collectPowerUp(powerUp, powerUp.x + pw / 2f, powerUp.y + ph / 2f);
        });
        // Pulsierende Zoom-In / Zoom-Out Animation auf das Power-Up anwenden
        Background3DHelper.applyGlowPulseAnimation(powerUpView);

        gamePlayArea.addView(powerUpView);
        activePowerUps.add(powerUp);
        attachManualDragListener(powerUpView, powerUp);
    }


    private View effectBorderView;
    private final Handler borderHandler = new Handler(Looper.getMainLooper());

    // Rahmeneffekte für Power-Ups und Debuffs
    public void showEffectBorder(int color, long durationMs) {
        if (mainLayout == null) {
            return;
        }

        SharedPreferences prefs = getSharedPreferences("SettingsPrefs", MODE_PRIVATE);
        if (!prefs.getBoolean("gfx_borders", true) || !prefs.getBoolean("gfx_buff_borders", true)) {
            return;
        }

        // View dynamisch erzeugen, falls noch nicht geschehen
        if (effectBorderView == null) {
            effectBorderView = new View(this);
            ConstraintLayout.LayoutParams params = new ConstraintLayout.LayoutParams(ConstraintLayout.LayoutParams.MATCH_PARENT, ConstraintLayout.LayoutParams.MATCH_PARENT);
            effectBorderView.setLayoutParams(params);
            effectBorderView.setClickable(false);
            effectBorderView.setFocusable(false);
            mainLayout.addView(effectBorderView);
        }

        // Vorherige Animationen & Timer abbrechen
        effectBorderView.animate().cancel();
        borderHandler.removeCallbacksAndMessages(null);

        // Rahmen zeichnen
        GradientDrawable borderDrawable = new GradientDrawable();
        borderDrawable.setColor(Color.TRANSPARENT);
        borderDrawable.setStroke(16, color);

        effectBorderView.setBackground(borderDrawable);
        effectBorderView.setAlpha(0.0f);
        effectBorderView.setVisibility(View.VISIBLE);

        // Smooth Fade-In Animation
        effectBorderView.animate()
                .alpha(1.0f)
                .setDuration(300)
                .start();

        // Nach Ablauf der Effekt-Dauer: Smooth-Fade-Out
        borderHandler.postDelayed(() -> {
            if (effectBorderView != null) {
                effectBorderView.animate()
                        .alpha(0.0f)
                        .setDuration(500)
                        .withEndAction(() -> effectBorderView.setVisibility(View.GONE))
                        .start();
            }
        }, durationMs);
    }

    private void showTapCircleEffect(float rawX, float rawY) {
        if (mainLayout == null) return;

        SharedPreferences prefs = getSharedPreferences("SettingsPrefs", MODE_PRIVATE);
        if (!prefs.getBoolean("gfx_special_powerup_anims", true)) {
            return;
        }

        int[] location = new int[2];
        mainLayout.getLocationOnScreen(location);
        float localX = rawX - location[0];
        float localY = rawY - location[1];

        // Ein runder weißer Kreis als temporäre View
        View circleView = new View(this) {
            private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);

            {
                paint.setColor(Color.WHITE);
                paint.setStyle(Paint.Style.FILL);
            }

            @Override
            protected void onDraw(Canvas canvas) {
                super.onDraw(canvas);
                float radius = getWidth() / 2f;
                canvas.drawCircle(radius, radius, radius, paint);
            }
        };

        int initialSize = 50;
        ConstraintLayout.LayoutParams params = new ConstraintLayout.LayoutParams(initialSize, initialSize);
        circleView.setLayoutParams(params);
        circleView.setX(localX - initialSize / 2f);
        circleView.setY(localY - initialSize / 2f);
        circleView.setAlpha(0.7f);
        circleView.setClickable(false);
        circleView.setEnabled(false);

        mainLayout.addView(circleView);

        // Expandier- & Verblassanimation
        circleView.animate().scaleX(4.5f).scaleY(4.5f).alpha(0.0f).setDuration(350).withEndAction(() -> {
            if (mainLayout != null) {
                mainLayout.removeView(circleView);
            }
        }).start();
    }

    @Override
    public boolean dispatchGenericMotionEvent(MotionEvent event) {
        // Echtzeit-Mauszeiger-Position präzise auf dem Spielfeld erfassen
        if (isTouchPositionDebugEnabled && mainLayout != null && (event.getAction() == MotionEvent.ACTION_HOVER_MOVE || event.getAction() == MotionEvent.ACTION_HOVER_ENTER)) {
            int[] location = new int[2];
            mainLayout.getLocationOnScreen(location);
            debugCurrentTouchX = event.getRawX() - location[0];
            debugCurrentTouchY = event.getRawY() - location[1];
        }
        return super.dispatchGenericMotionEvent(event);
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent event) {
        // Live-Positionen für Finger und Maus im Debug-Modus präzise erfassen
        if (isTouchPositionDebugEnabled && mainLayout != null) {
            int[] location = new int[2];
            mainLayout.getLocationOnScreen(location);
            debugCurrentTouchX = event.getRawX() - location[0];
            debugCurrentTouchY = event.getRawY() - location[1];

            // Beim Antippen/Klicken die letzte Klickposition speichern
            if (event.getAction() == MotionEvent.ACTION_DOWN) {
                debugLastClickX = debugCurrentTouchX;
                debugLastClickY = debugCurrentTouchY;
            }
        }

        // Weißer Klick-Kreiseffekt beim Antippen (mit RawX, RawY übergeben)
        if (event.getAction() == MotionEvent.ACTION_DOWN && !isPaused && !isGameOver) {
            showTapCircleEffect(event.getRawX(), event.getRawY());
        }

        return super.dispatchTouchEvent(event);
    }

    private void activatePowerUp(int type) {
        activatePowerUp(type, gamePlayArea != null ? gamePlayArea.getWidth() / 2f : 400f, gamePlayArea != null ? gamePlayArea.getHeight() / 2f : 600f);
    }

    private void activatePowerUp(int type, float touchX, float touchY) {
        int goldColor = Color.parseColor("#FFD700"); // Power-Up = Gold
        int redColor = Color.parseColor("#FF1744"); // Debuff = Rot
        // Rahmeneffektdauer
        long borderDurationMs = 5000;

        // Rahmeneffektdauer an die tatsächliche Effekt-Dauer anpassen
        if (type == 3) {
            borderDurationMs = 10000; // Punkte-Doppler
        } else if (type == 6) {
            borderDurationMs = 3000; // Licht Aus
        } else if (type == 2 || type == 7 || type == 8 || type == 9) {
            borderDurationMs = 2000; // Zeit-Bonus, Verschnellerung, Spawnrate, Spawnlimit
        }

        // Runden-Statistik & Rahmeneffekt auslösen
        if (type >= 4 && type <= 6) {
            runDebuffs++;
            showEffectBorder(redColor, borderDurationMs);
        } else {
            runPowerUps++;
            showEffectBorder(goldColor, borderDurationMs);
        }

        if (type == 1) { // Typ 1: 30% Verlangsamung
            incrementStat("total_powerup_slow");
            slowdownEndTimeMs = System.currentTimeMillis() + 5000L;

            // Alle aktuell fliegenden Mücken um 30% verlangsamen
            for (MueckeData muecke : activeMosquitos) {
                muecke.vx *= 0.7f;
                muecke.vy *= 0.7f;
            }

            showToast("❄️ Mücken um 30% verlangsamt!", "❄️ Mosquitoes slowed down by 30%!");

            // Nach 5 Sekunden die normale Geschwindigkeit wiederherstellen
            powerUpHandler.postDelayed(() -> {
                for (MueckeData muecke : activeMosquitos) {
                    muecke.vx /= 0.7f;
                    muecke.vy /= 0.7f;
                }
            }, 5000);

        } else if (type == 2) {
            incrementStat("total_powerup_time");
            // Typ 2: +10 Sekunden Zeit-Bonus
            if (countDownTimer != null) {
                countDownTimer.cancel();
            }

            // 10 Sekunden addieren, aber nur bis maximal 60 Sekunden
            timeLimitInMs = Math.min(60000, timeLimitInMs + 10000);

            // Timer mit der neuen Gesamtzeit starten
            startTimer();

            showToast("⏱️ +10 Sekunden Zeit-Bonus!", "⏱️ +10 seconds time bonus!");
        } else if (type == 3) {
            incrementStat("total_powerup_double_score");
            scoreMultiplier = 2; // Punkte verdoppeln
            doubleScoreEndTimeMs = System.currentTimeMillis() + 10000L;

            showToast("⭐ 2x Punkte für 10 Sekunden!", "⭐ 2x points for 10 seconds!");

            // Nach 10 Sekunden wieder auf 1 zurücksetzen
            powerUpHandler.postDelayed(() -> {
                scoreMultiplier = 1;
                showToast("Punkte-Doppler abgelaufen", "Score doubler expired");
            }, 10000);

        } else if (type == 4) {
            incrementStat("total_debuff_shock");
            shockEndTimeMs = System.currentTimeMillis() + 5000;

            triggerImpactEffect();

            // Typ 4: Schock-Debuff = Mücken doppelt so schnell auf dem Spielfeld
            for (MueckeData muecke : activeMosquitos) {
                muecke.vx *= 2.0f; // Geschwindigkeit verdoppeln
                muecke.vy *= 2.0f;
            }

            showToast("⚡ SCHOCK! Alle Mücken sind doppelt so schnell!", "⚡ SHOCK! All mosquitoes are twice as fast!");

            // Nach 5 Sekunden Mücken-Geschwindigkeit wieder halbieren
            powerUpHandler.postDelayed(() -> {
                for (MueckeData muecke : activeMosquitos) {
                    muecke.vx /= 2.0f; // Geschwindigkeit halbieren
                    muecke.vy /= 2.0f;
                }
                showToast("Schock-Effekt vorbei", "Shock effect ended");
            }, 5000);

        } else if (type == 5) {
            incrementStat("total_debuff_no_score");
            scoreBlockEndTimeMs = System.currentTimeMillis() + 5000L;
            // Typ 5: Keine-Punkte-Debuff für 5 Sekunden
            scoreMultiplier = 0;

            showToast("❌ PECH! 5 Sekunden lang keine Punkte!", "❌ NO SCORE! No points for 5 seconds!");

            // Nach 5 Sekunden wieder auf Normalwert 1 zurücksetzen
            powerUpHandler.postDelayed(() -> {
                scoreMultiplier = 1;
                showToast("Punkte-Sperre vorbei", "No-score debuff ended");
            }, 5000);

        } else if (type == 6) {
            incrementStat("total_debuff_darkness");
            lightsOutEndTimeMs = System.currentTimeMillis() + 3000L;
            // Typ 6: Licht-Aus-Debuff für 3 Sekunden
            if (overlayDarkness != null) {
                overlayDarkness.setVisibility(View.VISIBLE);
            }

            showToast("🌑 LICHT AUS! Es ist stockfinster!", "🌑 LIGHTS OUT! It is pitch black!");

            // Nach 3 Sekunden Licht wieder einschalten
            powerUpHandler.postDelayed(() -> {
                if (overlayDarkness != null) {
                    overlayDarkness.setVisibility(View.GONE);
                }
                showToast("Licht wieder an", "Lights back on");
            }, 3000);

        } else if (type == 7) {
            // (Exklusiv für Blitz-Modus) Typ 7: Verschnellerung Power-Up (+10% Globalgeschwindigkeit. +1 Punkt für alle Mücken)
            baseSpeed *= 1.10f;

            for (MueckeData muecke : activeMosquitos) {
                muecke.vx *= 1.10f;
                muecke.vy *= 1.10f;
            }

            blitzMosquitoBonusPoints++;
            int bonus = 1 + blitzMosquitoBonusPoints;
            showToast("⚡ Blitz-Boost! Mücken +10% schneller & geben +" + bonus + " Pkt!",
                    "⚡ Blitz Boost! Mosquitoes +10% faster & award +" + bonus + " pts!");

        } else if (type == 8) {
            // (Exklusiv für Blitz-Modus) Typ 8: Spawnrate-Power-Up (+10% Spawnrate)
            blitzSpawnRateMultiplier *= 1.10f;
            showToast("⚡ Blitz-Spawnrate erhöht! Mücken erscheinen jetzt schneller!",
                    "⚡ Blitz spawn rate increased! Mosquitoes spawn faster now!");

        } else if (type == 9) {
            blitzMaxMosquitosLimit *= 1.10f;
            int limit = (int) blitzMaxMosquitosLimit;
            showToast("⚡ Blitz-Limit! Mückenlimit auf dem Feld auf " + limit + " erhöht!",
                    "⚡ Blitz Limit! Mosquito limit on field increased to " + limit + "!");

        } else if (type == 11) { // Typ 11: Magnet-Power-Up
            incrementStat("total_powerup_magnet");
            if (soundPool != null && soundVolume > 0f) {
                if (magnetStreamId != 0) soundPool.stop(magnetStreamId);
                magnetStreamId = soundPool.play(soundMagnetActivate, soundVolume, soundVolume, 1, 0, 1.0f);
            }
            triggerImpactEffect();

            isMagnetActive = true;
            magnetEndTimeMs = System.currentTimeMillis() + 5000L;
            magnetDurationTicks = 300f;
            magnetTargetX = touchX;
            magnetTargetY = touchY;

            showToast("\uD83E\uDDF2 MAGNET! Mücken werden angezogen!", "\uD83E\uDDF2 MAGNET! Mosquitoes are attracted!");

        } else if (type == 12) { // Typ 12: Bomben-Power-Up
            incrementStat("total_powerup_bomb");
            if (soundPool != null && soundVolume > 0f) {
                if (bombStreamId != 0) soundPool.stop(bombStreamId);
                bombStreamId = soundPool.play(soundBombActivate, soundVolume, soundVolume, 1, 0, 1.0f);
            }
            triggerCircularCameraShake(); // Runder 360°-Camera Shake

            // Allen Mücken & Bossen auf dem Feld 10 Schaden zufügen (Ameisen bleiben verschont)
            List<MueckeData> targets = new ArrayList<>(activeMosquitos);
            for (MueckeData m : targets) {
                if (m != null && m.view != null && !m.isAnt && !m.isGiantAnt) {
                    float splashX = m.x + (m.view.getWidth() > 0 ? m.view.getWidth() / 2f : 50f);
                    float splashY = m.y + (m.view.getHeight() > 0 ? m.view.getHeight() / 2f : 50f);

                    m.hp -= 10;
                    if (m.hp <= 0) {
                        handleMosquitoElimination(m);

                        animateCatchAndRemove(m.view, () -> {
                            if (m.debugArrowView != null && gamePlayArea != null) {
                                gamePlayArea.removeView(m.debugArrowView);
                                m.debugArrowView = null;
                            }
                            activeMosquitos.remove(m);
                        });
                    }
                }
            }

            showToast("\uD83D\uDCA3 BOMBE! Feld bereinigt!", "\uD83D\uDCA3 BOMB! Field cleared!");

        } else if (type == 13) { // Typ 13: Schwarzes-Loch-Power-Up
            incrementStat("total_powerup_black_hole");
            if (soundPool != null && soundVolume > 0f) {
                if (blackHoleStreamId != 0) soundPool.stop(blackHoleStreamId);
                blackHoleStreamId = soundPool.play(soundBlackHoleActivate, soundVolume, soundVolume, 1, 0, 1.0f);
            }
            triggerImpactEffect();

            isBlackHoleActive = true;
            blackHoleEndTimeMs = System.currentTimeMillis() + 5000L; // Verlässlicher 5s-Zeitstempel
            blackHoleDurationTicks = 300f; // 5 Sekunden
            spawnBlackHoleVisualEffect();

            showToast("\uD83C\uDF0C SCHWARZES LOCH! Insekten werden eingesogen!", "\uD83C\uDF0C BLACK HOLE! Insects are being sucked in!");

        } else if (type == 14) { // Typ 14: Kettenblitz-Power-Up
            incrementStat("total_powerup_chain_lightning");
            if (soundPool != null && soundVolume > 0f) {
                if (chainLightningStreamId != 0) soundPool.stop(chainLightningStreamId);
                chainLightningStreamId = soundPool.play(soundChainLightningActivate, soundVolume, soundVolume, 1, 0, 1.0f);
            }
            triggerImpactEffect();

            isChainLightningActive = true;
            chainLightningEndTimeMs = System.currentTimeMillis() + 5000L;
            chainLightningDurationTicks = 300f; // 5 Sekunden

            showToast("⚡ KETTENBLITZ! Alle Mücken werden vom Blitz getroffen!", "⚡ CHAIN LIGHTNING! All mosquitoes shocked!");

        } else if (type == 15) { // Typ 15: Mückeneinfrierer Power-Up
            incrementStat("total_powerup_freeze");
            if (soundPool != null && soundVolume > 0f) {
                if (freezeStreamId != 0) soundPool.stop(freezeStreamId);
                freezeStreamId = soundPool.play(soundFreezeActivate, soundVolume, soundVolume, 1, 0, 1.0f);
            }
            triggerImpactEffect();

            isFreezeActive = true;
            freezeEndTimeMs = System.currentTimeMillis() + 5000L; // Verlässlicher 5s-Zeitstempel
            freezeDurationTicks = 300f; // 5 Sekunden
            spawnSnowfallVisualEffect();

            // Alle aktuellen Mücken an ihrer Position einfrieren (Ameisen bleiben immun)
            for (MueckeData m : activeMosquitos) {
                if (m != null && !m.isAnt && !m.isGiantAnt) {
                    m.vx = 0f;
                    m.vy = 0f;
                }
            }

            showToast("❄\uFE0F EINFRIEREN! Alle Mücken stehen für 5 Sekunden still!", "❄\uFE0F FREEZE! All mosquitoes frozen in place for 5 seconds!");
        }
    }

    private void triggerCircularCameraShake() {
        if (mainLayout == null) {
            return;
        }
        SharedPreferences settingsPrefs = getSharedPreferences("SettingsPrefs", MODE_PRIVATE);
        if (!settingsPrefs.getBoolean("gfx_camera_shake", true)) {
            return;
        }
        playSound(soundCameraShake);
        triggerVibration(150);

        ObjectAnimator animX = ObjectAnimator.ofFloat(mainLayout, "translationX", 0f, 16f, 0f, -16f, 0f);
        ObjectAnimator animY = ObjectAnimator.ofFloat(mainLayout, "translationY", -16f, 0f, 16f, 0f, -16f);

        animX.setDuration(400);
        animY.setDuration(400);

        AnimatorSet circularShake = new AnimatorSet();
        circularShake.playTogether(animX, animY);
        circularShake.start();
    }

    private void spawnMueckeFromBoss(MueckeData boss) {
        if (isCountdownActive || (isBlitzMode && isBlitzCountdownRunning)) return;
        if (gamePlayArea == null || isGameOver || boss == null || isFreezeActive || isBlackHoleActive)
            return;

        ImageView insektView = new ImageView(this);
        ConstraintLayout.LayoutParams params = new ConstraintLayout.LayoutParams(100, 100);
        insektView.setLayoutParams(params);
        insektView.setImageResource(R.drawable.ant); // Korrektes Ameisen-Sprite

        float startX = boss.x + 60f;
        float startY = boss.y + 60f;

        insektView.setX(startX);
        insektView.setY(startY);

        MueckeData data = new MueckeData();
        data.view = insektView;
        data.x = startX;
        data.y = startY;
        data.isAnt = true; // Als echte Ameise markiert
        data.isGiantAnt = false;
        data.angleOffset = 270f; // Korrekte Ameisen-Ausrichtung

        float angle = random.nextFloat() * 2 * (float) Math.PI;
        data.vx = (float) Math.cos(angle) * (baseSpeed * 1.2f);
        data.vy = (float) Math.sin(angle) * (baseSpeed * 1.2f);

        insektView.setOnClickListener(v -> {
            if (isGameOver) {
                return;
            }
            float w = insektView.getWidth() > 0 ? insektView.getWidth() : 100f;
            float h = insektView.getHeight() > 0 ? insektView.getHeight() : 100f;
            catchMosquitoOrAnt(data, data.x + w / 2f, data.y + h / 2f);
        });

        gamePlayArea.addView(insektView);
        activeMosquitos.add(data);
        attachManualDragListener(insektView, data);
    }

    private void spawnBossMuecke() {
        if (isCountdownActive || (isBlitzMode && isBlitzCountdownRunning)) return;
        if (gamePlayArea == null || isGameOver || isEndlessMode) {
            return;
        }

        ImageView bossView = new ImageView(this);

        // Größe für Königin (220x220 Pixel)
        ConstraintLayout.LayoutParams params = new ConstraintLayout.LayoutParams(220, 220);
        bossView.setLayoutParams(params);
        bossView.setImageResource(R.drawable.boss_muecke);

        GradientDrawable redBorder = new GradientDrawable();
        redBorder.setColor(Color.TRANSPARENT);
        redBorder.setStroke(8, Color.RED); // 8 Pixel roter Rand
        redBorder.setCornerRadius(20f); // Abgerundete Ecken

        bossView.setBackground(redBorder);
        bossView.setPadding(12, 12, 12, 12); // Innenabstand zum Rahmen

        float startX = areaWidth / 2f - 110f;
        float startY = areaHeight / 4f;

        bossView.setX(startX);
        bossView.setY(startY);

        MueckeData bossData = new MueckeData();
        bossData.view = bossView;
        bossData.x = startX;
        bossData.y = startY;
        bossData.isBoss = true;
        bossData.angleOffset = 90f;
        bossData.maxLifeTicks = -1; // Königin ist so lange auf dem Spielfeld, bis der Spieler sie besiegt

        // Dynamische Trefferpunktenskalierung (Level 5 = 15 HP | Level 10 = 20 HP | Level 15 = 25 HP | usw.)
        int bossHp = 15 + ((currentLevelNum / 5) - 1) * 5;
        bossData.hp = bossHp;
        bossData.maxHp = bossHp;

        // Boss fliegt etwas langsamer und majestätischer
        bossData.vx = baseSpeed * 0.6f;
        bossData.vy = baseSpeed * 0.4f;

        bossView.setOnClickListener(v -> {
            if (isGameOver) return;
            float w = bossView.getWidth() > 0 ? bossView.getWidth() : 220f;
            float h = bossView.getHeight() > 0 ? bossView.getHeight() : 220f;
            catchMosquitoOrAnt(bossData, bossData.x + w / 2f, bossData.y + h / 2f);
        });

        gamePlayArea.addView(bossView);
        activeMosquitos.add(bossData);
        attachManualDragListener(bossView, bossData);

        playSound(soundBossMuecke);
    }

    private void spawnMutatedBossQueen() {
        if (isCountdownActive || (isBlitzMode && isBlitzCountdownRunning)) return;
        if (gamePlayArea == null || isGameOver || isEndlessMode) {
            return;
        }
        ImageView bossView = new ImageView(this);

        // Zufällige Mutations-Größe (zwischen 120 und 220dp)
        int randomSize = 120 + random.nextInt(100);
        ConstraintLayout.LayoutParams params = new ConstraintLayout.LayoutParams(randomSize, randomSize);
        bossView.setLayoutParams(params);
        bossView.setImageResource(R.drawable.boss_muecke);

        // Zufällige leuchtende Mutations-Farbe (Rot, Neon-Lila, Gift-Grün, Eisblau, Gold)
        int[] mutationColors = {
                Color.RED,
                Color.parseColor("#7C4DFF"), // Neon-Lila
                Color.parseColor("#00E676"), // Gift-Grün
                Color.parseColor("#00E5FF"), // Eisblau
                Color.parseColor("#FFD700"), // Gold
        };
        int randomColor = mutationColors[random.nextInt(mutationColors.length)];

        GradientDrawable mutationBorder = new GradientDrawable();
        mutationBorder.setColor(Color.TRANSPARENT);
        mutationBorder.setStroke(8, randomColor);
        mutationBorder.setCornerRadius(20f);
        bossView.setBackground(mutationBorder);
        bossView.setPadding(12, 12, 12, 12);

        float startX = areaWidth / 2f - (randomSize / 2f);
        float startY = areaHeight / 4f;
        bossView.setX(startX);
        bossView.setY(startY);

        MueckeData bossData = new MueckeData();
        bossData.view = bossView;
        bossData.x = startX;
        bossData.y = startY;
        bossData.isBoss = true;
        bossData.angleOffset = 90f;
        bossData.maxLifeTicks = -1; // Despawnt nicht von allein
        bossData.pointsReward = GameProbabilities.BOSS_MIN_POINTS_REWARD + random.nextInt(GameProbabilities.BOSS_RANDOM_POINTS_RANGE); // Generiert zufällig Punktwerte von 15 bis 30 (inklusive)

        // Zufallswerte für Trefferpunkte & Fluggeschwindigkeit
        int baseHP = 10 + ((currentLevelNum / 5) - 1) * 5;
        bossData.hp = baseHP + random.nextInt(GameProbabilities.BOSS_RANDOM_HP_BONUS_RANGE); // Zufalls-Bonus Trefferpunkte
        bossData.maxHp = bossData.hp;

        float speedMultiplier = GameProbabilities.BOSS_SPEED_MIN_MULTIPLIER + random.nextFloat() * GameProbabilities.BOSS_SPEED_RANDOM_RANGE; // Zufallsbonus Geschwindigkeit (Träge bis schnell)
        bossData.vx = baseSpeed * speedMultiplier;
        bossData.vy = baseSpeed * (speedMultiplier * 0.7f);

        // Zufälliger Mutations-Titel
        String[] mutationTitlesDe = {
                "☠️ Gift-Königin",
                "⚡ Rasende Phantom-Königin",
                "🛡️ Gepanzerte Titanen-Königin",
                "🔮 Magische Schatten-Königin",
                "👑 Urzeit-Königin"
        };
        String[] mutationTitlesEn = {
                "☠️ Poison Queen",
                "⚡ Raging Phantom Queen",
                "🛡️ Armored Titan Queen",
                "🔮 Magical Shadow Queen",
                "👑 Primeval Queen"
        };
        boolean isEn = "en".equals(getResources().getConfiguration().locale.getLanguage());
        String bossTitle = (isEn ? mutationTitlesEn : mutationTitlesDe)[random.nextInt(mutationTitlesDe.length)];
        bossData.isMutatedBoss = true;
        bossData.bossTitle = bossTitle;

        bossView.setOnClickListener(v -> {
            if (isGameOver) return;
            float w = bossView.getWidth() > 0 ? bossView.getWidth() : randomSize;
            float h = bossView.getHeight() > 0 ? bossView.getHeight() : randomSize;
            catchMosquitoOrAnt(bossData, bossData.x + w / 2f, bossData.y + h / 2f);
        });

        gamePlayArea.addView(bossView);
        activeMosquitos.add(bossData);
        attachManualDragListener(bossView, bossData);

        playSound(soundBossMueckeMutated);
        showToast("⚠️ WARNUNG: " + bossTitle + " ist aufgetaucht!",
                "⚠️ WARNING: " + bossTitle + " appeared!");
    }

    public boolean isBossPresent() {
        for (MueckeData m : activeMosquitos) {
            if (m.isBoss) {
                return true;
            }
        }
        return false;
    }

    private void onBossDefeated(int pointsReward, boolean isCrit) {
        runBosses++;
        incrementStat("total_bosses_defeated");
        if (isCrit) {
            playSound(soundCriticalHit);
        } else {
            playSound(soundPopMuecke);
        }

        triggerImpactEffect();

        addScore(pointsReward, gamePlayArea != null ? gamePlayArea.getWidth() / 2f : 500f, gamePlayArea != null ? gamePlayArea.getHeight() / 2f : 500f, isCrit);

        int earnedPoints = pointsReward * scoreMultiplier * (isCrit ? 2 : 1);
        String prefix = isCrit ? "💥 KRITISCHER TREFFER! " : "";
        String prefixEn = isCrit ? "💥 CRITICAL HIT! " : "";
        showToast(prefix + "KÖNIGIN BESIEGT! +" + earnedPoints + " Punkte!",
                prefixEn + "QUEEN DEFEATED! +" + earnedPoints + " points!");

        if (GameModeManager.getInstance().checkLevelUp(this)) {
            triggerLevelUp();
        }
    }

    private void onBossDefeated(int pointsReward) {
        onBossDefeated(pointsReward, false);
    }

    private void onGoldenMueckeCaught(int variant, boolean isCrit) {
        float x = gamePlayArea != null ? gamePlayArea.getWidth() / 2f : 500f;
        float y = gamePlayArea != null ? gamePlayArea.getHeight() / 2f : 500f;
        onGoldenMueckeCaught(variant, isCrit, x, y);
    }

    private void onGoldenMueckeCaught(int variant, boolean isCrit, float localX, float localY) {
        runGolden++;
        incrementStat("total_golden_caught");
        if (goldenMueckeStreamId != 0 && soundPool != null) {
            soundPool.stop(goldenMueckeStreamId);
            goldenMueckeStreamId = 0;
        }
        if (isCrit) {
            playSound(soundCriticalHit);
        } else {
            playSound(soundPopMuecke);
        }

        int points;
        String msgDe;
        String msgEn;

        if (variant == 2) {
            points = GameProbabilities.GOLDEN_MOSQUITO_POINTS_LARGE;
            msgDe = "Große Goldene Mücke! +" + points + " Punkte!";
            msgEn = "Large Golden Mosquito! +" + points + " points!";
        } else {
            points = GameProbabilities.GOLDEN_MOSQUITO_POINTS_NORMAL;
            msgDe = "Goldene Mücke! +" + points + " Punkte!";
            msgEn = "Golden Mosquito! +" + points + " points!";
        }

        addScore(calculatePoints(points), localX, localY, isCrit);

        if (isCrit) {
            msgDe = "💥 CRIT! " + msgDe;
            msgEn = "💥 CRIT! " + msgEn;
        }
        showToast(msgDe, msgEn);

        if (GameModeManager.getInstance().checkLevelUp(this)) {
            triggerLevelUp();
        } else if (!isDebugSandbox) {
            spawnMuecke();
        }
    }

    private void onGoldenMueckeCaught(int variant) {
        onGoldenMueckeCaught(variant, false);
    }

    private void onZigzagMueckeCaught(boolean isCrit) {
        float x = gamePlayArea != null ? gamePlayArea.getWidth() / 2f : 500f;
        float y = gamePlayArea != null ? gamePlayArea.getHeight() / 2f : 500f;
        onZigzagMueckeCaught(isCrit, x, y);
    }

    private void onZigzagMueckeCaught(boolean isCrit, float localX, float localY) {
        runZigzag++;
        incrementStat("total_zigzag_caught");
        if (isCrit) {
            playSound(soundCriticalHit);
        } else {
            playSound(soundPopMuecke);
        }
        addScore(calculatePoints(2), localX, localY, isCrit);

        String msgDe = isCrit ? "💥 CRIT! Zickzack-Mücke! +4 Punkte!" : "Zickzack-Mücke besiegt! +2 Punkte!";
        String msgEn = isCrit ? "💥 CRIT! Zigzag mosquito! +4 points!" : "Zigzag mosquito defeated! +2 points!";
        showToast(msgDe, msgEn);

        if (GameModeManager.getInstance().checkLevelUp(this)) {
            triggerLevelUp();
        } else if (!isDebugSandbox) {
            spawnMuecke();
        }
    }

    private void onZigzagMueckeCaught() {
        onZigzagMueckeCaught(false);
    }

    private void onPanzerMueckeCaught(boolean isCrit) {
        float x = gamePlayArea != null ? gamePlayArea.getWidth() / 2f : 500f;
        float y = gamePlayArea != null ? gamePlayArea.getHeight() / 2f : 500f;
        onPanzerMueckeCaught(isCrit, x, y);
    }

    private void onPanzerMueckeCaught(boolean isCrit, float localX, float localY) {
        runPanzer++;
        incrementStat("total_panzer_caught");
        if (isCrit) {
            playSound(soundCriticalHit);
        } else {
            playSound(soundPopMuecke);
        }

        triggerImpactEffect();

        addScore(calculatePoints(2), localX, localY, isCrit);

        String msgDe = isCrit ? "💥 CRIT! Panzer geknackt! +4 Punkte!" : "Panzer geknackt! +2 Punkte!";
        String msgEn = isCrit ? "💥 CRIT! Armor cracked! +4 points!" : "Armor cracked! +2 points!";
        showToast(msgDe, msgEn);

        if (GameModeManager.getInstance().checkLevelUp(this)) {
            triggerLevelUp();
        } else if (!isDebugSandbox) {
            spawnMuecke();
        }
    }

    private void onPanzerMueckeCaught() {
        onPanzerMueckeCaught(false);
    }

    private void onMueckeCaught(boolean isCrit) {
        float splashX = gamePlayArea != null ? gamePlayArea.getWidth() / 2f : 500f;
        float splashY = gamePlayArea != null ? gamePlayArea.getHeight() / 2f : 500f;
        onMueckeCaught(isCrit, splashX, splashY, false);
    }

    private void onMueckeCaught(boolean isCrit, float localX, float localY) {
        onMueckeCaught(isCrit, localX, localY, false);
    }

    private void onMueckeCaught(boolean isCrit, float localX, float localY, boolean isLargeStandard) {
        runMosquitos++;
        incrementStat("total_mosquitos_caught");
        if (isLargeStandard) {
            incrementStat("total_large_standard_caught");
        }
        if (isCrit) {
            playSound(soundCriticalHit);
        } else {
            playSound(soundPopMuecke);
        }

        int basePts = isLargeStandard ? 3 : 1;
        addScore(calculatePoints(basePts), localX, localY, isCrit);

        if (isLargeStandard) {
            String msgDe = isCrit ? "💥 CRIT! Große Standardmücke! +" + (basePts * 2) + " Punkte!" : "Große Standardmücke! +" + basePts + " Punkte!";
            String msgEn = isCrit ? "💥 CRIT! Large Standard Mosquito! +" + (basePts * 2) + " points!" : "Large Standard Mosquito! +" + basePts + " points!";
            showToast(msgDe, msgEn);
        } else if (isCrit) {
            showToast("💥 CRIT! Mücke erwischt! +2 Punkte!", "💥 CRIT! Mosquito caught! +2 points!");
        }

        if (GameModeManager.getInstance().checkLevelUp(this)) {
            triggerLevelUp();
        } else if (!isDebugSandbox) {
            spawnMuecke();
        }
    }

    private void handleMosquitoElimination(MueckeData m) {
        handleMosquitoElimination(m, false);
    }

    private void handleMosquitoElimination(MueckeData m, boolean isCritHit) {
        if (m == null || m.view == null) {
            return;
        }

        if (m.soundStreamId != 0 && soundPool != null) {
            soundPool.stop(m.soundStreamId);
            activeRainbowStreamIds.remove(m.soundStreamId);
            m.soundStreamId = 0;
        }
        float w = m.view.getWidth() > 0 ? m.view.getWidth() : 100f;
        float h = m.view.getHeight() > 0 ? m.view.getHeight() : 100f;
        float localX = m.x + w / 2f;
        float localY = m.y + h / 2f;
        if (m.isSuperRainbow) {
            if (rainbowMueckeStreamId != 0 && soundPool != null) {
                soundPool.stop(rainbowMueckeStreamId);
                rainbowMueckeStreamId = 0;
            }
            float splashX = gamePlayArea.getX() + localX;
            float splashY = gamePlayArea.getY() + localY;
            showProceduralInkSplash(splashX, splashY, Color.parseColor("#FFD700"));
            incrementStat("total_super_rainbow_caught");
            playSound(soundSuperRainbowCollect);
            showToast("🌈 ULTRA-REGENBOGEN-MÜCKE ERWISCHT! +2.500 Pkt!", "🌈 ULTRA RAINBOW MOSQUITO HIT! +2,500 pts!");
            showRainbowScorePopup(localX, localY, 2500);
            currentScore += 2500;
            totalRunScore += 2500;
            updateScoreDisplay();
            checkNewHighscoreLive();
        } else if (m.isRainbow) {
            if (rainbowMueckeStreamId != 0 && soundPool != null) {
                soundPool.stop(rainbowMueckeStreamId);
                rainbowMueckeStreamId = 0;
            }
            float splashX = gamePlayArea.getX() + localX;
            float splashY = gamePlayArea.getY() + localY;
            showProceduralInkSplash(splashX, splashY, Color.parseColor("#FFD700"));
            incrementStat("total_rainbow_caught");
            playSound(soundRainbowCollect);
            showToast("🌈 REGENBOGEN-MÜCKE ERWISCHT! +500 Pkt!", "🌈 RAINBOW MOSQUITO HIT! +500 pts!");
            showRainbowScorePopup(localX, localY, 500);
            currentScore += 500;
            totalRunScore += 500;
            updateScoreDisplay();
            checkNewHighscoreLive();
        } else if (m.isBoss) {
            onBossDefeated(m.pointsReward > 0 ? m.pointsReward : 15, isCritHit);
        } else if (m.isPanzer) {
            onPanzerMueckeCaught(isCritHit, localX, localY);
        } else if (m.isZigZag) {
            onZigzagMueckeCaught(isCritHit, localX, localY);
        } else if (m.goldenVariant > 0) {
            onGoldenMueckeCaught(m.goldenVariant, isCritHit, localX, localY);
        } else {
            onMueckeCaught(isCritHit, localX, localY, m.isLargeStandard);
        }
    }

    private void onMueckeCaught() {
        onMueckeCaught(false);
    }

    private int calculatePoints(int basePoints) {
        // Basis-Punkte + Blitz-Bonus (pro Klick +1)
        return basePoints + blitzMosquitoBonusPoints;
    }

    // Hilfsmethode für Ameisen-Zähler in Normal-Modus
    private void handleAntHit(int penalty, String msgDe, String msgEn, float touchX, float touchY) {
        // Combo bei Ameisen-Klick sofort auf 0 zurücksetzen
        comboCount = 0;
        lastCatchTimeMs = 0;
        lastHyperComboTierReached = 0;
        hideHyperBorderEffect();
        stopRainbowAnimation();
        if (tvComboCount != null) {
            tvComboCount.setText("Combo: 0");
        }
        if (progressComboTime != null) {
            progressComboTime.setProgress(0);
        }
        if (tvComboTime != null) {
            tvComboTime.setText("0.0s");
        }

        updateScoreDisplay();
        showFloatingScorePopup(touchX, touchY, penalty, false);
        updateAntsCounterDisplay();

        lastAntMsgDe = msgDe;
        lastAntMsgEn = msgEn;
        GameModeManager.getInstance().onAntHit(this, penalty);

        if (tvAntsCounter != null) {
            int maxAnts = Math.max(5, 22 - currentLevelNum);
            tvAntsCounter.setText("🐜 : " + Math.max(0, maxAnts - currentLevelAntHits));
        }
    }

    private void handleAntHit(int penalty, String msgDe, String msgEn) {
        handleAntHit(penalty, msgDe, msgEn, gamePlayArea != null ? gamePlayArea.getWidth() / 2f : 500f, gamePlayArea != null ? gamePlayArea.getHeight() / 2f : 500f);
    }

    private void onAntCaught(float touchX, float touchY) {
        runAnts++;
        incrementStat("total_ants_caught");
        playSound(soundAnt);
        handleAntHit(1, "Ameise erwischt! -1 Punkt", "Ant hit! -1 point", touchX, touchY);
    }

    private void onAntCaught() {
        onAntCaught(gamePlayArea != null ? gamePlayArea.getWidth() / 2f : 500f, gamePlayArea != null ? gamePlayArea.getHeight() / 2f : 500f);
    }

    private void triggerLevelUp() {
        if (isLevelUpInProgress || isGameOver) {
            return;
        }
        isLevelUpInProgress = true;

        stopAllSpecialSoundsAndHandlers();
        stopFreezeEffect();
        // Blitz-Modus Level-Up Check
        if (isBlitzMode) {
            return;
        }

        // Magneteffekt beim Level-Up sofort beenden & zurücksetzen
        isMagnetActive = false;
        magnetDurationTicks = 0f;

        // Goldene Mücke & Spezielle Audio-Streams beim Level-Up zurücksetzen
        if (goldenMueckeStreamId != 0 && soundPool != null) {
            soundPool.stop(goldenMueckeStreamId);
            goldenMueckeStreamId = 0;
        }
        if (rainbowMueckeStreamId != 0 && soundPool != null) {
            soundPool.stop(rainbowMueckeStreamId);
            rainbowMueckeStreamId = 0;
        }
        if (blackHoleStreamId != 0 && soundPool != null) {
            soundPool.stop(blackHoleStreamId);
            blackHoleStreamId = 0;
        }
        if (chainLightningStreamId != 0 && soundPool != null) {
            soundPool.stop(chainLightningStreamId);
            chainLightningStreamId = 0;
        }

        // Laufende Timer und Spielschleife für den Wechsel stoppen
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        Choreographer.getInstance().removeFrameCallback(frameCallback);

        // Spielfeld komplett leeren und alte Insekten löschen
        if (gamePlayArea != null) gamePlayArea.removeAllViews();
        activeMosquitos.clear();

        if (isSwipeMode) {
            ensureSwipeTrailOverlay();
        }

        // Power-Ups beim Level-Up zurücksetzen
        for (PowerUpData p : activePowerUps) {
            if (p.view != null && gamePlayArea != null) {
                gamePlayArea.removeView(p.view);
            }
        }
        activePowerUps.clear();
        powerUpTimerTicks = 0f;

        // Licht beim Levelwechsel einschalten
        if (overlayDarkness != null) {
            overlayDarkness.setVisibility(View.GONE);
        }

        // Level-Up Sound & zweisprachiger Toast (Deutsch + Englisch)
        playSound(soundLevelUp);
        showToast("🎉 LEVEL UP! Level " + (currentLevelNum + 1) + " erreicht!",
                "🎉 LEVEL UP! Level " + (currentLevelNum + 1) + " reached!");

        // Sauber ins nächste Level wechseln (speichert Normal- bzw. Endlos-Modus korrekt)
        proceedToNextLevel();
    }

    // Eigentlicher Level-Wechsel (zuvor in triggerLevelUp)
    private void proceedToNextLevel() {
        stopAllSpecialSoundsAndHandlers();
        displayedScore = 0;
        displayedTotalScore = 0;
        GameModeManager.getInstance().getActiveStrategy().proceedToNextLevel(this);
    }

    public void startTimer() {
        GameModeManager.getInstance().getActiveStrategy().startTimer(this);
    }

    public void executeGameOver() {
        if (isGameOver || isDestroyed()) {
            return; // Highscore & Statistik nicht doppelt speichern
        }
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        multiplierManager.reset();
        updateMultiplierHud();
        stopBlackHoleEffect();
        stopFreezeEffect();
        updateTimeAndLevelStats();
        isGameOver = true;

        // GameModeManager Game-Over aufrufen
        GameModeManager.getInstance().onGameOver(this);

        Choreographer.getInstance().removeFrameCallback(frameCallback);

        // Rahmeneffekt & Timer bei Pause ausblenden
        if (effectBorderView != null) {
            effectBorderView.animate().cancel();
            effectBorderView.setVisibility(View.GONE);
        }
        if (borderHandler != null) {
            borderHandler.removeCallbacksAndMessages(null);
        }

        // Debug-Musikplayer beim Game Over ausblenden
        if (hugDebugMusicPlayer != null) {
            hugDebugMusicPlayer.setVisibility(View.GONE);
        }

        // Spielmodus-Musik & Hintergrundkulisse bei Game Over pausieren
        if (gameModeMusicPlayer != null && gameModeMusicPlayer.isPlaying()) {
            gameModeMusicPlayer.pause();
        }
        if (backgroundAmbiance != null && backgroundAmbiance.isPlaying()) {
            backgroundAmbiance.pause();
        }

        // Game Over Sound abspielen
        playSound(soundGameOver);

        if (gamePlayArea != null) {
            gamePlayArea.removeAllViews();
            activeMosquitos.clear();

            int scoreToRecord = totalRunScore > 0 ? totalRunScore : currentScore;

            if (tvFinalScore != null) {
                tvFinalScore.setText(getString(R.string.game_over_score, scoreToRecord));
            }

            TextView tvGameOverTitle = findViewById(R.id.tv_game_over_title);
            if (tvGameOverTitle != null) {
                boolean isEn = UIHelper.isEnglish(this);
                if (isBlitzMode && timeLimitInMs <= 0) {
                    tvGameOverTitle.setText(isEn ? "TIME'S UP!" : "ZEIT ABGELAUFEN!");
                } else {
                    tvGameOverTitle.setText(getString(R.string.game_over_title));
                }
            }

            SharedPreferences stats = getSharedPreferences("StatsPrefs", MODE_PRIVATE);
            int oldHighestCombo = stats.getInt("highest_combo_reached", 0);
            if (runHighestCombo > oldHighestCombo) {
                stats.edit().putInt("highest_combo_reached", runHighestCombo).apply();
            }
            // Automatisches Backup im Hintergrund ausführen
            AutoBackupManager.performAutoBackup(this);

            // Combo-HUD im Game Over ausblenden
            View containerCombo = findViewById(R.id.container_combo_display);
            if (containerCombo != null) {
                containerCombo.setVisibility(View.GONE);
            }

            // Runden-Statistik im Game-Over in sauberer Tabellenform befüllen
            TextView tvGameOverStats = findViewById(R.id.tv_game_over_stats);
            if (tvGameOverStats != null) {
                boolean isEn = UIHelper.isEnglish(this);

                StringBuilder sb = new StringBuilder();
                sb.append("🦟 ").append(isEn ? "Mosquitoes: " : "Mücken: ").append(runMosquitos).append("   |   ")
                        .append("🐜 ").append(isEn ? "Ants: " : "Ameisen: ").append(runAnts).append("\n");
                sb.append("💥 ").append(isEn ? "Giant Ants: " : "Großameisen: ").append(runGiantAnts).append("   |   ")
                        .append("👑 ").append(isEn ? "Bosses: " : "Boss: ").append(runBosses);
                if (runMutatedBosses > 0) {
                    sb.append(" (🌟 ").append(runMutatedBosses).append(")");
                }
                sb.append("\n");
                sb.append("⭐ ").append(isEn ? "Golden: " : "Gold: ").append(runGolden).append("   |   ")
                        .append("⚡ ").append(isEn ? "Zigzag: " : "Zickzack: ").append(runZigzag).append("\n");
                sb.append("🛡️ ").append(isEn ? "Armored: " : "Panzer: ").append(runPanzer).append("   |   ")
                        .append("✨ ").append(isEn ? "Power-Ups: " : "Power-Ups: ").append(runPowerUps).append("\n");
                sb.append("❓ ").append(isEn ? "Mystery: " : "Mystery: ").append(runMysteryPowerUps).append("   |   ")
                        .append("❌ ").append(isEn ? "Debuffs: " : "Debuffs: ").append(runDebuffs).append("\n");
                sb.append("🔥 ").append(isEn ? "Highest combo: " : "Höchster Combo: ").append(runHighestCombo);

                tvGameOverStats.setText(sb.toString());
            }

            if (layoutGameOver != null) {
                layoutGameOver.setVisibility(View.VISIBLE);
            }
            Button btnDebugContinue = findViewById(R.id.btn_debug_continue_game_over);
            if (btnDebugContinue != null) {
                btnDebugContinue.setVisibility(isDebugSandbox ? View.VISIBLE : View.GONE);
            }
        }
    }

    // Hilfsmethode für Game-Over-Debug-Menü Funktion
    private void continueFromGameOver() {
        if (layoutGameOver != null) {
            layoutGameOver.setVisibility(View.GONE);
        }

        isGameOver = false;
        isPaused = false;

        if (hugDebugMusicPlayer != null) {
            boolean showDebugHud = isDebugSandbox;
            hugDebugMusicPlayer.setVisibility(showDebugHud ? View.VISIBLE : View.GONE);
        }

        // Zeit wieder auf 60 Sekunden & Zeitbalken/Alpha zurücksetzen
        timeLimitInMs = 60000;
        if (progressTime != null) {
            progressTime.setMax(60000);
            progressTime.setProgress(60000);
            progressTime.setAlpha(1.0f); // Pulsieren stoppen & weißes Fade zurücksetzen
        }

        // Hintergrundmusik wieder starten, falls aktiviert
        if (backgroundAmbiance != null && !backgroundAmbiance.isPlaying() && musicVolume > 0f) {
            backgroundAmbiance.start();
        }

        // Zeit-Timer und Game Loop neu starten
        if (!isTimeFrozen) {
            startTimer();
        }
        Choreographer.getInstance().postFrameCallback(frameCallback);

        showToast("🛠️ Spiel nach Game Over fortgesetzt!",
                "🛠️ Game resumed after Game Over!");
    }

    private void restartGame() {
        isRoundCounted = false;
        isPaused = false;
        isGameOver = false;

        // Magneteffekt beim Neustart komplett zurücksetzen
        isMagnetActive = false;
        magnetDurationTicks = 0f;

        if (layoutGameOver != null) {
            layoutGameOver.setVisibility(View.GONE);
        }
        if (layoutPause != null) {
            layoutPause.setVisibility(View.GONE);
        }

        // Goldene Mücke Sound beim Spielneustart zurücksetzen
        if (goldenMueckeStreamId != 0 && soundPool != null) {
            soundPool.stop(goldenMueckeStreamId);
            goldenMueckeStreamId = 0;
        }

        // 1. Alte Loops stoppen: Choreografer, CountDownTimer, Handler-Callbacks
        if (countDownTimer != null) {
            countDownTimer.cancel();
            countDownTimer = null;
        }
        Choreographer.getInstance().removeFrameCallback(frameCallback);
        countdownHandler.removeCallbacksAndMessages(null);

        if (activeCountdownOverlay != null && mainLayout != null) {
            mainLayout.removeView(activeCountdownOverlay);
            activeCountdownOverlay = null;
        }

        isCountdownActive = false;
        isBlitzCountdownRunning = false;

        // Spielfeld leeren und alte Insekten entfernen
        if (gamePlayArea != null) gamePlayArea.removeAllViews();
        activeMosquitos.clear();

        // Power-Ups beim Neustart zurücksetzen
        for (PowerUpData p : activePowerUps) {
            if (p.view != null && gamePlayArea != null) {
                gamePlayArea.removeView(p.view);
            }
        }
        activePowerUps.clear();

        // Licht beim Neustart einschalten
        if (overlayDarkness != null) {
            overlayDarkness.setVisibility(View.GONE);
        }

        // Alle Attribute exakt auf Level 1 zurücksetzen
        currentScore = 0;
        totalRunScore = 0;

        // Highscore für den neuen Spiellauf neu einlesen & Rekord-Flag zurücksetzen
        SharedPreferences prefsRestart = getSharedPreferences("HighscorePrefs", MODE_PRIVATE);
        String restartScoreKey = (isEndlessMode && isSwipeMode) ? "highscore_endless_swipe" : ((isBlitzMode && isSwipeMode) ? "highscore_swipe" : (isSwipeMode ? "highscore_normal_swipe" : (isBlitzMode ? "highscore_blitz" : (isEndlessMode ? "highscore_endless" : "highscore"))));
        currentPersonalBest = prefsRestart.getInt(restartScoreKey, 0);
        hasTriggeredNewHighscore = false;

        updateScoreDisplay();

        // Punkte-TextViews visuell sofort auf 0 zurücksetzen
        if (tvScore != null) {
            tvScore.setText(getString(R.string.hud_score, 0));
        }

        // Combo-Zähler, Multiplikator, Timer und Anzeige komplett zurücksetzen
        comboCount = 0;
        multiplierManager.reset();
        updateMultiplierHud();
        hideHyperBorderEffect();
        lastHyperComboTierReached = 0;
        if (tvComboCount != null) {
            tvComboCount.setText("Combo: 0");
        }
        if (tvComboTime != null) {
            tvComboTime.setText("0.0s");
        }
        if (progressComboTime != null) {
            progressComboTime.setProgress(0); // Setzt den Combo-Zeitbalken komplett auf 0 zurück
        }
        View containerCombo = findViewById(R.id.container_combo_display);
        if (containerCombo != null) {
            containerCombo.setVisibility(View.VISIBLE);
        }

        scoreMultiplier = 1;
        blitzMosquitoBonusPoints = 0;
        blitzSpawnRateMultiplier = 1.0f;
        blitzMaxMosquitosLimit = 15.0f;
        currentLevelNum = 1;
        targetScore = GameProbabilities.NORMAL_MODE_BASE_TARGET; // Startziel für Level 1 bei 50
        maxMosquitos = 3;
        displayedScore = 0;
        displayedTotalScore = 0;

        String difficulty = getIntent().getStringExtra("DIFFICULTY");
        if ("Anfänger".equals(difficulty)) {
            baseSpeed = 4.0f; // Langsam für Anfänger
            targetScore = GameProbabilities.NORMAL_MODE_BASE_TARGET;
            maxMosquitos = 3;
        } else if ("Profi".equals(difficulty)) {
            baseSpeed = 9.0f;
            targetScore = GameProbabilities.NORMAL_MODE_BASE_TARGET;
            maxMosquitos = 4;
        } else {
            baseSpeed = 6.0f;
            targetScore = GameProbabilities.NORMAL_MODE_BASE_TARGET;
            maxMosquitos = 3;
        }

        if (!isBlitzMode && !isEndlessMode && isSwipeMode) {
            maxMosquitos += 2;
        }

        lastFrameTimeNanos = 0;
        runTimeTicks = 0f;
        timeLimitInMs = 60000;
        spawnTimerTicks = 0f;
        powerUpTimerTicks = 0f;
        bossSpawnTimerTicks = 0f;
        runMosquitos = 0;
        runAnts = 0;
        runGiantAnts = 0;
        runBosses = 0;
        runMutatedBosses = 0;
        runGolden = 0;
        runZigzag = 0;
        runPanzer = 0;
        runHighestCombo = 0;
        runPowerUps = 0;
        runMysteryPowerUps = 0;
        runDebuffs = 0;
        isGameOver = false;
        isPaused = false;
        isTimeFrozen = false;
        isCountdownActive = true;

        // Beide Overlays (Game Over & Pause) ausblenden
        if (layoutGameOver != null) {
            layoutGameOver.setVisibility(View.GONE);
        }
        if (layoutPause != null) {
            layoutPause.setVisibility(View.GONE);
        }
        isPaused = false;
        lastFrameTimeNanos = 0;
        if (gameModeMusicPlayer != null && !gameModeMusicPlayer.isPlaying() && musicVolume > 0f) {
            gameModeMusicPlayer.start();
        }
        if (!isBlitzMode && backgroundAmbiance != null && !backgroundAmbiance.isPlaying() && musicVolume > 0f) {
            backgroundAmbiance.start();
        }

        // 3. Level visuell vorbereiten & Gameplay mit Countdown neu starten
        setupLevel();
        if (isEndlessMode) {
            startRoundAfterCountdown(() -> {
                GameModeManager.getInstance().getActiveStrategy().startEndlessGameplay(this);
            });
        } else if (isBlitzMode) {
            isBlitzCountdownRunning = true;
            startRoundAfterCountdown(() -> {
                isBlitzCountdownRunning = false;
                startLevelGameplay();
            });
        } else {
            startRoundAfterCountdown(this::startLevelGameplay);
        }
    }

    private void loadSettings() {
        SharedPreferences prefs = getSharedPreferences("SettingsPrefs", MODE_PRIVATE);
        soundVolume = prefs.getInt("sound_volume", 100) / 100.0f;
        musicVolume = prefs.getInt("music_volume", 100) / 100.0f;
        targetFps = prefs.getInt("target_fps", 60);
        comboVolumeFactor = prefs.getInt("vol_combos", 100) / 100.0f;
    }

    private void applyBackgroundEffectSetting() {
        View bgRed = findViewById(R.id.bg_red);
        View bgCyan = findViewById(R.id.bg_cyan);
        if (bgRed == null || bgCyan == null) {
            return;
        }

        boolean enabled = getSharedPreferences("SettingsPrefs", MODE_PRIVATE)
                .getBoolean("background_effect_enabled", true);
        if (enabled) {
            boolean redRunning = bgRed.getTag() instanceof AnimatorSet
                    && ((AnimatorSet) bgRed.getTag()).isRunning();
            boolean cyanRunning = bgCyan.getTag() instanceof AnimatorSet
                    && ((AnimatorSet) bgCyan.getTag()).isRunning();
            if (!redRunning || !cyanRunning) {
                Background3DHelper.startPrismChromaticAberration(bgRed, bgCyan);
            }
        } else {
            Background3DHelper.stopSwayAnimation(bgRed);
            Background3DHelper.stopSwayAnimation(bgCyan);
        }
    }

    private void applyFpsSettings() {
        SharedPreferences prefs = getSharedPreferences("SettingsPrefs", MODE_PRIVATE);
        int targetFps = prefs.getInt("target_fps", 60);
        this.targetFps = targetFps; // Gecachten Wert sofort aktualisieren

        // DisplayMode- & LayoutParams-Einstellungen konfigurieren
        WindowManager.LayoutParams params = getWindow().getAttributes();
        params.preferredRefreshRate = (float) targetFps;

        // Sucht den exakten Hardware-DisplayMode (z. B. 120 Hz) für moderne Android-Versionen
        Display display = getWindowManager().getDefaultDisplay();
        if (display != null) {
            Display.Mode[] supportedModes = display.getSupportedModes();
            int bestModeId = 0;

            // Exakter Treffer der Bildwiederholdrate (z.B. 120Hz)
            for (Display.Mode mode : supportedModes) {
                if (Math.abs(mode.getRefreshRate() - targetFps) < 1.0f) {
                    bestModeId = mode.getModeId();
                    break;
                }
            }

            // Nächstgelegender Modus, falls exakter Treffer nicht existiert
            if (bestModeId == 0) {
                float smallestDiff = Float.MAX_VALUE;
                for (Display.Mode mode : supportedModes) {
                    float diff = Math.abs(mode.getRefreshRate() - targetFps);
                    if (diff < smallestDiff) {
                        smallestDiff = diff;
                        bestModeId = mode.getModeId();
                    }
                }
            }

            if (bestModeId != 0) {
                params.preferredDisplayModeId = bestModeId;
            }
        }
        getWindow().setAttributes(params);
    }

    private void pauseGame() {
        if (isGameOver) {
            return;
        }
        if (isPaused) {
            // Pause während des Fortsetzen-Countdowns: zurück ins Pause-Menü statt im Hintergrund weiterzuspielen
            if (isCountdownActive) {
                interruptCountdown();
                if (layoutPause != null) {
                    layoutPause.setVisibility(View.VISIBLE);
                }
                View comboContainer = findViewById(R.id.container_combo_display);
                if (comboContainer != null) {
                    comboContainer.setVisibility(View.GONE);
                }
                if (hugDebugMusicPlayer != null) {
                    hugDebugMusicPlayer.setVisibility(View.GONE);
                }
            }
            return;
        }
        if (isCountdownActive) {
            interruptCountdown();
        }
        isPaused = true;
        pauseStartTimeMs = System.currentTimeMillis();

        // Speichert den Endlos-Modus Spielstand beim Öffnen des Pause-Menüs
        if (isEndlessMode) {
            saveProgressIfLoaded();
        }

        // Rahmeneffekt & Timer bei Pause ausblenden
        if (effectBorderView != null) {
            effectBorderView.animate().cancel();
            effectBorderView.setVisibility(View.GONE);
        }
        if (borderHandler != null) {
            borderHandler.removeCallbacksAndMessages(null);
        }

        // Musik & Hintergrundkulisse im Pause-Menü pausieren
        if (gameModeMusicPlayer != null && gameModeMusicPlayer.isPlaying()) {
            gameModeMusicPlayer.pause();
        }
        if (backgroundAmbiance != null && backgroundAmbiance.isPlaying()) {
            backgroundAmbiance.pause();
        }

        // Auch alle aktiven Test-Musiken aus dem Debug-Menü im Pause-Menü pausieren
        if (testMenuPlayer != null && testMenuPlayer.isPlaying()) {
            testMenuPlayer.pause();
        }
        if (testNormalPlayer != null && testNormalPlayer.isPlaying()) {
            testNormalPlayer.pause();
        }
        if (testBlitzPlayer != null && testBlitzPlayer.isPlaying()) {
            testBlitzPlayer.pause();
        }
        if (testEndlessPlayer != null && testEndlessPlayer.isPlaying()) {
            testEndlessPlayer.pause();
        }

        if (hugDebugMusicPlayer != null) {
            hugDebugMusicPlayer.setVisibility(View.GONE);
        }

        if (countDownTimer != null) {
            countDownTimer.cancel();
        }

        if (layoutPause != null) {
            // Entwicklermodus-Status beim Öffnen des Pause-Menüs frisch prüfen
            SharedPreferences settingsPrefs = getSharedPreferences("SettingsPrefs", MODE_PRIVATE);
            boolean isDevMode = settingsPrefs.getBoolean("dev_mode_enabled", false);
            Button btnDebug = findViewById(R.id.btn_debug_menu);
            if (btnDebug != null) {
                btnDebug.setVisibility(isDevMode ? View.VISIBLE : View.GONE);
            }

            // Restart-Button im Endlos-Modus ausblenden
            Button btnPauseRestart = findViewById(R.id.btn_pause_restart);
            if (btnPauseRestart != null) {
                btnPauseRestart.setVisibility(isEndlessMode ? View.GONE : View.VISIBLE);
            }

            View containerCombo = findViewById(R.id.container_combo_display);
            if (containerCombo != null) {
                containerCombo.setVisibility(View.GONE);
            }

            layoutPause.setVisibility(View.VISIBLE);
        }
    }

    private void resumeGame() {
        if (isPaused) {
            if (layoutPause != null) {
                layoutPause.setVisibility(View.GONE);
            }

            View containerCombo = findViewById(R.id.container_combo_display);
            if (containerCombo != null) {
                containerCombo.setVisibility(View.VISIBLE);
            }

            Runnable resumeAction = () -> {
                isPaused = false;
                if (lastCatchTimeMs > 0 && pauseStartTimeMs > 0) {
                    long pauseDuration = System.currentTimeMillis() - pauseStartTimeMs;
                    lastCatchTimeMs += pauseDuration;
                    if (doubleScoreEndTimeMs > 0) {
                        doubleScoreEndTimeMs += pauseDuration;
                    }
                    if (magnetEndTimeMs > 0) {
                        magnetEndTimeMs += pauseDuration;
                    }
                    if (freezeEndTimeMs > 0) {
                        freezeEndTimeMs += pauseDuration;
                    }
                    if (blackHoleEndTimeMs > 0) {
                        blackHoleEndTimeMs += pauseDuration;
                    }
                    if (chainLightningEndTimeMs > 0) {
                        chainLightningEndTimeMs += pauseDuration;
                    }
                    if (slowdownEndTimeMs > 0) {
                        slowdownEndTimeMs += pauseDuration;
                    }
                    if (shockEndTimeMs > 0) {
                        shockEndTimeMs += pauseDuration;
                    }
                    if (scoreBlockEndTimeMs > 0) {
                        scoreBlockEndTimeMs += pauseDuration;
                    }
                    if (lightsOutEndTimeMs > 0) {
                        lightsOutEndTimeMs += pauseDuration;
                    }
                    pauseStartTimeMs = 0;
                }
                lastFrameTimeNanos = 0; // Setzt den Zeitzähler nach der Pause sauber zurück
                if (gameModeMusicPlayer != null && !gameModeMusicPlayer.isPlaying() && musicVolume > 0f) {
                    gameModeMusicPlayer.start();
                }
                if (!isBlitzMode && backgroundAmbiance != null && !backgroundAmbiance.isPlaying() && musicVolume > 0f) {
                    backgroundAmbiance.start();
                }

                Choreographer.getInstance().removeFrameCallback(frameCallback);
                Choreographer.getInstance().postFrameCallback(frameCallback);

                // Spielzeit erst nach dem Countdown weiterlaufen lassen
                if (pendingRoundStart != null) {
                    runPendingRoundStart();
                } else if (!isTimeFrozen) {
                    startTimer();
                }
            };

            // Wenn im Sandbox-Modus direkt fortsetzen ohne Countdown
            if (isDebugSandbox) {
                resumeAction.run();
            } else {
                startCountdownAndRun(resumeAction);
            }

            if (hugDebugMusicPlayer != null) {
                boolean showDebugHud = isDebugSandbox;
                hugDebugMusicPlayer.setVisibility(showDebugHud ? View.VISIBLE : View.GONE);
            }

            applyFpsSettings();

            // Auch alle aktiven Test-Musiken aus dem Debug-Menü fortsetzen
            if (testMenuPlayer != null && !testMenuPlayer.isPlaying() && musicVolume > 0f) {
                testMenuPlayer.start();
            }
            if (testNormalPlayer != null && !testNormalPlayer.isPlaying() && musicVolume > 0f) {
                testNormalPlayer.start();
            }
            if (testBlitzPlayer != null && !testBlitzPlayer.isPlaying() && musicVolume > 0f) {
                testBlitzPlayer.start();
            }
            if (testEndlessPlayer != null && !testEndlessPlayer.isPlaying() && musicVolume > 0f) {
                testEndlessPlayer.start();
            }
        }
        ;
    }

    private void spawnSpecificInsect(int insectType) {
        if (isCountdownActive || (isBlitzMode && isBlitzCountdownRunning)) return;
        if (gamePlayArea == null || isGameOver) {
            return;
        }

        int validWidth = areaWidth > 120 ? areaWidth : 800;
        int validHeight = areaHeight > 120 ? areaHeight : 1200;

        ImageView insektView = new ImageView(this);
        ConstraintLayout.LayoutParams params = new ConstraintLayout.LayoutParams(100, 100);
        insektView.setLayoutParams(params);

        float startX = validWidth / 2f - 50f;
        float startY = validHeight / 2f - 50f;
        insektView.setX(startX);
        insektView.setY(startY);

        MueckeData data = new MueckeData();
        data.view = insektView;
        data.x = startX;
        data.y = startY;

        switch (insectType) {
            case 1: // normale Mücke
                insektView.setImageResource(R.drawable.muecke);
                break;
            case 2: // Ameise
                data.isAnt = true;
                insektView.setImageResource(R.drawable.ant);
                break;
            case 3: // Zickzack-Mücke
                data.isZigZag = true;
                data.hp = 1;
                data.rotationSpeed = 8.0f;
                insektView.setImageResource(R.drawable.zickzack_muecke);
                GradientDrawable grayBorder = new GradientDrawable();
                grayBorder.setColor(Color.TRANSPARENT);
                grayBorder.setStroke(4, Color.GRAY);
                grayBorder.setCornerRadius(12f);
                insektView.setBackground(grayBorder);
                insektView.setPadding(6, 6, 6, 6);
                break;
            case 4: // Panzer-Mücke
                data.isPanzer = true;
                data.hp = 2;
                insektView.setImageResource(R.drawable.panzer_muecke);
                break;
            case 5: // Goldene Mücke Variante 1 (3 Punkte)
                data.goldenVariant = 1;
                insektView.setImageResource(R.drawable.goldene_muecke);

                // Goldener Pulsier-Glow-Effekt
                GradientDrawable goldGlow = new GradientDrawable();
                goldGlow.setColor(Color.parseColor("#AA8B6508"));
                goldGlow.setStroke(6, Color.parseColor("#FFD700"));
                goldGlow.setCornerRadius(80f);
                insektView.setBackground(goldGlow);
                insektView.setPadding(8, 8, 8, 8);
                Background3DHelper.applyGlowPulseAnimation(insektView);

                if (soundPool != null && soundVolume > 0f) {
                    if (goldenMueckeStreamId != 0) {
                        soundPool.stop(goldenMueckeStreamId);
                    }
                    goldenMueckeStreamId = soundPool.play(soundGoldenMuecke, soundVolume, soundVolume, 1, 0, 1.0f);
                }
                break;
            case 6: // Goldene Mücke Variante 2 (5 Punkte)
                data.goldenVariant = 2;
                params.width = 140;
                params.height = 140;
                insektView.setLayoutParams(params);
                insektView.setImageResource(R.drawable.goldene_muecke);

                // Goldener Pulsier-Glow-Effekt
                goldGlow = new GradientDrawable();
                goldGlow.setColor(Color.parseColor("#AA8B6508"));
                goldGlow.setStroke(6, Color.parseColor("#FFD700"));
                goldGlow.setCornerRadius(80f);
                insektView.setBackground(goldGlow);
                insektView.setPadding(8, 8, 8, 8);
                Background3DHelper.applyGlowPulseAnimation(insektView);

                if (soundPool != null && soundVolume > 0f) {
                    if (goldenMueckeStreamId != 0) {
                        soundPool.stop(goldenMueckeStreamId);
                    }
                    goldenMueckeStreamId = soundPool.play(soundGoldenMuecke2, soundVolume, soundVolume, 1, 0, 1.0f);
                }
                break;
            case 7: // Großameise (Debug)
                data.isAnt = false;
                data.isGiantAnt = true;
                insektView.setImageResource(R.drawable.ant);
                params.width = 160;
                params.height = 160;
                insektView.setLayoutParams(params);

                GradientDrawable redGlow = new GradientDrawable();
                redGlow.setColor(Color.parseColor("#44FF0000"));
                redGlow.setStroke(6, Color.RED);
                redGlow.setCornerRadius(80f);
                insektView.setBackground(redGlow);
                insektView.setPadding(8, 8, 8, 8);
                Background3DHelper.applyGlowPulseAnimation(insektView);
                break;
            case 8: // Große Standardmücke (Debug)
                data.isLargeStandard = true;
                params.width = 140; // 140x140 dp
                params.height = 140;
                insektView.setLayoutParams(params);
                insektView.setImageResource(R.drawable.muecke);
                insektView.setColorFilter(null); // Normale Mückenfarbe

                // Dynamischer Grau-Weiß-Welleneffekt (Exakt wie Regenbogenmücke)
                if (data.isLargeStandard) {
                    ValueAnimator greyWhiteAnim = ValueAnimator.ofArgb(Color.parseColor("#616161"), Color.WHITE, Color.parseColor("#616161"));
                    greyWhiteAnim.setDuration(1500);
                    greyWhiteAnim.setRepeatCount(ValueAnimator.INFINITE);
                    greyWhiteAnim.setInterpolator(new LinearInterpolator());
                    greyWhiteAnim.addUpdateListener(animation -> {
                        int col = (int) animation.getAnimatedValue();
                        insektView.setColorFilter(new PorterDuffColorFilter(col, PorterDuff.Mode.SRC_IN));
                    });
                    greyWhiteAnim.start();
                    data.colorAnimator = greyWhiteAnim;
                    Background3DHelper.cancelOnDetach(insektView, greyWhiteAnim);

                    Background3DHelper.applyGlowPulseAnimation(insektView);
                }
                break;
        }

        if (data.isAnt || data.isGiantAnt) {
            data.angleOffset = 270f;
        } else {
            data.angleOffset = 90f;
        }

        float speed = baseSpeed;
        if (data.goldenVariant > 0) {
            speed *= 1.5f;
        } else if (data.isZigZag) {
            speed *= 1.3f;
        }

        float angle = random.nextFloat() * 2 * (float) Math.PI;
        data.vx = (float) Math.cos(angle) * speed;
        data.vy = (float) Math.sin(angle) * speed;

        insektView.setOnClickListener(v -> {
            if (isGameOver) {
                return;
            }
            if (data.debugArrowView != null && gamePlayArea != null) {
                gamePlayArea.removeView(data.debugArrowView);
                data.debugArrowView = null;
            }

            activeMosquitos.remove(data);

            animateCatchAndRemove(insektView, () -> {
                if (data.isGiantAnt) {
                    runGiantAnts++;
                    incrementStat("total_giant_ants_caught");
                    triggerImpactEffect();
                    playSound(soundAnt, 0.65f); // Tiefes Monster-Geräusch
                    handleAntHit(3, "💥 Großameise erwischt! -3 Punkte", "💥 Giant ant hit! -3 points");
                } else if (data.isAnt) {
                    onAntCaught();
                } else if (data.isPanzer) {
                    onPanzerMueckeCaught();
                } else if (data.isZigZag) {
                    onZigzagMueckeCaught();
                } else if (data.goldenVariant > 0) {
                    onGoldenMueckeCaught(data.goldenVariant);
                } else {
                    onMueckeCaught();
                }
            });
        });

        gamePlayArea.addView(insektView);
        activeMosquitos.add(data);

        // Beim Spawnen im Drag-Modus sofort anhalten
        if (isManualDragDebugEnabled) {
            data.vx = 0f;
            data.vy = 0f;
        }

        attachManualDragListener(insektView, data);
    }

    private void spawnSpecificPowerUp(int type) {
        if (isCountdownActive || (isBlitzMode && isBlitzCountdownRunning)) return;
        if (gamePlayArea == null || isGameOver) return;

        ImageView powerUpView = new ImageView(this);
        ConstraintLayout.LayoutParams params = new ConstraintLayout.LayoutParams(110, 110);
        powerUpView.setLayoutParams(params);

        GradientDrawable glowBackground = new GradientDrawable();
        glowBackground.setColor(Color.parseColor("#33FFFFFF"));
        glowBackground.setStroke(6, Color.YELLOW);
        glowBackground.setCornerRadius(50f);
        powerUpView.setBackground(glowBackground);
        powerUpView.setPadding(8, 8, 8, 8);

        int validWidth = areaWidth > 120 ? areaWidth : 800;
        int validHeight = areaHeight > 120 ? areaHeight : 1200;
        int minTopMargin = 220;
        int maxX = Math.max(1, validWidth - 140);
        int maxY = Math.max(minTopMargin + 1, validHeight - 140);
        float startX = random.nextInt(maxX);
        float startY = minTopMargin + random.nextInt(Math.max(1, maxY - minTopMargin));

        powerUpView.setX(startX);
        powerUpView.setY(startY);

        PowerUpData powerUp = new PowerUpData();
        powerUp.view = powerUpView;
        powerUp.x = startX;
        powerUp.y = startY;
        powerUp.type = type;

        // Bild zuweisen je nach Typ
        switch (type) {
            case 1:
                powerUpView.setImageResource(R.drawable.verlangsamung_powerup);
                break;
            case 2:
                powerUpView.setImageResource(R.drawable.zeit_powerup);
                break;
            case 3:
                powerUpView.setImageResource(R.drawable.punkte_powerup);
                break;
            case 4:
                powerUpView.setImageResource(R.drawable.schock_debuff);
                break;
            case 5:
                powerUpView.setImageResource(R.drawable.keine_punkte_debuff);
                break;
            case 6:
                powerUpView.setImageResource(R.drawable.licht_aus_debuff);
                break;

            // Blitz-Power-Ups
            case 7:
                powerUpView.setImageResource(R.drawable.verschnellerung_blitz_powerup);
                break;
            case 8:
                powerUpView.setImageResource(R.drawable.spawnrate_powerup);
                break;
            case 9:
                powerUpView.setImageResource(R.drawable.spawnlimit_powerup);
                break;
            case 10:
                powerUpView.setImageResource(R.drawable.mystery_powerup);
                break;
            case 11:
                powerUpView.setImageResource(R.drawable.magnet_powerup);
                playSound(soundMagnetSpawn);
                break;
            case 12:
                powerUpView.setImageResource(R.drawable.bomb_powerup);
                playSound(soundBombSpawn);
                break;
            case 13:
                powerUpView.setImageResource(R.drawable.blackhole_powerup);
                playSound(soundBlackHoleSpawn);
                break;
        }

        powerUpView.setOnClickListener(v -> {
            if (isGameOver) {
                return;
            }

            // Gelben Entwickler-Pfeil beim Einsammeln löschen
            if (powerUp.debugArrowView != null && gamePlayArea != null) {
                gamePlayArea.removeView(powerUp.debugArrowView);
                powerUp.debugArrowView = null;
            }

            activePowerUps.remove(powerUp);

            if (powerUp.type == 10) {
                runMysteryPowerUps++;
                incrementStat("total_powerup_mystery");

                int maxTypes = isBlitzMode ? GameProbabilities.MYSTERY_POWERUP_MAX_TYPES_BLITZ : GameProbabilities.MYSTERY_POWERUP_MAX_TYPES_NORMAL;
                int randomEffect = 1 + random.nextInt(maxTypes);

                // Sound passend zum zufällig gezogenen Effekt abspielen
                if (randomEffect >= 4 && randomEffect <= 6) {
                    playSound(soundDebuff); // Schock, keine Punkte, Licht aus
                } else {
                    playSound(soundPowerUp); // Verlangsamung, Zeit, Doppel-Punkte
                }

                showToast("❓ Mystery-Power-Up! Zufallseffekt ausgelöst!");

                animateCatchAndRemove(powerUpView, () -> {
                    activatePowerUp(randomEffect);
                });
            } else {
                // Regulärer Sound für Typ 1 bis 13
                if (powerUp.type == 11) {
                    playSound(soundMagnetActivate);
                } else if (powerUp.type == 12) {
                    playSound(soundBombActivate);
                } else if (powerUp.type == 13) {
                    playSound(soundBlackHoleActivate);
                } else if (powerUp.type >= 4 && powerUp.type != 7) {
                    playSound(soundDebuff);
                } else {
                    playSound(soundPowerUp);
                }

                animateCatchAndRemove(powerUpView, () -> {
                    activatePowerUp(powerUp.type);
                });
            }
        });

        Background3DHelper.applyGlowPulseAnimation(powerUpView);
        gamePlayArea.addView(powerUpView);
        activePowerUps.add(powerUp);
        attachManualDragListener(powerUpView, powerUp);

        if (type == 10) {
            playSound(soundMysteryPowerUp);
        }
    }

    private void startRainbowAnimation() {
        if (rainbowAnimator != null && rainbowAnimator.isRunning()) {
            return;
        }
        if (tvComboCount == null) {
            return;
        }
        tvComboCount.setLayerType(View.LAYER_TYPE_HARDWARE, null);

        float gradientWidth = 400f;
        rainbowAnimator = ValueAnimator.ofFloat(0f, gradientWidth);
        rainbowAnimator.setDuration(2000);
        rainbowAnimator.setRepeatCount(ValueAnimator.INFINITE);
        rainbowAnimator.setRepeatMode(ValueAnimator.RESTART);
        rainbowAnimator.setInterpolator(new LinearInterpolator());
        rainbowAnimator.addUpdateListener(animation -> {
            float translate = (float) animation.getAnimatedValue();
            currentRainbowTranslate = translate;
            if (tvComboCount != null) {
                int textWidth = tvComboCount.getWidth();
                if (textWidth <= 0) {
                    textWidth = 300; // Fallback
                }
                int[] colors = {
                        Color.RED, Color.YELLOW, Color.GREEN, Color.CYAN,
                        Color.BLUE, Color.MAGENTA, Color.RED
                };
                LinearGradient shader = new LinearGradient(
                        0, 0, gradientWidth, 0,
                        colors, null,
                        Shader.TileMode.REPEAT
                );
                shaderMatrix.setTranslate(translate, 0);
                shader.setLocalMatrix(shaderMatrix);
                tvComboCount.getPaint().setShader(shader);
                tvComboCount.invalidate();
            }
        });
        rainbowAnimator.start();
    }

    private void stopRainbowAnimation() {
        if (rainbowAnimator != null) {
            rainbowAnimator.cancel();
            rainbowAnimator = null;
        }
        if (tvComboCount != null) {
            tvComboCount.getPaint().setShader(null);
            tvComboCount.setTextColor(Color.parseColor("#FF9800")); // Zurück zu Standard-Orange
            tvComboCount.invalidate();
        }
    }

    private void showDebugMenu() {
        String[] originalOptions = getResources().getStringArray(R.array.debug_menu_options);

        // Layout für Suchleiste und ListView
        LinearLayout container = new LinearLayout(this);
        container.setOrientation(LinearLayout.VERTICAL);
        container.setPadding(24, 16, 24, 16);

        // Suchleiste (EditText)
        EditText searchBar = new EditText(this);
        searchBar.setHint(R.string.debug_search_hint);
        searchBar.setInputType(InputType.TYPE_CLASS_TEXT);
        searchBar.setPadding(16, 16, 16, 16);
        container.addView(searchBar);

        // ListView für Optionen
        ListView listView = new ListView(this);
        container.addView(listView);

        // Hilfsklasse zum Speichern des Original-Indexes nach dem Filtern
        class OptionItem {
            String text;
            int originalIndex;

            OptionItem(String t, int i) {
                text = t;
                originalIndex = i;
            }

            @Override
            public String toString() {
                return text;
            }
        }

        List<OptionItem> allItems = new ArrayList<>();
        for (int i = 0; i < originalOptions.length; i++) {
            allItems.add(new OptionItem(originalOptions[i], i));
        }

        ArrayAdapter<OptionItem> adapter = new ArrayAdapter<>(this, android.R.layout.simple_list_item_1, new ArrayList<>(allItems));
        listView.setAdapter(adapter);

        // Echtzeit-Suche via TextWatcher
        searchBar.addTextChangedListener(new android.text.TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {
            }

            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {
                String query = s.toString().toLowerCase(java.util.Locale.ROOT);
                List<OptionItem> filtered = new ArrayList<>();
                for (OptionItem item : allItems) {
                    if (item.text.toLowerCase(java.util.Locale.ROOT).contains(query)) {
                        filtered.add(item);
                    }
                }
                adapter.clear();
                adapter.addAll(filtered);
                adapter.notifyDataSetChanged();
            }

            @Override
            public void afterTextChanged(android.text.Editable s) {
            }
        });

        AlertDialog debugDialog = new AlertDialog.Builder(this)
                .setTitle(R.string.btn_debug_menu)
                .setView(container)
                .setNegativeButton(R.string.debug_dialog_close, null)
                .create();

        // Klick-Listener auf gefilterte Liste
        listView.setOnItemClickListener((parent, view, position, id) -> {
            OptionItem selectedItem = adapter.getItem(position);
            if (selectedItem == null) return;
            int originalIndex = selectedItem.originalIndex;

            resumeGame();
            switch (originalIndex) {
                case 0: // Sandbox-Modus aktivieren
                    isDebugSandbox = true;
                    if (hugDebugMusicPlayer != null) {
                        hugDebugMusicPlayer.setVisibility(View.VISIBLE);
                    }
                    isTimeFrozen = true;
                    if (countDownTimer != null) {
                        countDownTimer.cancel();
                    }
                    if (gameModeMusicPlayer != null) {
                        gameModeMusicPlayer.stop();
                        gameModeMusicPlayer.release();
                        gameModeMusicPlayer = null;
                    }
                    if (backgroundAmbiance != null) {
                        backgroundAmbiance.stop();
                        backgroundAmbiance.release();
                        backgroundAmbiance = null;
                    }
                    if (gamePlayArea != null) {
                        gamePlayArea.removeAllViews();
                    }
                    activeMosquitos.clear();
                    activePowerUps.clear();
                    showToast("Debug: Feld geleert, Musik gestoppt & Auto-Spawn deaktiviert", "Debug: Field cleared, music stopped & auto-spawn disabled");
                    break;
                case 1: // Sandbox-Modus deaktivieren
                    isDebugSandbox = false;
                    if (hugDebugMusicPlayer != null) {
                        hugDebugMusicPlayer.setVisibility(View.GONE);
                    }
                    showToast("Debug: Auto-Spawn aktiviert", "Debug: Auto-spawn enabled");
                    break;
                case 2: // Zeit einfrieren
                    isTimeFrozen = true;
                    if (countDownTimer != null) {
                        countDownTimer.cancel();
                    }
                    showToast("Debug: Zeit eingefroren", "Debug: Time frozen");
                    break;
                case 3: // Zeit weiterlaufen lassen
                    isTimeFrozen = false;
                    startTimer();
                    showToast("Debug: Zeit weiterlaufen lassen", "Debug: Time resumed");
                    break;
                case 4: // +10 Punkte
                    currentScore += 10;
                    updateScoreDisplay();
                    if (currentScore >= targetScore) {
                        triggerLevelUp();
                    }
                    showToast("Debug: +10 Punkte", "Debug: +10 points");
                    break;
                case 5: // +100 Punkte
                    currentScore += 100;
                    updateScoreDisplay();
                    if (currentScore >= targetScore && !isBlitzMode) {
                        triggerLevelUp();
                    }
                    showToast("Debug: +100 Punkte", "Debug: +100 points");
                    break;
                case 6:
                    showSetScoreDialog();
                    break;
                case 7:
                    currentScore = targetScore;
                    triggerLevelUp();
                    showToast("Debug: Level Up ausgelöst", "Debug: Level up triggered");
                    break;
                case 8:
                    spawnSpecificInsect(1);
                    showToast("Debug: Normale Mücke gespawnt", "Debug: Normal mosquito spawned");
                    break;
                case 9:
                    spawnSpecificInsect(2);
                    showToast("Debug: Ameise gespawnt", "Debug: Ant spawned");
                    break;
                case 10:
                    spawnSpecificInsect(3);
                    showToast("Debug: Zickzack-Mücke gespawnt", "Debug: Zigzag mosquito spawned");
                    break;
                case 11:
                    spawnSpecificInsect(4);
                    showToast("Debug: Panzer-Mücke gespawnt", "Debug: Armored mosquito spawned");
                    break;
                case 12:
                    spawnSpecificInsect(5);
                    showToast("Debug: Große Goldene Mücke gespawnt (Variante 1)", "Debug: Giant Golden Mosquito spawned (Variant 1)");
                    break;
                case 13:
                    spawnSpecificInsect(6);
                    showToast("Debug: Große Goldene Mücke gespawnt (Variante 2)", "Debug: Giant Golden Mosquito spawned (Variant 2)");
                    break;
                case 14:
                    spawnBossMuecke();
                    showToast("Debug: Boss gespawnt", "Debug: Boss queen spawned");
                    break;
                case 15:
                    spawnMutatedBossQueen();
                    showToast("Debug: Mutierte Königin gespawnt", "Debug: Mutated queen spawned");
                    break;
                case 16:
                    showSetLevelDialog();
                    break;
                case 17:
                    spawnSpecificPowerUp(1);
                    showToast("Debug: Verlangsamungs-PowerUp gespawnt", "Debug: Slowdown power-up spawned");
                    break;
                case 18:
                    spawnSpecificPowerUp(2);
                    showToast("Debug: Zeit-PowerUp gespawnt", "Debug: Time power-up spawned");
                    break;
                case 19:
                    spawnSpecificPowerUp(3);
                    showToast("Debug: Punkte-Doppler-PowerUp gespawnt", "Debug: Score doubler power-up spawned");
                    break;
                case 20:
                    spawnSpecificPowerUp(4);
                    showToast("Debug: Schock-Debuff gespawnt", "Debug: Shock debuff spawned");
                    break;
                case 21:
                    spawnSpecificPowerUp(5);
                    showToast("Debug: Keine-Punkte-Debuff gespawnt", "Debug: No-score debuff spawned");
                    break;
                case 22:
                    spawnSpecificPowerUp(6);
                    showToast("Debug: Licht-Aus-Debuff gespawnt", "Debug: Lights-out debuff spawned");
                    break;
                case 23:
                    spawnSpecificPowerUp(7);
                    showToast("Debug: Blitz Verschnellerungs-Power-Up gespawnt", "Debug: Blitz speed power-up spawned");
                    break;
                case 24:
                    spawnSpecificPowerUp(8);
                    showToast("Debug: Blitz Spawnrate-Power-Up gespawnt", "Debug: Blitz spawn rate power-up spawned");
                    break;
                case 25:
                    spawnSpecificPowerUp(9);
                    showToast("Debug: Blitz Spawnlimit-Power-Up gespawnt", "Debug: Blitz spawn limit power-up spawned");
                    break;
                case 26:
                    spawnSpecificPowerUp(10);
                    showToast("Debug: Mystery-Power-Up gespawnt", "Debug: Mystery power-up spawned");
                    break;
                case 27:
                    executeGameOver();
                    showToast("Debug: Game Over erzwungen", "Debug: Forced Game Over");
                    break;
                case 28:
                    isHitboxDebugEnabled = !isHitboxDebugEnabled;
                    showToast("Debug: Hitboxen & XYZ-Overlay " + (isHitboxDebugEnabled ? "AKTIVIERT" : "DEAKTIVIERT"),
                            "Debug: Hitboxes & XYZ overlay " + (isHitboxDebugEnabled ? "ENABLED" : "DISABLED"));
                    break;
                case 29:
                    timeLimitInMs = Math.max(0, timeLimitInMs - 10000);
                    if (countDownTimer != null) countDownTimer.cancel();
                    if (progressTime != null) progressTime.setProgress((int) timeLimitInMs);
                    if (!isTimeFrozen) startTimer();
                    showToast("Debug: -10s abgezogen (" + (timeLimitInMs / 1000) + "s übrig)",
                            "Debug: -10s subtracted (" + (timeLimitInMs / 1000) + "s left)");
                    if (timeLimitInMs <= 0) executeGameOver();
                    break;
                case 30:
                    timeLimitInMs = Math.max(0, timeLimitInMs - 30000);
                    if (countDownTimer != null) countDownTimer.cancel();
                    if (progressTime != null) progressTime.setProgress((int) timeLimitInMs);
                    if (!isTimeFrozen) startTimer();
                    showToast("Debug: -30s abgezogen (" + (timeLimitInMs / 1000) + "s übrig)",
                            "Debug: -30s subtracted (" + (timeLimitInMs / 1000) + "s left)");
                    if (timeLimitInMs <= 0) executeGameOver();
                    break;
                case 31:
                    spawnSpecificInsect(7);
                    showToast("Debug: Großameise gespawnt", "Debug: Giant ant spawned");
                    break;
                case 32:
                    isManualDragDebugEnabled = !isManualDragDebugEnabled;
                    if (isManualDragDebugEnabled) {
                        for (MueckeData m : activeMosquitos) {
                            m.vx = 0f;
                            m.vy = 0f;
                        }
                    }
                    showToast("Debug: Manuelles Verschieben & Stillstand " + (isManualDragDebugEnabled ? "AKTIVIERT" : "DEAKTIVIERT"),
                            "Debug: Manual drag & freeze " + (isManualDragDebugEnabled ? "ENABLED" : "DISABLED"));
                    break;
                case 33:
                    showSetTimeDialog();
                    break;
                case 34:
                    toggleDebugMusic(R.raw.menu_music, UIHelper.isEnglish(this) ? "Menu Music" : "Menü-Musik");
                    break;
                case 35:
                    toggleDebugMusic(R.raw.normal_mode_music, UIHelper.isEnglish(this) ? "Normal Mode Music" : "Normal-Modus-Musik");
                    break;
                case 36:
                    toggleDebugMusic(R.raw.blitz_mode_music, UIHelper.isEnglish(this) ? "Blitz Mode Music" : "Blitz-Modus-Musik");
                    break;
                case 37:
                    toggleDebugMusic(R.raw.endless_mode_music, UIHelper.isEnglish(this) ? "Endless Mode Music" : "Endlos-Modus-Musik");
                    break;
                case 38:
                    stopAllDebugMusic();
                    break;
                case 39:
                    isTouchPositionDebugEnabled = !isTouchPositionDebugEnabled;
                    showToast("Debug: Touch- & Maus-Positionen " + (isTouchPositionDebugEnabled ? "AKTIVIERT" : "DEAKTIVIERT"),
                            "Debug: Touch & mouse position " + (isTouchPositionDebugEnabled ? "ENABLED" : "DISABLED"));
                    break;
                case 40:
                    playDebugSound(soundPopMuecke);
                    showToast("🔊 Sound: Mücken-Pop", "🔊 Sound: Mosquito Pop");
                    break;
                case 41:
                    playDebugSound(soundAnt);
                    showToast("🔊 Sound: Ameise", "🔊 Sound: Ant");
                    break;
                case 42:
                    playDebugSound(soundBossMuecke);
                    showToast("🔊 Sound: Königin", "🔊 Sound: Queen");
                    break;
                case 43:
                    playDebugSound(soundBossMueckeMutated);
                    showToast("🔊 Sound: Mutierte Königin", "🔊 Sound: Mutated Queen");
                    break;
                case 44:
                    playDebugSound(soundPowerUp);
                    showToast("🔊 Sound: Power-Up", "🔊 Sound: Power-Up");
                    break;
                case 45:
                    playDebugSound(soundDebuff);
                    showToast("🔊 Sound: Debuff", "🔊 Sound: Debuff");
                    break;
                case 46:
                    playDebugSound(soundMysteryPowerUp);
                    showToast("🔊 Sound: Mystery Power-Up", "🔊 Sound: Mystery Power-Up");
                    break;
                case 47:
                    playDebugSound(soundLevelUp);
                    showToast("🔊 Sound: Level-Up", "🔊 Sound: Level Up");
                    break;
                case 48:
                    playDebugSound(soundGameOver);
                    showToast("🔊 Sound: Game Over", "🔊 Sound: Game Over");
                    break;
                case 49:
                    playDebugSound(soundCameraShake);
                    showToast("🔊 Sound: Kamera-Wackeln", "🔊 Sound: Camera Shake");
                    break;
                case 50:
                    playDebugSound(soundAnt, 0.65f);
                    showToast("🔊 Sound: Großameise (Monster)", "🔊 Sound: Giant Ant (Monster)");
                    break;
                case 51: // Combo 1 Sound
                    playDebugSound(soundCombo1);
                    showToast("🔊 Sound: Combo 1", "🔊 Sound: Combo 1");
                    break;
                case 52:
                    playDebugSound(soundCombo2);
                    showToast("🔊 Sound: Combo 2", "🔊 Sound: Combo 2");
                    break;
                case 53:
                    playDebugSound(soundCombo3);
                    showToast("🔊 Sound: Combo 3");
                    break;
                case 54:
                    playDebugSound(soundCombo4);
                    showToast("🔊 Sound: Combo 4");
                    break;
                case 55:
                    playDebugSound(soundCombo5);
                    showToast("🔊 Sound: Combo 5");
                    break;
                case 56: // Combo Finished Sound
                    playDebugSound(soundComboFinished);
                    showToast("🔊 Sound: Combo Finished");
                    break;
                case 57: // +1 Ameisenhit
                    currentLevelAntHits++;
                    updateAntsCounterDisplay(); // Aktualisiert den TextView im HUD
                    showToast("Debug: +1 Ameisenhit (" + currentLevelAntHits + ")", "Debug: +1 ant hit (" + currentLevelAntHits + ")");
                    int maxAnts = Math.max(5, 22 - currentLevelNum);
                    if (currentLevelAntHits >= maxAnts && !isBlitzMode) {
                        executeGameOver();
                    }
                    break;
                case 58: // +10 Ameisenhits
                    currentLevelAntHits += 10;
                    updateAntsCounterDisplay(); // Aktualisiert den TextView im HUD
                    showToast("Debug: +10 Ameisenhits (" + currentLevelAntHits + ")", "Debug: +10 ant hits (" + currentLevelAntHits + ")");
                    int maxAnts10 = Math.max(5, 22 - currentLevelNum);
                    if (currentLevelAntHits >= maxAnts10 && !isBlitzMode) {
                        executeGameOver();
                    }
                    break;
                case 59: // -1 Ameisenhit
                    currentLevelAntHits = Math.max(0, currentLevelAntHits - 1);
                    updateAntsCounterDisplay(); // Aktualisiert den TextView im HUD
                    showToast("Debug: -1 Ameisenhit (" + currentLevelAntHits + ")", "Debug: -1 ant hit (" + currentLevelAntHits + ")");
                    break;
                case 60: // -10 Ameisenhits
                    currentLevelAntHits = Math.max(0, currentLevelAntHits - 10);
                    updateAntsCounterDisplay(); // Aktualisiert den TextView im HUD
                    showToast("Debug: -10 Ameisenhits (" + currentLevelAntHits + ")", "Debug: -10 ant hits (" + currentLevelAntHits + ")");
                    break;
                case 61: // Ameisenhit manuell eintippen
                    showSetAntHitsDialog();
                    break;
                case 62: // Countdown erzwingen
                    if (isCountdownActive) {
                        showToast("Countdown läuft bereits!", "Countdown already running!");
                        break;
                    }
                    // Sandbox temporär erlauben oder Countdown erzwingen
                    boolean wasSandbox = isDebugSandbox;
                    isDebugSandbox = false; // Kurzzeitig auf normal schalten, damit der Countdown startet
                    pendingRoundStart = () -> {
                        isDebugSandbox = wasSandbox; // Sandbox-Status wiederherstellen (auch nach einer Pause)
                    };
                    startCountdownAndRun(this::runPendingRoundStart);
                    break;
                case 63: // Magnet-Power-Up spawnen
                    spawnSpecificPowerUp(11);
                    showToast("Debug: Magnet-Power-Up gespawnt", "Debug: Magnet power-up spawned");
                    break;
                case 64: // Bomben-Power-Up spawnen
                    spawnSpecificPowerUp(12);
                    showToast("Debug: Bomben-Power-Up gespawnt", "Debug: Bomb power-up spawned");
                    break;
                case 65: // Bombe sofort zünden
                    float splashXBomb = gamePlayArea != null ? gamePlayArea.getWidth() / 2f : 400f;
                    float splashYBomb = gamePlayArea != null ? gamePlayArea.getHeight() / 2f : 600f;
                    activatePowerUp(12, splashXBomb, splashYBomb);
                    showToast("Debug: Bombe sofort gezündet!", "Debug: Bomb detonated instantly!");
                    break;
                case 66: // Magnet sofort aktivieren (ohne Warten auf Spawn)
                    float splashXMag = gamePlayArea != null ? gamePlayArea.getWidth() / 2f : 400f;
                    float splashYMag = gamePlayArea != null ? gamePlayArea.getHeight() / 2f : 600f;
                    activatePowerUp(11, splashXMag, splashYMag);
                    showToast("Debug: Magnet sofort aktiviert!", "Debug: Magnet activated instantly!");
                    break;
                case 67: // Magneteffekt sofort abbrechen
                    isMagnetActive = false;
                    magnetDurationTicks = 0f;
                    showToast("Debug: Magnet-Effekt gestoppt!", "Debug: Magnet effect stopped!");
                    break;
                case 68: // Spawnrate im PowerUpSpawnManager steuern
                    showSetPowerUpSpawnRateDialog();
                    break;
                case 69: // Alle aktiven Power-Ups auf dem Spielfeld löschen
                    if (gamePlayArea != null) {
                        for (PowerUpData p : activePowerUps) {
                            if (p.view != null) {
                                gamePlayArea.removeView(p.view);
                            }
                            if (p.debugArrowView != null) {
                                gamePlayArea.removeView(p.debugArrowView);
                            }
                        }
                    }
                    activePowerUps.clear();
                    showToast("Debug: Alle Power-Ups gelöscht!", "Debug: All power-ups cleared!");
                    break;
                case 70: // Test: Bomb Spawn Sound
                    playDebugSound(soundBombSpawn);
                    showToast("\uD83D\uDD0A Test: Bombe Spawn Sound", "\uD83D\uDD0A Bomb Spawn Sound");
                    break;
                case 71: // Test: Bomb Aktivierung Sound
                    playDebugSound(soundBombActivate);
                    showToast("\uD83D\uDD0A Test: Bombe Aktivierung Sound", "\uD83D\uDD0A Test: Bomb Activate Sound");
                    break;
                case 72: // Test: Magnet Spawn Sound
                    playDebugSound(soundMagnetSpawn);
                    showToast("\uD83D\uDD0A Test: Magnet Spawn Sound", "\uD83D\uDD0A Magnet Spawn Sound");
                    break;
                case 73: // Test: Magnet Aktivierung Sound
                    playDebugSound(soundMagnetActivate);
                    showToast("\uD83D\uDD0A Test: Magnet Aktivierung Sound", "\uD83D\uDD0A Test: Magnet Activate Sound");
                    break;
                case 74: // Test: Combo auf 10 setzen (Hyper 1.5x)
                    comboCount = 10;
                    lastCatchTimeMs = System.currentTimeMillis();
                    updateComboHud();
                    showToast("🔥 Debug: Combo auf 10 gesetzt (Hyper 1.5x)", "🔥 Debug: Combo set to 10 (Hyper 1.5x)");
                    break;
                case 75: // Test: Combo auf 30 setzen (Hyper 3.0x)
                    comboCount = 30;
                    lastCatchTimeMs = System.currentTimeMillis();
                    updateComboHud();
                    showToast("🔥 Debug: Combo auf 30 gesetzt (Hyper 3.0x)", "🔥 Debug: Combo set to 30 (Hyper 3.0x)");
                    break;
                case 76: // Test: Combo auf 50 setzen (Hyper 5.0x)
                    comboCount = 50;
                    lastCatchTimeMs = System.currentTimeMillis();
                    updateComboHud();
                    showToast("🔥 Debug: Combo auf 50 setzen (Hyper 5.0x)", "🔥 Debug: Combo set to 50 (Hyper 5.0x)");
                    break;
                case 77: // Test: Hyper Combo Sound 1
                    playDebugSound(soundHyperCombo1);
                    showToast("🔊 Test: Hyper Combo Sound 1", "🔊 Hyper Combo Sound 1");
                    break;
                case 78: // Test: Hyper Combo Sound 2
                    playDebugSound(soundHyperCombo2);
                    showToast("🔊 Test: Hyper Combo Sound 2", "🔊 Hyper Combo Sound 2");
                    break;
                case 79: // Test: Hyper Combo Sound 3
                    playDebugSound(soundHyperCombo3);
                    showToast("🔊 Test: Hyper Combo Sound 3", "🔊 Hyper Combo Sound 3");
                    break;
                case 80: // 100% Crit Test Umschalten
                    isDebugForceCrit = !isDebugForceCrit;
                    showToast("💥 100% Kritische Treffer: " + (isDebugForceCrit ? "EINGESCHALTET" : "AUSGESCHALTET"),
                            "💥 100% Critical Hits: " + (isDebugForceCrit ? "ENABLED" : "DISABLED"));
                    break;
                case 81: // Test: kritischer Treffer Sound
                    playDebugSound(soundCriticalHit);
                    showToast("🔊 Test: Critical Hit Sound", "🔊 Test: Critical Hit Sound");
                    break;
                case 82: // Schwarzes Loch spawnen
                    spawnSpecificPowerUp(13);
                    showToast("Debug: Schwarzes Loch gespawnt", "Debug: Black hole spawned");
                    break;
                case 83: // Schwarzes Loch aktivieren
                    activatePowerUp(13);
                    showToast("Debug: Schwarzes Loch aktiviert", "Debug: Black hole activated");
                    break;
                case 84: // Test: Black Hole Spawn Sound
                    playDebugSound(soundBlackHoleSpawn);
                    showToast("\uD83D\uDD0A Test: Black Hole Spawn Sound", "\uD83D\uDD0A Test: Black Hole Spawn Sound");
                    break;
                case 85: // Test: Black Hole Activate Sound
                    playDebugSound(soundBlackHoleActivate);
                    showToast("\uD83D\uDD0A Test: Black Hole Activate Sound", "\uD83D\uDD0A Test: Black Hole Activate Sound");
                    break;
                case 86: // Kettenblitz spawnen
                    spawnSpecificPowerUp(14);
                    showToast("Debug: Kettenblitz gespawnt", "Debug: Chain lightning spawned");
                    break;
                case 87: // Kettenblitz sofort aktivieren
                    activatePowerUp(14);
                    showToast("Debug: Kettenblitz aktiviert!", "Debug: Chain lightning activated!");
                    break;
                case 88: // Test: Chain Lightning Spawn Sound
                    playDebugSound(soundChainLightningSpawn);
                    showToast("🔊 Test: Chain Lightning Spawn Sound", "🔊 Chain Lightning Spawn Sound");
                    break;
                case 89: // Test: Chain Lightning Activate Sound
                    playDebugSound(soundChainLightningActivate);
                    showToast("🔊 Test: Chain Lightning Activate Sound", "🔊 Chain Lightning Activate Sound");
                    break;
                case 90: // Freeze Power-Up spawnen
                    spawnSpecificPowerUp(15);
                    showToast("Debug: Mückeneinfrierer gespawnt", "Debug: Mosquito freeze spawned");
                    break;
                case 91: // Mücken sofort einfrieren
                    activatePowerUp(15);
                    showToast("Debug: Mücken eingefroren!", "Debug: Mosquitoes frozen!");
                    break;
                case 92: // Test: Freeze Spawn Sound
                    playDebugSound(soundFreezeSpawn);
                    showToast("🔊 Test: Freeze Spawn Sound", "🔊 Freeze Spawn Sound");
                    break;
                case 93: // Test: Freeze Activate Sound
                    playDebugSound(soundFreezeActivate);
                    showToast("🔊 Test: Freeze Activate Sound", "🔊 Freeze Activate Sound");
                    break;
                case 94: // Multiplikator Stufe manuell setzen
                    AlertDialog.Builder builder = new AlertDialog.Builder(GameActivity.this);
                    builder.setTitle("⭐ Multiplikator Stufe wählen (x1 - x10)");
                    String[] tiers = {"x1", "x2", "x3", "x4", "x5", "x6", "x7", "x8", "x9", "x10"};
                    builder.setItems(tiers, (dialog, which) -> {
                        int chosenTier = which + 1;
                        // Stufe direkt im MultiplierManager setzen (Fortschritt auf 0)
                        while (multiplierManager.getTier() < chosenTier) {
                            multiplierManager.onMosquitoCaught();
                        }
                        while (multiplierManager.getTier() > chosenTier) {
                            multiplierManager.onMissClicked();
                        }
                        updateMultiplierHud();
                        showToast("Multiplikator auf x" + chosenTier + " gesetzt!", "Multiplier set to x" + chosenTier + "!");
                    });
                    builder.show();
                    break;
                case 95: // Test: Multiplier Progress Sound
                    playDebugSound(soundMultiplierProgress);
                    showToast("🔊 Multiplier Progress Sound", "🔊 Multiplier Progress Sound");
                    break;
                case 96: // Test: Multiplier Up Sound 1
                    playDebugSound(soundMultiplierUp1);
                    showToast("🔊 Multiplier Up Sound 1", "🔊 Multiplier Up Sound 1");
                    break;
                case 97: // Test: Multiplier Up Sound 2
                    playDebugSound(soundMultiplierUp2);
                    showToast("🔊 Multiplier Up Sound 2", "🔊 Multiplier Up Sound 2");
                    break;
                case 98: // Test: Multiplier Up Sound 3
                    playDebugSound(soundMultiplierUp3);
                    showToast("🔊 Multiplier Up Sound 3", "🔊 Multiplier Up Sound 3");
                    break;
                case 99: // Test: Multiplier Up Sound 4
                    playDebugSound(soundMultiplierUp4);
                    showToast("🔊 Multiplier Up Sound 4", "🔊 Multiplier Up Sound 4");
                    break;
                case 100: // Test: Multiplier Down Sound
                    playDebugSound(soundMultiplierDown);
                    showToast("🔊 Multiplier Down Sound", "🔊 Multiplier Down Sound");
                    break;
                case 101: // Regenbogen-Mücke spawnen
                    spawnRainbowMosquito();
                    showToast("Debug: Regenbogen-Mücke gespawnt", "Debug: Rainbow mosquito spawned");
                    break;
                case 102: // Ultra-Regenbogen-Mücke spawnen
                    spawnSuperRainbowMosquito();
                    showToast("Debug: Groß-Regenbogen-Mücke gespawnt", "Debug: Ultra rainbow mosquito spawned");
                    break;
                case 103: // Test: Regenbogen-Mücke Spawn Sound
                    playDebugSound(soundRainbowSpawn);
                    showToast("🔊 Test: Regenbogen-Mücke Spawn Sound", "🔊 Test: Rainbow Mosquito Spawn Sound");
                    break;
                case 104: // Test: Regenbogen-Mücke Fang Sound
                    playDebugSound(soundRainbowCollect);
                    showToast("🔊 Test: Regenbogen-Mücke Fang Sound", "🔊 Test: Rainbow Mosquito Collect Sound");
                    break;
                case 105: // Test: Groß-Regenbogen-Mücke Spawn Sound
                    playDebugSound(soundSuperRainbowSpawn);
                    showToast("🔊 Test: Groß-Regenbogen-Mücke Spawn Sound", "🔊 Test: Ultra Rainbow Mosquito Spawn Sound");
                    break;
                case 106: // Test: Groß-Regenbogen-Mücke Fang Sound
                    playDebugSound(soundSuperRainbowCollect);
                    showToast("🔊 Test: Groß-Regenbogen-Mücke Fang Sound", "🔊 Test: Ultra Rainbow Mosquito Collect Sound");
                    break;
                case 107: // Große Standardmücke spawnen
                    spawnSpecificInsect(8);
                    showToast("Debug: Große Standardmücke gespawnt", "Debug: Large standard mosquito spawned");
                    break;
            }
        });

        debugDialog.show();
    }

    private void showSetScoreDialog() {
        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER); // Tastatur nur auf Zahlen stellen
        input.setHint("Punkte eingeben");

        new AlertDialog.Builder(this)
                .setTitle("\uD83D\uDCAF Punktzahl manuell einstellen")
                .setView(input)
                .setPositiveButton("Übernehmen", (dialog, which) -> {
                    String text = input.getText().toString().trim();
                    if (!text.isEmpty()) {
                        try {
                            int newScore = Integer.parseInt(text);
                            if (newScore >= 0) {
                                currentScore = newScore;
                                updateScoreDisplay();

                                if (currentScore >= targetScore && !isBlitzMode) {
                                    triggerLevelUp();
                                }
                                showToast("Punkte auf " + currentScore + " gesetzt", "Points set to " + currentScore);
                            }
                        } catch (NumberFormatException e) {
                            showToast("Ungültige Punkteanzahl!", "Invalid points amount!");
                        }
                    }
                })
                .setNegativeButton("Abbrechen", null)
                .show();
    }

    private void showSetAntHitsDialog() {
        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setHint("Ameisenhits eingeben");

        new AlertDialog.Builder(this)
                .setTitle("🐜 Ameisenhits manuell einstellen")
                .setView(input)
                .setPositiveButton("Übernehmen", (dialog, which) -> {
                    String text = input.getText().toString().trim();
                    if (!text.isEmpty()) {
                        try {
                            int hits = Integer.parseInt(text);
                            if (hits >= 0) {
                                currentLevelAntHits = hits;
                                updateAntsCounterDisplay();
                                showToast("Debug: Ameisenhits auf " + currentLevelAntHits + " gesetzt", "Debug: Ant hits set to " + currentLevelAntHits);
                                int maxAnts = Math.max(5, 22 - currentLevelNum);
                                if (currentLevelAntHits >= maxAnts && !isBlitzMode) {
                                    executeGameOver();
                                }
                            }
                        } catch (NumberFormatException e) {
                            showToast("Ungültige Anzahl!", "Invalid amount!");
                        }
                    }
                })
                .setNegativeButton("Abbrechen", null)
                .show();
    }

    public void updateAntsCounterDisplay() {
        if (tvAntsCounter != null) {
            if (!isEndlessMode) {
                tvAntsCounter.setVisibility(View.VISIBLE);
                int maxAnts = Math.max(5, 22 - currentLevelNum);
                tvAntsCounter.setText("🐜 : " + Math.max(0, maxAnts - currentLevelAntHits));
            } else {
                tvAntsCounter.setVisibility(View.GONE);
            }
        }
    }

    private void updateComboHud() {
        if (isGameOver || isPaused || isCountdownActive) return;

        SharedPreferences prefs = getSharedPreferences("SettingsPrefs", MODE_PRIVATE);
        boolean comboVisible = prefs.getBoolean("gfx_combo", true);
        View containerCombo = findViewById(R.id.container_combo_display);
        if (containerCombo != null) {
            containerCombo.setVisibility(comboVisible ? View.VISIBLE : View.GONE);
        }

        if (containerCompactCombo != null && tvCompactCombo != null && progressCompactCombo != null) {
            if (comboCount > 0 && lastCatchTimeMs > 0) {
                containerCompactCombo.setVisibility(View.VISIBLE);
                tvCompactCombo.setText(getString(R.string.hud_compact_combo, comboCount));

                long elapsed = System.currentTimeMillis() - lastCatchTimeMs;
                long remainingMs = Math.max(0, 5000 - elapsed);
                if (progressCompactCombo.getMax() != 5000) {
                    progressCompactCombo.setMax(5000);
                }
                progressCompactCombo.setProgress((int) remainingMs);
            } else {
                containerCompactCombo.setVisibility(View.GONE);
            }
        }

        if (comboCount < 10) {
            stopRainbowAnimation();
        }
        if (tvComboCount != null && progressComboTime != null) {
            if (progressComboTime.getMax() != 5000) {
                progressComboTime.setMax(5000);
            }
            if (comboCount > 0 && lastCatchTimeMs > 0) {
                // Solange Freeze oder Schwarzes Loch aktiv ist: Combo-Timer in der UI & Logik anhalten
                if (isFreezeActive || isBlackHoleActive) {
                    if (progressComboTime.getProgress() <= 0) {
                        progressComboTime.setProgress(5000);
                    }
                    lastCatchTimeMs = System.currentTimeMillis() - (5000 - progressComboTime.getProgress());
                }

                long elapsed = System.currentTimeMillis() - lastCatchTimeMs;
                long remainingMs = Math.max(0, 5000 - elapsed);

                if (remainingMs <= 0) {
                    // Combo-Zeitfenster abgelaufen (5 Sekunden vorbei)
                    if (comboCount >= 2) {
                        playComboSound(soundComboFinished);
                    }
                    comboCount = 0;
                    lastCatchTimeMs = 0;
                    lastHyperComboTierReached = 0;
                    stopRainbowAnimation();
                    tvComboCount.setText("Combo: 0");
                    tvComboCount.setTextColor(Color.parseColor("#FF9800"));
                    progressComboTime.setProgress(0);
                    hideHyperBorderEffect(); // Sanftes Ausfaden!
                    if (tvComboTime != null) {
                        tvComboTime.setText("0.0s");
                    }
                } else {
                    // Text & feuriges Einfärben des Combo-Balkens im Hyper-Modus
                    if (isHyperModeActive()) {
                        float mult = getHyperMultiplier();
                        tvComboCount.setText(String.format(Locale.ROOT, "🔥 HYPER %.1fx!", mult));
                        tvComboCount.setTextColor(Color.parseColor("#FFD700"));

                        int fireColor = mult >= 5.0f ? Color.parseColor("#FF00FF") : (mult >= 3.0f ? Color.parseColor("#FF4500") : Color.parseColor("#FFD700"));
                        progressComboTime.setProgressTintList(ColorStateList.valueOf(fireColor));
                        updateHyperBorderEffect(); // Border rendern & aktualisieren!
                    } else {
                        tvComboCount.setText("Combo: " + comboCount);
                        tvComboCount.setTextColor(Color.parseColor("#FF9800"));
                        hideHyperBorderEffect();
                    }

                    // Verbleibende Millisekunden in Sekunden umrechnen und setzen
                    float seconds = remainingMs / 1000.0f;
                    if (tvComboTime != null) {
                        tvComboTime.setText(String.format(Locale.ROOT, "%.1fs", seconds));
                    }

                    progressComboTime.setProgress((int) remainingMs);
                }
            } else {
                stopRainbowAnimation();
                tvComboCount.setText("Combo: 0");
                tvComboCount.setTextColor(Color.parseColor("#FF9800"));
                hideHyperBorderEffect();
                if (tvComboTime != null) {
                    tvComboTime.setText("0.0s");
                }
                progressComboTime.setProgress(0);
            }
        }
    }

    private void animateBossHp(int startHp, int targetHp) {
        if (progressBossHp == null) {
            return;
        }
        if (bossHpAnimator != null && bossHpAnimator.isRunning()) {
            bossHpAnimator.cancel(); // Bricht laufende Animation bei schnellen Treffern ab
        }
        bossHpAnimator = ValueAnimator.ofInt(startHp, targetHp);
        bossHpAnimator.setDuration(300); // 0,3 Sekunden flüssiges Heruntergleiten
        bossHpAnimator.setInterpolator(new DecelerateInterpolator());
        bossHpAnimator.addUpdateListener(animation -> {
            int val = (int) animation.getAnimatedValue();
            if (progressBossHp != null) {
                progressBossHp.setProgress(val);
            }
        });
        bossHpAnimator.start();
    }

    public void updateBossHpDisplay(MueckeData boss) {
        if (containerBossHp == null || tvBossHpTitle == null || progressBossHp == null) return;
        if (boss != null && boss.isBoss && boss.hp > 0 && !isGameOver) {
            boolean isNewSpawn = (containerBossHp.getVisibility() != View.VISIBLE);
            containerBossHp.setVisibility(View.VISIBLE);
            if (boss.maxHp <= 0) boss.maxHp = Math.max(boss.hp, 15);
            int currentHp = Math.max(0, boss.hp);
            String title = boss.bossTitle != null ? boss.bossTitle : (UIHelper.isEnglish(this) ? "Boss Queen" : "Boss-Königin");
            tvBossHpTitle.setText(title + " | " + currentHp + " / " + boss.maxHp + " HP");
            progressBossHp.setMax(boss.maxHp);

            if (isNewSpawn) {
                // Beim Spawnen: Sofort auf 100% (maxHp) ohne Verzögerung
                if (bossHpAnimator != null && bossHpAnimator.isRunning()) {
                    bossHpAnimator.cancel();
                }
                progressBossHp.setProgress(boss.maxHp);
            } else {
                // Bei Treffern: Flüssiges Heruntergleiten vom aktuellen Stand zum neuen Zielwert
                animateBossHp(progressBossHp.getProgress(), currentHp);
            }

            int themeColor = boss.isMutatedBoss ? Color.parseColor("#7C4DFF") : Color.parseColor("#E53935");
            tvBossHpTitle.setTextColor(themeColor);
            if (progressBossHp.getProgressDrawable() != null) {
                progressBossHp.getProgressDrawable().setColorFilter(new PorterDuffColorFilter(themeColor, PorterDuff.Mode.SRC_IN));
            }
        } else {
            if (bossHpAnimator != null && bossHpAnimator.isRunning()) {
                bossHpAnimator.cancel(); // Beim Besiegen/Level-Up: Animator sauber abbrechen
            }
            containerBossHp.setVisibility(View.GONE);
        }
    }

    // Entwickler-Dialog: Restzeit in Sekunden manuell eingeben
    private void showSetTimeDialog() {
        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER);
        input.setHint("Sekunden eingeben");

        new AlertDialog.Builder(this)
                .setTitle("⏱️ Restzeit manuell einstellen")
                .setView(input)
                .setPositiveButton("Übernehmen", (dialog, which) -> {
                    String text = input.getText().toString().trim();
                    if (!text.isEmpty()) {
                        try {
                            int seconds = Integer.parseInt(text);
                            if (seconds >= 0) {
                                timeLimitInMs = seconds * 1000L;

                                // Laufenden Timer stoppen & frisch mit der neuen Zeit starten
                                if (countDownTimer != null) {
                                    countDownTimer.cancel();
                                }
                                if (progressTime != null) {
                                    progressTime.setProgress((int) timeLimitInMs);
                                }
                                if (!isTimeFrozen) {
                                    startTimer();
                                }

                                showToast("Debug: Restzeit auf " + seconds + " Sekunden gesetzt",
                                        "Debug: Remaining time set to " + seconds + " seconds");

                                if (timeLimitInMs <= 0) {
                                    executeGameOver();
                                }
                            }
                        } catch (NumberFormatException e) {
                            showToast("Ungültige Sekundenanzahl!", "Invalid seconds amount!");
                        }
                    }
                })
                .setNegativeButton("Abbrechen", null)
                .show();
    }

    private void showSetLevelDialog() {
        EditText input = new EditText(this);
        input.setInputType(InputType.TYPE_CLASS_NUMBER); // Tastatur nur auf Zahlen stellen
        input.setHint("Level eingeben");

        new AlertDialog.Builder(this)
                .setTitle("🔢 Level manuell einstellen")
                .setView(input)
                .setPositiveButton("Übernehmen", (dialog, which) -> {
                    String text = input.getText().toString().trim();
                    if (!text.isEmpty()) {
                        try {
                            int newLevel = Integer.parseInt(text);
                            if (newLevel > 0) {
                                currentLevelNum = newLevel;
                                targetScore = 10 + (newLevel - 1) * 10; // Passendes Ziel berechnen
                                applyAtrributesForLevel(currentLevelNum); // Geschwindigkeit & Mückenanzahl für das neue Level berechnen
                                setupLevel(); // Aktualisiert Titel & Hintergrund für das eingetippte Level
                                showToast("Level manuell auf " + currentLevelNum + " gesetzt!",
                                        "Level set manually to " + currentLevelNum + "!");
                            }
                        } catch (NumberFormatException e) {
                            showToast("Ungültiges Level!", "Invalid level!");
                        }
                    }
                })
                .setNegativeButton("Abbrechen", null)
                .show();
    }

    // Entwickler-Dialog: Power-Up Spawnrate im PowerUpSpawnManager anpassen
    private void showSetPowerUpSpawnRateDialog() {
        boolean isEn = UIHelper.isEnglish(this);
        String[] rateOptions = isEn ?
                new String[]{"0x (Off)", "1x (Normal)", "2x (Fast)", "5x (Very High)", "10x (Extreme)"} : new String[]{"0x (Aus)", "1x (Normal)", "2x (Schnell)", "5x (Sehr oft)", "10x (Extrem)"};

        new AlertDialog.Builder(this)
                .setTitle(isEn ? "⚙\uFE0F Power-Up Spawn Rate" : "⚙\uFE0F Power-Up Spawnrate")
                .setItems(rateOptions, (dialog, which) -> {
                    if (which == 0) {
                        // Deaktivieren
                        PowerUpSpawnManager.getInstance().setSpawnIntervalTicks(999999f);
                        showToast("Debug: Power-Up Spawn DEAKTIVIERT!", "Debug: Power-up spawn DISABLED!");
                    } else {
                        float baseInterval = isBlitzMode ? 200f : 500f;
                        float factor = 1.0f;
                        switch (which) {
                            case 1:
                                factor = 1.0f; // 1x
                                break;
                            case 2:
                                factor = 0.5f; // 2x
                                break;
                            case 3:
                                factor = 0.2f; // 5x
                                break;
                            case 4:
                                factor = 0.1f; // 10x
                                break;
                        }
                        PowerUpSpawnManager.getInstance().setSpawnIntervalTicks(baseInterval * factor);
                        showToast("Debug: Power-Up Spawnrate angepasst!", "Debug: Power-up spawn rate adjusted!");
                    }
                })
                .setNegativeButton(isEn ? "Cancel" : "Abbrechen", null)
                .show();
    }

    // Fliegende Punkte-Zahl an der Klickstelle (+1, +5, -3)
    private void showFloatingScorePopup(float x, float y, int points, boolean isPositive) {
        showFloatingScorePopup(x, y, points, isPositive, false);
    }

    private void showFloatingScorePopup(float x, float y, int points, boolean isPositive, boolean isCrit) {
        if (gamePlayArea == null) {
            return;
        }
        SharedPreferences prefs = getSharedPreferences("SettingsPrefs", MODE_PRIVATE);
        if (!prefs.getBoolean("gfx_floating", true)) {
            return;
        }

        TextView tvPop = new TextView(this);
        float hyperMult = getHyperMultiplier();

        if (isCrit && isPositive) {
            String text = String.format(Locale.ROOT, "💥 CRIT! +%d", points);
            if (hyperMult > 1.0f) {
                text += String.format(Locale.ROOT, " (x%.1f)", hyperMult);
            }
            tvPop.setText(text);
            tvPop.setTextColor(Color.parseColor("#FF0033")); // Knallrot / Gold
            tvPop.setTextSize(26f); // Größer & fett
        } else if (isPositive && hyperMult > 1.0f) {
            tvPop.setText(String.format(Locale.ROOT, "+%d (x%.1f)", points, hyperMult));
            tvPop.setTextColor(Color.parseColor("#FFD700"));
            tvPop.setTextSize(24f);
        } else {
            tvPop.setText((isPositive ? "+" : "-") + points);
            tvPop.setTextColor(isPositive ? Color.parseColor("#4CAF50") : Color.parseColor("#F44336")); // Grün für Plus, Rot für Minus
            tvPop.setTextSize(20f);
        }

        tvPop.setTypeface(null, Typeface.BOLD);
        tvPop.setShadowLayer(4f, 2f, 2f, Color.BLACK);
        tvPop.setClickable(false);
        tvPop.setEnabled(false);

        ConstraintLayout.LayoutParams params = new ConstraintLayout.LayoutParams(
                ConstraintLayout.LayoutParams.WRAP_CONTENT,
                ConstraintLayout.LayoutParams.WRAP_CONTENT
        );
        tvPop.setLayoutParams(params);
        tvPop.setX(x);
        tvPop.setY(y);

        gamePlayArea.addView(tvPop);

        tvPop.animate()
                .translationYBy(-110f)
                .scaleX(1.4f)
                .scaleY(1.4f)
                .alpha(0.0f)
                .setDuration(800)
                .withEndAction(() -> {
                    if (gamePlayArea != null) {
                        gamePlayArea.removeView(tvPop);
                    }
                })
                .start();

        if (isPositive && (isCrit || hyperMult > 1.0f)) {
            spawnHyperSparkParticles(x, y, isCrit ? Math.max(2.5f, hyperMult) : hyperMult);
        }
    }

    // Leuchtendes Combo-Popup (ab 3er-Serie)
    private void showComboPopup(float x, float y, int combo) {
        if (gamePlayArea == null) {
            return;
        }
        SharedPreferences prefs = getSharedPreferences("SettingsPrefs", MODE_PRIVATE);
        if (!prefs.getBoolean("gfx_floating", true)) {
            return;
        }
        TextView tvCombo = new TextView(this);
        tvCombo.setText("\uD83D\uDD25 COMBO x" + combo + "!");
        tvCombo.setTextSize(22f);
        tvCombo.setTypeface(null, Typeface.BOLD);
        tvCombo.setShadowLayer(3f, 2f, 2f, Color.BLACK);
        tvCombo.setClickable(false);
        tvCombo.setEnabled(false);

        ConstraintLayout.LayoutParams params = new ConstraintLayout.LayoutParams(
                ConstraintLayout.LayoutParams.WRAP_CONTENT,
                ConstraintLayout.LayoutParams.WRAP_CONTENT
        );
        tvCombo.setLayoutParams(params);
        tvCombo.setX(x - 30f);
        tvCombo.setY(y - 40f);

        gamePlayArea.addView(tvCombo);

        if (combo >= 10) {
            tvCombo.setLayerType(View.LAYER_TYPE_HARDWARE, null);
            float gradientWidth = 400f;
            int[] colors = {
                    Color.RED, Color.YELLOW, Color.GREEN, Color.CYAN,
                    Color.BLUE, Color.MAGENTA, Color.RED
            };
            LinearGradient shader = new LinearGradient(
                    0, 0, gradientWidth, 0,
                    colors, null,
                    Shader.TileMode.REPEAT
            );
            tvCombo.getPaint().setShader(shader);

            tvCombo.animate()
                    .translationYBy(-110f)
                    .scaleX(1.4f)
                    .scaleY(1.4f)
                    .alpha(0.0f)
                    .setDuration(900)
                    .setUpdateListener(animation -> {
                        long now = android.os.SystemClock.uptimeMillis();
                        float translate = (now % 2000) * (400f / 2000f);
                        Matrix popupMatrix = new Matrix();
                        popupMatrix.setTranslate(translate, 0);
                        shader.setLocalMatrix(popupMatrix);
                        tvCombo.getPaint().setShader(shader);
                        tvCombo.invalidate();
                    })
                    .withEndAction(() -> {
                        if (gamePlayArea != null) {
                            gamePlayArea.removeView(tvCombo);
                        }
                    })
                    .start();
        } else {
            tvCombo.getPaint().setShader(null);
            tvCombo.setTextColor(Color.parseColor("#FF9800")); // Standard-Orange

            tvCombo.animate()
                    .translationYBy(-110f)
                    .scaleX(1.4f)
                    .scaleY(1.4f)
                    .alpha(0.0f)
                    .setDuration(900)
                    .withEndAction(() -> {
                        if (gamePlayArea != null) {
                            gamePlayArea.removeView(tvCombo);
                        }
                    })
                    .start();
        }
    }

    // Spezieller, großer Regenbogen-Punkte-Text für die Regenbogen-Mücke (+500 Bonuspunkte)
    private void showRainbowScorePopup(float x, float y, int points) {
        if (gamePlayArea == null) {
            return;
        }
        SharedPreferences prefs = getSharedPreferences("SettingsPrefs", MODE_PRIVATE);
        if (!prefs.getBoolean("gfx_floating", true)) {
            return;
        }

        TextView tvPop = new TextView(this);
        tvPop.setText("\uD83C\uDF08 +" + points + "!");
        tvPop.setTextSize(40f); // Doppelt so groß wie normale Mücken (40sp statt 20sp)
        tvPop.setTypeface(Typeface.DEFAULT_BOLD, Typeface.BOLD);
        tvPop.setShadowLayer(8f, 3f, 3f, Color.BLACK); // Markante dunkle Kontur / Schlagschatten
        tvPop.setClickable(false);
        tvPop.setEnabled(false);

        ConstraintLayout.LayoutParams params = new ConstraintLayout.LayoutParams(ConstraintLayout.LayoutParams.WRAP_CONTENT, ConstraintLayout.LayoutParams.WRAP_CONTENT);
        tvPop.setLayoutParams(params);
        tvPop.setX(x - 50f);
        tvPop.setY(y - 30f);

        // Lebendiger Regenbogen-Farbverlauf (LinearGradient mit bewegter Shader-Matrix)
        tvPop.setLayerType(View.LAYER_TYPE_HARDWARE, null);
        float gradientWidth = 400f;
        int[] rainbowColors = {Color.RED, Color.YELLOW, Color.GREEN, Color.CYAN, Color.BLUE, Color.MAGENTA, Color.RED};
        LinearGradient shader = new LinearGradient(0, 0, gradientWidth, 0, rainbowColors, null, Shader.TileMode.REPEAT);
        tvPop.getPaint().setShader(shader);

        gamePlayArea.addView(tvPop);

        // Schwebe- und Ausblend-Animation nach oben mit durchlaufendem HSV/Regenbogen-Farbwechsel
        tvPop.animate()
                .translationYBy(-140f)
                .scaleX(1.5f)
                .scaleY(1.5f)
                .alpha(0.0f)
                .setDuration(1200)
                .setUpdateListener(animation -> {
                    long now = SystemClock.uptimeMillis();
                    float translate = (now % 1500) * (gradientWidth / 1500f);
                    Matrix matrix = new Matrix();
                    matrix.setTranslate(translate, 0);
                    shader.setLocalMatrix(matrix);
                    tvPop.invalidate();
                })
                .withEndAction(() -> {
                    if (gamePlayArea != null) {
                        gamePlayArea.removeView(tvPop);
                    }
                })
                .start();

        // Zusätzliche visuelle Sternen-Funken an der Klickstelle
        spawnHyperSparkParticles(x, y, 4.0f);
    }

    private void applyAtrributesForLevel(int targetLevel) {
        String difficulty = getIntent().getStringExtra("DIFFICULTY");
        boolean isEasy = "Anfänger".equals(difficulty);
        boolean isProfi = "Profi".equals(difficulty);

        // Basis-Startwerte für Level 1 festlegen
        if (isEasy) {
            baseSpeed = 4.0f;
            maxMosquitos = 3;
        } else if (isProfi) {
            baseSpeed = 9.0f;
            maxMosquitos = 4;
        } else {
            baseSpeed = 6.0f;
            maxMosquitos = 3;
        }

        // Geschwindigkeit & Mückenanzahl für das Ziel-Level hochrechnen
        int effectiveLevel = Math.min(targetLevel, 5);
        for (int i = 1; i < effectiveLevel; i++) {
            int inc = isEasy ? 1 : (isProfi ? 2 : 1);
            maxMosquitos += inc;
            float speedFactor = 1.02f;
            baseSpeed *= speedFactor;
        }
        if (!isBlitzMode && !isEndlessMode && isSwipeMode) {
            maxMosquitos += 2;
        }
    }


    public void showToast(String message) {
        SharedPreferences prefs = getSharedPreferences("SettingsPrefs", MODE_PRIVATE);
        if (!prefs.getBoolean("gfx_notifications", true)) {
            return;
        }
        if (currentToast != null) {
            currentToast.cancel(); // Bricht den vorhanden Toast ab
        }
        currentToast = Toast.makeText(this, message, Toast.LENGTH_SHORT);
        currentToast.show();
    }

    public void showToast(String deMessage, String enMessage) {
        showToast(UIHelper.isEnglish(this) ? enMessage : deMessage);
    }

    // Erlaubt das freie Verschieben per Maus/Finger mit instantaner 360-Grad-Drehung von Körper & Pfeil
    @SuppressLint("ClickableViewAccessibility")
    private void attachManualDragListener(View targetView, Object entityData) {
        if (targetView == null) return;

        targetView.setOnTouchListener(new View.OnTouchListener() {
            private float lastRawX, lastRawY;
            private float downRawX, downRawY;
            private long downTimeMs;

            @Override
            public boolean onTouch(View v, MotionEvent event) {
                if (!isManualDragDebugEnabled) {
                    return false; // Im normalen Modus normalen Klick zulassen
                }

                switch (event.getAction()) {
                    case MotionEvent.ACTION_DOWN:
                        if (v.getParent() != null) {
                            v.getParent().requestDisallowInterceptTouchEvent(true);
                        }
                        downTimeMs = System.currentTimeMillis();
                        downRawX = event.getRawX();
                        downRawY = event.getRawY();
                        lastRawX = event.getRawX();
                        lastRawY = event.getRawY();
                        return true;

                    case MotionEvent.ACTION_MOVE:
                        float deltaX = event.getRawX() - lastRawX;
                        float deltaY = event.getRawY() - lastRawY;

                        lastRawX = event.getRawX();
                        lastRawY = event.getRawY();

                        float newX = v.getX() + deltaX;
                        float newY = v.getY() + deltaY;

                        // Spielfeldgrenzen einhalten
                        if (gamePlayArea != null && gamePlayArea.getWidth() > 0) {
                            int vw = v.getWidth() > 0 ? v.getWidth() : 100;
                            int vh = v.getHeight() > 0 ? v.getHeight() : 100;
                            newX = Math.max(0, Math.min(newX, gamePlayArea.getWidth() - vw));
                            newY = Math.max(0, Math.min(newY, gamePlayArea.getHeight() - vh));
                        }

                        v.setX(newX);
                        v.setY(newY);

                        if (entityData instanceof MueckeData) {
                            MueckeData m = (MueckeData) entityData;
                            m.x = newX;
                            m.y = newY;
                            m.ageTicks = 0; // Kein Despawn beim Verschieben

                            // Reagiert bei feinen Mausbewegungen (> 0.1f) in alle 360 Grad
                            if (Math.abs(deltaX) > 0.1f || Math.abs(deltaY) > 0.1f) {
                                float moveAngle = (float) Math.toDegrees(Math.atan2(deltaY, deltaX));

                                // 1. Insekten-Körper in Maus-Zugrichtung drehen
                                float spriteAngle = moveAngle + m.angleOffset;

                                if (v.getWidth() > 0) {
                                    v.setPivotX(v.getWidth() / 2f);
                                    v.setPivotY(v.getHeight() / 2f);
                                }

                                m.rotation = spriteAngle;
                                v.setRotation(m.rotation);

                                // 2. Entwickler-Pfeil (➔) synchron in Maus-Zugrichtung drehen & positionieren
                                if (m.debugArrowView != null) {
                                    float mueckeW = v.getWidth() > 0 ? v.getWidth() : 100f;
                                    m.debugArrowView.setX(newX + mueckeW + 4f);
                                    m.debugArrowView.setY(newY);
                                    m.debugArrowView.setRotation(moveAngle);
                                }
                            }
                            m.vx = 0f;
                            m.vy = 0f;
                        } else if (entityData instanceof PowerUpData) {
                            PowerUpData p = (PowerUpData) entityData;
                            p.x = newX;
                            p.y = newY;
                            p.ageTicks = 0;

                            if (p.debugArrowView != null) {
                                float pw = v.getWidth() > 0 ? v.getWidth() : 110f;
                                p.debugArrowView.setX(newX + pw + 4f);
                                p.debugArrowView.setY(newY);
                            }
                        }
                        return true;

                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        if (entityData instanceof MueckeData) {
                            MueckeData m = (MueckeData) entityData;
                            m.vx = 0f;
                            m.vy = 0f;
                        }

                        // Kurzer Klick -> Tier/Power-Up fangen
                        float totalDragDist = (float) Math.hypot(event.getRawX() - downRawX, event.getRawY() - downRawY);
                        long pressDuration = System.currentTimeMillis() - downTimeMs;

                        if (totalDragDist < 12f && pressDuration < 300) {
                            v.performClick();
                        }
                        return true;
                }
                return false;
            }
        });
    }

    private void playSound(int soundId) {
        if (soundId == soundPopMuecke) {
            float randomPitch = GameProbabilities.AUDIO_PITCH_MIN + random.nextFloat() * GameProbabilities.AUDIO_PITCH_RANGE; // Mikro-Pitching ±5%
            playSound(soundId, randomPitch);
        } else {
            playSound(soundId, 1.0f);
        }
    }

    private void playComboSound(int soundId) {
        if (soundPool != null && soundVolume > 0f && comboVolumeFactor > 0f) {
            float vol = soundVolume * comboVolumeFactor;
            int sid = soundPool.play(soundId, vol, vol, 1, 0, 1.0f);
            trackStream(sid);
        }
    }

    private void playDebugSound(int soundId) {
        playDebugSound(soundId, 1.0f);
    }

    private void playDebugSound(int soundId, float rate) {
        if (soundPool != null && soundVolume > 0f) {
            if (lastDebugSoundStreamId != 0) {
                soundPool.stop(lastDebugSoundStreamId);
            }
            float vol = soundVolume;
            if (soundId == soundLevelUp) {
                vol = Math.min(1.0f, soundVolume * 1.5f);
            }
            lastDebugSoundStreamId = soundPool.play(soundId, vol, vol, 1, 0, rate);
            trackStream(lastDebugSoundStreamId);
        }
    }

    private void playSound(int soundId, float rate) {
        if (soundPool != null && soundVolume > 0f) {
            float vol = soundVolume;
            // Lautstärkeanpassung speziell für den Level-Up Sound
            if (soundId == soundLevelUp) {
                vol = Math.min(1.0f, soundVolume * 1.5f); // Maximal 1.0f
            }

            int sid = soundPool.play(soundId, vol, vol, 1, 0, rate);
            trackStream(sid);
        }
    }

    // Ändert zwischen der Spielmusik im Debug-Modus hin und her
    private void switchDebugTrack(int trackIndex) {
        stopAllDebugMusic(false);
        if (gameModeMusicPlayer != null) {
            gameModeMusicPlayer.stop();
            gameModeMusicPlayer.release();
            gameModeMusicPlayer = null;
        }

        int resId;
        String trackName;

        boolean isEn = UIHelper.isEnglish(this);
        switch (trackIndex) {
            case 1:
                resId = R.raw.blitz_mode_music;
                trackName = isEn ? "⚡ Blitz Music" : "⚡ Blitz-Musik";
                break;
            case 2:
                resId = R.raw.endless_mode_music;
                trackName = isEn ? "♾️ Endless Music" : "♾️ Endlos-Musik";
                break;
            case 3:
                resId = R.raw.menu_music;
                trackName = isEn ? "📜 Menu Music" : "📜 Menü-Musik";
                break;
            case 0:
            default:
                resId = R.raw.normal_mode_music;
                trackName = isEn ? "🎵 Normal Music" : "🎵 Normal-Musik";
                break;
        }

        try {
            gameModeMusicPlayer = MediaPlayer.create(this, resId);
            if (gameModeMusicPlayer != null) {
                // Looping-Zustand übernehmen
                gameModeMusicPlayer.setLooping(isDebugMusicLoopEnabled);
                gameModeMusicPlayer.setVolume(musicVolume, musicVolume);
                gameModeMusicPlayer.start();

                // Wenn Loop aus ist und das Lied zu Ende läuft = Auf Play zurücksetzen & stehen bleiben
                gameModeMusicPlayer.setOnCompletionListener(mp -> {
                    if (!isDebugMusicLoopEnabled) {
                        if (btnDebugMusicPlayPause != null) {
                            btnDebugMusicPlayPause.setImageResource(android.R.drawable.ic_media_play);
                            btnDebugMusicPlayPause.setColorFilter(Color.parseColor("#333333"));
                        }
                    }
                });

                if (tvDebugMusicName != null) {
                    tvDebugMusicName.setText(trackName);
                }
                if (btnDebugMusicPlayPause != null) {
                    btnDebugMusicPlayPause.setImageResource(android.R.drawable.ic_media_pause);
                    btnDebugMusicPlayPause.setColorFilter(Color.parseColor("#333333"));
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private void startBackgroundAmbiance() {
        if (musicVolume <= 0f) {
            return;
        }

        // Modusspezifische Musik laden und abspielen
        if (gameModeMusicPlayer == null) {
            int musicResId;
            if (isBlitzMode) {
                musicResId = R.raw.blitz_mode_music;
            } else if (isEndlessMode) {
                musicResId = R.raw.endless_mode_music;
            } else {
                musicResId = R.raw.normal_mode_music;
            }

            try {
                gameModeMusicPlayer = MediaPlayer.create(this, musicResId);
                if (gameModeMusicPlayer != null) {
                    gameModeMusicPlayer.setLooping(isDebugMusicLoopEnabled); // Nutzt das Loop-Flag
                    gameModeMusicPlayer.setVolume(musicVolume, musicVolume);

                    gameModeMusicPlayer.setOnCompletionListener(mp -> {
                        if (!isDebugMusicLoopEnabled) {
                            if (btnDebugMusicPlayPause != null) {
                                btnDebugMusicPlayPause.setImageResource(android.R.drawable.ic_media_play);
                                btnDebugMusicPlayPause.setColorFilter(Color.parseColor("#333333"));
                            }
                        }
                    });

                    gameModeMusicPlayer.start();
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else if (!gameModeMusicPlayer.isPlaying()) {
            gameModeMusicPlayer.start();
        }

        // Hintergrundkulisse nur im Normal- und Endlos-Modus abspielen
        if (!isBlitzMode) {
            if (backgroundAmbiance == null) {
                backgroundAmbiance = MediaPlayer.create(this, R.raw.background);
                if (backgroundAmbiance != null) {
                    backgroundAmbiance.setLooping(true);
                    backgroundAmbiance.setVolume(musicVolume, musicVolume);
                    backgroundAmbiance.start();
                }
            } else if (!backgroundAmbiance.isPlaying()) {
                backgroundAmbiance.start();
            }
        }
    }

    private void toggleDebugMusic(int resId, String musicName) {
        // Prüfen, ob das angeklickte Stück bereits läuft
        boolean wasPlaying = false;
        if (resId == R.raw.menu_music && testMenuPlayer != null && testMenuPlayer.isPlaying()) {
            wasPlaying = true;
        }
        if (resId == R.raw.normal_mode_music && testNormalPlayer != null && testNormalPlayer.isPlaying()) {
            wasPlaying = true;
        }
        if (resId == R.raw.blitz_mode_music && testBlitzPlayer != null && testBlitzPlayer.isPlaying()) {
            wasPlaying = true;
        }
        if (resId == R.raw.endless_mode_music && testEndlessPlayer != null && testEndlessPlayer.isPlaying()) {
            wasPlaying = true;
        }

        // Verhindert gleichzeitiges Abspielen
        stopAllDebugMusic(false);

        // Wenn es noch nicht lief, jetzt für das gewählte Stück starten
        if (!wasPlaying) {
            MediaPlayer player = null;
            if (resId == R.raw.menu_music) {
                if (testMenuPlayer == null) {
                    testMenuPlayer = MediaPlayer.create(this, resId);
                }
                player = testMenuPlayer;
            } else if (resId == R.raw.normal_mode_music) {
                if (testNormalPlayer == null) {
                    testNormalPlayer = MediaPlayer.create(this, resId);
                }
                player = testNormalPlayer;
            } else if (resId == R.raw.blitz_mode_music) {
                if (testBlitzPlayer == null) {
                    testBlitzPlayer = MediaPlayer.create(this, resId);
                }
                player = testBlitzPlayer;
            } else if (resId == R.raw.endless_mode_music) {
                if (testEndlessPlayer == null) {
                    testEndlessPlayer = MediaPlayer.create(this, resId);
                }
                player = testEndlessPlayer;
            }

            if (player != null) {
                player.setLooping(true);
                player.setVolume(musicVolume, musicVolume);
                player.start();
                showToast("\uD83C\uDFB5 Test Audio: " + musicName + " läuft");
            }
        }
    }

    private void stopAllDebugMusic() {
        stopAllDebugMusic(true);
    }

    private void stopAllDebugMusic(boolean showToast) {
        boolean playerWasActive = (testMenuPlayer != null || testNormalPlayer != null || testBlitzPlayer != null || testEndlessPlayer != null);

        if (testMenuPlayer != null) {
            testMenuPlayer.stop();
            testMenuPlayer.release();
            testMenuPlayer = null;
        }
        if (testNormalPlayer != null) {
            testNormalPlayer.stop();
            testNormalPlayer.release();
            testNormalPlayer = null;
        }
        if (testBlitzPlayer != null) {
            testBlitzPlayer.stop();
            testBlitzPlayer.release();
            testBlitzPlayer = null;
        }
        if (testEndlessPlayer != null) {
            testEndlessPlayer.stop();
            testEndlessPlayer.release();
            testEndlessPlayer = null;
        }

        if (showToast && playerWasActive) {
            showToast("⏹️ Alle Test-Musikstücke gestoppt", "⏹️ All test music tracks stopped");
        }
    }

    public void incrementStat(String key, int value) {
        SharedPreferences prefs = getSharedPreferences("StatsPrefs", MODE_PRIVATE);
        int current = prefs.getInt(key, 0);
        if (value > current) {
            prefs.edit().putInt(key, value).apply();
        } else {
            return;
        }

        boolean isEn = "en".equals(getResources().getConfiguration().locale.getLanguage());

        // eins zu eins Live-Erfolgsprüfungen (1 bis 100.000) analog zu AchievementsActivity.java
        switch (key) {
            case "total_mosquitos_caught":
                checkAndNotifyAchievement(key, 1, isEn ? "First Sting 🦟" : "Erster Stich 🦟", isEn ? "Collect your first mosquito" : "Sammle deine erste Mücke");
                checkAndNotifyAchievement(key, 5, isEn ? "Getting Better 🦟" : "Es wird schon besser 🦟", isEn ? "Collect 5 mosquitoes" : "Sammle 5 Mücken");
                checkAndNotifyAchievement(key, 10, isEn ? "Sting Resistant 🦟" : "Stechresistent 🦟", isEn ? "Collect 10 mosquitoes" : "Sammle 10 Mücken");
                checkAndNotifyAchievement(key, 50, isEn ? "Mosquito Swarm 🦟" : "Mückenschwarm 🦟", isEn ? "Collect 50 mosquitoes" : "Sammle 50 Mücken");
                checkAndNotifyAchievement(key, 100, isEn ? "Exterminator I 🥇" : "Kammerjäger I 🥇", isEn ? "Collect 100 mosquitoes" : "Sammle 100 Mücken");
                checkAndNotifyAchievement(key, 500, isEn ? "Exterminator II 🥇" : "Kammerjäger II 🥇", isEn ? "Collect 500 mosquitoes" : "Sammle 500 Mücken");
                checkAndNotifyAchievement(key, 1000, isEn ? "Mosquito Eradicator I 💥" : "Mücken-Vernichter I 💥", isEn ? "Collect 1,000 mosquitoes" : "Sammle 1.000 Mücken");
                checkAndNotifyAchievement(key, 5000, isEn ? "Mosquito Eradicator II 💥" : "Mücken-Vernichter II 💥", isEn ? "Collect 5,000 mosquitoes" : "Sammle 5.000 Mücken");
                checkAndNotifyAchievement(key, 10000, isEn ? "Mosquito Titan 👑" : "Mücken-Titan 👑", isEn ? "Collect 10,000 mosquitoes" : "Sammle 10.000 Mücken");
                checkAndNotifyAchievement(key, 50000, isEn ? "Mosquito God I ⚡" : "Mücken-Gott I ⚡", isEn ? "Collect 50,000 mosquitoes" : "Sammle 50.000 Mücken");
                checkAndNotifyAchievement(key, 100000, isEn ? "Mosquito God II ⚡" : "Mücken-Gott II ⚡", isEn ? "Collect 100,000 mosquitoes" : "Sammle 100.000 Mücken");
                break;

            case "total_large_standard_caught":
                checkAndNotifyAchievement(key, 1, isEn ? "Large Standard Hunter I 🦟" : "Große-Standard-Jäger I 🦟", isEn ? "Collect 1 large standard mosquito" : "Sammle 1 große Standardmücke");
                checkAndNotifyAchievement(key, 5, isEn ? "Large Standard Hunter II 🦟" : "Große-Standard-Jäger II 🦟", isEn ? "Collect 5 large standard mosquitoes" : "Sammle 5 große Standardmücken");
                checkAndNotifyAchievement(key, 10, isEn ? "Large Standard Hunter III 🦟" : "Große-Standard-Jäger III 🦟", isEn ? "Collect 10 large standard mosquitoes" : "Sammle 10 große Standardmücken");
                checkAndNotifyAchievement(key, 50, isEn ? "Large Standard Collector I 🦟" : "Große-Standard-Sammler I 🦟", isEn ? "Collect 50 large standard mosquitoes" : "Sammle 50 große Standardmücken");
                checkAndNotifyAchievement(key, 100, isEn ? "Large Standard Collector II 🦟" : "Große-Standard-Sammler II 🦟", isEn ? "Collect 100 large standard mosquitoes" : "Sammle 100 große Standardmücken");
                checkAndNotifyAchievement(key, 500, isEn ? "Large Standard Master I 🦟" : "Große-Standard-Meister I 🦟", isEn ? "Collect 500 large standard mosquitoes" : "Sammle 500 große Standardmücken");
                checkAndNotifyAchievement(key, 1000, isEn ? "Large Standard Master II 🦟" : "Große-Standard-Meister II 🦟", isEn ? "Collect 1,000 large standard mosquitoes" : "Sammle 1.000 große Standardmücken");
                checkAndNotifyAchievement(key, 5000, isEn ? "Large Standard Conqueror 🦟" : "Große-Standard-Bezwinger 🦟", isEn ? "Collect 5,000 large standard mosquitoes" : "Sammle 5.000 große Standardmücken");
                checkAndNotifyAchievement(key, 10000, isEn ? "Large Standard Titan 🦟" : "Große-Standard-Titan 🦟", isEn ? "Collect 10,000 large standard mosquitoes" : "Sammle 10.000 große Standardmücken");
                checkAndNotifyAchievement(key, 50000, isEn ? "Large Standard God I 🦟" : "Große-Standard-Gott I 🦟", isEn ? "Collect 50,000 large standard mosquitoes" : "Sammle 50.000 große Standardmücken");
                checkAndNotifyAchievement(key, 100000, isEn ? "Large Standard God II 🦟" : "Große-Standard-Gott II 🦟", isEn ? "Collect 100,000 large standard mosquitoes" : "Sammle 100.000 große Standardmücken");
                break;

            case "total_zigzag_caught":
                checkAndNotifyAchievement(key, 1, isEn ? "Zigzag Terror I ⚡" : "Zickzack-Schreck I ⚡", isEn ? "Collect 1 zigzag mosquito" : "Sammle eine Zickzack-Mücke");
                checkAndNotifyAchievement(key, 5, isEn ? "Zigzag Terror II ⚡" : "Zickzack-Schreck II ⚡", isEn ? "Collect 5 zigzag mosquitoes" : "Sammle 5 Zickzack-Mücken");
                checkAndNotifyAchievement(key, 10, isEn ? "Zigzag Terror III ⚡" : "Zickzack-Schreck III ⚡", isEn ? "Collect 10 zigzag mosquitoes" : "Sammle 10 Zickzack-Mücken");
                checkAndNotifyAchievement(key, 50, isEn ? "Zigzag Hunter I ⚡" : "Zickzack-Jäger I ⚡", isEn ? "Collect 50 zigzag mosquitoes" : "Sammle 50 Zickzack-Mücken");
                checkAndNotifyAchievement(key, 100, isEn ? "Zigzag Hunter II ⚡" : "Zickzack-Jäger II ⚡", isEn ? "Collect 100 zigzag mosquitoes" : "Sammle 100 Zickzack-Mücken");
                checkAndNotifyAchievement(key, 500, isEn ? "Zigzag Master I ⚡" : "Zickzack-Meister I ⚡", isEn ? "Collect 500 zigzag mosquitoes" : "Sammle 500 Zickzack-Mücken");
                checkAndNotifyAchievement(key, 1000, isEn ? "Zigzag Master II ⚡" : "Zickzack-Meister II ⚡", isEn ? "Collect 1,000 zigzag mosquitoes" : "Sammle 1.000 Zickzack-Mücken");
                checkAndNotifyAchievement(key, 5000, isEn ? "Zigzag Conqueror ⚡" : "Zickzack-Bezwinger ⚡", isEn ? "Collect 5,000 zigzag mosquitoes" : "Sammle 5.000 Zickzack-Mücken");
                checkAndNotifyAchievement(key, 10000, isEn ? "Zigzag Titan ⚡" : "Zickzack-Titan ⚡", isEn ? "Collect 10,000 zigzag mosquitoes" : "Sammle 10.000 Zickzack-Mücken");
                checkAndNotifyAchievement(key, 50000, isEn ? "Zigzag God I ⚡" : "Zickzack-Gott I ⚡", isEn ? "Collect 50,000 zigzag mosquitoes" : "Sammle 50.000 Zickzack-Mücken");
                checkAndNotifyAchievement(key, 100000, isEn ? "Zigzag God II ⚡" : "Zickzack-Gott II ⚡", isEn ? "Collect 100,000 zigzag mosquitoes" : "Sammle 100.000 Zickzack-Mücken");
                break;

            case "total_panzer_caught":
                checkAndNotifyAchievement(key, 1, isEn ? "Armor Breaker I 🛡️" : "Panzer-Knacker I 🛡️", isEn ? "Collect 1 armored mosquito" : "Sammle ein Panzer-Mücke");
                checkAndNotifyAchievement(key, 5, isEn ? "Armor Breaker II 🛡️" : "Panzer-Knacker II 🛡️", isEn ? "Collect 5 armored mosquitoes" : "Sammle 5 Panzer-Mücken");
                checkAndNotifyAchievement(key, 10, isEn ? "Armor Breaker III 🛡️" : "Panzer-Knacker III 🛡️", isEn ? "Collect 10 armored mosquitoes" : "Sammle 10 Panzer-Mücken");
                checkAndNotifyAchievement(key, 50, isEn ? "Armor Hunter I 🛡️" : "Panzer-Jäger I 🛡️", isEn ? "Collect 50 armored mosquitoes" : "Sammle 50 Panzer-Mücken");
                checkAndNotifyAchievement(key, 100, isEn ? "Armor Hunter II 🛡️" : "Panzer-Jäger II 🛡️", isEn ? "Collect 100 armored mosquitoes" : "Sammle 100 Panzer-Mücken");
                checkAndNotifyAchievement(key, 500, isEn ? "Armor Master I 🛡️" : "Panzer-Meister I 🛡️", isEn ? "Collect 500 armored mosquitoes" : "Sammle 500 Panzer-Mücken");
                checkAndNotifyAchievement(key, 1000, isEn ? "Armor Master II 🛡️" : "Panzer-Meister II 🛡️", isEn ? "Collect 1,000 armored mosquitoes" : "Sammle 1.000 Panzer-Mücken");
                checkAndNotifyAchievement(key, 5000, isEn ? "Armor Destroyer 🛡️" : "Panzer-Zerstörer 🛡️", isEn ? "Collect 5,000 armored mosquitoes" : "Sammle 5.000 Panzer-Mücken");
                checkAndNotifyAchievement(key, 10000, isEn ? "Armor Titan 🛡️" : "Panzer-Titan 🛡️", isEn ? "Collect 10,000 armored mosquitoes" : "Sammle 10.000 Panzer-Mücken");
                checkAndNotifyAchievement(key, 50000, isEn ? "Armor God I 🛡️" : "Panzer-Gott I 🛡️", isEn ? "Collect 50,000 armored mosquitoes" : "Sammle 50.000 Panzer-Mücken");
                checkAndNotifyAchievement(key, 100000, isEn ? "Armor God II 🛡️" : "Panzer-Gott II 🛡️", isEn ? "Collect 100,000 armored mosquitoes" : "Sammle 100.000 Panzer-Mücken");
                break;

            case "total_rainbow_caught":
                checkAndNotifyAchievement(key, 1, isEn ? "Rainbow Hunter I 🌈" : "Regenbogen-Jäger I 🌈", isEn ? "Collect 1 rainbow mosquito" : "Sammle eine Regenbogen-Mücke");
                checkAndNotifyAchievement(key, 5, isEn ? "Rainbow Hunter II 🌈" : "Regenbogen-Jäger II 🌈", isEn ? "Collect 5 rainbow mosquitoes" : "Sammle 5 Regenbogen-Mücken");
                checkAndNotifyAchievement(key, 10, isEn ? "Rainbow Hunter III 🌈" : "Regenbogen-Jäger III 🌈", isEn ? "Collect 10 rainbow mosquitoes" : "Sammle 10 Regenbogen-Mücken");
                checkAndNotifyAchievement(key, 50, isEn ? "Rainbow Collector I 🌈" : "Regenbogen-Sammler I 🌈", isEn ? "Collect 50 rainbow mosquitoes" : "Sammle 50 Regenbogen-Mücken");
                checkAndNotifyAchievement(key, 100, isEn ? "Rainbow Collector II 🌈" : "Regenbogen-Sammler II 🌈", isEn ? "Collect 100 rainbow mosquitoes" : "Sammle 100 Regenbogen-Mücken");
                checkAndNotifyAchievement(key, 500, isEn ? "Rainbow Master I 🌈" : "Regenbogen-Meister I 🌈", isEn ? "Collect 500 rainbow mosquitoes" : "Sammle 500 Regenbogen-Mücken");
                checkAndNotifyAchievement(key, 1000, isEn ? "Rainbow Master II 🌈" : "Regenbogen-Meister II 🌈", isEn ? "Collect 1,000 rainbow mosquitoes" : "Sammle 1.000 Regenbogen-Mücken");
                checkAndNotifyAchievement(key, 5000, isEn ? "Rainbow Conqueror 🌈" : "Regenbogen-Bezwinger 🌈", isEn ? "Collect 5,000 rainbow mosquitoes" : "Sammle 5.000 Regenbogen-Mücken");
                checkAndNotifyAchievement(key, 10000, isEn ? "Rainbow Titan 🌈" : "Regenbogen-Titan 🌈", isEn ? "Collect 10,000 rainbow mosquitoes" : "Sammle 10.000 Regenbogen-Mücken");
                checkAndNotifyAchievement(key, 50000, isEn ? "Rainbow God I 🌈" : "Regenbogen-Gott I 🌈", isEn ? "Collect 50,000 rainbow mosquitoes" : "Sammle 50.000 Regenbogen-Mücken");
                checkAndNotifyAchievement(key, 100000, isEn ? "Rainbow God II 🌈" : "Regenbogen-Gott II 🌈", isEn ? "Collect 100,000 rainbow mosquitoes" : "Sammle 100.000 Regenbogen-Mücken");
                break;

            case "total_super_rainbow_caught":
                checkAndNotifyAchievement(key, 1, isEn ? "Ultra Rainbow Hunter I ✨" : "Groß-Regenbogen-Jäger I ✨", isEn ? "Collect 1 ultra rainbow mosquito" : "Sammle 1 Groß-Regenbogen-Mücke");
                checkAndNotifyAchievement(key, 5, isEn ? "Ultra Rainbow Hunter II ✨" : "Groß-Regenbogen-Jäger II ✨", isEn ? "Collect 5 ultra rainbow mosquitoes" : "Sammle 5 Groß-Regenbogen-Mücken");
                checkAndNotifyAchievement(key, 10, isEn ? "Ultra Rainbow Hunter III ✨" : "Groß-Regenbogen-Jäger III ✨", isEn ? "Collect 10 ultra rainbow mosquitoes" : "Sammle 10 Groß-Regenbogen-Mücken");
                checkAndNotifyAchievement(key, 50, isEn ? "Ultra Rainbow Collector I ✨" : "Groß-Regenbogen-Sammler I ✨", isEn ? "Collect 50 ultra rainbow mosquitoes" : "Sammle 50 Groß-Regenbogen-Mücken");
                checkAndNotifyAchievement(key, 100, isEn ? "Ultra Rainbow Collector II ✨" : "Groß-Regenbogen-Sammler II ✨", isEn ? "Collect 100 ultra rainbow mosquitoes" : "Sammle 100 Groß-Regenbogen-Mücken");
                checkAndNotifyAchievement(key, 500, isEn ? "Ultra Rainbow Master I ✨" : "Groß-Regenbogen-Meister I ✨", isEn ? "Collect 500 ultra rainbow mosquitoes" : "Sammle 500 Groß-Regenbogen-Mücken");
                checkAndNotifyAchievement(key, 1000, isEn ? "Ultra Rainbow Master II ✨" : "Groß-Regenbogen-Meister II ✨", isEn ? "Collect 1,000 ultra rainbow mosquitoes" : "Sammle 1.000 Groß-Regenbogen-Mücken");
                checkAndNotifyAchievement(key, 5000, isEn ? "Ultra Rainbow Conqueror ✨" : "Groß-Regenbogen-Bezwinger ✨", isEn ? "Collect 5,000 ultra rainbow mosquitoes" : "Sammle 5.000 Groß-Regenbogen-Mücken");
                checkAndNotifyAchievement(key, 10000, isEn ? "Ultra Rainbow Titan ✨" : "Groß-Regenbogen-Titan ✨", isEn ? "Collect 10,000 ultra rainbow mosquitoes" : "Sammle 10.000 Groß-Regenbogen-Mücken");
                checkAndNotifyAchievement(key, 50000, isEn ? "Ultra Rainbow God I ✨" : "Groß-Regenbogen-Gott I ✨", isEn ? "Collect 50,000 ultra rainbow mosquitoes" : "Sammle 50.000 Groß-Regenbogen-Mücken");
                checkAndNotifyAchievement(key, 100000, isEn ? "Ultra Rainbow God II ✨" : "Groß-Regenbogen-Gott II ✨", isEn ? "Collect 100,000 ultra rainbow mosquitoes" : "Sammle 100.000 Groß-Regenbogen-Mücken");
                break;

            case "total_bosses_defeated":
                checkAndNotifyAchievement(key, 1, isEn ? "Queen Slayer I 👑" : "Königinnenmörder I 👑", isEn ? "Defeat 1 boss queen" : "Besiege 1 Boss-Königin");
                checkAndNotifyAchievement(key, 5, isEn ? "Queen Slayer II 👑" : "Königinnenmörder II 👑", isEn ? "Defeat 5 boss queens" : "Besiege 5 Boss-Königinnen");
                checkAndNotifyAchievement(key, 10, isEn ? "Queen Slayer III 👑" : "Königinnenmörder III 👑", isEn ? "Defeat 10 boss queens" : "Besiege 10 Boss-Königinnen");
                checkAndNotifyAchievement(key, 50, isEn ? "Monarch Downfall 👑" : "Monrach-Sturz 👑", isEn ? "Defeat 50 boss queens" : "Besiege 50 Boss-Königinnen");
                checkAndNotifyAchievement(key, 100, isEn ? "Kingdom Nightmare 🏰" : "Königreichs-Albtraum 🏰", isEn ? "Defeat 100 boss queens" : "Besiege 100 Boss-Königinnen");
                checkAndNotifyAchievement(key, 500, isEn ? "Empress Conqueror 🔱" : "Kaiserinnen-Bezwinger 🔱", isEn ? "Defeat 500 boss queens" : "Besiege 500 Boss-Königinnen");
                checkAndNotifyAchievement(key, 1000, isEn ? "Throne Destroyer 💥" : "Thron-Zerstörer 💥", isEn ? "Defeat 1,000 boss queens" : "Besiege 1.000 Boss-Königinnen");
                checkAndNotifyAchievement(key, 5000, isEn ? "Ruler Conqueror 🔱" : "Herrscher-Bezwinger 🔱", isEn ? "Defeat 5,000 boss queens" : "Besiege 5.000 Boss-Königinnen");
                checkAndNotifyAchievement(key, 10000, isEn ? "Queen God I 🌌" : "Königinnen-Gott I 🌌", isEn ? "Defeat 10,000 boss queens" : "Besiege 10.000 Boss-Königinnen");
                checkAndNotifyAchievement(key, 50000, isEn ? "Queen God II 🌌" : "Königinnen-Gott II 🌌", isEn ? "Defeat 50,000 boss queens" : "Besiege 50.000 Boss-Königinnen");
                checkAndNotifyAchievement(key, 100000, isEn ? "Queen Legend 🌟" : "Königinnen-Legende 🌟", isEn ? "Defeat 100,000 boss queens" : "Besiege 100.000 Boss-Königinnen");
                break;

            case "total_mutated_bosses_defeated":
                checkAndNotifyAchievement(key, 1, isEn ? "Mutant Slayer I 🌟" : "Mutierten-Schreck I 🌟", isEn ? "Defeat 1 mutated queen" : "Besiege 1 mutierte Königin");
                checkAndNotifyAchievement(key, 5, isEn ? "Mutant Slayer II 🌟" : "Mutierten-Schreck II 🌟", isEn ? "Defeat 5 mutated queens" : "Besiege 5 mutierte Königinnen");
                checkAndNotifyAchievement(key, 10, isEn ? "Mutant Slayer III 🌟" : "Mutierten-Schreck III 🌟", isEn ? "Defeat 10 mutated queens" : "Besiege 10 mutierte Königinnen");
                checkAndNotifyAchievement(key, 50, isEn ? "Mutation Tamer 🌟" : "Mutationen-Bändiger 🌟", isEn ? "Defeat 50 mutated queens" : "Besiege 50 mutierte Königinnen");
                checkAndNotifyAchievement(key, 100, isEn ? "Mutation Master 🌟" : "Mutations-Meister 🌟", isEn ? "Defeat 100 mutated queens" : "Besiege 100 mutierte Königinnen");
                checkAndNotifyAchievement(key, 500, isEn ? "Mutation Exterminator 🌟" : "Mutations-Exterminator 🌟", isEn ? "Defeat 500 mutated queens" : "Besiege 500 mutierte Königinnen");
                checkAndNotifyAchievement(key, 1000, isEn ? "Mutation Terror 🌟" : "Mutations-Schreck 🌟", isEn ? "Defeat 1,000 mutated queens" : "Besiege 1.000 mutierte Königinnen");
                checkAndNotifyAchievement(key, 5000, isEn ? "Mutation Eradicator 🌟" : "Mutations-Vernichter 🌟", isEn ? "Defeat 5,000 mutated queens" : "Besiege 5.000 mutierte Königinnen");
                checkAndNotifyAchievement(key, 10000, isEn ? "Mutation Conqueror 🌟" : "Mutations-Bezwinger 🌟", isEn ? "Defeat 10,000 mutated queens" : "Besiege 10.000 mutierte Königinnen");
                checkAndNotifyAchievement(key, 50000, isEn ? "Mutation Giant 🌟" : "Mutations-Gigant 🌟", isEn ? "Defeat 50,000 mutated queens" : "Besiege 50.000 mutierte Königinnen");
                checkAndNotifyAchievement(key, 100000, isEn ? "Mutation Legend 🌟" : "Mutations-Legende 🌟", isEn ? "Defeat 100,000 mutated queens" : "Besiege 100.000 mutierte Königinnen");
                break;

            case "total_golden_caught":
                checkAndNotifyAchievement(key, 7, isEn ? "Lucky One I ⭐" : "Glückspilz I ⭐", isEn ? "Collect 7 golden mosquitoes" : "Sammle 7 goldene Mücken");
                checkAndNotifyAchievement(key, 77, isEn ? "Lucky One II ⭐" : "Glückspilz II ⭐", isEn ? "Collect 77 golden mosquitoes" : "Sammle 77 goldene Mücken");
                checkAndNotifyAchievement(key, 777, isEn ? "Gold Digger 🌟" : "Goldsucher 🌟", isEn ? "Collect 777 golden mosquitoes" : "Sammle 777 goldene Mücken");
                checkAndNotifyAchievement(key, 7777, isEn ? "Gold Rush 💰" : "Goldrausch 💰", isEn ? "Collect 7,777 golden mosquitoes" : "Sammle 7.777 goldene Mücken");
                checkAndNotifyAchievement(key, 77777, isEn ? "Midas Touch 👑" : "Midas-Hand 👑", isEn ? "Collect 77,777 golden mosquitoes" : "Sammle 77.777 goldene Mücken");
                break;

            case "total_ants_caught":
                checkAndNotifyAchievement(key, 1, isEn ? "Ant Terror I 🐜" : "Ameisen-Schreck I 🐜", isEn ? "Hit 1 ant" : "Erwische eine Ameise");
                checkAndNotifyAchievement(key, 5, isEn ? "Ant Terror II 🐜" : "Ameisen-Schreck II 🐜", isEn ? "Hit 5 ants" : "Erwische 5 Ameisen");
                checkAndNotifyAchievement(key, 10, isEn ? "Ant Terror III 🐜" : "Ameisen-Schreck III 🐜", isEn ? "Hit 10 ants" : "Erwische 10 Ameisen");
                checkAndNotifyAchievement(key, 50, isEn ? "Ant Tamer I 🐜" : "Ameisenbändiger I 🐜", isEn ? "Hit 50 ants" : "Erwische 50 Ameisen");
                checkAndNotifyAchievement(key, 100, isEn ? "Ant Tamer II 🐜" : "Ameisenbändiger II 🐜", isEn ? "Hit 100 ants" : "Erwische 100 Ameisen");
                checkAndNotifyAchievement(key, 500, isEn ? "Formicarium Terror I 🐜" : "Formicarium-Schreck I 🐜", isEn ? "Hit 500 ants" : "Erwische 500 Ameisen");
                checkAndNotifyAchievement(key, 1000, isEn ? "Formicarium Terror II 🐜" : "Formicarium-Schreck II 🐜", isEn ? "Hit 1,000 ants" : "Erwische 1.000 Ameisen");
                checkAndNotifyAchievement(key, 5000, isEn ? "Ant Destroyer 🐜" : "Ameisen-Zerstörer 🐜", isEn ? "Hit 5,000 ants" : "Erwische 5.000 Ameisen");
                checkAndNotifyAchievement(key, 10000, isEn ? "Ant Titan 🐜" : "Ameisen-Titan 🐜", isEn ? "Hit 10,000 ants" : "Erwische 10.000 Ameisen");
                checkAndNotifyAchievement(key, 50000, isEn ? "Ant God I 🐜" : "Ameisen-Gott I 🐜", isEn ? "Hit 50,000 ants" : "Erwische 50.000 Ameisen");
                checkAndNotifyAchievement(key, 100000, isEn ? "Ant God II 🐜" : "Ameisen-Gott II 🐜", isEn ? "Hit 100,000 ants" : "Erwische 100.000 Ameisen");
                break;

            case "total_giant_ants_caught":
                checkAndNotifyAchievement(key, 1, isEn ? "Giant Ant First Contact 💥" : "Großameisen-Erstkontakt 💥", isEn ? "Hit 1 giant ant" : "Erwische deine 1. Großameise");
                checkAndNotifyAchievement(key, 5, isEn ? "Giant Ant Hunter I 💥" : "Großameisen-Jäger I 💥", isEn ? "Hit 5 giant ants" : "Erwische 5 Großameisen");
                checkAndNotifyAchievement(key, 10, isEn ? "Giant Ant Hunter II 💥" : "Großameisen-Jäger II 💥", isEn ? "Hit 10 giant ants" : "Erwische 10 Großameisen");
                checkAndNotifyAchievement(key, 50, isEn ? "Giant Ant Tamer 💥" : "Großameisen-Bändiger 💥", isEn ? "Hit 50 giant ants" : "Erwische 50 Großameisen");
                checkAndNotifyAchievement(key, 100, isEn ? "Giant Ant Master 💥" : "Großameisen-Meister 💥", isEn ? "Hit 100 giant ants" : "Erwische 100 Großameisen");
                checkAndNotifyAchievement(key, 500, isEn ? "Giant Ant Exterminator 💥" : "Großameisen-Exterminator 💥", isEn ? "Hit 500 giant ants" : "Erwische 500 Großameisen");
                checkAndNotifyAchievement(key, 1000, isEn ? "Giant Ant Terror 💥" : "Großameisen-Schreck 💥", isEn ? "Hit 1,000 giant ants" : "Erwische 1.000 Großameisen");
                checkAndNotifyAchievement(key, 5000, isEn ? "Giant Ant Eradicator 💥" : "Großameisen-Vernichter 💥", isEn ? "Hit 5,000 giant ants" : "Erwische 5.000 Großameisen");
                checkAndNotifyAchievement(key, 10000, isEn ? "Giant Ant Conqueror 💥" : "Großameisen-Bezwinger 💥", isEn ? "Hit 10,000 giant ants" : "Erwische 10.000 Großameisen");
                checkAndNotifyAchievement(key, 50000, isEn ? "Giant Ant Giant 💥" : "Großameisen-Gigant 💥", isEn ? "Hit 50,000 giant ants" : "Erwische 50.000 Großameisen");
                checkAndNotifyAchievement(key, 100000, isEn ? "Giant Ant Legend 💥" : "Großameisen-Legende 💥", isEn ? "Hit 100,000 giant ants" : "Erwische 100.000 Großameisen");
                break;

            case "total_games_played":
                checkAndNotifyAchievement(key, 1, isEn ? "First Round 🎮" : "Erste Runde 🎮", isEn ? "Play your first round" : "Spiele deine erste Runde");
                checkAndNotifyAchievement(key, 5, isEn ? "Warmed Up 🎮" : "Warmgespielt 🎮", isEn ? "Play 5 rounds" : "Spiele 5 Runden");
                checkAndNotifyAchievement(key, 10, isEn ? "Regular I 🎮" : "Stammgast I 🎮", isEn ? "Play 10 rounds" : "Spiele 10 Runden");
                checkAndNotifyAchievement(key, 50, isEn ? "Regular II 🎮" : "Stammgast II 🎮", isEn ? "Play 50 rounds" : "Spiele 50 Runden");
                checkAndNotifyAchievement(key, 100, isEn ? "Regular III 🎮" : "Stammgast III 🎮", isEn ? "Play 100 rounds" : "Spiele 100 Runden");
                checkAndNotifyAchievement(key, 500, isEn ? "Frequent Player I 🎮" : "Dauerspieler I 🎮", isEn ? "Play 500 rounds" : "Spiele 500 Runden");
                checkAndNotifyAchievement(key, 1000, isEn ? "Frequent Player II 🎮" : "Dauerspieler II 🎮", isEn ? "Play 1,000 rounds" : "Spiele 1.000 Runden");
                checkAndNotifyAchievement(key, 5000, isEn ? "Addicted 🎮" : "Suchtgefahr 🎮", isEn ? "Play 5,000 rounds" : "Spiele 5.000 Runden");
                checkAndNotifyAchievement(key, 10000, isEn ? "Veteran Status 🎮" : "Veteran-Status 🎮", isEn ? "Play 10,000 rounds" : "Spiele 10.000 Runden");
                checkAndNotifyAchievement(key, 50000, isEn ? "Game Legend I 🎮" : "Spiele-Legende I 🎮", isEn ? "Play 50,000 rounds" : "Spiele 50.000 Runden");
                checkAndNotifyAchievement(key, 100000, isEn ? "Game Legend II 🎮" : "Spiele-Legende II 🎮", isEn ? "Play 100,000 rounds" : "Spiele 100.000 Runden");
                break;

            case "total_playtime_seconds":
                checkAndNotifyAchievement(key, 3600, isEn ? "Endurance Runner ⏱️" : "Ausdauer-Läufer ⏱️", isEn ? "Reach 1 hour playtime" : "Erreiche eine Stunde Spielzeit");
                checkAndNotifyAchievement(key, 43200, isEn ? "Night Shift 🌙" : "Nachtschicht 🌙", isEn ? "Reach 12 hours playtime" : "Erreiche 12 Stunden Spielzeit");
                checkAndNotifyAchievement(key, 86400, isEn ? "Day's Work ☀️" : "Tageswerk ☀️", isEn ? "Reach 1 day playtime" : "Erreiche 1 Tag Spielzeit");
                checkAndNotifyAchievement(key, 604800, isEn ? "Weekly Hero 📅" : "Wochen-Hero 📅", isEn ? "Reach 7 days playtime" : "Erreiche 7 Tage Spielzeit");
                checkAndNotifyAchievement(key, 2678400, isEn ? "Monthly Master 🗓️" : "Monats-Meister 🗓️", isEn ? "Reach 1 month playtime" : "Erreiche 1 Monat Spielzeit");
                checkAndNotifyAchievement(key, 31536000, isEn ? "Yearly Legend 🏆" : "Jahres-Legende 🏆", isEn ? "Reach 1 year playtime" : "Erreiche 1 Jahr Spielzeit");
                break;

            case "total_powerup_slow":
                checkAndNotifyAchievement(key, 1, isEn ? "Icicle I ❄️" : "Eiszapfen I ❄️", isEn ? "Collect 1 slow power-up" : "Sammle ein Verlangsamung-Power-Up");
                checkAndNotifyAchievement(key, 5, isEn ? "Icicle II ❄️" : "Eiszapfen II ❄️", isEn ? "Collect 5 slow power-ups" : "Sammle 5 Verlangsamung-Power-Ups");
                checkAndNotifyAchievement(key, 10, isEn ? "Icicle III ❄️" : "Eiszapfen III ❄️", isEn ? "Collect 10 slow power-ups" : "Sammle 10 Verlangsamung-Power-Ups");
                checkAndNotifyAchievement(key, 50, isEn ? "Frost Master I ❄️" : "Frost-Meister I ❄️", isEn ? "Collect 50 slow power-ups" : "Sammle 50 Verlangsamung-Power-Ups");
                checkAndNotifyAchievement(key, 100, isEn ? "Frost Master II ❄️" : "Frost-Meister II ❄️", isEn ? "Collect 100 slow power-ups" : "Sammle 100 Verlangsamung-Power-Ups");
                checkAndNotifyAchievement(key, 500, isEn ? "Ice Age King I ❄️" : "Eiszeit-König I ❄️", isEn ? "Collect 500 slow power-ups" : "Sammle 500 Verlangsamung-Power-Ups");
                checkAndNotifyAchievement(key, 1000, isEn ? "Ice Age King II ❄️" : "Eiszeit-König II ❄️", isEn ? "Collect 1,000 slow power-ups" : "Sammle 1.000 Verlangsamung-Power-Ups");
                checkAndNotifyAchievement(key, 5000, isEn ? "Glacier God ❄️" : "Gletscher-Gott ❄️", isEn ? "Collect 5,000 slow power-ups" : "Sammle 5.000 Verlangsamung-Power-Ups");
                checkAndNotifyAchievement(key, 10000, isEn ? "Absolute Zero I ❄️" : "Absoluter Nullpunkt I ❄️", isEn ? "Collect 10,000 slow power-ups" : "Sammle 10.000 Verlangsamung-Power-Ups");
                checkAndNotifyAchievement(key, 50000, isEn ? "Absolute Zero II ❄️" : "Absoluter Nullpunkt II ❄️", isEn ? "Collect 50,000 slow power-ups" : "Sammle 50.000 Verlangsamung-Power-Ups");
                checkAndNotifyAchievement(key, 100000, isEn ? "Frost Legend ❄️" : "Frost-Legende ❄️", isEn ? "Collect 100,000 slow power-ups" : "Sammle 100.000 Verlangsamung-Power-Ups");
                break;

            case "total_powerup_time":
                checkAndNotifyAchievement(key, 1, isEn ? "Time Gain I ⏱️" : "Zeitgewinn I ⏱️", isEn ? "Collect 1 time bonus power-up" : "Sammle ein Zeit-Bonus-Power-Up");
                checkAndNotifyAchievement(key, 5, isEn ? "Time Gain II ⏱️" : "Zeitgewinn II ⏱️", isEn ? "Collect 5 time bonus power-ups" : "Sammle 5 Zeit-Bonus-Power-Ups");
                checkAndNotifyAchievement(key, 10, isEn ? "Time Gain III ⏱️" : "Zeitgewinn III ⏱️", isEn ? "Collect 10 time bonus power-ups" : "Sammle 10 Zeit-Bonus-Power-Ups");
                checkAndNotifyAchievement(key, 50, isEn ? "Clockmaker I ⏱️" : "Uhrmacher I ⏱️", isEn ? "Collect 50 time bonus power-ups" : "Sammle 50 Zeit-Bonus-Power-Ups");
                checkAndNotifyAchievement(key, 100, isEn ? "Clockmaker II ⏱️" : "Uhrmacher II ⏱️", isEn ? "Collect 100 time bonus power-ups" : "Sammle 100 Zeit-Bonus-Power-Ups");
                checkAndNotifyAchievement(key, 500, isEn ? "Time Guardian I ⏱️" : "Zeitwächter I ⏱️", isEn ? "Collect 500 time bonus power-ups" : "Sammle 500 Zeit-Bonus-Power-Ups");
                checkAndNotifyAchievement(key, 1000, isEn ? "Time Guardian II ⏱️" : "Zeitwächter II ⏱️", isEn ? "Collect 1,000 time bonus power-ups" : "Sammle 1.000 Zeit-Bonus-Power-Ups");
                checkAndNotifyAchievement(key, 5000, isEn ? "Chronos Conqueror ⏱️" : "Chronos-Bezwinger ⏱️", isEn ? "Collect 5,000 time bonus power-ups" : "Sammle 5.000 Zeit-Bonus-Power-Ups");
                checkAndNotifyAchievement(key, 10000, isEn ? "Ruler of Time ⏱️" : "Zeit-Herrscher ⏱️", isEn ? "Collect 10,000 time bonus power-ups" : "Sammle 10.000 Zeit-Bonus-Power-Ups");
                checkAndNotifyAchievement(key, 50000, isEn ? "Eternity I ⏱️" : "Ewigkeit I ⏱️", isEn ? "Collect 50,000 time bonus power-ups" : "Sammle 50.000 Zeit-Bonus-Power-Ups");
                checkAndNotifyAchievement(key, 100000, isEn ? "Eternity II ⏱️" : "Ewigkeit II ⏱️", isEn ? "Collect 100,000 time bonus power-ups" : "Sammle 100.000 Zeit-Bonus-Power-Ups");
                break;

            case "total_powerup_double_score":
                checkAndNotifyAchievement(key, 1, isEn ? "Double Win I ⭐" : "Doppelter Gewinn I ⭐", isEn ? "Collect 1 score doubler power-up" : "Sammle ein Punkte-Doppler-Power-Up");
                checkAndNotifyAchievement(key, 5, isEn ? "Double Win II ⭐" : "Doppelter Gewinn II ⭐", isEn ? "Collect 5 score doubler power-ups" : "Sammle 5 Punkte-Doppler-Power-Ups");
                checkAndNotifyAchievement(key, 10, isEn ? "Double Win III ⭐" : "Doppelter Gewinn III ⭐", isEn ? "Collect 10 score doubler power-ups" : "Sammle 10 Punkte-Doppler-Power-Ups");
                checkAndNotifyAchievement(key, 50, isEn ? "Point Collector I ⭐" : "Punkte-Sammler I ⭐", isEn ? "Collect 50 score doubler power-ups" : "Sammle 50 Punkte-Doppler-Power-Ups");
                checkAndNotifyAchievement(key, 100, isEn ? "Point Collector II ⭐" : "Punkte-Sammler II ⭐", isEn ? "Collect 100 score doubler power-ups" : "Sammle 100 Punkte-Doppler-Power-Ups");
                checkAndNotifyAchievement(key, 500, isEn ? "Point Tycoon I ⭐" : "Punkte-Magnat I ⭐", isEn ? "Collect 500 score doubler power-ups" : "Sammle 500 Punkte-Doppler-Power-Ups");
                checkAndNotifyAchievement(key, 1000, isEn ? "Point Tycoon II ⭐" : "Punkte-Magnat II ⭐", isEn ? "Collect 1,000 score doubler power-ups" : "Sammle 1.000 Punkte-Doppler-Power-Ups");
                checkAndNotifyAchievement(key, 5000, isEn ? "Point Millionaire ⭐" : "Punkte-Millionär ⭐", isEn ? "Collect 5,000 score doubler power-ups" : "Sammle 5.000 Punkte-Doppler-Power-Ups");
                checkAndNotifyAchievement(key, 10000, isEn ? "Point Titan ⭐" : "Punkte-Titan ⭐", isEn ? "Collect 10,000 score doubler power-ups" : "Sammle 10.000 Punkte-Doppler-Power-Ups");
                checkAndNotifyAchievement(key, 50000, isEn ? "Point God I ⭐" : "Punkte-Gott I ⭐", isEn ? "Collect 50,000 score doubler power-ups" : "Sammle 50.000 Punkte-Doppler-Power-Ups");
                checkAndNotifyAchievement(key, 100000, isEn ? "Point God II ⭐" : "Punkte-Gott II ⭐", isEn ? "Collect 100,000 score doubler power-ups" : "Sammle 100.000 Punkte-Doppler-Power-Ups");
                break;

            case "total_powerup_mystery":
                checkAndNotifyAchievement(key, 1, isEn ? "Mystery Bag I ❓" : "Wundertüte I ❓", isEn ? "Collect 1 mystery power-up" : "Sammle ein Mystery-Power-Up");
                checkAndNotifyAchievement(key, 5, isEn ? "Mystery Bag II ❓" : "Wundertüte II ❓", isEn ? "Collect 5 mystery power-ups" : "Sammle 5 Mystery-Power-Ups");
                checkAndNotifyAchievement(key, 10, isEn ? "Mystery Bag III ❓" : "Wundertüte III ❓", isEn ? "Collect 10 mystery power-ups" : "Sammle 10 Mystery-Power-Ups");
                checkAndNotifyAchievement(key, 50, isEn ? "Wonder Finder I ❓" : "Wunder-Finder I ❓", isEn ? "Collect 50 mystery power-ups" : "Sammle 50 Mystery-Power-Ups");
                checkAndNotifyAchievement(key, 100, isEn ? "Wonder Finder II ❓" : "Wunder-Finder II ❓", isEn ? "Collect 100 mystery power-ups" : "Sammle 100 Mystery-Power-Ups");
                checkAndNotifyAchievement(key, 500, isEn ? "Mystery Master I ❓" : "Mystery-Meister I ❓", isEn ? "Collect 500 mystery power-ups" : "Sammle 500 Mystery-Power-Ups");
                checkAndNotifyAchievement(key, 1000, isEn ? "Mystery Master II ❓" : "Mystery-Meister II ❓", isEn ? "Collect 1,000 mystery power-ups" : "Sammle 1.000 Mystery-Power-Ups");
                checkAndNotifyAchievement(key, 5000, isEn ? "Wonder Conqueror ❓" : "Wunder-Bezwinger ❓", isEn ? "Collect 5,000 mystery power-ups" : "Sammle 5.000 Mystery-Power-Ups");
                checkAndNotifyAchievement(key, 10000, isEn ? "Mystery Titan ❓" : "Mystery-Titan ❓", isEn ? "Collect 10,000 mystery power-ups" : "Sammle 10.000 Mystery-Power-Ups");
                checkAndNotifyAchievement(key, 50000, isEn ? "Mystery God ❓" : "Mystery-Gott ❓", isEn ? "Collect 50,000 mystery power-ups" : "Sammle 50.000 Mystery-Power-Ups");
                checkAndNotifyAchievement(key, 100000, isEn ? "Mystery Legend ❓" : "Mystery-Legende ❓", isEn ? "Collect 100,000 mystery power-ups" : "Sammle 100.000 Mystery-Power-Ups");
                break;

            case "total_debuff_shock":
                checkAndNotifyAchievement(key, 1, isEn ? "Electrified I ⚡" : "Unter Strom I ⚡", isEn ? "Collect 1 shock debuff" : "Sammle einen Schock-Debuff");
                checkAndNotifyAchievement(key, 5, isEn ? "Electrified II ⚡" : "Unter Strom II ⚡", isEn ? "Collect 5 shock debuffs" : "Sammle 5 Schock-Debuffs");
                checkAndNotifyAchievement(key, 10, isEn ? "Electrified III ⚡" : "Unter Strom III ⚡", isEn ? "Collect 10 shock debuffs" : "Sammle 10 Schock-Debuffs");
                checkAndNotifyAchievement(key, 50, isEn ? "Lightning Rod I ⚡" : "Blitzableiter I ⚡", isEn ? "Collect 50 shock debuffs" : "Sammle 50 Schock-Debuffs");
                checkAndNotifyAchievement(key, 100, isEn ? "Lightning Rod II ⚡" : "Blitzableiter II ⚡", isEn ? "Collect 100 shock debuffs" : "Sammle 100 Schock-Debuffs");
                checkAndNotifyAchievement(key, 500, isEn ? "High Voltage I ⚡" : "Hochspannung I ⚡", isEn ? "Collect 500 shock debuffs" : "Sammle 500 Schock-Debuffs");
                checkAndNotifyAchievement(key, 1000, isEn ? "High Voltage II ⚡" : "Hochspannung II ⚡", isEn ? "Collect 1,000 shock debuffs" : "Sammle 1.000 Schock-Debuffs");
                checkAndNotifyAchievement(key, 5000, isEn ? "Electro Master ⚡" : "Elektro-Meister ⚡", isEn ? "Collect 5,000 shock debuffs" : "Sammle 5.000 Schock-Debuffs");
                checkAndNotifyAchievement(key, 10000, isEn ? "Storm Conqueror ⚡" : "Sturm-Bezwinger ⚡", isEn ? "Collect 10,000 shock debuffs" : "Sammle 10.000 Schock-Debuffs");
                checkAndNotifyAchievement(key, 50000, isEn ? "Thor Survivor I ⚡" : "Thor-Überlebender I ⚡", isEn ? "Collect 50,000 shock debuffs" : "Sammle 50.000 Schock-Debuffs");
                checkAndNotifyAchievement(key, 100000, isEn ? "Thor Survivor II ⚡" : "Thor-Überlebender II ⚡", isEn ? "Collect 100,000 shock debuffs" : "Sammle 100.000 Schock-Debuffs");
                break;

            case "total_debuff_no_score":
                checkAndNotifyAchievement(key, 1, isEn ? "Zero Round I ❌" : "Nullrunde I ❌", isEn ? "Collect 1 no-score debuff" : "Sammle ein Keine-Punkte-Debuff");
                checkAndNotifyAchievement(key, 5, isEn ? "Zero Round II ❌" : "Nullrunde II ❌", isEn ? "Collect 5 no-score debuffs" : "Sammle 5 Keine-Punkte-Debuffs");
                checkAndNotifyAchievement(key, 10, isEn ? "Zero Round III ❌" : "Nullrunde III ❌", isEn ? "Collect 10 no-score debuffs" : "Sammle 10 Keine-Punkte-Debuffs");
                checkAndNotifyAchievement(key, 50, isEn ? "Unlucky One I ❌" : "Pechvogel I ❌", isEn ? "Collect 50 no-score debuffs" : "Sammle 50 Keine-Punkte-Debuffs");
                checkAndNotifyAchievement(key, 100, isEn ? "Unlucky One II ❌" : "Pechvogel II ❌", isEn ? "Collect 100 no-score debuffs" : "Sammle 100 Keine-Punkte-Debuffs");
                checkAndNotifyAchievement(key, 500, isEn ? "Stoic I ❌" : "Stoiker I ❌", isEn ? "Collect 500 no-score debuffs" : "Sammle 500 Keine-Punkte-Debuffs");
                checkAndNotifyAchievement(key, 1000, isEn ? "Stoic II ❌" : "Stoiker II ❌", isEn ? "Collect 1,000 no-score debuffs" : "Sammle 1.000 Keine-Punkte-Debuffs");
                checkAndNotifyAchievement(key, 5000, isEn ? "Unimpressed ❌" : "Unbeeindruckt ❌", isEn ? "Collect 5,000 no-score debuffs" : "Sammle 5.000 Keine-Punkte-Debuffs");
                checkAndNotifyAchievement(key, 10000, isEn ? "Iron Will ❌" : "Eiserner Wille ❌", isEn ? "Collect 10,000 no-score debuffs" : "Sammle 10.000 Keine-Punkte-Debuffs");
                checkAndNotifyAchievement(key, 50000, isEn ? "Bad Luck Legend I ❌" : "Pech-Legende I ❌", isEn ? "Collect 50,000 no-score debuffs" : "Sammle 50.000 Keine-Punkte-Debuffs");
                checkAndNotifyAchievement(key, 100000, isEn ? "Bad Luck Legend II ❌" : "Pech-Legende II ❌", isEn ? "Collect 100,000 no-score debuffs" : "Sammle 100.000 Keine-Punkte-Debuffs");
                break;

            case "total_debuff_darkness":
                checkAndNotifyAchievement(key, 1, isEn ? "In the Dark I 🌑" : "Im Dunkeln I 🌑", isEn ? "Collect 1 lights-out debuff" : "Sammle ein Licht-Aus-Debuff");
                checkAndNotifyAchievement(key, 5, isEn ? "In the Dark II 🌑" : "Im Dunkeln II 🌑", isEn ? "Collect 5 lights-out debuffs" : "Sammle 5 Licht-Aus-Debuffs");
                checkAndNotifyAchievement(key, 10, isEn ? "In the Dark III 🌑" : "Im Dunkeln III 🌑", isEn ? "Collect 10 lights-out debuffs" : "Sammle 10 Licht-Aus-Debuffs");
                checkAndNotifyAchievement(key, 50, isEn ? "Night Watchman I 🌑" : "Nachtwächter I 🌑", isEn ? "Collect 50 lights-out debuffs" : "Sammle 50 Licht-Aus-Debuffs");
                checkAndNotifyAchievement(key, 100, isEn ? "Night Watchman II 🌑" : "Nachtwächter II 🌑", isEn ? "Collect 100 lights-out debuffs" : "Sammle 100 Licht-Aus-Debuffs");
                checkAndNotifyAchievement(key, 500, isEn ? "Shadow Runner I 🌑" : "Schattenläufer I 🌑", isEn ? "Collect 500 lights-out debuffs" : "Sammle 500 Licht-Aus-Debuffs");
                checkAndNotifyAchievement(key, 1000, isEn ? "Shadow Runner II 🌑" : "Schattenläufer II 🌑", isEn ? "Collect 1,000 lights-out debuffs" : "Sammle 1.000 Licht-Aus-Debuffs");
                checkAndNotifyAchievement(key, 5000, isEn ? "Darkness Master 🌑" : "Finsternis-Meister 🌑", isEn ? "Collect 5,000 lights-out debuffs" : "Sammle 5.000 Licht-Aus-Debuffs");
                checkAndNotifyAchievement(key, 10000, isEn ? "Night King 🌑" : "Nacht-König 🌑", isEn ? "Collect 10,000 lights-out debuffs" : "Sammle 10.000 Licht-Aus-Debuffs");
                checkAndNotifyAchievement(key, 50000, isEn ? "Darkness God I 🌑" : "Finsternis-Gott I 🌑", isEn ? "Collect 50,000 lights-out debuffs" : "Sammle 50.000 Licht-Aus-Debuffs");
                checkAndNotifyAchievement(key, 100000, isEn ? "Darkness God II 🌑" : "Finsternis-Gott II 🌑", isEn ? "Collect 100,000 lights-out debuffs" : "Sammle 100.000 Licht-Aus-Debuffs");
                break;

            case "total_normal_points":
                checkAndNotifyAchievement(key, 1, isEn ? "Normal Points I 🏆" : "Normal-Punkte I 🏆", isEn ? "Collect 1 point in total in Normal Mode" : "Sammle insgesamt einen Punkt im Normal-Modus");
                checkAndNotifyAchievement(key, 5, isEn ? "Normal Points II 🏆" : "Normal-Punkte II 🏆", isEn ? "Collect 5 points in total in Normal Mode" : "Sammle insgesamt 5 Punkte im Normal-Modus");
                checkAndNotifyAchievement(key, 10, isEn ? "Normal Points III 🏆" : "Normal-Punkte III 🏆", isEn ? "Collect 10 points in total in Normal Mode" : "Sammle insgesamt 10 Punkte im Normal-Modus");
                checkAndNotifyAchievement(key, 50, isEn ? "Normal Points IV 🏆" : "Normal-Punkte IV 🏆", isEn ? "Collect 50 points in total in Normal Mode" : "Sammle insgesamt 50 Punkte im Normal-Modus");
                checkAndNotifyAchievement(key, 100, isEn ? "Normal Collector I 🏆" : "Normal-Sammler I 🏆", isEn ? "Collect 100 points in total in Normal Mode" : "Sammle insgesamt 100 Punkte im Normal-Modus");
                checkAndNotifyAchievement(key, 500, isEn ? "Normal Collector II 🏆" : "Normal-Sammler II 🏆", isEn ? "Collect 500 points in total in Normal Mode" : "Sammle insgesamt 500 Punkte im Normal-Modus");
                checkAndNotifyAchievement(key, 1000, isEn ? "Normal Treasurer I 🏆" : "Normal-Schatzmeister I 🏆", isEn ? "Collect 1,000 points in total in Normal Mode" : "Sammle insgesamt 1.000 Punkte im Normal-Modus");
                checkAndNotifyAchievement(key, 5000, isEn ? "Normal Treasurer II 🏆" : "Normal-Schatzmeister II 🏆", isEn ? "Collect 5,000 points in total in Normal Mode" : "Sammle insgesamt 5.000 Punkte im Normal-Modus");
                checkAndNotifyAchievement(key, 10000, isEn ? "Normal Mogul I 🏆" : "Normal-Mogul I 🏆", isEn ? "Collect 10,000 points in total in Normal Mode" : "Sammle insgesamt 10.000 Punkte im Normal-Modus");
                checkAndNotifyAchievement(key, 50000, isEn ? "Normal Mogul II 🏆" : "Normal-Mogul II 🏆", isEn ? "Collect 50,000 points in total in Normal Mode" : "Sammle insgesamt 50.000 Punkte im Normal-Modus");
                checkAndNotifyAchievement(key, 100000, isEn ? "Normal Legend 🏆" : "Normal-Legende 🏆", isEn ? "Collect 100,000 points in total in Normal Mode" : "Sammle insgesamt 100.000 Punkte im Normal-Modus");
                break;

            case "total_blitz_points":
                checkAndNotifyAchievement(key, 1, isEn ? "Blitz Points I ⚡" : "Blitz-Punkte I ⚡", isEn ? "Collect 1 point in total in Blitz Mode" : "Sammle insgesamt einen Punkt im Blitz-Modus");
                checkAndNotifyAchievement(key, 5, isEn ? "Blitz Points II ⚡" : "Blitz-Punkte II ⚡", isEn ? "Collect 5 points in total in Blitz Mode" : "Sammle insgesamt 5 Punkte im Blitz-Modus");
                checkAndNotifyAchievement(key, 10, isEn ? "Blitz Points III ⚡" : "Blitz-Punkte III ⚡", isEn ? "Collect 10 points in total in Blitz Mode" : "Sammle insgesamt 10 Punkte im Blitz-Modus");
                checkAndNotifyAchievement(key, 50, isEn ? "Blitz Points IV ⚡" : "Blitz-Punkte IV ⚡", isEn ? "Collect 50 points in total in Blitz Mode" : "Sammle insgesamt 50 Punkte im Blitz-Modus");
                checkAndNotifyAchievement(key, 100, isEn ? "Blitz Collector I ⚡" : "Blitz-Sammler I ⚡", isEn ? "Collect 100 points in total in Blitz Mode" : "Sammle insgesamt 100 Punkte im Blitz-Modus");
                checkAndNotifyAchievement(key, 500, isEn ? "Blitz Collector II ⚡" : "Blitz-Sammler II ⚡", isEn ? "Collect 500 points in total in Blitz Mode" : "Sammle insgesamt 500 Punkte im Blitz-Modus");
                checkAndNotifyAchievement(key, 1000, isEn ? "Blitz Treasurer I ⚡" : "Blitz-Schatzmeister I ⚡", isEn ? "Collect 1,000 points in total in Blitz Mode" : "Sammle insgesamt 1.000 Punkte im Blitz-Modus");
                checkAndNotifyAchievement(key, 5000, isEn ? "Blitz Treasurer II ⚡" : "Blitz-Schatzmeister II ⚡", isEn ? "Collect 5,000 points in total in Blitz Mode" : "Sammle insgesamt 5.000 Punkte im Blitz-Modus");
                checkAndNotifyAchievement(key, 10000, isEn ? "Blitz Mogul I ⚡" : "Blitz-Mogul I ⚡", isEn ? "Collect 10,000 points in total in Blitz Mode" : "Sammle insgesamt 10.000 Punkte im Blitz-Modus");
                checkAndNotifyAchievement(key, 50000, isEn ? "Blitz Mogul II ⚡" : "Blitz-Mogul II ⚡", isEn ? "Collect 50,000 points in total in Blitz Mode" : "Sammle insgesamt 50.000 Punkte im Blitz-Modus");
                checkAndNotifyAchievement(key, 100000, isEn ? "Blitz Legend ⚡" : "Blitz-Legende ⚡", isEn ? "Collect 100,000 points in total in Blitz Mode" : "Sammle insgesamt 100.000 Punkte im Blitz-Modus");
                break;

            case "total_endless_points":
                checkAndNotifyAchievement(key, 1, isEn ? "Endless Points I 🏰" : "Endlos-Punkte I 🏰", isEn ? "Collect 1 point in total in Endless Mode" : "Sammle insgesamt einen Punkt im Endlos-Modus");
                checkAndNotifyAchievement(key, 5, isEn ? "Endless Points II 🏰" : "Endlos-Punkte II 🏰", isEn ? "Collect 5 points in total in Endless Mode" : "Sammle insgesamt 5 Punkte im Endlos-Modus");
                checkAndNotifyAchievement(key, 10, isEn ? "Endless Points III 🏰" : "Endlos-Punkte III 🏰", isEn ? "Collect 10 points in total in Endless Mode" : "Sammle insgesamt 10 Punkte im Endlos-Modus");
                checkAndNotifyAchievement(key, 50, isEn ? "Endless Points IV 🏰" : "Endlos-Punkte IV 🏰", isEn ? "Collect 50 points in total in Endless Mode" : "Sammle insgesamt 50 Punkte im Endlos-Modus");
                checkAndNotifyAchievement(key, 100, isEn ? "Endless Collector I 🏰" : "Endlos-Sammler I 🏰", isEn ? "Collect 100 points in total in Endless Mode" : "Sammle insgesamt 100 Punkte im Endlos-Modus");
                checkAndNotifyAchievement(key, 500, isEn ? "Endless Collector II 🏰" : "Endlos-Sammler II 🏰", isEn ? "Collect 500 points in total in Endless Mode" : "Sammle insgesamt 500 Punkte im Endlos-Modus");
                checkAndNotifyAchievement(key, 1000, isEn ? "Endless Treasurer I 🏰" : "Endlos-Schatzmeister I 🏰", isEn ? "Collect 1,000 points in total in Endless Mode" : "Sammle insgesamt 1.000 Punkte im Endlos-Modus");
                checkAndNotifyAchievement(key, 5000, isEn ? "Endless Treasurer II 🏰" : "Endlos-Schatzmeister II 🏰", isEn ? "Collect 5,000 points in total in Endless Mode" : "Sammle insgesamt 5.000 Punkte im Endlos-Modus");
                checkAndNotifyAchievement(key, 10000, isEn ? "Endless Mogul I 🏰" : "Endlos-Mogul I 🏰", isEn ? "Collect 10,000 points in total in Endless Mode" : "Sammle insgesamt 10.000 Punkte im Endlos-Modus");
                checkAndNotifyAchievement(key, 50000, isEn ? "Endless Mogul II 🏰" : "Endlos-Mogul II 🏰", isEn ? "Collect 50,000 points in total in Endless Mode" : "Sammle insgesamt 50.000 Punkte im Endlos-Modus");
                checkAndNotifyAchievement(key, 100000, isEn ? "Endless Legend 🏰" : "Endlos-Legende 🏰", isEn ? "Collect 100,000 points in total in Endless Mode" : "Sammle insgesamt 100.000 Punkte im Endlos-Modus");
                checkAndNotifyAchievement(key, 1000000, isEn ? "Endless Millionaire 🌌" : "Endlos-Millionär 🌌", isEn ? "Collect 1,000,000 total points in Endless Mode" : "Sammle insgesamt 1.000.000 Endlos-Gesamtpunkte");
                checkAndNotifyAchievement(key, 5000000, isEn ? "Endless Multi-Millionaire 🌌" : "Endlos-Multi-Millionär 🌌", isEn ? "Collect 5,000,000 total points in Endless Mode" : "Sammle insgesamt 5.000.000 Endlos-Gesamtpunkte");
                checkAndNotifyAchievement(key, 10000000, isEn ? "Endless Overlord 🌌" : "Endlos-Titan 🌌", isEn ? "Collect 10,000,000 total points in Endless Mode" : "Sammle insgesamt 10.000.000 Endlos-Gesamtpunkte");
                checkAndNotifyAchievement(key, 50000000, isEn ? "Endless Supreme 🌌" : "Endlos-König 🌌", isEn ? "Collect 50,000,000 total points in Endless Mode" : "Sammle insgesamt 50.000.000 Endlos-Gesamtpunkte");
                checkAndNotifyAchievement(key, 100000000, isEn ? "Endless Transcendent 🌌" : "Endlos-Gott 🌌", isEn ? "Collect 100,000,000 total points in Endless Mode" : "Sammle insgesamt 100.000.000 Endlos-Gesamtpunkte");
                break;

            case "endless_max_level":
                checkAndNotifyAchievement(key, 1, isEn ? "Endless Pioneer I ♾️" : "Endlos-Pionier I ♾️", isEn ? "Reach level 1 in Endless Mode" : "Erreiche Level 1 im Endlos-Modus");
                checkAndNotifyAchievement(key, 5, isEn ? "Endless Pioneer II ♾️" : "Endlos-Pionier II ♾️", isEn ? "Reach level 5 in Endless Mode" : "Erreiche Level 5 im Endlos-Modus");
                checkAndNotifyAchievement(key, 10, isEn ? "Endless Explorer I ♾️" : "Endlos-Entdecker I ♾️", isEn ? "Reach level 10 in Endless Mode" : "Erreiche Level 10 im Endlos-Modus");
                checkAndNotifyAchievement(key, 25, isEn ? "Endless Explorer II ♾️" : "Endlos-Entdecker II ♾️", isEn ? "Reach level 25 in Endless Mode" : "Erreiche Level 25 im Endlos-Modus");
                checkAndNotifyAchievement(key, 50, isEn ? "Endless Challenger I ♾️" : "Endlos-Herausforderer I ♾️", isEn ? "Reach level 50 in Endless Mode" : "Erreiche Level 50 im Endlos-Modus");
                checkAndNotifyAchievement(key, 75, isEn ? "Endless Challenger II ♾️" : "Endlos-Herausforderer II ♾️", isEn ? "Reach level 75 in Endless Mode" : "Erreiche Level 75 im Endlos-Modus");
                checkAndNotifyAchievement(key, 100, isEn ? "Endless Master I ♾️" : "Endlos-Meister I ♾️", isEn ? "Reach level 100 in Endless Mode" : "Erreiche Level 100 im Endlos-Modus");
                checkAndNotifyAchievement(key, 250, isEn ? "Endless Master II ♾️" : "Endlos-Meister II ♾️", isEn ? "Reach level 250 in Endless Mode" : "Erreiche Level 250 im Endlos-Modus");
                checkAndNotifyAchievement(key, 500, isEn ? "Endless Legend ♾️" : "Endlos-Legende ♾️", isEn ? "Reach level 500 in Endless Mode" : "Erreiche Level 500 im Endlos-Modus");
                checkAndNotifyAchievement(key, 750, isEn ? "Endless Titan ♾️" : "Endlos-Titan ♾️", isEn ? "Reach level 750 in Endless Mode" : "Erreiche Level 750 im Endlos-Modus");
                checkAndNotifyAchievement(key, 1000, isEn ? "Endless God ♾️" : "Endlos-Gott ♾️", isEn ? "Reach level 1,000 in Endless Mode" : "Erreiche Level 1.000 im Endlos-Modus");
                break;

            case "endless_swipe_max_level":
                checkAndNotifyAchievement(key, 1, isEn ? "Swipe Endless Pioneer I 🌀" : "Endlos-Swipe-Pionier I 🌀", isEn ? "Reach level 1 in Endless Swipe Mode" : "Erreiche Level 1 im Endlos-Swipe-Modus");
                checkAndNotifyAchievement(key, 5, isEn ? "Swipe Endless Pioneer II 🌀" : "Endlos-Swipe-Pionier II 🌀", isEn ? "Reach level 5 in Endless Swipe Mode" : "Erreiche Level 5 im Endlos-Swipe-Modus");
                checkAndNotifyAchievement(key, 10, isEn ? "Swipe Endless Explorer I 🌀" : "Endlos-Swipe-Entdecker I 🌀", isEn ? "Reach level 10 in Endless Swipe Mode" : "Erreiche Level 10 im Endlos-Swipe-Modus");
                checkAndNotifyAchievement(key, 25, isEn ? "Swipe Endless Explorer II 🌀" : "Endlos-Swipe-Entdecker II 🌀", isEn ? "Reach level 25 in Endless Swipe Mode" : "Erreiche Level 25 im Endlos-Swipe-Modus");
                checkAndNotifyAchievement(key, 50, isEn ? "Swipe Endless Challenger I 🌀" : "Endlos-Swipe-Herausforderer I 🌀", isEn ? "Reach level 50 in Endless Swipe Mode" : "Erreiche Level 50 im Endlos-Swipe-Modus");
                checkAndNotifyAchievement(key, 75, isEn ? "Swipe Endless Challenger II 🌀" : "Endlos-Swipe-Herausforderer II 🌀", isEn ? "Reach level 75 in Endless Swipe Mode" : "Erreiche Level 75 im Endlos-Swipe-Modus");
                checkAndNotifyAchievement(key, 100, isEn ? "Swipe Endless Master I 🌀" : "Endlos-Swipe-Meister I 🌀", isEn ? "Reach level 100 in Endless Swipe Mode" : "Erreiche Level 100 im Endlos-Swipe-Modus");
                checkAndNotifyAchievement(key, 250, isEn ? "Swipe Endless Master II 🌀" : "Endlos-Swipe-Meister II 🌀", isEn ? "Reach level 250 in Endless Swipe Mode" : "Erreiche Level 250 im Endlos-Swipe-Modus");
                checkAndNotifyAchievement(key, 500, isEn ? "Swipe Endless Legend 🌀" : "Endlos-Swipe-Legende 🌀", isEn ? "Reach level 500 in Endless Swipe Mode" : "Erreiche Level 500 im Endlos-Swipe-Modus");
                checkAndNotifyAchievement(key, 750, isEn ? "Swipe Endless Titan 🌀" : "Endlos-Swipe-Titan 🌀", isEn ? "Reach level 750 in Endless Swipe Mode" : "Erreiche Level 750 im Endlos-Swipe-Modus");
                checkAndNotifyAchievement(key, 1000, isEn ? "Swipe Endless God 🌀" : "Endlos-Swipe-Gott 🌀", isEn ? "Reach level 1,000 in Endless Swipe Mode" : "Erreiche Level 1.000 im Endlos-Swipe-Modus");
                break;

            case "total_powerup_black_hole":
                checkAndNotifyAchievement(key, 1, isEn ? "Event Horizon 🌌" : "Ereignishorizont 🌌", isEn ? "Collect 1 black hole" : "Sammle ein Schwarzes Loch");
                checkAndNotifyAchievement(key, 5, isEn ? "Gravity Wave 🌌" : "Gravitationswelle 🌌", isEn ? "Collect 5 black holes" : "Sammle 5 Schwarze Löcher");
                checkAndNotifyAchievement(key, 10, isEn ? "Spacetime Curvature 🌌" : "Raumzeit-Krümmung 🌌", isEn ? "Collect 10 black holes" : "Sammle 10 Schwarze Löcher");
                checkAndNotifyAchievement(key, 50, isEn ? "Wormhole 🌌" : "Wurmloch 🌌", isEn ? "Collect 50 black holes" : "Sammle 50 Schwarze Löcher");
                checkAndNotifyAchievement(key, 100, isEn ? "Singularity 🌌" : "Singularität 🌌", isEn ? "Collect 100 black holes" : "Sammle 100 Schwarze Löcher");
                checkAndNotifyAchievement(key, 500, isEn ? "Cosmic Vortex 🌌" : "Kosmischer Wirbel 🌌", isEn ? "Collect 500 black holes" : "Sammle 500 Schwarze Löcher");
                checkAndNotifyAchievement(key, 1000, isEn ? "Supermassive 🌌" : "Supermassereich 🌌", isEn ? "Collect 1,000 black holes" : "Sammle 1.000 Schwarze Löcher");
                checkAndNotifyAchievement(key, 5000, isEn ? "Cosmic Maw 🌌" : "Kosmischer Schlund 🌌", isEn ? "Collect 5,000 black holes" : "Sammle 5.000 Schwarze Löcher");
                checkAndNotifyAchievement(key, 10000, isEn ? "Galaxy Devourer 🌌" : "Galaxien-Verschlinger 🌌", isEn ? "Collect 10,000 black holes" : "Sammle 10.000 Schwarze Löcher");
                checkAndNotifyAchievement(key, 50000, isEn ? "Big Bang Pull 🌌" : "Urknall-Sog 🌌", isEn ? "Collect 50,000 black holes" : "Sammle 50.000 Schwarze Löcher");
                checkAndNotifyAchievement(key, 100000, isEn ? "Master of Dark Matter 🌌" : "Herr der Dunklen Materie 🌌", isEn ? "Collect 100,000 black holes" : "Sammle 100.000 Schwarze Löcher");
                break;

            case "total_powerup_freeze":
                checkAndNotifyAchievement(key, 1, isEn ? "Frost Touch ❄️" : "Frosthauch ❄️", isEn ? "Collect 1 freeze" : "Sammle ein Mückeneinfrierer");
                checkAndNotifyAchievement(key, 5, isEn ? "Ice Crystal ❄️" : "Eiskristall ❄️", isEn ? "Collect 5 freezes" : "Sammle 5 Mückeneinfrierer");
                checkAndNotifyAchievement(key, 10, isEn ? "Cold Wave ❄️" : "Kältewelle ❄️", isEn ? "Collect 10 freezes" : "Sammle 10 Mückeneinfrierer");
                checkAndNotifyAchievement(key, 50, isEn ? "Ice Age ❄️" : "Eiszeit ❄️", isEn ? "Collect 50 freezes" : "Sammle 50 Mückeneinfrierer");
                checkAndNotifyAchievement(key, 100, isEn ? "Frost Master ❄️" : "Frost-Meister ❄️", isEn ? "Collect 100 freezes" : "Sammle 100 Mückeneinfrierer");
                checkAndNotifyAchievement(key, 500, isEn ? "Glacier Storm ❄️" : "Gletschersturm ❄️", isEn ? "Collect 500 freezes" : "Sammle 500 Mückeneinfrierer");
                checkAndNotifyAchievement(key, 1000, isEn ? "Permafrost King ❄️" : "Permafrost-König ❄️", isEn ? "Collect 1,000 freezes" : "Sammle 1.000 Mückeneinfrierer");
                checkAndNotifyAchievement(key, 5000, isEn ? "Arctic Maw ❄️" : "Arktischer Schlund ❄️", isEn ? "Collect 5,000 freezes" : "Sammle 5.000 Mückeneinfrierer");
                checkAndNotifyAchievement(key, 10000, isEn ? "Frost Titan ❄️" : "Frost-Titan ❄️", isEn ? "Collect 10,000 freezes" : "Sammle 10.000 Mückeneinfrierer");
                checkAndNotifyAchievement(key, 50000, isEn ? "Ice God ❄️" : "Eis-Gott ❄️", isEn ? "Collect 50,000 freezes" : "Sammle 50.000 Mückeneinfrierer");
                checkAndNotifyAchievement(key, 100000, isEn ? "Master of Absolute Zero ❄️" : "Herr des Absoluten Nullpunkts ❄️", isEn ? "Collect 100,000 freezes" : "Sammle 100.000 Mückeneinfrierer");
                break;

            case "total_powerup_bomb":
                checkAndNotifyAchievement(key, 1, isEn ? "First Bang 💣" : "Erster Knall 💣", isEn ? "Collect 1 bomb" : "Sammle eine Bombe");
                checkAndNotifyAchievement(key, 5, isEn ? "Small Blast 💣" : "Kleinsprengung 💣", isEn ? "Collect 5 bombs" : "Sammle 5 Bomben");
                checkAndNotifyAchievement(key, 10, isEn ? "Shockwave 💣" : "Druckwelle 💣", isEn ? "Collect 10 bombs" : "Sammle 10 Bomben");
                checkAndNotifyAchievement(key, 50, isEn ? "Detonation 💣" : "Detonation 💣", isEn ? "Collect 50 bombs" : "Sammle 50 Bomben");
                checkAndNotifyAchievement(key, 100, isEn ? "Blast Master 💣" : "Sprengmeister 💣", isEn ? "Collect 100 bombs" : "Sammle 100 Bomben");
                checkAndNotifyAchievement(key, 500, isEn ? "Explosive Force 💣" : "Sprengkraft 💣", isEn ? "Collect 500 bombs" : "Sammle 500 Bomben");
                checkAndNotifyAchievement(key, 1000, isEn ? "Chain Reaction 💣" : "Kettenreaktion 💣", isEn ? "Collect 1,000 bombs" : "Sammle 1.000 Bomben");
                checkAndNotifyAchievement(key, 5000, isEn ? "Megaton 💣" : "Megatonne 💣", isEn ? "Collect 5,000 bombs" : "Sammle 5.000 Bomben");
                checkAndNotifyAchievement(key, 10000, isEn ? "Nuclear Strike 💣" : "Nuklear-Schlag 💣", isEn ? "Collect 10,000 bombs" : "Sammle 10.000 Bomben");
                checkAndNotifyAchievement(key, 50000, isEn ? "Supernova 💣" : "Supernova 💣", isEn ? "Collect 50,000 bombs" : "Sammle 50.000 Bomben");
                checkAndNotifyAchievement(key, 100000, isEn ? "Exterminator Apocalypse 💣" : "Kammerjäger-Apokalypse 💣", isEn ? "Collect 100,000 bombs" : "Sammle 100.000 Bomben");
                break;

            case "total_powerup_magnet":
                checkAndNotifyAchievement(key, 1, isEn ? "Attraction 🧲" : "Anziehungskraft 🧲", isEn ? "Collect 1 magnet" : "Sammle ein Magnet");
                checkAndNotifyAchievement(key, 5, isEn ? "Magnetic Field 🧲" : "Magnetfeld 🧲", isEn ? "Collect 5 magnets" : "Sammle 5 Magnete");
                checkAndNotifyAchievement(key, 10, isEn ? "North Pole 🧲" : "Nordpol 🧲", isEn ? "Collect 10 magnets" : "Sammle 10 Magnete");
                checkAndNotifyAchievement(key, 50, isEn ? "Magnetic Pull 🧲" : "Magnetischer Sog 🧲", isEn ? "Collect 50 magnets" : "Sammle 50 Magnete");
                checkAndNotifyAchievement(key, 100, isEn ? "Electromagnet 🧲" : "Elektromagnet 🧲", isEn ? "Collect 100 magnets" : "Sammle 100 Magnete");
                checkAndNotifyAchievement(key, 500, isEn ? "Neodymium Pull 🧲" : "Neodym-Sog 🧲", isEn ? "Collect 500 magnets" : "Sammle 500 Magnete");
                checkAndNotifyAchievement(key, 1000, isEn ? "Magnet Tycoon 🧲" : "Magnet-Tycoon 🧲", isEn ? "Collect 1,000 magnets" : "Sammle 1.000 Magnete");
                checkAndNotifyAchievement(key, 5000, isEn ? "Gravity Magnet 🧲" : "Gravitations-Magnet 🧲", isEn ? "Collect 5,000 magnets" : "Sammle 5.000 Magnete");
                checkAndNotifyAchievement(key, 10000, isEn ? "Magnet Titan 🧲" : "Magnet-Titan 🧲", isEn ? "Collect 10,000 magnets" : "Sammle 10.000 Magnete");
                checkAndNotifyAchievement(key, 50000, isEn ? "Magnet God 🧲" : "Magnet-Gott 🧲", isEn ? "Collect 50,000 magnets" : "Sammle 50.000 Magnete");
                checkAndNotifyAchievement(key, 100000, isEn ? "Master of Magnetism 🧲" : "Herr des Magnetismus 🧲", isEn ? "Collect 100,000 magnets" : "Sammle 100.000 Magnete");
                break;

            case "total_powerup_chain_lightning":
                checkAndNotifyAchievement(key, 1, isEn ? "Spark ⚡" : "Funke ⚡", isEn ? "Collect 1 chain lightning" : "Sammle ein Kettenblitz");
                checkAndNotifyAchievement(key, 5, isEn ? "Plasma Flash ⚡" : "Plasmablitz ⚡", isEn ? "Collect 5 chain lightnings" : "Sammle 5 Kettenblitze");
                checkAndNotifyAchievement(key, 10, isEn ? "High Voltage ⚡" : "Hochspannung ⚡", isEn ? "Collect 10 chain lightnings" : "Sammle 10 Kettenblitze");
                checkAndNotifyAchievement(key, 50, isEn ? "Thunderstorm ⚡" : "Gewittersturm ⚡", isEn ? "Collect 50 chain lightnings" : "Sammle 50 Kettenblitze");
                checkAndNotifyAchievement(key, 100, isEn ? "Chain Reaction ⚡" : "Kettenreaktion ⚡", isEn ? "Collect 100 chain lightnings" : "Sammle 100 Kettenblitze");
                checkAndNotifyAchievement(key, 500, isEn ? "Lightning Storm ⚡" : "Blitzgewitter ⚡", isEn ? "Collect 500 chain lightnings" : "Sammle 500 Kettenblitze");
                checkAndNotifyAchievement(key, 1000, isEn ? "Plasma Tycoon ⚡" : "Plasmablitz-Tycoon ⚡", isEn ? "Collect 1,000 chain lightnings" : "Sammle 1.000 Kettenblitze");
                checkAndNotifyAchievement(key, 5000, isEn ? "Mega Chain Lightning ⚡" : "Mega-Kettenblitz ⚡", isEn ? "Collect 5,000 chain lightnings" : "Sammle 5.000 Kettenblitze");
                checkAndNotifyAchievement(key, 10000, isEn ? "Lightning Titan ⚡" : "Blitz-Titan ⚡", isEn ? "Collect 10,000 chain lightnings" : "Sammle 10.000 Kettenblitze");
                checkAndNotifyAchievement(key, 50000, isEn ? "Lightning God ⚡" : "Blitz-Gott ⚡", isEn ? "Collect 50,000 chain lightnings" : "Sammle 50.000 Kettenblitze");
                checkAndNotifyAchievement(key, 100000, isEn ? "Master of Electricity ⚡" : "Meister der Elektrizität ⚡", isEn ? "Collect 100,000 chain lightnings" : "Sammle 100.000 Kettenblitze");
                break;
        }
    }

    private void incrementStat(String key) {
        incrementStat(key, getSharedPreferences("StatsPrefs", MODE_PRIVATE).getInt(key, 0) + 1);
    }

    private void checkAndNotifyAchievement(String statKey, int milestone, String title, String desc) {
        SharedPreferences prefs = getSharedPreferences("StatsPrefs", MODE_PRIVATE);
        int currentVal = prefs.getInt(statKey, 0);

        String notifiedKey = "ach_notified_" + statKey + "_" + milestone;
        boolean alreadyNotified = prefs.getBoolean(notifiedKey, false);

        if (currentVal >= milestone && !alreadyNotified) {
            prefs.edit().putBoolean(notifiedKey, true).apply();
            showAchievementPopup(title, desc);
        }
    }

    public void saveTop10Highscore(String scoreKey, int newScore) {
        if (newScore <= 0) {
            return;
        }

        // Highscores dauerhaft speichern (Top-10-Liste)
        SharedPreferences prefs = getSharedPreferences("HighscorePrefs", MODE_PRIVATE);
        String listKey = scoreKey + "_list";

        List<Integer> highscores = new ArrayList<>();
        String savedString = prefs.getString(listKey, "");

        // 1. Gespeicherte Top-10-Liste einlesen
        if (!savedString.isEmpty()) {
            String[] parts = savedString.split(",");
            for (String part : parts) {
                try {
                    highscores.add(Integer.parseInt(part.trim()));
                } catch (NumberFormatException ignored) {
                }
            }
        } else {
            // Migration: Falls noch keine Liste existiert, alten Einzel-Highscore übernehmen (z. B. 50 Pkt.)
            int oldSingleScore = prefs.getInt(scoreKey, 0);
            if (oldSingleScore > 0) {
                highscores.add(oldSingleScore);
            }
        }

        // 2. Neuen Score hinzufügen, absteigend sortieren & auf maximal 10 Einträge kürzen
        highscores.add(newScore);
        Collections.sort(highscores, Collections.reverseOrder());

        if (highscores.size() > 10) {
            highscores = highscores.subList(0, 10);
        }

        // 3. Liste als kommagetrennten String zusammensetzen
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < highscores.size(); i++) {
            sb.append(highscores.get(i));
            if (i < highscores.size() - 1) {
                sb.append(",");
            }
        }

        // 4. In SharedPreferences speichern (inklusive Update des alten Keys für Abwärtskompatibilität)
        prefs.edit()
                .putString(listKey, sb.toString())
                .putInt(scoreKey, highscores.get(0)) // Platz 1 bleibt auch im alten Key erhalten
                .apply();

        // Automatisches Backup im Hintergrund ausführen
        AutoBackupManager.performAutoBackup(this);
    }

    private int getSafeInt(SharedPreferences prefs, String key, int defaultValue) {
        try {
            return prefs.getInt(key, defaultValue);
        } catch (ClassCastException e) {
            try {
                return (int) prefs.getFloat(key, defaultValue);
            } catch (Exception ex) {
                return defaultValue;
            }
        }
    }

    private void updateTimeAndLevelStats() {
        if (currentRunTimeSeconds <= 0) {
            return;
        }

        SharedPreferences prefs = getSharedPreferences("StatsPrefs", MODE_PRIVATE);
        SharedPreferences.Editor editor = prefs.edit();

        // Gesamte Spielzeit aufaddieren
        int totalTime = getSafeInt(prefs, "total_playtime_seconds", 0);
        editor.putInt("total_playtime_seconds", totalTime + (int) currentRunTimeSeconds);

        // Längste Spielzeit einer einzelnen Runde prüfen
        int maxTime = getSafeInt(prefs, "max_playtime_seconds", 0);
        if (currentRunTimeSeconds > maxTime) {
            editor.putInt("max_playtime_seconds", (int) currentRunTimeSeconds);
        }

        // Höchste erreichte Runde prüfen
        int maxLevel = getSafeInt(prefs, "highest_level_reached", 1);
        if (currentLevelNum > maxLevel) {
            editor.putInt("highest_level_reached", currentLevelNum);
        }

        editor.apply(); // Alle Änderungen werden gemeinsam gespeichert

        // Zähler zurücksetzen
        currentRunTimeSeconds = 0;
        runTimeTicks = 0;
    }

    // Formatiert Millisekunden in das Format M:SS
    private String formatTimeMs(int millis) {
        int totalSeconds = millis / 1000;
        int minutes = totalSeconds / 60;
        int seconds = totalSeconds % 60;
        return String.format(Locale.getDefault(), "%d:%02d", minutes, seconds);
    }

    private void animateCatchAndRemove(View view, Runnable onComplete) {
        if (view == null) {
            if (onComplete != null) {
                onComplete.run();
            }
            return;
        }

        SharedPreferences prefs = getSharedPreferences("SettingsPrefs", MODE_PRIVATE);
        if (!prefs.getBoolean("gfx_catch_anim", true)) {
            // Sofortiges Entfernen ohne Ausfaden/Drehen
            if (gamePlayArea != null) {
                gamePlayArea.removeView(view);
            }
            if (onComplete != null) {
                onComplete.run();
            }
            return;
        }

        // weitere Klicks auf dieselbe Mücke sperren
        view.setEnabled(false);
        view.setOnClickListener(null);
        view.setOnTouchListener(null);

        // Fade-Out + Verkleinerung + 360° Drehung in 220 Millisekunden
        view.animate()
                .alpha(0.0f) // Ausfaden
                .scaleX(0.1f) // auf 10% verkleinern
                .scaleY(0.1f)
                .rotationBy(360f) // Um 360 Grad drehen
                .setDuration(220) // 220 Millisekunden
                .withEndAction(() -> {
                    if (gamePlayArea != null) {
                        gamePlayArea.removeView(view); // Nach der Animationsprozess vom Spielfeld löschen
                    }
                    if (onComplete != null) {
                        onComplete.run(); // Punkte & Logik ausführen
                    }
                })
                .start();
    }

    // Sanfte Smooth-Fill-Up Animation für den grünen Level-Fortschrittsbalken
    private void animateProgressLevel(int startProgress, int targetProgress) {
        if (progressLevel == null) {
            return;
        }

        ValueAnimator animator = ValueAnimator.ofInt(startProgress, targetProgress);
        animator.setDuration(350); // 0,35 Sekunden flüssige Auffüllung
        animator.setInterpolator(new DecelerateInterpolator());
        animator.addUpdateListener(animation -> {
            int val = (int) animation.getAnimatedValue();
            if (progressLevel != null) {
                progressLevel.setProgress(val);
            }

            // Prozentzahl live während der Animation mitzählen lassen (0% bis 100%)
            if (tvProgressPercentage != null && targetScore > 0) {
                int percent = (int) Math.min(100, (val * 100L) / targetScore);
                tvProgressPercentage.setText(percent + "%");
            }

        });
        animator.start();
    }

    // Hilfsmethode zum sanften Blenden zwischen Farben (Rot & Weiß)
    public int blendColors(int color1, int color2, float ratio) {
        final float inverseRatio = 1f - ratio;
        float r = (Color.red(color1) * inverseRatio) + (Color.red(color2) * ratio);
        float g = (Color.green(color1) * inverseRatio) + (Color.green(color2) * ratio);
        float b = (Color.blue(color1) * inverseRatio) + (Color.blue(color2) * ratio);
        return Color.rgb((int) r, (int) g, (int) b);
    }

    private void animateScoreZoom() {
        if (tvScore == null) {
            return;
        }
        // Bisherige Animation abbrechen und Reset auf Normalgröße
        tvScore.animate().cancel();
        tvScore.setScaleX(1.0f);
        tvScore.setScaleY(1.0f);

        // Ankerpunkt nach links verschieben (20%), damit der Text nach rechts vergrößert wird und nicht links abgeschnitten wird
        tvScore.setPivotX(tvScore.getWidth() * 0.2f);

        // Phase 1: In 0,25 Sekunden auf 135% vergrößern (Zoom-In)
        tvScore.animate()
                .scaleX(1.35f)
                .scaleY(1.35f)
                .setDuration(250)
                .withEndAction(() -> {
                    // Phase 2: In 250ms wieder auf Normalgröße zurückschrumpfen (Zoom-Out)
                    if (tvScore != null) {
                        tvScore.animate()
                                .scaleX(1.0f)
                                .scaleY(1.0f)
                                .setDuration(250)
                                .start();
                    }
                })
                .start();
    }

    // Hilfs-/Universalmethode für den Button-Klick-Zoom-/Skalierungseffekt
    @SuppressLint("ClickableViewAccessibility")
    private void applyButtonPressEffect(View button) {
        if (button == null) {
            return;
        }
        button.setOnTouchListener((v, event) -> {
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

    public void updateScoreDisplay() {
        if (tvScore != null) {
            SharedPreferences settingsPrefs = getSharedPreferences("SettingsPrefs", MODE_PRIVATE);
            boolean scoreAnimEnabled = settingsPrefs.getBoolean("gfx_score_anim", true);

            if (scoreAnimEnabled) {
                animateScore(displayedScore, currentScore);
            } else {
                displayedScore = currentScore;
                tvScore.setText(getString(R.string.hud_score, currentScore));
                animateScoreZoom();
            }
        }
        if (tvTotalScore != null) {
            SharedPreferences settingsPrefs = getSharedPreferences("SettingsPrefs", MODE_PRIVATE);
            boolean scoreAnimEnabled = settingsPrefs.getBoolean("gfx_score_anim", true);

            if (scoreAnimEnabled) {
                animateTotalScore(displayedTotalScore, totalRunScore);
            } else {
                displayedTotalScore = totalRunScore;
                tvTotalScore.setText(getString(R.string.hud_total, totalRunScore));
            }
        }
        if (tvProgressPercentage != null && targetScore > 0) {
            int percent = (int) Math.min(100, (currentScore * 100L) / targetScore);
            tvProgressPercentage.setText(percent + "%");
        }

        if (progressLevel != null) {
            // Smooth-Fill-Up Animation statt hartem Sprung
            animateProgressLevel(progressLevel.getProgress(), currentScore);
        }
    }

    private void animateScore(int startScore, int targetScore) {
        if (tvScore == null) {
            return;
        }

        if (scoreAnimator != null && scoreAnimator.isRunning()) {
            scoreAnimator.cancel();
        }

        scoreAnimator = ValueAnimator.ofInt(startScore, targetScore);
        scoreAnimator.setDuration(300); // 0,3 Sekunden flüssiger Count-up
        scoreAnimator.setInterpolator(new DecelerateInterpolator());
        scoreAnimator.addUpdateListener(animation -> {
            int val = (int) animation.getAnimatedValue();
            displayedScore = val;
            if (tvScore != null) {
                tvScore.setText(getString(R.string.hud_score, val));
            }
        });
        scoreAnimator.start();
        animateScoreZoom();
    }

    private void animateTotalScore(int startScore, int targetScore) {
        if (tvTotalScore == null) {
            return;
        }

        if (totalScoreAnimator != null && totalScoreAnimator.isRunning()) {
            totalScoreAnimator.cancel();
        }

        totalScoreAnimator = ValueAnimator.ofInt(startScore, targetScore);
        totalScoreAnimator.setDuration(300); // 0,3 Sekunden flüssiger Count-up
        totalScoreAnimator.setInterpolator(new DecelerateInterpolator());
        totalScoreAnimator.addUpdateListener(animation -> {
            int val = (int) animation.getAnimatedValue();
            displayedTotalScore = val;
            if (tvTotalScore != null) {
                tvTotalScore.setText(getString(R.string.hud_total, val));
            }
        });
        totalScoreAnimator.start();
    }

    private void startMultiplierEnergyPulse() {
        if (multiplierEnergyAnimator != null && multiplierEnergyAnimator.isRunning()) {
            return;
        }

        multiplierEnergyAnimator = ValueAnimator.ofFloat(0f, 1f);
        multiplierEnergyAnimator.setDuration(1200); // 1,2 Sekunden pro Puls-Zyklus
        multiplierEnergyAnimator.setRepeatCount(ValueAnimator.INFINITE);
        multiplierEnergyAnimator.setRepeatMode(ValueAnimator.REVERSE);
        multiplierEnergyAnimator.setInterpolator(new android.view.animation.AccelerateDecelerateInterpolator());
        multiplierEnergyAnimator.addUpdateListener(animation -> {
            if (multiplierManager == null || multiplierManager.getTier() <= 1) {
                return;
            }
            float t = (float) animation.getAnimatedValue();
            int tier = multiplierManager.getTier();
            boolean isOver = multiplierManager.isOvercharging();

            // Stufenabhängige Intensität (mehr Skalierung & Mikro-Vibration bei hohen Stufen)
            float maxScale = 1.01f + (tier * 0.005f); // bis 1.06f bei x10
            if (isOver) {
                maxScale = 1.06f;
            }
            float scale = 1.0f + (maxScale - 1.0f) * t;

            if (containerMultiplierDisplay != null && (tvMultiplierDisplay == null || tvMultiplierDisplay.animate().getDuration() <= 0)) {
                containerMultiplierDisplay.setScaleX(scale);
                containerMultiplierDisplay.setScaleY(scale);

                // Subtiles Mikro-Vibrieren (1dp - 2dp)
                float maxJitter = tier >= 8 ? 2.0f : 1.0f;
                float jX = (random.nextFloat() - 0.5f) * maxJitter;
                float jY = (random.nextFloat() - 0.5f) * maxJitter;
                containerMultiplierDisplay.setTranslationX(jX);
                containerMultiplierDisplay.setTranslationY(jY);
            }

            // Dynamischer Leuchtschein (setShadowLayer) auf der TextView
            if (tvMultiplierDisplay != null) {
                int glowColor;
                if (isOver) {
                    float[] hsv = new float[]{(System.currentTimeMillis() % 1500) * (360f / 1500f), 1f, 1f};
                    glowColor = Color.HSVToColor(hsv);
                } else if (tier >= 8) {
                    glowColor = Color.parseColor("#FFD700"); // Gold
                } else if (tier >= 5) {
                    glowColor = Color.parseColor("#FF9800"); // Orange
                } else {
                    glowColor = Color.parseColor("#00E5FF"); // Cyan
                }
                float shadowRadius = 4f + (t * 6f); // 4px bis 10px pulsierender Glow
                tvMultiplierDisplay.setShadowLayer(shadowRadius, 2f, 2f, glowColor);
            }
        });
        multiplierEnergyAnimator.start();
    }

    private void stopMultiplierEnergyPulse() {
        if (multiplierEnergyAnimator != null) {
            multiplierEnergyAnimator.cancel();
            multiplierEnergyAnimator = null;
        }
        if (containerMultiplierDisplay != null) {
            containerMultiplierDisplay.setScaleX(1.0f);
            containerMultiplierDisplay.setScaleY(1.0f);
            containerMultiplierDisplay.setTranslationX(0f);
            containerMultiplierDisplay.setTranslationY(0f);
        }
        if (tvMultiplierDisplay != null) {
            tvMultiplierDisplay.setShadowLayer(3f, 1f, 1f, Color.BLACK);
        }
    }

    private void updateMultiplierHud() {
        if (tvMultiplierDisplay != null && progressMultiplier != null) {
            tvMultiplierDisplay.setText("x" + multiplierManager.getTier());

            if (multiplierLightningDrawable != null) {
                multiplierLightningDrawable.setMultiplierState(multiplierManager.getTier(), multiplierManager.isOvercharging());
            }

            int tier = multiplierManager.getTier();
            if (tier >= 2) {
                startMultiplierEnergyPulse();
            } else {
                stopMultiplierEnergyPulse();
            }

            if (multiplierManager.getTier() >= 10 && multiplierManager.isOvercharging()) {
                progressMultiplier.setMax(10); // 10 Fänge für Überladung in Phase 2
                progressMultiplier.setProgress(multiplierManager.getProgress());

                // Phase 2: Lebendiger Regenbogen-Farbverlauf für den Überladungsring bei x10
                if (multiplierRainbowAnimator == null || !multiplierRainbowAnimator.isRunning()) {
                    float[] hsv = new float[]{0f, 1f, 1f};
                    multiplierRainbowAnimator = ValueAnimator.ofFloat(0f, 360f);
                    multiplierRainbowAnimator.setDuration(2500);
                    multiplierRainbowAnimator.setRepeatCount(ValueAnimator.INFINITE);
                    multiplierRainbowAnimator.setInterpolator(new LinearInterpolator());
                    multiplierRainbowAnimator.addUpdateListener(animation -> {
                        float hue = (float) animation.getAnimatedValue();
                        hsv[0] = hue;
                        int rainbowColor = Color.HSVToColor(hsv);
                        if (progressMultiplier.getProgressDrawable() != null) {
                            progressMultiplier.getProgressDrawable().setColorFilter(new PorterDuffColorFilter(rainbowColor, PorterDuff.Mode.SRC_IN));
                        }
                    });
                    multiplierRainbowAnimator.start();
                }
            } else {
                // Phase 1 (Gold x10) oder Stufen x1-x9: Regenbogen-Filter stoppen & zurücksetzen
                if (multiplierRainbowAnimator != null) {
                    multiplierRainbowAnimator.cancel();
                    multiplierRainbowAnimator = null;
                }
                if (progressMultiplier.getProgressDrawable() != null) {
                    progressMultiplier.getProgressDrawable().clearColorFilter();
                }
                progressMultiplier.setMax(multiplierManager.getMaxProgressForCurrentTier());
                progressMultiplier.setProgress(multiplierManager.getProgress());
            }
        }
    }

    // Partikel-Flug von Trefferposition zum Multiplikator-HUD
    private void animateMultiplierSpark(float startX, float startY, Runnable onArrival) {
        if (mainLayout == null || tvMultiplierDisplay == null) {
            if (onArrival != null) {
                onArrival.run();
            }
            return;
        }

        mainLayout.post(() -> {
            View spark = new View(this);
            spark.setLayoutParams(new ViewGroup.LayoutParams(32, 32));
            spark.setBackgroundResource(android.R.drawable.presence_online);
            spark.setElevation(250f);
            mainLayout.addView(spark);

            spark.setX((gamePlayArea != null ? gamePlayArea.getX() : 0f) + startX);
            spark.setY((gamePlayArea != null ? gamePlayArea.getY() : 0f) + startY);

            int[] hudLoc = new int[2];
            if (progressMultiplier != null) {
                progressMultiplier.getLocationOnScreen(hudLoc);
            } else if (tvMultiplierDisplay != null) {
                tvMultiplierDisplay.getLocationOnScreen(hudLoc);
            }
            int[] mainLoc = new int[2];
            mainLayout.getLocationOnScreen(mainLoc);

            float targetWidth = progressMultiplier != null ? progressMultiplier.getWidth() : 38f;
            float targetHeight = progressMultiplier != null ? progressMultiplier.getHeight() : 38f;

            float targetX = hudLoc[0] - mainLoc[0] + (targetWidth / 2f) - 16f;
            float targetY = hudLoc[1] - mainLoc[1] + (targetHeight / 2f) - 16f;

            spark.animate()
                    .x(targetX)
                    .y(targetY)
                    .scaleX(2.0f)
                    .scaleY(2.0f)
                    .setDuration(350)
                    .withEndAction(() -> {
                        if (mainLayout != null) {
                            mainLayout.removeView(spark);
                        }
                        if (onArrival != null) {
                            onArrival.run();
                        }
                    })
                    .start();
        });
    }

    // Aktualisiert die aktiven Restzeit-Badges im HUD
    private void updateActivePowerUpBadges() {
        if (containerActivePowerUpBadges == null) {
            return;
        }

        containerActivePowerUpBadges.removeAllViews();
        long now = System.currentTimeMillis();

        addTimedBadgeIfActive(R.drawable.verlangsamung_powerup, slowdownEndTimeMs, 5000L, false, now);
        addTimedBadgeIfActive(R.drawable.punkte_powerup, doubleScoreEndTimeMs, 10000L, false, now);
        addTimedBadgeIfActive(R.drawable.schock_debuff, shockEndTimeMs, 5000L, true, now);
        addTimedBadgeIfActive(R.drawable.keine_punkte_debuff, scoreBlockEndTimeMs, 5000L, true, now);
        addTimedBadgeIfActive(R.drawable.licht_aus_debuff, lightsOutEndTimeMs, 3000L, true, now);
        addTimedBadgeIfActive(R.drawable.magnet_powerup, magnetEndTimeMs, 5000L, false, now);
        addTimedBadgeIfActive(R.drawable.blackhole_powerup, blackHoleEndTimeMs, 5000L, false, now);
        addTimedBadgeIfActive(R.drawable.chain_lightning_powerup, chainLightningEndTimeMs, 5000L, false, now);
        addTimedBadgeIfActive(R.drawable.freeze_powerup, freezeEndTimeMs, 5000L, false, now);
    }

    private void addTimedBadgeIfActive(int drawableResId, long endTimeMs, long totalDurationMs, boolean isDebuff, long now) {
        if (endTimeMs > now) {
            long remainingMs = endTimeMs - now;
            if (remainingMs <= 0) {
                return;
            }
            LinearLayout badgeLayout = new LinearLayout(this);
            LinearLayout.LayoutParams badgeParams = new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT);
            badgeParams.setMargins(4,0,4,0);
            badgeLayout.setLayoutParams(badgeParams);
            badgeLayout.setOrientation(LinearLayout.VERTICAL);
            badgeLayout.setGravity(Gravity.CENTER);

            FrameLayout iconFrame = new FrameLayout(this);
            FrameLayout.LayoutParams frameParams = new FrameLayout.LayoutParams(36,36);
            iconFrame.setLayoutParams(frameParams);

            ProgressBar ringProgress = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
            FrameLayout.LayoutParams ringParams = new FrameLayout.LayoutParams(36,36);
            ringProgress.setLayoutParams(ringParams);
            ringProgress.setMax((int) totalDurationMs);
            ringProgress.setProgress((int) remainingMs);
            ringProgress.setIndeterminate(false);
            ringProgress.setProgressDrawable(getResources().getDrawable(R.drawable.circular_progress));

            if (isDebuff) {
                ringProgress.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#FF1744")));
            } else {
                ringProgress.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#FFD700")));
            }
            iconFrame.addView(ringProgress);

            ImageView imageView = new ImageView(this);
            FrameLayout.LayoutParams imgParams = new FrameLayout.LayoutParams(24, 24);
            imgParams.gravity = Gravity.CENTER;
            imageView.setLayoutParams(imgParams);
            imageView.setImageResource(drawableResId);
            iconFrame.addView(imageView);

            badgeLayout.addView(iconFrame);

            TextView tvSeconds = new TextView(this);
            tvSeconds.setLayoutParams(new LinearLayout.LayoutParams(LinearLayout.LayoutParams.WRAP_CONTENT, LinearLayout.LayoutParams.WRAP_CONTENT));
            tvSeconds.setText(String.format(Locale.getDefault(), "%.1fs", remainingMs / 1000f));
            tvSeconds.setTextSize(9f);
            tvSeconds.setTextColor(isDebuff ? Color.parseColor("#FF1744") : Color.parseColor("#FFD700"));
            tvSeconds.setShadowLayer(2f,1f,1f,Color.BLACK);
            badgeLayout.addView(tvSeconds);

            containerActivePowerUpBadges.addView(badgeLayout);
        }
    }

    private void spawnRainbowMosquito() {
        if (isCountdownActive || (isBlitzMode && isBlitzCountdownRunning)) return;
        if (gamePlayArea == null || isGameOver) {
            return;
        }

        ImageView rainbowView = new ImageView(this);
        ConstraintLayout.LayoutParams params = new ConstraintLayout.LayoutParams(110, 110);
        rainbowView.setLayoutParams(params);
        rainbowView.setImageResource(R.drawable.muecke);

        int validWidth = areaWidth > 120 ? areaWidth : 800;
        int validHeight = areaHeight > 120 ? areaHeight : 1200;
        float startX = random.nextInt(Math.max(100, validWidth - 150));
        float startY = random.nextInt(Math.max(100, validHeight - 150));

        rainbowView.setX(startX);
        rainbowView.setY(startY);

        MueckeData data = new MueckeData();
        data.view = rainbowView;
        data.x = startX;
        data.y = startY;
        data.maxLifeTicks = 450; // 7,5 Sekunden Lebensdauer
        data.angleOffset = 90f; // Exakt wie bei normalen Mücken, Panzer, Zickzack & Gold Mücken
        data.isRainbow = true;

        float angle = random.nextFloat() * 2 * (float) Math.PI;
        data.vx = (float) Math.cos(angle) * (baseSpeed * 1.4f);
        data.vy = (float) Math.sin(angle) * (baseSpeed * 1.4f);
        data.rotation = (float) Math.toDegrees(angle) + data.angleOffset; // Sofortige Ausrichtung in Flugrichtung

        // Regenbogen-Farbwechsel-Animation gekoppelt an gfx_wave_animation
        SharedPreferences wavePrefs = getSharedPreferences("SettingsPrefs", MODE_PRIVATE);
        if (wavePrefs.getBoolean("gfx_wave_animation", true)) {
            float[] hsv = new float[]{0f, 1f, 1f};
            ValueAnimator colorAnim = ValueAnimator.ofFloat(0f, 360f);
            colorAnim.setDuration(1500);
            colorAnim.setRepeatCount(ValueAnimator.INFINITE);
            colorAnim.setInterpolator(new LinearInterpolator());
            colorAnim.addUpdateListener(animation -> {
                hsv[0] = (float) animation.getAnimatedValue();
                int color = Color.HSVToColor(hsv);
                rainbowView.setColorFilter(new PorterDuffColorFilter(color, PorterDuff.Mode.SRC_IN));
            });
            colorAnim.start();
            data.colorAnimator = colorAnim;
            Background3DHelper.cancelOnDetach(rainbowView, colorAnim);

            Background3DHelper.applyGlowPulseAnimation(rainbowView);
        }
        if (soundPool != null && soundVolume > 0f) {
            int streamId = soundPool.play(soundRainbowSpawn, soundVolume, soundVolume, 1, 0, 1.0f);
            if (streamId > 0) {
                data.soundStreamId = streamId;
                activeRainbowStreamIds.add(streamId);
            }
        }

        rainbowView.setOnClickListener(v -> {
            if (isGameOver) {
                return;
            }
            float w = rainbowView.getWidth() > 0 ? rainbowView.getWidth() : 110f;
            float h = rainbowView.getHeight() > 0 ? rainbowView.getHeight() : 110f;
            catchMosquitoOrAnt(data, data.x + w / 2f, data.y + h / 2f);
        });

        gamePlayArea.addView(rainbowView);
        activeMosquitos.add(data);
    }

    private void spawnSuperRainbowMosquito() {
        if (isCountdownActive || (isBlitzMode && isBlitzCountdownRunning)) return;
        if (gamePlayArea == null || isGameOver) {
            return;
        }

        ImageView superRainbowView = new ImageView(this);
        ConstraintLayout.LayoutParams params = new ConstraintLayout.LayoutParams(140, 140);
        superRainbowView.setLayoutParams(params);
        superRainbowView.setImageResource(R.drawable.muecke);

        int validWidth = areaWidth > 120 ? areaWidth : 800;
        int validHeight = areaHeight > 120 ? areaHeight : 1200;
        float startX = random.nextInt(Math.max(100, validWidth - 150));
        float startY = random.nextInt(Math.max(100, validHeight - 150));

        superRainbowView.setX(startX);
        superRainbowView.setY(startY);

        MueckeData data = new MueckeData();
        data.view = superRainbowView;
        data.x = startX;
        data.y = startY;
        data.maxLifeTicks = 450; // 7,5 Sekunden Lebensdauer
        data.angleOffset = 90f; // Exakt wie bei normalen Mücken, Panzer, Zickzack & Gold Mücken
        data.isSuperRainbow = true;
        data.isRainbow = true;

        float angle = random.nextFloat() * 2 * (float) Math.PI;
        data.vx = (float) Math.cos(angle) * (baseSpeed * 1.4f);
        data.vy = (float) Math.sin(angle) * (baseSpeed * 1.4f);
        data.rotation = (float) Math.toDegrees(angle) + data.angleOffset; // Sofortige Ausrichtung in Flugrichtung

        // Leuchtender, pulsierender goldener Aura-Rahmen
        GradientDrawable superGlow = new GradientDrawable();
        superGlow.setColor(Color.TRANSPARENT);
        superGlow.setStroke(8, Color.parseColor("#FFD700")); // 8px goldene Aura
        superGlow.setCornerRadius(90f);
        superRainbowView.setBackground(superGlow);
        superRainbowView.setPadding(10,10,10,10);

        SharedPreferences wavePrefs = getSharedPreferences("SettingsPrefs", MODE_PRIVATE);
        boolean waveAnimEnabled = wavePrefs.getBoolean("gfx_wave_animation", true);

        if (waveAnimEnabled) {
            Background3DHelper.applyGlowPulseAnimation(superRainbowView);
        }

        if (soundPool != null && soundVolume > 0f) {
            int streamId = soundPool.play(soundSuperRainbowSpawn, soundVolume, soundVolume, 1, 0, 1.0f);
            if (streamId > 0) {
                data.soundStreamId = streamId;
                activeRainbowStreamIds.add(streamId);
            }
        }

        // Regenbogen-Farbwechsel-Animation gekoppelt an gfx_wave_animation
        if (waveAnimEnabled) {
            float[] hsv = new float[]{0f, 1f, 1f};
            ValueAnimator colorAnim = ValueAnimator.ofFloat(0f, 360f);
            colorAnim.setDuration(1500);
            colorAnim.setRepeatCount(ValueAnimator.INFINITE);
            colorAnim.setInterpolator(new LinearInterpolator());
            colorAnim.addUpdateListener(animation -> {
                hsv[0] = (float) animation.getAnimatedValue();
                int color = Color.HSVToColor(hsv);
                superRainbowView.setColorFilter(new PorterDuffColorFilter(color, PorterDuff.Mode.SRC_IN));
            });
            colorAnim.start();
            data.colorAnimator = colorAnim;
            Background3DHelper.cancelOnDetach(superRainbowView, colorAnim);
        }

        superRainbowView.setOnClickListener(v -> {
            if (isGameOver) {
                return;
            }
            float w = superRainbowView.getWidth() > 0 ? superRainbowView.getWidth() : 110f;
            float h = superRainbowView.getHeight() > 0 ? superRainbowView.getHeight() : 110f;
            catchMosquitoOrAnt(data, data.x + w / 2f, data.y + h / 2f);
        });

        gamePlayArea.addView(superRainbowView);
        activeMosquitos.add(data);
    }

    // Goldene Fade-In / Fade-Out Animation für den Fortschrittsbalken ab 75%
    private void updateProgressLevelGoldenPulse() {
        if (progressLevel == null || targetScore <= 0) {
            return;
        }
        int percent = (int) Math.min(100, (currentScore * 100L) / targetScore);
        if (percent >= 75) {
            // Relativer Forschritt von 75% (0.0) bis 100% (1.0)
            float progressRatio = (percent - 75f) / 25f;
            progressRatio = Math.max(0.0f, Math.min(1.0f, progressRatio));

            // Zyklusdauer wird schneller: von 1,2 Sekunden (bei 75%) runter auf 250ms (bei 100%)
            double cycleTimeMs = 1200.0 - (progressRatio * 950.0);

            // Sinus-Welle für flüssigen Fade-In / Fade-Out Zyklus
            float t = (float) Math.abs(Math.sin((System.currentTimeMillis() * 2.0 * Math.PI) / cycleTimeMs));

            // Sanftes Blenden zwischen Grün (#4CAF50) und Gold (#FFD700)
            int goldColor = blendColors(Color.parseColor("#4CAF50"), Color.parseColor("#FFD700"), t);
            progressLevel.setProgressTintList(ColorStateList.valueOf(goldColor));

            // Sanftes Ein- und Ausfaden der Transparenz (50% bis 100%)
            progressLevel.setAlpha(0.5f + 0.5f * t);
        } else {
            // Unter 75%: Normales Grün und volle Deckkraft
            progressLevel.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#4CAF50")));
            progressLevel.setAlpha(1.0f);
        }
    }

    private ObjectAnimator currentShakeAnimator = null;

    // Bildschirm-Wackeln (Screen Shake mit gestaffelter Intensität je nach Combo)
    public void triggerScreenShake() {
        triggerScreenShake(1.0f);
    }

    public void triggerScreenShake(float customIntensity) {
        if (mainLayout == null) {
            return;
        }

        SharedPreferences settingsPrefs = getSharedPreferences("SettingsPrefs", MODE_PRIVATE);
        if (!settingsPrefs.getBoolean("gfx_camera_shake", true)) {
            return;
        }

        // Unter Combo 10 kein Shake bei normalen Mückentreffern (außer spezieller Impact customIntensity > 1.0f)
        if (comboCount < 10 && customIntensity <= 1.0f) {
            return;
        }

        // Laufenden Shake sofort abbrechen und neu starten, damit Mikro-Shakes nicht blockiert werden
        if (currentShakeAnimator != null && currentShakeAnimator.isRunning()) {
            currentShakeAnimator.cancel();
        }
        mainLayout.animate().cancel();
        mainLayout.setTranslationX(0f);
        mainLayout.setTranslationY(0f);

        float density = getResources().getDisplayMetrics().density;
        float baseDistPx;
        long durationMs;

        if (customIntensity > 1.0f) {
            // Spezieller Impact-Shake (z. B. Boss, Panzer, Großameise, Bomben)
            playSound(soundCameraShake);
            baseDistPx = 16f * density * customIntensity;
            durationMs = 220;
        } else if (comboCount == 10 || comboCount == 30 || comboCount == 50) {
            // Exakter Meilenstein-Shake bei Combo 10, 30 und 50 (kräftig & prägnant)
            float milestoneScale = (comboCount == 50) ? 1.6f : ((comboCount == 30) ? 1.35f : 1.15f);
            baseDistPx = 14f * density * milestoneScale;
            durationMs = 200;
        } else {
            // Dazwischen (Combo 11–29, 31–49, 51+): Leichter, spürbarer Custom-Mikro-Shake (4dp–6dp über ~90ms)
            baseDistPx = 5.0f * density; // ~5dp Dichte-unabhängig
            durationMs = 90;
        }

        currentShakeAnimator = ObjectAnimator.ofFloat(mainLayout, "translationX",
                0f, baseDistPx, -baseDistPx, baseDistPx * 0.5f, -baseDistPx * 0.5f, 0f);
        currentShakeAnimator.setDuration(durationMs);
        currentShakeAnimator.start();
    }

    // Kurz-Vibration (Haptik)
    public void triggerVibration(long durationMs) {
        try {
            SharedPreferences settingsPrefs = getSharedPreferences("SettingsPrefs", MODE_PRIVATE);
            boolean isVibrationEnabled = settingsPrefs.getBoolean("vibration_enabled", true);
            if (!isVibrationEnabled) {
                return; // Vibration ist in den Einstellungen deaktiviert
            }

            Vibrator vibrator = (Vibrator) getSystemService(VIBRATOR_SERVICE);
            if (vibrator != null && vibrator.hasVibrator()) {
                int strengthPercent = settingsPrefs.getInt("vibration_strength", 50);

                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                    // Amplitude zwischen 1 und 255 berechnen
                    int amplitude = Math.max(1, Math.min(255, (int) (255 * (strengthPercent / 100.0f))));
                    vibrator.vibrate(VibrationEffect.createOneShot(durationMs, amplitude));
                } else {
                    long adjustedDuration = Math.max(1, (long) (durationMs * (strengthPercent / 100.0f)));
                    vibrator.vibrate(durationMs);
                }
            }
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Kombinierter Impact-Effekt (Wackeln + Vibration)
    private void triggerImpactEffect() {
        triggerScreenShake(1.5f);
        triggerVibration(100);
    }

    private void triggerChainLightningFrom(MueckeData startMuecke) {
        if (gamePlayArea == null || startMuecke == null) {
            return;
        }

        List<MueckeData> targets = new ArrayList<>();
        List<float[]> pointsList = new ArrayList<>();

        // Unbesuchte Mücken filtern (Ameisen und Großameisen werden komplett ignoriert)
        List<MueckeData> unvisited = new ArrayList<>();
        for (MueckeData m : activeMosquitos) {
            if (m != null && m.view != null && !m.isAnt && !m.isGiantAnt) {
                unvisited.add(m);
            }
        }

        // Koordinaten der zuerst angetippten Mücke (Zentrum des Views)
        float startX = startMuecke.x + (startMuecke.view != null && startMuecke.view.getWidth() > 0 ? startMuecke.view.getWidth() / 2f : 50f);
        float startY = startMuecke.y + (startMuecke.view != null && startMuecke.view.getHeight() > 0 ? startMuecke.view.getHeight() / 2f : 50f);
        pointsList.add(new float[]{startX, startY});

        float currX = startX;
        float currY = startY;

        // Leitende Ketten-Pfadberechnung (Nearest-Neighbor-Kette)
        while (!unvisited.isEmpty()) {
            MueckeData nearest = null;
            float minDistSq = Float.MAX_VALUE;

            for (MueckeData candidate : unvisited) {
                float candX = candidate.x + (candidate.view.getWidth() > 0 ? candidate.view.getWidth() / 2f : 50f);
                float candY = candidate.y + (candidate.view.getHeight() > 0 ? candidate.view.getHeight() / 2f : 50f);
                float dx = candX - currX;
                float dy = candY - currY;
                float distSq = dx * dx + dy * dy;

                if (distSq < minDistSq) {
                    minDistSq = distSq;
                    nearest = candidate;
                }
            }

            if (nearest == null) {
                break;
            }
            unvisited.remove(nearest);
            targets.add(nearest);

            float nearestX = nearest.x + (nearest.view != null && nearest.view.getWidth() > 0 ? nearest.view.getWidth() / 2f : 50f);
            float nearestY = nearest.y + (nearest.view != null && nearest.view.getHeight() > 0 ? nearest.view.getHeight() / 2f : 50f);
            pointsList.add(new float[]{nearestX, nearestY});

            currX = nearestX;
            currY = nearestY;
        }

        if (soundPool != null && soundVolume > 0f) {
            if (chainLightningStreamId != 0) {
                soundPool.stop(chainLightningStreamId);
            }
            chainLightningStreamId = soundPool.play(soundChainLightningActivate, soundVolume, soundVolume, 1, 0, 1.0f);
        }

        long jumpDelayMs = 20; // 20ms Sprung-Verzögerung pro Kettenglied für flüssigen Stromfluss

        // Visuellen Zickzack-Kettenblitz auf dem Canvas-Overlay anzeigen
        SharedPreferences prefs = getSharedPreferences("SettingsPrefs", MODE_PRIVATE);
        boolean showLightningAnim = prefs.getBoolean("gfx_lightning", true) && prefs.getBoolean("gfx_special_powerup_anims", true);

        if (showLightningAnim && pointsList.size() >= 2) {
            ChainLightningOverlayView lightningView = new ChainLightningOverlayView(this, pointsList, jumpDelayMs);
            ConstraintLayout.LayoutParams params = new ConstraintLayout.LayoutParams(ConstraintLayout.LayoutParams.MATCH_PARENT, ConstraintLayout.LayoutParams.MATCH_PARENT);
            lightningView.setLayoutParams(params);
            lightningView.setElevation(30f);
            lightningView.setClickable(false);

            gamePlayArea.addView(lightningView);

            long totalDurationMs = (pointsList.size() - 1) * jumpDelayMs + 300;
            new Handler(Looper.getMainLooper()).postDelayed(() -> {
                if (gamePlayArea != null) {
                    gamePlayArea.removeView(lightningView);
                }
            }, totalDurationMs);

            if (pointsList.size() >= 5) {
                triggerScreenShake(1.25f);
            }
        }

        // Gestaffelte Schadens- und Punkteverarbeitung für alle verketteten Mücken
        for (int i = 0; i < targets.size(); i++) {
            MueckeData m = targets.get(i);
            long delay = (i + 1) * jumpDelayMs;

            chainLightningHandler.postDelayed(() -> {
                if (isGameOver || isPaused || isLevelUpInProgress) return;
                if (m != null && m.view != null) {
                    boolean isCritHit = checkIsCrit();
                    playSound(isCritHit ? soundCriticalHit : soundPopMuecke);

                    m.hp -= 1;
                    if (m.hp <= 0) {
                        handleMosquitoElimination(m, isCritHit);

                        animateCatchAndRemove(m.view, () -> {
                            if (m.debugArrowView != null && gamePlayArea != null) {
                                gamePlayArea.removeView(m.debugArrowView);
                                m.debugArrowView = null;
                            }
                            activeMosquitos.remove(m);
                        });
                    }
                }
            }, delay);
        }
    }

    // Custom View für den gezeichneten Zickzack-Kettenblitz
    private static class ChainLightningOverlayView extends View {
        private final Paint outerGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint innerCorePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint sparkGlowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint sparkCorePaint = new Paint(Paint.ANTI_ALIAS_FLAG);


        private final List<float[]> chainPoints = new ArrayList<>();
        private final long startTime = System.currentTimeMillis();
        private final long jumpDelayMs;
        private static final long SEGMENT_LIFETIME_MS = 240; // Lebensdauer jedes Segments in Millisekunden

        private final float density;
        private final float glowWidthPx;
        private final float coreWidthPx;
        private final float sparkRadiusPx;

        public ChainLightningOverlayView(Context context, List<float[]> points, long jumpDelayMs) {
            super(context);
            this.jumpDelayMs = jumpDelayMs;
            if (points != null) {
                this.chainPoints.addAll(points);
            }

            density = getResources().getDisplayMetrics().density;
            glowWidthPx = 8.0f * density; // Ca. 8dp Glow-Breite (#00E5FF)
            coreWidthPx = 2.5f * density; // Ca. 2.5dp Kern-Breite (#FFFFFF)
            sparkRadiusPx = 6.0f * density; // Funkenpunkt-Radius

            // Outer Glow: Cyan (#00E5FF), halbtransparent
            outerGlowPaint.setStyle(Paint.Style.STROKE);
            outerGlowPaint.setStrokeWidth(glowWidthPx);
            outerGlowPaint.setStrokeCap(Paint.Cap.ROUND);
            outerGlowPaint.setStrokeJoin(Paint.Join.ROUND);
            outerGlowPaint.setColor(Color.parseColor("#00E5FF")); // Cyan Schein

            // Inner Core: Strahlendes Weiß (#FFFFFF)
            innerCorePaint.setStyle(Paint.Style.STROKE);
            innerCorePaint.setStrokeWidth(coreWidthPx);
            innerCorePaint.setStrokeCap(Paint.Cap.ROUND);
            innerCorePaint.setStrokeJoin(Paint.Join.ROUND);
            innerCorePaint.setColor(Color.WHITE); // Weißer Kern

            // Funken-Glow
            sparkGlowPaint.setStyle(Paint.Style.FILL);
            sparkGlowPaint.setColor(Color.parseColor("#00E5FF"));

            // Funken-Kern
            sparkGlowPaint.setStyle(Paint.Style.FILL);
            sparkGlowPaint.setColor(Color.WHITE);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);

            long now = System.currentTimeMillis();
            long elapsedTotal = now - startTime;
            int numSegments = chainPoints.size() - 1;
            long totalDurationMs = (numSegments - 1) * jumpDelayMs + SEGMENT_LIFETIME_MS;

            if (elapsedTotal > totalDurationMs) {
                return;
            }

            Random rand = new Random(startTime + elapsedTotal / 25);
            boolean isStillAnimating = false;

            for (int i = 0; i < numSegments; i++) {
                long segmentStartTime = i * jumpDelayMs;
                long segElapsed = elapsedTotal - segmentStartTime;

                // Sprung hat an diesem Glied noch nicht stattgefunden
                if (segElapsed < 0) {
                    continue;
                }

                // Segment ist bereits abgelaufen
                if (segElapsed >= SEGMENT_LIFETIME_MS) {
                    continue;
                }

                isStillAnimating = true;

                // Weicher Fade-Out Verlauf
                float alphaRatio = 1.0f - (segElapsed / (float) SEGMENT_LIFETIME_MS);
                int baseAlpha = (int) (255 * Math.max(0f, Math.min(1f, alphaRatio)));

                float[] p1 = chainPoints.get(i);
                float[] p2 = chainPoints.get(i + 1);

                // Zickzack-Pfad mit 4-6 Jitter-Punkten zeichnen
                drawZigzagLightningSegment(canvas, p1[0], p1[1], p2[0], p2[1], baseAlpha, rand);

                // Funkenpunkt an der Ziel-Mücke (und der Startmücke beim 1. Segment)
                drawSparkAtPoint(canvas, p2[0], p2[1], baseAlpha, rand);
                if (i == 0) {
                    drawSparkAtPoint(canvas, p1[0], p1[1], baseAlpha, rand);
                }
            }

            if (isStillAnimating || elapsedTotal <= totalDurationMs) {
                postInvalidateOnAnimation();
            }
        }

        private void drawZigzagLightningSegment(Canvas canvas, float x1, float y1, float x2, float y2, int baseAlpha, Random rand) {
            float dx = x2 - x1;
            float dy = y2 - y1;
            float dist = (float) Math.hypot(dx, dy);
            if (dist <= 0) {
                return;
            }
            float nx = -dy / dist;
            float ny = dx / dist;

            Path path = new Path();
            path.moveTo(x1, y1);

            // 4 bis 6 Zwischenpunkte für echten Zickzack-Look
            int jitterCount = 4 * rand.nextInt(3);
            float maxOffsetPx = 18.0f * density;

            for (int k = 1; k <= jitterCount; k++) {
                float t = k / (float) (jitterCount + 1);
                float px = x1 + dx * t;
                float py = y1 + dy * t;

                float offset = (rand.nextFloat() - 0.5f) * 2.0f * maxOffsetPx; // Jitter-Ausschlag
                px += nx * offset;
                py += ny * offset;

                path.lineTo(px, py);
            }
            path.lineTo(x2, y2);

            // Alpha-Werte setzen: Cyan Glow ist leicht transparent (75%), Kern ist voll deckend
            outerGlowPaint.setAlpha((int) (baseAlpha * 0.75f));
            innerCorePaint.setAlpha(baseAlpha);

            canvas.drawPath(path, outerGlowPaint);
            canvas.drawPath(path, innerCorePaint);
        }

        private void drawSparkAtPoint(Canvas canvas, float x, float y, int baseAlpha, Random rand) {
            sparkGlowPaint.setAlpha((int) (baseAlpha * 0.6f));
            sparkCorePaint.setAlpha(baseAlpha);

            // Funken-Leuchten (Cyan Außenkreis & weißer Innenkern)
            canvas.drawCircle(x, y, sparkRadiusPx * 1.6f, sparkGlowPaint);
            canvas.drawCircle(x, y, sparkRadiusPx * 0.8f, sparkCorePaint);

            // Kurze elektrische Treffer-Funkenstrahlen (3-4 Mini-Spikes)
            int numSparks = 3 + rand.nextInt(2);
            for (int s = 0; s < numSparks; s++) {
                float angle = rand.nextFloat() * (float) (2 * Math.PI);
                float sparkLen = (4.0f + rand.nextFloat() * 8.0f) * density;
                float ex = x + (float) Math.cos(angle) * sparkLen;
                float ey = y + (float) Math.sin(angle) * sparkLen;

                innerCorePaint.setAlpha((int) (baseAlpha * 0.9f));
                canvas.drawLine(x, y, ex, ey, innerCorePaint);
            }
        }
    }

    private void addScore(int points) {
        addScore(points, gamePlayArea != null ? gamePlayArea.getWidth() / 2f : 500f, gamePlayArea != null ? gamePlayArea.getHeight() / 2f : 500f);
    }

    private void addScore(int points, float touchX, float touchY) {
        addScore(points, touchX, touchY, false);
    }

    private void addScore(int points, float touchX, float touchY, boolean isCrit) {
        addScore(points, touchX, touchY, isCrit, true);
    }

    private void addScore(int points, float touchX, float touchY, boolean isCrit, boolean advanceMultiplierProgress) {
        int finalPoints = multiplierManager.applyMultiplier(points);

        if (advanceMultiplierProgress) {
            // Partikeleffekt nun auch bei x10 aktiv, um den Regenbogen-Ring aufzuladen
            animateMultiplierSpark(touchX, touchY, () -> {
                playSound(soundMultiplierProgress);
                int leveledUpTier = multiplierManager.onMosquitoCaught();

                // Prüfen, ob x10 Überladung (10 Fänge) voll ist = Regenbogen-Mücke spawnen
                if (multiplierManager.getTier() >= 10 && multiplierManager.isOverchargeReady()) {
                    spawnRainbowMosquito();
                    showToast("🌈 ÜBERLADUNG! Regenbogen-Mücke gespawnt!", "🌈 OVERCHARGE! Rainbow mosquito spawned!");
                }

                if (leveledUpTier > 1) {
                    if (leveledUpTier == 2) {
                        playSound(soundMultiplierUp2);
                    } else if (leveledUpTier == 3) {
                        playSound(soundMultiplierUp3);
                    } else {
                        playSound(soundMultiplierUp4);
                    }

                    if (tvMultiplierDisplay != null) {
                        tvMultiplierDisplay.animate().cancel();
                        tvMultiplierDisplay.setRotation(0f);
                        tvMultiplierDisplay.setScaleX(1.0f);
                        tvMultiplierDisplay.setScaleY(1.0f);
                        tvMultiplierDisplay.animate().scaleX(1.3f).scaleY(1.3f).setDuration(150).withEndAction(() -> {
                            if (tvMultiplierDisplay != null) {
                                tvMultiplierDisplay.animate().cancel();
                                tvMultiplierDisplay.setScaleX(1.0f);
                                tvMultiplierDisplay.setScaleY(1.0f);
                                tvMultiplierDisplay.setRotation(0f);
                            }
                        }).start();
                    }
                } else if (multiplierManager.getTier() == 1 && multiplierManager.getProgress() == 1) {
                    playSound(soundMultiplierUp1);
                }
                updateMultiplierHud();
            });

            long now = System.currentTimeMillis();
            if (now - lastCatchTimeMs <= 5000) { // 5 Sekunden großzügiges Zeitfenster für Combos
                comboCount++;

                if (comboCount > runHighestCombo) {
                    runHighestCombo = comboCount;
                }

                // Stufen-Sounds beim erstmaligen Erreichen von Combo 10, 30 und 50 abspielen
                if (comboCount >= 50 && lastHyperComboTierReached < 3) {
                    lastHyperComboTierReached = 3;
                    playComboSound(soundHyperCombo3);
                } else if (comboCount >= 30 && lastHyperComboTierReached < 2) {
                    lastHyperComboTierReached = 2;
                    playComboSound(soundHyperCombo2);
                } else if (comboCount >= 10 && lastHyperComboTierReached < 1) {
                    lastHyperComboTierReached = 1;
                    playComboSound(soundHyperCombo1);
                }

                // Combo-Meilenstein-Blitz bei 10x, 20x, usw. auslösen
                triggerComboMilestoneFlash(comboCount);

                // Passenden Combo-Sound abspielen (Stufe 1 bis 5+)
                int comboSound = soundCombo1;
                if (comboCount == 2) {
                    comboSound = soundCombo2;
                } else if (comboCount == 3) {
                    comboSound = soundCombo3;
                } else if (comboCount == 4) {
                    comboSound = soundCombo4;
                } else if (comboCount >= 5) {
                    comboSound = soundCombo5;
                }
                playComboSound(comboSound);

                if (comboCount >= 2) {
                    // Exklusiv im Blitz-Modus unendliche Skalierung, sonst auf max +5 gedeckelt
                    int comboBonus = isBlitzMode ? comboCount : Math.min(5, comboCount);
                    finalPoints += comboBonus;
                    showComboPopup(touchX, touchY, comboCount);
                }
            } else {
                // Wenn zu lange gewartet wurde, vorherige Combo war beendet
                if (comboCount > 1) {
                    playComboSound(soundComboFinished);
                }
                comboCount = 1;
                lastHyperComboTierReached = 0;
            }
            lastCatchTimeMs = now;
        } else {
            showFloatingScorePopup(touchX, touchY, finalPoints, isCrit);
        }

        // 2x Punkte bei kritischem Treffer
        if (isCrit) {
            finalPoints *= 2;
        }

        finalPoints *= scoreMultiplier; // Multipliziert sowohl Basispunkte als auch Combo-Bonus mit dem Punkte-Doppler

        // Hyper-Modus Multiplikator (1.5x bis 5x ab Combo >= 10) anwenden
        float hyperMult = getHyperMultiplier();
        if (hyperMult > 1.0f) {
            finalPoints = Math.round(finalPoints * hyperMult);
        }

        currentScore += finalPoints;
        totalRunScore += finalPoints;
        updateScoreDisplay();

        if (isEndlessMode) {
            SharedPreferences stats = getSharedPreferences("StatsPrefs", MODE_PRIVATE);
            String endlessStatKey = isSwipeMode ? "total_endless_swipe_points" : "total_endless_points";
            int currentMaxEndless = stats.getInt(endlessStatKey, 0);
            if (totalRunScore > currentMaxEndless) {
                stats.edit().putInt(endlessStatKey, totalRunScore).apply();
            }
        }

        // Live-Prüfung für "Neuer Rekord!" während des Spiels
        checkNewHighscoreLive();

        // Mückentreffer-Camera-Shake nur im Hyper-Modus (Combo >= 10) auslösen
        if (comboCount >= 10) {
            triggerScreenShake();
        }

        showFloatingScorePopup(touchX, touchY, finalPoints, true, isCrit);
    }

    private void subScore(int points) {
        subScore(points, gamePlayArea != null ? gamePlayArea.getWidth() / 2f : 500f, gamePlayArea != null ? gamePlayArea.getHeight() / 2f : 500f);
    }

    private void subScore(int points, float touchX, float touchY) {
        comboCount = 0; // Combo durch Ameise/Großameise unterbrochen
        lastCatchTimeMs = 0;
        lastHyperComboTierReached = 0;
        hideHyperBorderEffect(); // Sanftes Ausfaden bei Ameisen-Treffer!

        currentScore = Math.max(0, currentScore - points);
        totalRunScore = Math.max(0, totalRunScore - points);
        updateScoreDisplay();

        showFloatingScorePopup(touchX, touchY, points, false);
    }

    private void showProceduralInkSplash(float centerX, float centerY, int tintColor) {
        if (mainLayout == null) {
            return;
        }

        SharedPreferences prefs = getSharedPreferences("SettingsPrefs", MODE_PRIVATE);
        if (!prefs.getBoolean("gfx_splash_effects", true)) {
            return;
        }

        View splashView = new View(this) {
            private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            private final List<float[]> blobs = new ArrayList<>();
            private final List<float[]> droplets = new ArrayList<>();

            {
                paint.setColor(tintColor);
                paint.setStyle(Paint.Style.FILL);

                // Zufällige Blobs im Zentrum für eine unregelmäßige Fleckenform
                int blobCount = 5 + random.nextInt(4);
                for (int i = 0; i < blobCount; i++) {
                    float bx = 80f + (random.nextFloat() - 0.5f) * 40f;
                    float by = 80f + (random.nextFloat() - 0.5f) * 40f;
                    float br = 15f + random.nextInt(18);
                    blobs.add(new float[]{bx, by, br});
                }

                // Kleine Satelliten-Tröpfchen (Spritzer im Kreis)
                int dropCount = 10 + random.nextInt(8);
                for (int i = 0; i < dropCount; i++) {
                    double angle = random.nextDouble() * 2 * Math.PI;
                    float dist = 30f + random.nextInt(50);
                    float dx = (float) (Math.cos(angle) * dist);
                    float dy = (float) (Math.sin(angle) * dist);
                    float dr = 2f + random.nextInt(5);
                    droplets.add(new float[]{dx, dy, dr});
                }
            }

            @Override
            protected void onDraw(Canvas canvas) {
                super.onDraw(canvas);

                // Zentraler Hauptklecks
                paint.setAlpha(230);
                canvas.drawCircle(80f, 80f, 22f, paint);

                // Unregelmäßige Blobs zeichnen
                for (float[] blob : blobs) {
                    canvas.drawCircle(blob[0], blob[1], blob[2], paint);
                }

                // Spritzer-Tröpfchen zeichnen
                for (float[] drop : droplets) {
                    canvas.drawCircle(drop[0], drop[1], drop[2], paint);
                }
            }
        };

        int size = 160; // 160x160px Canvas-Fläche für den Splatter
        ConstraintLayout.LayoutParams params = new ConstraintLayout.LayoutParams(size, size);
        splashView.setLayoutParams(params);

        // Positionieren des Splatters in der Mitte
        splashView.setPivotX(size / 2f);
        splashView.setPivotY(size / 2f);

        splashView.setX(centerX - size / 2f);
        splashView.setY(centerY - size / 2f);
        splashView.setAlpha(1.0f);
        splashView.setScaleX(0.2f);
        splashView.setScaleY(0.2f);
        splashView.setRotation(random.nextInt(360)); // Zufällige Drehung bei jedem Klick
        splashView.setClickable(false);
        splashView.setEnabled(false);

        mainLayout.addView(splashView);

        // Animation: Aufpoppen, leicht nachschwingen und weich verblassen
        splashView.animate()
                .scaleX(1.25f)
                .scaleY(1.25f)
                .alpha(0.0f)
                .setDuration(500) // 500 Millisekunden
                .withEndAction(() -> {
                    if (mainLayout != null) {
                        mainLayout.removeView(splashView);
                    }
                })
                .start();
    }

    private void showAchievementPopup(String achievementTitle, String description) {
        if (mainLayout == null || isGameOver) {
            return;
        }
        SharedPreferences prefs = getSharedPreferences("SettingsPrefs", MODE_PRIVATE);
        if (!prefs.getBoolean("gfx_notifications", true)) {
            return;
        }

        LinearLayout banner = new LinearLayout(this);
        banner.setOrientation(LinearLayout.VERTICAL);
        banner.setPadding(32, 24, 32, 24);

        // Stillvoller goldener Hintergrund mit abgerundeten Ecken
        GradientDrawable bg = new GradientDrawable();
        bg.setColor(Color.parseColor("#FFF8E1")); // Helles Gold
        bg.setStroke(4, Color.parseColor("#FFD700")); // Goldener Rahmen
        bg.setCornerRadius(16f);
        banner.setBackground(bg);

        TextView tvTitle = new TextView(this);
        tvTitle.setText(R.string.achievement_unlocked);
        tvTitle.setTextColor(Color.parseColor("#F57F17")); // Dunkles Gold/Orange
        tvTitle.setTextSize(16f);
        tvTitle.setTypeface(null, Typeface.BOLD);

        TextView tvDesc = new TextView(this);
        tvDesc.setText(achievementTitle + "\n" + description);
        tvDesc.setTextColor(Color.DKGRAY);
        tvDesc.setTextSize(14f);

        banner.addView(tvTitle);
        banner.addView(tvDesc);

        // Oben am Bildschirmrand zentriert platzieren
        ConstraintLayout.LayoutParams params = new ConstraintLayout.LayoutParams(ConstraintLayout.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        params.topToTop = ConstraintLayout.LayoutParams.PARENT_ID;
        params.startToStart = ConstraintLayout.LayoutParams.PARENT_ID;
        params.endToEnd = ConstraintLayout.LayoutParams.PARENT_ID;
        params.setMargins(0, 48, 0, 0);
        banner.setLayoutParams(params);
        banner.setElevation(25f);

        banner.setTranslationY(-350f); // Startet oberhalb des Bildschirms
        mainLayout.addView(banner);

        // Fanfaren-Sound abspielen
        playSound(soundLevelUp);

        // Animation: Von oben nach unten einfliegen (Slide Down)
        banner.animate()
                .translationY(0f)
                .setDuration(400)
                .withEndAction(() -> {
                    // Nach 3 Sekunden automatisch wieder nach oben verschwinden (Slide Up)
                    banner.animate()
                            .translationY(-350f)
                            .setDuration(400)
                            .setStartDelay(3000)
                            .withEndAction(() -> {
                                if (mainLayout != null) {
                                    mainLayout.removeView(banner);
                                }
                            }).start();
                }).start();
    }

    // Zeigt einen Bestätigungsdialog beim Verlessen des laufenden Spiels. Pausiert automatisch das Spiel (Timer & Spielschleife), ohne Dialog direkt ins Hauptmenü zurückkehren
    private void showExitConfirmationDialog() {
        // Falls das Spiel bereits vorbei ist (Game Over), ohne Dialog ins Hauptmenü zurückkehren
        if (isGameOver) {
            returnToMainMenu();
            return;
        }

        // Spiellogik pausieren (hält Timer, Musik & Choreografer-Loop an)
        pauseGame();

        // Sprache ermitteln (Deutsch vs. Englisch)
        boolean isEn = "en".equals(getResources().getConfiguration().locale.getLanguage());

        String title = isEn ? "Leave Game?" : "Spiel verlassen?";
        String message;

        if (isBlitzMode) {
            message = isEn ? "Your current Blitz run will be lost!" : "Dein aktueller Blitz-Lauf geht dabei verloren!";
        } else {
            message = isEn ? "Your current progress will be saved automatically." : "Dein aktueller Spielstand wird automatisch gespeichert.";
        }

        String positiveBtn = isEn ? "Leave" : "Verlassen";
        String negativeBtn = isEn ? "Resume" : "Weiterspielen";

        new AlertDialog.Builder(this)
                .setTitle(title)
                .setMessage(message)
                .setCancelable(false)
                .setPositiveButton(positiveBtn, (dialog, which) -> {
                    returnToMainMenu();
                })
                .setNegativeButton(negativeBtn, (dialog, which) -> {
                    // Dialog wird geschlossen. Das Spiel bleibt im Pause-Menü, sodass der Spieler selbst entscheidet, wann er weiterklickt
                    dialog.dismiss();
                })
                .show();
    }

    // Hilfsmethode
    private void checkNewHighscoreLive() {
        // Endlos-Modi (weder regulär noch live, traditionell noch Swipe) spielen niemals den Highscore-Sound ab
        if (isEndlessMode) {
            return;
        }

        if (hasTriggeredNewHighscore) {
            return;
        }
        // In der allerersten Runde (wenn noch kein Highscore > 0 existiert) während des Spiels NICHT auslösen.
        // Erst ab der 2. Runde (sobald ein echter Highscore > 0 aus einer Vorrunde existiert).
        if (currentPersonalBest <= 0) {
            return;
        }

        int effectiveScore = totalRunScore > 0 ? totalRunScore : currentScore;
        if (effectiveScore > currentPersonalBest) {
            hasTriggeredNewHighscore = true;
            triggerNewHighscoreCelebration();
        }
    }

    private void triggerNewHighscoreCelebration() {
        // Garantierte und sofortige Audiowiedergabe über MediaPlayer als Fallback/Direktstart
        try {
            if (soundVolume > 0f) {
                MediaPlayer mp = MediaPlayer.create(this, R.raw.new_highscore_sound);
                if (mp != null) {
                    mp.setVolume(soundVolume, soundVolume);
                    mp.setOnCompletionListener(MediaPlayer::release);
                    mp.start();
                }
            }
        } catch (Exception e) {
            playSound(soundNewHighscore);
        }

        if (tvNewHighscore != null) {
            tvNewHighscore.setVisibility(View.VISIBLE);
            tvNewHighscore.setAlpha(0f);
            tvNewHighscore.setScaleX(0.5f);
            tvNewHighscore.setScaleY(0.5f);
            tvNewHighscore.animate()
                    .alpha(1f)
                    .scaleX(1.2f)
                    .scaleY(1.2f)
                    .setDuration(300)
                    .withEndAction(() -> {
                        tvNewHighscore.animate()
                                .alpha(0f)
                                .scaleX(1.0f)
                                .scaleY(1.0f)
                                .setStartDelay(1200)
                                .setDuration(400)
                                .withEndAction(() -> tvNewHighscore.setVisibility(View.GONE))
                                .start();
                    })
                    .start();
        }
    }

    private void triggerComboMilestoneFlash(int combo) {
        if (combo > 0 && combo % 10 == 0) {
            // Haptisches Feedback (respektiert die Einstellungen des Spielers)
            triggerVibration(60); // knackiger Impuls
        }

        if (combo >= 10) {
            if (rainbowAnimator == null || !rainbowAnimator.isRunning()) {
                startRainbowAnimation();
            }
        } else {
            stopRainbowAnimation();
        }
    }

    // Hilfsmethode im Startbildschirm zurückzukehren und den Spielstand sauber zu sichern
    private void returnToMainMenu() {
        // Spielstand nur speichern, wenn das Spiel nicht im Game-Over-Zustand ist
        if (!isGameOver) {
            saveProgressIfLoaded();
        }

        Intent intent = new Intent(GameActivity.this, MainActivity.class);
        // schließt alle Zwischen-Aktivitäten (Modus-Auswahl & Schwierigkeitsgrad)
        intent.addFlags(Intent.FLAG_ACTIVITY_CLEAR_TOP | Intent.FLAG_ACTIVITY_SINGLE_TOP);
        startActivity(intent);
        finish();
    }

    @Override
    protected void onResume() {
        super.onResume();
        // Menü-Musik stoppen, falls man aus den Einstellungen zurückkommt
        MenuMusicManager.stopMusic();
        loadSettings(); // Aktualisierte Lautstärken & Einstellungen laden
        applyBackgroundEffectSetting();
    }

    @Override
    protected void onPause() {
        super.onPause();

        // 1. Spiel automatisch in den Pause-Zustand versetzen
        if (!isGameOver) {
            pauseGame();
        }

        // 2. Ingame-Musikstücke pausieren
        if (gameModeMusicPlayer != null && gameModeMusicPlayer.isPlaying()) {
            gameModeMusicPlayer.pause();
        }
        if (backgroundAmbiance != null && backgroundAmbiance.isPlaying()) {
            backgroundAmbiance.pause();
        }

        // 3. Laufende SoundPool-Loops (goldene Mücke, Regenbogen, Schwarzes Loch, Kettenblitz) stoppen
        stopAllSpecialSoundsAndHandlers();

        // 4. Speicherstände sichern
        if (!isGameOver) {
            saveProgressIfLoaded();
        }
        if (containerBossHp != null) {
            containerBossHp.setVisibility(View.GONE);
        }
    }

    @Override
    public void onWindowFocusChanged(boolean hasFocus) {
        super.onWindowFocusChanged(hasFocus);
        if (hasFocus) {
            // Stellt sicher, dass nach Fokusverlust (z.B. nach Wischen oder Dialogen) der Vollbildmodus aktiv bleibt
            UIHelper.enableImmersiveMode(this);
        }
    }

    @Override
    protected void onDestroy() {
        updateTimeAndLevelStats();
        super.onDestroy();

        // Test-Musikstücke freigeben
        if (testMenuPlayer != null) {
            testMenuPlayer.release();
            testMenuPlayer = null;
        }
        if (testNormalPlayer != null) {
            testNormalPlayer.release();
            testNormalPlayer = null;
        }
        if (testBlitzPlayer != null) {
            testBlitzPlayer.release();
            testBlitzPlayer = null;
        }
        if (testEndlessPlayer != null) {
            testEndlessPlayer.release();
            testEndlessPlayer = null;
        }

        // Bestehende Player freigeben
        if (preferenceChangeListener != null) {
            SharedPreferences prefs = getSharedPreferences("SettingsPrefs", MODE_PRIVATE);
            prefs.unregisterOnSharedPreferenceChangeListener(preferenceChangeListener);
        }

        // Zeitleisten-Handler stoppen und Speicher freigeben
        if (musicSeekHandler != null && musicSeekRunnable != null) {
            musicSeekHandler.removeCallbacks(musicSeekRunnable);
        }

        // Alle noch geplanten Aktionen verwerfen, damit nach dem Verlassen nichts mehr startet
        pendingRoundStart = null;
        interruptCountdown();
        borderHandler.removeCallbacksAndMessages(null);
        powerUpHandler.removeCallbacksAndMessages(null);
        chainLightningHandler.removeCallbacksAndMessages(null);
        cancelAllActiveAnimators();

        Choreographer.getInstance().removeFrameCallback(frameCallback);
        if (countDownTimer != null) {
            countDownTimer.cancel();
        }
        if (soundPool != null) {
            soundPool.release();
            soundPool = null;
        }

        // MediaPlayer-Speicher freigeben
        if (gameModeMusicPlayer != null) {
            gameModeMusicPlayer.release();
            gameModeMusicPlayer = null;
        }
        if (backgroundAmbiance != null) {
            if (backgroundAmbiance.isPlaying()) {
                backgroundAmbiance.stop();
            }
            backgroundAmbiance.release();
            backgroundAmbiance = null;
        }
    }

    private static class HitboxDebugOverlayView extends View {
        private final List<MueckeData> mosquitos;
        private final List<PowerUpData> powerUps;
        private final View playArea;
        private final Paint greenPaint = new Paint();
        private final Paint redPaint = new Paint();
        private final Paint yellowPaint = new Paint();

        public HitboxDebugOverlayView(Context context, List<MueckeData> mosquitos, List<PowerUpData> powerUps, View playArea) {
            super(context);
            this.mosquitos = mosquitos;
            this.powerUps = powerUps;
            this.playArea = playArea;

            greenPaint.setColor(Color.GREEN);
            greenPaint.setStyle(Paint.Style.STROKE);
            greenPaint.setStrokeWidth(4f);

            redPaint.setColor(Color.RED);
            redPaint.setStyle(Paint.Style.STROKE);
            redPaint.setStrokeWidth(3f);

            yellowPaint.setColor(Color.YELLOW);
            yellowPaint.setStyle(Paint.Style.STROKE);
            yellowPaint.setStrokeWidth(3f);
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            if (playArea != null) {
                canvas.drawRect(2f, 2f, playArea.getWidth() - 2f, playArea.getHeight() - 2f, greenPaint);
            }
            if (mosquitos != null) {
                for (int i = 0; i < mosquitos.size(); i++) {
                    MueckeData m = mosquitos.get(i);
                    if (m != null && m.view != null && m.view.getVisibility() == View.VISIBLE && m.view.getAlpha() > 0.05f) {
                        float x = m.view.getX() - 14f;
                        float y = m.view.getY() - 14f;
                        float w = (m.view.getWidth() > 0 ? m.view.getWidth() : 100f) + 28f;
                        float h = (m.view.getHeight() > 0 ? m.view.getHeight() : 100f) + 28f;
                        canvas.drawRect(x, y, x + w, y + h, redPaint);
                    }
                }
            }
            if (powerUps != null) {
                for (int i = 0; i < powerUps.size(); i++) {
                    PowerUpData p = powerUps.get(i);
                    if (p != null && p.view != null && p.view.getVisibility() == View.VISIBLE && p.view.getAlpha() > 0.05f) {
                        float x = p.view.getX() - 14f;
                        float y = p.view.getY() - 14f;
                        float w = (p.view.getWidth() > 0 ? p.view.getWidth() : 110f) + 28f;
                        float h = (p.view.getHeight() > 0 ? p.view.getHeight() : 110f) + 28f;
                        canvas.drawRect(x, y, x + w, y + h, yellowPaint);
                    }
                }
            }
        }
    }

    // Public Getter-Methoden für den GameModeManager & die Strategie-Klassen
    public int getCurrentScore() {
        return currentScore;
    }

    public int getTargetScore() {
        return targetScore;
    }

    public int getCurrentLevelNum() {
        return currentLevelNum;
    }

    public MultiplierManager getMultiplierManager() {
        return multiplierManager;
    }

    public int getCurrentLevelAntHits() {
        return currentLevelAntHits;
    }

    public int getTotalRunScore() {
        return totalRunScore;
    }

    public long getTimeLimitInMs() {
        return timeLimitInMs;
    }

    public void setBaseSpeed(float baseSpeed) {
        this.baseSpeed = baseSpeed;
    }

    public void setMaxMosquitos(int maxMosquitos) {
        this.maxMosquitos = maxMosquitos;
    }

    public ProgressBar getProgressTime() {
        return progressTime;
    }

    public TextView getTvTimeDisplay() {
        return tvTimeDisplay;
    }

    public ProgressBar getProgressLevel() {
        return progressLevel;
    }

    public ConstraintLayout getGamePlayArea() {
        return gamePlayArea;
    }

    public List<MueckeData> getActiveMosquitos() {
        return activeMosquitos;
    }

    public List<PowerUpData> getActivePowerUps() {
        return activePowerUps;
    }

    public void setCurrentPersonalBest(int best) {
        this.currentPersonalBest = best;
    }

    public void setHasTriggeredNewHighscore(boolean triggered) {
        this.hasTriggeredNewHighscore = triggered;
    }

    public void setLastFrameTimeNanos(long time) {
        this.lastFrameTimeNanos = time;
    }

    public void setFpsCounter(int fps) {
        this.fpsCounter = fps;
    }

    public Choreographer.FrameCallback getFrameCallback() {
        return frameCallback;
    }

    public void setCurrentScore(int score) {
        this.currentScore = score;
        updateScoreDisplay();
    }

    public void setTotalRunScore(int score) {
        this.totalRunScore = score;
    }

    public void setCurrentLevelAntHits(int hits) {
        this.currentLevelAntHits = hits;
        updateAntsCounterDisplay();
    }

    public boolean isDebugSandbox() {
        return isDebugSandbox;
    }

    public int getMaxMosquitos() {
        return maxMosquitos;
    }

    private String lastAntMsgDe = "";
    private String lastAntMsgEn = "";

    public String getLastAntMsgDe() {
        return lastAntMsgDe;
    }

    public String getLastAntMsgEn() {
        return lastAntMsgEn;
    }

    public void setCurrentLevelNum(int levelNum) {
        this.currentLevelNum = levelNum;
    }

    public void setTargetScore(int targetScore) {
        this.targetScore = targetScore;
    }

    public TextView getTvScore() {
        return tvScore;
    }

    public boolean isEndlessMode() {
        return isEndlessMode;
    }

    public float getBaseSpeed() {
        return baseSpeed;
    }

    public void setLastWarningSecond(int sec) {
        this.lastWarningSecond = sec;
    }

    public int getLastWarningSecond() {
        return lastWarningSecond;
    }

    public void setTimeLimitInMs(long time) {
        this.timeLimitInMs = time;
    }

    public boolean isTimeFrozen() {
        return isTimeFrozen;
    }

    public boolean isGameOver() {
        return isGameOver;
    }

    public SoundPool getSoundPool() {
        return soundPool;
    }

    public float getSoundVolume() {
        return soundVolume;
    }

    public int getSoundCountdownTick() {
        return soundCountdownTick;
    }

    public void setCountDownTimer(CountDownTimer timer) {
        // Alten Timer immer stoppen, damit nie zwei Timer gleichzeitig laufen
        if (this.countDownTimer != null && this.countDownTimer != timer) {
            this.countDownTimer.cancel();
        }
        this.countDownTimer = timer;
    }

    public CountDownTimer getCountDownTimer() {
        return countDownTimer;
    }

    public float getHyperMultiplier() {
        if (comboCount >= 50) {
            return 5.0f;
        }
        if (comboCount >= 40) {
            return 4.0f;
        }
        if (comboCount >= 30) {
            return 3.0f;
        }
        if (comboCount >= 20) {
            return 2.0f;
        }
        if (comboCount >= 10) {
            return 1.5f;
        }
        return 1.0f;
    }

    public boolean isHyperModeActive() {
        return comboCount >= 10;
    }

    private void hideHyperBorderEffect() {
        if (hyperBorderView != null && hyperBorderView.getVisibility() == View.VISIBLE && !isHyperBorderFadingOut) {
            isHyperBorderFadingOut = true;
            hyperBorderView.animate().cancel();
            hyperBorderView.animate()
                    .alpha(0.0f)
                    .setDuration(380)
                    .withEndAction(() -> {
                        if (hyperBorderView != null) {
                            hyperBorderView.setVisibility(View.GONE);
                            isHyperBorderFadingOut = false;
                        }
                    })
                    .start();
        }
    }

    private void updateHyperBorderEffect() {
        SharedPreferences settingsPrefs = getSharedPreferences("SettingsPrefs", MODE_PRIVATE);
        if (!settingsPrefs.getBoolean("gfx_hyper_border", true) || !isHyperModeActive() || isGameOver) {
            hideHyperBorderEffect();
            return;
        }

        if (hyperBorderView == null && mainLayout != null) {
            hyperBorderView = new HyperVignetteBorderView(this);
            ConstraintLayout.LayoutParams params = new ConstraintLayout.LayoutParams(
                    ConstraintLayout.LayoutParams.MATCH_PARENT,
                    ConstraintLayout.LayoutParams.MATCH_PARENT
            );
            hyperBorderView.setLayoutParams(params);
            hyperBorderView.setElevation(15f);
            hyperBorderView.setClickable(false);
            hyperBorderView.setFocusable(false);
            mainLayout.addView(hyperBorderView);
        }

        if (hyperBorderView != null) {
            if (isHyperBorderFadingOut || hyperBorderView.getVisibility() != View.VISIBLE) {
                hyperBorderView.animate().cancel();
                isHyperBorderFadingOut = false;
                hyperBorderView.setVisibility(View.VISIBLE);
            }

            float mult = getHyperMultiplier();
            int borderColor;
            float borderWidthDp;

            if (mult >= 5.0f) {
                borderColor = Color.parseColor("#FF0066");
                borderWidthDp = 95f;
            } else if (mult >= 3.0f) {
                borderColor = Color.parseColor("#FF2200");
                borderWidthDp = 85f;
            } else if (mult >= 2.0f) {
                borderColor = Color.parseColor("#FF5500");
                borderWidthDp = 60f;
            } else {
                borderColor = Color.parseColor("#FFD700");
                borderWidthDp = 35f;
            }

            hyperBorderView.setGlowStyle(borderColor, borderWidthDp);

            double cycleTimeMs = comboCount >= 50 ? 500.0 : 800.0;
            float targetAlpha = 0.4f + 0.5f * (float) Math.abs(Math.sin(System.currentTimeMillis() / (cycleTimeMs / (2.0 * Math.PI))));
            hyperBorderView.setAlpha(targetAlpha);
        }
    }

    private void spawnHyperSparkParticles(float centerX, float centerY, float multiplier) {
        if (gamePlayArea == null) return;
        SharedPreferences prefs = getSharedPreferences("SettingsPrefs", MODE_PRIVATE);
        if (!prefs.getBoolean("gfx_lightning", true)) {
            return;
        }

        int numParticles = (int) (6 * multiplier);
        int[] sparkColors = {
                Color.parseColor("#FFD700"),
                Color.parseColor("#FF4500"),
                Color.parseColor("#FFFF00"),
                Color.parseColor("#FF00FF")
        };

        for (int i = 0; i < numParticles; i++) {
            View spark = new View(this);
            int size = (int) (8 + random.nextFloat() * 12);
            ConstraintLayout.LayoutParams params = new ConstraintLayout.LayoutParams(size, size);
            spark.setLayoutParams(params);

            GradientDrawable particleCircle = new GradientDrawable();
            particleCircle.setShape(GradientDrawable.OVAL);
            particleCircle.setColor(sparkColors[random.nextInt(sparkColors.length)]);
            spark.setBackground(particleCircle);

            spark.setX(centerX + (random.nextFloat() - 0.5f) * 60f);
            spark.setY(centerY + (random.nextFloat() - 0.5f) * 60f);
            spark.setClickable(false);

            gamePlayArea.addView(spark);

            float targetX = spark.getX() + (random.nextFloat() - 0.5f) * 180f;
            float targetY = spark.getY() + (random.nextFloat() - 0.5f) * 180f - 40f;

            spark.animate()
                    .x(targetX)
                    .y(targetY)
                    .scaleX(0.1f)
                    .scaleY(0.1f)
                    .alpha(0.0f)
                    .setDuration(400 + random.nextInt(300))
                    .withEndAction(() -> {
                        if (gamePlayArea != null) {
                            gamePlayArea.removeView(spark);
                        }
                    })
                    .start();
        }
    }

    private void spawnBlackHoleVisualEffect() {
        if (gamePlayArea == null) {
            return;
        }

        if (blackHoleView != null) {
            gamePlayArea.removeView(blackHoleView);
        }

        BlackHoleVortexView vortexView = new BlackHoleVortexView(this);
        int size = 500; // Sehr großes Schwarzes Loch (~250dp Durchmesser)
        ConstraintLayout.LayoutParams params = new ConstraintLayout.LayoutParams(size, size);
        vortexView.setLayoutParams(params);

        float centerX = (gamePlayArea.getWidth() > 0 ? gamePlayArea.getWidth() / 2f : 500) - (size / 2f);
        float centerY = (gamePlayArea.getHeight() > 0 ? gamePlayArea.getHeight() / 2f : 500) - (size / 2f);

        vortexView.setX(centerX);
        vortexView.setY(centerY);
        vortexView.setPivotX(size / 2f);
        vortexView.setPivotY(size / 2f);
        vortexView.setScaleX(0.1f);
        vortexView.setScaleY(0.1f);
        vortexView.setAlpha(0.0f);
        vortexView.setClickable(false);
        vortexView.setEnabled(false);

        gamePlayArea.addView(vortexView);
        blackHoleView = vortexView;

        // Sanftes Zoom-In beim Start (400ms)
        vortexView.animate()
                .scaleX(1.0f)
                .scaleY(1.0f)
                .alpha(1.0f)
                .setDuration(400)
                .start();
    }

    private void stopBlackHoleEffect() {
        isBlackHoleActive = false;
        blackHoleDurationTicks = 0f;
        blackHoleEndTimeMs = 0L;

        if (blackHoleStreamId != 0 && soundPool != null) {
            soundPool.stop(blackHoleStreamId);
            blackHoleStreamId = 0;
        }

        // Nach Ablauf des Schwarzen Lochs: Mücken wieder mit normaler Fluggeschwindigkeit versorgen
        for (MueckeData m : activeMosquitos) {
            if (m != null && !m.isAnt && !m.isGiantAnt) {
                float angle = random.nextFloat() * 2 * (float) Math.PI;
                float speed = baseSpeed;
                if (m.goldenVariant > 0) speed *= 1.5f;
                else if (m.isZigZag) speed *= 1.3f;

                m.vx = (float) Math.cos(angle) * speed;
                m.vy = (float) Math.sin(angle) * speed;

                if (m.view != null) {
                    m.view.setScaleX(1.0f);
                    m.view.setScaleY(1.0f);
                }
            }
        }

        if (blackHoleView != null && gamePlayArea != null) {
            View viewToRemove = blackHoleView;
            blackHoleView = null;
            // Sanftes Zoom-Out am Ende (350ms)
            viewToRemove.animate()
                    .scaleX(0.1f)
                    .scaleY(0.1f)
                    .alpha(0.0f)
                    .setDuration(350)
                    .withEndAction(() -> {
                        if (gamePlayArea != null) {
                            gamePlayArea.removeView(viewToRemove);
                        }
                    })
                    .start();
        }

        // Sofortiges Nachspawnen: Spielfeld ohne Verzögerung sofort wieder auffüllen
        if (!isDebugSandbox && !isGameOver && gamePlayArea != null && !isFreezeActive) {
            int needed = Math.max(0, maxMosquitos - activeMosquitos.size());
            for (int i = 0; i < needed; i++) {
                spawnMuecke();
            }
        }
    }

    private void spawnSnowfallVisualEffect() {
        if (gamePlayArea == null) {
            return;
        }

        SharedPreferences prefs = getSharedPreferences("SettingsPrefs", MODE_PRIVATE);
        if (!prefs.getBoolean("gfx_snowfall_effects", true)) {
            return;
        }
        if (snowfallOverlayView != null) {
            gamePlayArea.removeView(snowfallOverlayView);
        }

        SnowfallOverlayView snowView = new SnowfallOverlayView(this);
        ConstraintLayout.LayoutParams params = new ConstraintLayout.LayoutParams(ConstraintLayout.LayoutParams.MATCH_PARENT, ConstraintLayout.LayoutParams.MATCH_PARENT);
        snowView.setLayoutParams(params);
        snowView.setElevation(25f);
        snowView.setClickable(false);
        snowView.setAlpha(0.0f);

        gamePlayArea.addView(snowView);
        snowfallOverlayView = snowView;

        snowView.animate().alpha(1.0f).setDuration(300).start();
    }

    private void stopFreezeEffect() {
        isFreezeActive = false;
        freezeDurationTicks = 0f;

        if (freezeStreamId != 0 && soundPool != null) {
            soundPool.stop(freezeStreamId);
            freezeStreamId = 0;
        }

        // Bewegung für alle lebenden Mücken (außer Ameisen) wiederherstellen
        for (MueckeData m : activeMosquitos) {
            if (m != null && !m.isAnt && !m.isGiantAnt) {
                if (m.vx == 0f && m.vy == 0f) {
                    float angle = random.nextFloat() * 2 * (float) Math.PI;
                    float speed = baseSpeed;
                    if (m.goldenVariant > 0) {
                        speed *= 1.5f;
                    } else if (m.isZigZag) {
                        speed *= 1.3f;
                    }

                    m.vx = (float) Math.cos(angle) * speed;
                    m.vy = (float) Math.sin(angle) * speed;
                }
            }
        }

        if (snowfallOverlayView != null && gamePlayArea != null) {
            View viewToRemove = snowfallOverlayView;
            snowfallOverlayView = null;
            viewToRemove.animate()
                    .alpha(0.0f)
                    .setDuration(300)
                    .withEndAction(() -> {
                        if (gamePlayArea != null) {
                            gamePlayArea.removeView(viewToRemove);
                        }
                    })
                    .start();
        }

        // Sicheres Nachspawnen: Zählende For-Schleife verhindert unendliche Blockaden des UI-Threads
        if (!isDebugSandbox && !isGameOver && gamePlayArea != null && !isBlackHoleActive) {
            int needed = Math.max(0, maxMosquitos - activeMosquitos.size());
            for (int i = 0; i < needed; i++) {
                spawnMuecke();
            }
        }
    }

    // Custom View für fallende Schneeflocken & Eisrand
    private static class SnowfallOverlayView extends View {
        private static class Snowflake {
            float x, y;
            float radius;
            float speedY;
            float oscillationSpeed;
            float oscillationAmp;
            int alpha;
        }

        private final Paint flakePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint borderPaintTop = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint borderPaintBottom = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint borderPaintLeft = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint borderPaintRight = new Paint(Paint.ANTI_ALIAS_FLAG);

        private final List<Snowflake> snowflakes = new ArrayList<>();
        private final Random rand = new Random();
        private final long startTime = System.currentTimeMillis();
        private int lastW = 0, lastH = 0;

        public SnowfallOverlayView(Context context) {
            super(context);
            flakePaint.setStyle(Paint.Style.FILL);
            flakePaint.setColor(Color.WHITE);
        }

        private void initFlakes(int width, int height) {
            if (width <= 0 || height <= 0 || !snowflakes.isEmpty()) {
                return;
            }
            float density = getResources().getDisplayMetrics().density;
            int numFlakes = 48; // 48 Schneeflocken

            for (int i = 0; i < numFlakes; i++) {
                Snowflake f = new Snowflake();
                f.x = rand.nextFloat() * width;
                f.y = rand.nextFloat() * height;
                f.radius = (2f + rand.nextFloat() * 3f) * density; // 2dp-5dp
                f.speedY = (1.2f + rand.nextFloat() * 2.5f) * density;
                f.oscillationSpeed = 1f + rand.nextFloat() * 2f;
                f.oscillationAmp = (10f + rand.nextFloat() * 15f) * density;
                f.alpha = 130 + rand.nextInt(101); // Alpha 130-230
                snowflakes.add(f);
            }
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            this.lastW = w;
            this.lastH = h;
            initFlakes(w, h);
            updateBorderShaders(w, h);
        }

        private void updateBorderShaders(int w, int h) {
            if (w <= 0 || h <= 0) {
                return;
            }
            float margin = 45f * getResources().getDisplayMetrics().density;
            int iceColor = Color.parseColor("#80DEEA");
            int colorOuter = Color.argb(160, Color.red(iceColor), Color.green(iceColor), Color.blue(iceColor));
            int colorInner = Color.TRANSPARENT;
            int[] colors = {colorOuter, colorInner};
            float[] pos = {0.0f, 1.0f};

            borderPaintTop.setShader(new LinearGradient(0, 0, 0, margin, colors, pos, Shader.TileMode.CLAMP));
            borderPaintBottom.setShader(new LinearGradient(0, h, 0, h - margin, colors, pos, Shader.TileMode.CLAMP));
            borderPaintLeft.setShader(new LinearGradient(0, 0, margin, 0, colors, pos, Shader.TileMode.CLAMP));
            borderPaintRight.setShader(new LinearGradient(w, 0, w - margin, 0, colors, pos, Shader.TileMode.CLAMP));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            if (lastW <= 0 || lastH <= 0) {
                return;
            }
            float margin = 45f * getResources().getDisplayMetrics().density;
            canvas.drawRect(0, 0, lastW, margin, borderPaintTop);
            canvas.drawRect(0, lastH - margin, lastW, lastH, borderPaintBottom);
            canvas.drawRect(0, 0, margin, lastH, borderPaintLeft);
            canvas.drawRect(lastW - margin, 0, lastW, lastH, borderPaintRight);

            long elapsed = System.currentTimeMillis() - startTime;
            float sec = elapsed / 1000f;

            for (Snowflake f : snowflakes) {
                f.y += f.speedY;
                float currentX = f.x + (float) Math.sin(sec * f.oscillationSpeed) * f.oscillationAmp;

                if (f.y > lastH) {
                    f.y = -10f;
                    f.x = rand.nextFloat() * lastW;
                }

                flakePaint.setAlpha(f.alpha);
                canvas.drawCircle(currentX, f.y, f.radius, flakePaint);
            }

            invalidate();
        }
    }

    private static class HyperVignetteBorderView extends View {
        private final Paint topPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint bottomPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint leftPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint rightPaint = new Paint(Paint.ANTI_ALIAS_FLAG);

        private int currentColor = Color.parseColor("#FFD700");
        private float currentBorderWidthDp = 35f;
        private int lastWidth = 0;
        private int lastHeight = 0;

        public HyperVignetteBorderView(Context context) {
            super(context);
        }

        public void setGlowStyle(int color, float borderWidthDp) {
            if (this.currentColor != color || this.currentBorderWidthDp != borderWidthDp) {
                this.currentColor = color;
                this.currentBorderWidthDp = borderWidthDp;
                updateShaders();
                invalidate();
            }
        }

        @Override
        protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            this.lastWidth = w;
            this.lastHeight = h;
            updateShaders();
        }

        private void updateShaders() {
            if (lastWidth <= 0 || lastHeight <= 0) return;

            float margin = currentBorderWidthDp * getResources().getDisplayMetrics().density;

            int r = Color.red(currentColor);
            int g = Color.green(currentColor);
            int b = Color.blue(currentColor);

            int colorOuter = Color.argb((int) (255 * 0.45f), r, g, b);
            int colorMid = Color.argb((int) (255 * 0.15f), r, g, b);
            int colorInner = Color.argb(0, r, g, b);

            int[] colors = {colorOuter, colorMid, colorInner};
            float[] positions = {0.0f, 0.4f, 1.0f};

            topPaint.setShader(new LinearGradient(0, 0, 0, margin, colors, positions, Shader.TileMode.CLAMP));
            bottomPaint.setShader(new LinearGradient(0, lastHeight, 0, lastHeight - margin, colors, positions, Shader.TileMode.CLAMP));
            leftPaint.setShader(new LinearGradient(0, 0, margin, 0, colors, positions, Shader.TileMode.CLAMP));
            rightPaint.setShader(new LinearGradient(lastWidth, 0, lastWidth - margin, 0, colors, positions, Shader.TileMode.CLAMP));
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            if (lastWidth <= 0 || lastHeight <= 0) return;

            float margin = currentBorderWidthDp * getResources().getDisplayMetrics().density;

            canvas.drawRect(0, 0, lastWidth, margin, topPaint);
            canvas.drawRect(0, lastHeight - margin, lastWidth, lastHeight, bottomPaint);
            canvas.drawRect(0, 0, margin, lastHeight, leftPaint);
            canvas.drawRect(lastWidth - margin, 0, lastWidth, lastHeight, rightPaint);
        }
    }

    private static class BlackHoleVortexView extends View {
        private final Paint corePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint ringPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint particlePaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint glowPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final long startTime = System.currentTimeMillis();

        public BlackHoleVortexView(Context context) {
            super(context);
            corePaint.setStyle(Paint.Style.FILL);
            corePaint.setColor(Color.BLACK);

            ringPaint.setStyle(Paint.Style.STROKE);
            ringPaint.setStrokeWidth(7f);

            particlePaint.setStyle(Paint.Style.FILL);
            particlePaint.setColor(Color.parseColor("#00E5FF")); // Cyan / Blau
        }

        @Override
        protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            int w = getWidth();
            int h = getHeight();
            if (w <= 0 || h <= 0) return;

            float cx = w / 2f;
            float cy = h / 2f;
            float radius = Math.min(cx, cy) * 0.85f; // Großer Ereignishorizont

            SharedPreferences prefs = getContext().getSharedPreferences("SettingsPrefs", Context.MODE_PRIVATE);
            boolean specialAnims = prefs.getBoolean("gfx_special_powerup_anims", true);

            if (!specialAnims) {
                // Statische, ressourcenschonende Darstellung ohne Wirbel-/Partikel-Animation
                canvas.drawCircle(cx, cy, radius * 0.55f, corePaint);
                ringPaint.setStyle(Paint.Style.STROKE);
                ringPaint.setStrokeWidth(7f);
                ringPaint.setColor(Color.parseColor("#00E5FF"));
                canvas.drawCircle(cx, cy, radius, ringPaint);
                return;
            }

            long elapsed = System.currentTimeMillis() - startTime;
            float phase = (elapsed % 1000f) / 1000f; // 0.0 bis 1.0 Schleife

            // 1. Äußeres Leuchten (Radial Gradient)
            float glowRadius = radius * (1.0f + 0.12f * (float) Math.sin(elapsed / 180.0));
            RadialGradient glowGradient = new RadialGradient(cx, cy, glowRadius,
                    new int[]{Color.parseColor("#7C4DFF"), Color.parseColor("#00E5FF"), Color.TRANSPARENT},
                    new float[]{0.3f, 0.7f, 1.0f}, Shader.TileMode.CLAMP);
            glowPaint.setShader(glowGradient);
            canvas.drawCircle(cx, cy, glowRadius, glowPaint);

            // 2. Tiefschwarzer Kern
            canvas.drawCircle(cx, cy, radius * 0.55f, corePaint);

            // 3. Konzentrische, einwärts ziehende Sog-Ringe
            for (int i = 0; i < 3; i++) {
                float ringProgress = (phase + (i / 3.0f)) % 1.0f;
                float ringRadius = radius * 1.8f * (1.0f - ringProgress);
                int alpha = (int) (255 * ringProgress * (1.0f - ringProgress) * 4f);
                alpha = Math.max(0, Math.min(255, alpha));
                ringPaint.setAlpha(alpha);
                ringPaint.setColor(i % 2 == 0 ? Color.parseColor("#00E5FF") : Color.parseColor("#BA68C8"));
                canvas.drawCircle(cx, cy, ringRadius, ringPaint);
            }

            // 4. Wirbelnde Energie-Partikel (Sog-Linien / Spirale)
            int numParticles = 20;
            for (int i = 0; i < numParticles; i++) {
                float angle = (i * (360f / numParticles)) + (elapsed / 4.0f);
                float rad = (float) Math.toRadians(angle);
                float pProgress = ((elapsed + (i * 120L)) % 1100L) / 1100f;
                float currentDist = radius * 1.65f * (1.0f - pProgress);
                float px = cx + (float) Math.cos(rad) * currentDist;
                float py = cy + (float) Math.sin(rad) * currentDist;

                int pAlpha = (int) (255 * pProgress);
                particlePaint.setAlpha(Math.max(0, Math.min(255, pAlpha)));
                canvas.drawCircle(px, py, 4f + (pProgress * 4.5f), particlePaint);
            }

            // Kontinuierliches Redraw für flüssige 60 FPS
            invalidate();
        }
    }

    // Öffentliche Getter für Zustandseingrenzungen
    public boolean isCountdownActive() {
        return isCountdownActive;
    }

    public void setCountdownActive(boolean active) {
        this.isCountdownActive = active;
    }

    public boolean isLevelUpInProgress() {
        return isLevelUpInProgress;
    }

    public boolean isSwipeMode() {
        return isSwipeMode;
    }

    public boolean isPaused() {
        return isPaused;
    }

    public boolean isManualDragDebugEnabled() {
        return isManualDragDebugEnabled;
    }

    public void ensureSwipeTrailOverlay() {
        if (!isSwipeMode || gamePlayArea == null) {
            return;
        }
        if (swipeTrailView == null) {
            swipeTrailView = new SwipeTrailOverlayView(this);
            ConstraintLayout.LayoutParams lp = new ConstraintLayout.LayoutParams(
                    ConstraintLayout.LayoutParams.MATCH_PARENT,
                    ConstraintLayout.LayoutParams.MATCH_PARENT
            );
            swipeTrailView.setLayoutParams(lp);
            swipeTrailView.setElevation(200f);
        }
        if (swipeTrailView.getParent() != gamePlayArea) {
            if (swipeTrailView.getParent() instanceof ViewGroup) {
                ((ViewGroup) swipeTrailView.getParent()).removeView(swipeTrailView);
            }
            gamePlayArea.addView(swipeTrailView);
        }
        swipeTrailView.bringToFront();
    }

    public void removeSwipeTrailOverlay() {
        if (swipeTrailView != null && swipeTrailView.getParent() instanceof ViewGroup) {
            ((ViewGroup) swipeTrailView.getParent()).removeView(swipeTrailView);
        }
        swipeTrailView = null;
    }

    private void catchMosquitoOrAnt(MueckeData data, float localCenterX, float localCenterY) {
        if (isGameOver || data == null || data.view == null || data.isCaught || gamePlayArea == null) {
            return;
        }

        float splashX = gamePlayArea.getX() + localCenterX;
        float splashY = gamePlayArea.getY() + localCenterY;
        showProceduralInkSplash(splashX, splashY, data.isRainbow ? Color.parseColor("#FFD700") : Color.parseColor("#B71C1C"));

        boolean isCritHit = checkIsCrit();
        int damage = isCritHit ? 2 : 1;

        if (data.isBoss) {
            data.hp -= damage;
            updateBossHpDisplay(data); // Aktualisiert den HP-Balken (Rot oder Lila) flüssig

            // Treffer-Sound & Vibration für jeden Wisch- oder Tipp-Treffer
            if (isCritHit) {
                playSound(soundCriticalHit);
                triggerVibration(120);
            } else {
                playSound(soundPopMuecke);
                triggerVibration(60);
            }

            if (data.hp > 0) {
                return; // Solange HP > 0: 0 Punkte, 0 Combos, nur HP-Balken, Sound & Vibration
            } else {
                updateBossHpDisplay(null); // Sobald besiegt, HP-Balken ausblenden
            }
        }

        data.isCaught = true;
        if (data.soundStreamId != 0 && soundPool != null) {
            soundPool.stop(data.soundStreamId);
            activeRainbowStreamIds.remove(data.soundStreamId);
            data.soundStreamId = 0;
        }
        if (data.colorAnimator != null) {
            data.colorAnimator.cancel();
            data.colorAnimator = null;
        }
        if (data.debugArrowView != null) {
            gamePlayArea.removeView(data.debugArrowView);
            data.debugArrowView = null;
        }

        activeMosquitos.remove(data);

        if (isChainLightningActive && !data.isAnt && !data.isGiantAnt) {
            triggerChainLightningFrom(data);
        }

        animateCatchAndRemove(data.view, () -> {
            if (data.isGiantAnt) {
                runGiantAnts++;
                incrementStat("total_giant_ants_caught");
                triggerImpactEffect();
                playSound(soundAnt, 0.65f);
                handleAntHit(3, "💥 Großameise erwischt! -3 Punkte", "💥 Giant ant hit! -3 points", localCenterX, localCenterY);
            } else if (data.isAnt) {
                onAntCaught(localCenterX, localCenterY);
            } else if (data.isSuperRainbow) {
                incrementStat("total_super_rainbow_caught");
                playSound(soundSuperRainbowCollect);
                showToast("🌈 ULTRA-REGENBOGEN-MÜCKE GEFANGEN! +2.500 Punkte!", "🌈 ULTRA RAINBOW MOSQUITO CAUGHT! +2,500 points!");
                showRainbowScorePopup(localCenterX, localCenterY, 2500);
                currentScore += 2500;
                totalRunScore += 2500;
                updateScoreDisplay();
                checkNewHighscoreLive();
            } else if (data.isRainbow) {
                incrementStat("total_rainbow_caught");
                playSound(soundRainbowCollect);
                showToast("\uD83C\uDF08 REGENBOGEN-MÜCKE GEFANGEN! +500 Punkte!", "\uD83C\uDF08 RAINBOW MOSQUITO CAUGHT! +500 points!");
                showRainbowScorePopup(localCenterX, localCenterY, 500);
                currentScore += 500;
                totalRunScore += 500;
                updateScoreDisplay();
                checkNewHighscoreLive();
            } else if (data.isBoss) {
                if (data.isMutatedBoss) {
                    runMutatedBosses++;
                    incrementStat("total_mutated_bosses_defeated");
                }
                onBossDefeated(data.pointsReward > 0 ? data.pointsReward : 20, isCritHit);
            } else if (data.isPanzer) {
                onPanzerMueckeCaught(isCritHit, localCenterX, localCenterY);
            } else if (data.isZigZag) {
                onZigzagMueckeCaught(isCritHit, localCenterX, localCenterY);
            } else if (data.goldenVariant > 0) {
                onGoldenMueckeCaught(data.goldenVariant, isCritHit, localCenterX, localCenterY);
            } else {
                onMueckeCaught(isCritHit, localCenterX, localCenterY, data.isLargeStandard);
            }
        });
    }

    private void collectPowerUp(PowerUpData powerUp, float localCenterX, float localCenterY) {
        if (isGameOver || powerUp == null || powerUp.view == null || powerUp.isCollected || gamePlayArea == null) {
            return;
        }
        powerUp.isCollected = true;

        float splashX = gamePlayArea.getX() + localCenterX;
        float splashY = gamePlayArea.getY() + localCenterY;
        PowerUpType type = PowerUpType.fromId(powerUp.type);
        showProceduralInkSplash(splashX, splashY, type.isDebuff() ? Color.parseColor("#7C4DFF") : Color.parseColor("#FFD700"));

        activePowerUps.remove(powerUp);
        if (powerUp.debugArrowView != null) {
            gamePlayArea.removeView(powerUp.debugArrowView);
            powerUp.debugArrowView = null;
        }
        animateCatchAndRemove(powerUp.view, null);

        if (type == PowerUpType.MYSTERY) {
            runMysteryPowerUps++;
            incrementStat("total_powerup_mystery");
            int maxTypes = isBlitzMode ? GameProbabilities.MYSTERY_POWERUP_MAX_TYPES_BLITZ : GameProbabilities.MYSTERY_POWERUP_MAX_TYPES_NORMAL;
            int randomEffect = 1 + random.nextInt(maxTypes);
            if (randomEffect >= 4 && randomEffect <= 6) {
                playSound(soundDebuff);
            } else {
                playSound(soundPowerUp);
            }
            showToast("❓ Mystery-Power-Up! Zufallseffekt ausgelöst!", "❓ Mystery Power-Up! Random effect triggered!");
            activatePowerUp(randomEffect, localCenterX, localCenterY);
            return;
        }

        if (type == PowerUpType.MAGNET) {
            // Audio-Stream-Start & Tracking erfolgt gezielt in activatePowerUp(11)
        } else if (type == PowerUpType.BOMB) {
            // Audio-Stream-Start & Tracking erfolgt gezielt in activatePowerUp(12)
        } else if (type == PowerUpType.BLACK_HOLE) {
            // Audio-Stream-Start & Tracking erfolgt gezielt in activatePowerUp(13)
        } else if (type == PowerUpType.CHAIN_LIGHTNING) {
            // Audio-Stream-Start & Tracking erfolgt gezielt in activatePowerUp(14)
        } else if (type == PowerUpType.FREEZE) {
            playSound(soundFreezeActivate);
        } else if (type.isDebuff()) {
            playSound(soundDebuff);
        } else {
            playSound(soundPowerUp);
        }

        activatePowerUp(powerUp.type, localCenterX, localCenterY);
    }

    private boolean swiperCaughtAnyThisGesture = false;
    private int swipeMosquitoCatchCountInGesture = 0;
    private float lastSwipePopupX = 500f;
    private float lastSwipePopupY = 500f;
    private final java.util.Set<MueckeData> hitInCurrentSwipe = new java.util.HashSet<>();

    public void onSwipeStart() {
        swiperCaughtAnyThisGesture = false;
        swipeMosquitoCatchCountInGesture = 0;
        hitInCurrentSwipe.clear();
    }

    // Wisch-Bewegung aus der SwipeTrailOverlayView verarbeiten (in gamePlayArea-Koordinaten)
    public void onSwipeMove(float x1, float y1, float x2, float y2) {
        if (isGameOver || isPaused || isCountdownActive || isLevelUpInProgress || gamePlayArea == null) {
            return;
        }
        lastSwipePopupX = x2;
        lastSwipePopupY = y2;

        if (activeMosquitos != null && !activeMosquitos.isEmpty()) {
            for (MueckeData m : new ArrayList<>(activeMosquitos)) {
                if (m == null || m.view == null || m.view.getVisibility() != View.VISIBLE || m.isCaught) {
                    continue;
                }

                long now = System.currentTimeMillis();

                // ✔️ Mücken-Sperre vs. Boss-Wisch-Cooldown (150ms pro Treffer beim Hin- und Herwischen)
                if (m.isBoss) {
                    if (now - m.spawnTimeMs < 150L) {
                        continue;
                    }
                } else {
                    if (hitInCurrentSwipe.contains(m) || now - m.spawnTimeMs < 90L) {
                        continue;
                    }
                }

                float w = m.view.getWidth() > 0 ? m.view.getWidth() : (m.isGiantAnt ? 160f : (m.isAnt ? 120f : (m.isBoss ? 220f : 100f)));
                float h = m.view.getHeight() > 0 ? m.view.getHeight() : (m.isGiantAnt ? 160f : (m.isAnt ? 120f : (m.isBoss ? 220f : 100f)));

                // ✔️ Exakte Live-Bildschirm-Position der View im gamePlayArea
                float mX = (m.view.getX() > 0 ? m.view.getX() : m.x) + w / 2f;
                float mY = (m.view.getY() > 0 ? m.view.getY() : m.y) + h / 2f;
                float radius = Math.max(w, h) / 2f + (m.isBoss ? 30f : 14f); // ✔️ Großzügige Boss-Hitbox

                // ✔️ 360°-Segment-Check erfasst Sprünge in allen Richtungen
                if (intersectLineCircle(x1, y1, x2, y2, mX, mY, radius)) {
                    if (m.isBoss) {
                        m.spawnTimeMs = now; // Cooldown zurücksetzen
                    } else {
                        hitInCurrentSwipe.add(m);
                    }

                    swiperCaughtAnyThisGesture = true;
                    if (!m.isAnt && !m.isGiantAnt) {
                        swipeMosquitoCatchCountInGesture++;
                    }
                    catchMosquitoOrAnt(m, mX, mY);
                    if (isGameOver) {
                        return;
                    }
                }
            }
        }

        // Power-Ups per Swipe einsammeln
        if (activePowerUps != null && !activePowerUps.isEmpty()) {
            for (PowerUpData p : new ArrayList<>(activePowerUps)) {
                if (p == null || p.view == null || p.view.getVisibility() != View.VISIBLE || p.isCollected) {
                    continue;
                }

                float pw = p.view.getWidth() > 0 ? p.view.getWidth() : 110f;
                float ph = p.view.getHeight() > 0 ? p.view.getHeight() : 110f;
                float pX = p.x + pw / 2f;
                float pY = p.y + ph / 2f;
                float radius = Math.max(pw, ph) / 2f + 14f;

                if (intersectLineCircle(x1, y1, x2, y2, pX, pY, radius)) {
                    swiperCaughtAnyThisGesture = true;
                    collectPowerUp(p, pX, pY);
                }
            }
        }
    }

    public void onSwipeUp() {
        hitInCurrentSwipe.clear();

        // Multi-Catch-Kombo-Bonus bei 3 oder mehr gefangenen Mücken in einem einzigen Schwung
        if (isSwipeMode && !isGameOver && !isPaused && !isLevelUpInProgress && swipeMosquitoCatchCountInGesture >= 3) {
            int bonus = swipeMosquitoCatchCountInGesture * 25;
            currentScore += bonus;
            totalRunScore += bonus;
            updateScoreDisplay();
            checkNewHighscoreLive();
            showFloatingScorePopup(lastSwipePopupX, lastSwipePopupY, bonus, true, true);
            showToast(
                    "⚡ MULTI-SWIPE x" + swipeMosquitoCatchCountInGesture + "! +" + bonus + " Bonus!",
                    "⚡ MULTI-SWIPE x" + swipeMosquitoCatchCountInGesture + "! +" + bonus + " Bonus!"
            );
            if (isEndlessMode) {
                SharedPreferences stats = getSharedPreferences("StatsPrefs", MODE_PRIVATE);
                int currentMaxEndlessSwipe = stats.getInt("total_endless_swipe_points", 0);
                if (totalRunScore > currentMaxEndlessSwipe) {
                    stats.edit().putInt("total_endless_swipe_points", totalRunScore).apply();
                }
            }
            if (GameModeManager.getInstance().checkLevelUp(this)) {
                triggerLevelUp();
            }
        }

        // Faire Swipe-Fehlklick-Regel: Nur Finger-Abheben ohne einen einzigen Fang zählt als Fehlklick
        if (!swiperCaughtAnyThisGesture && !isDebugSandbox && isSwipeMode && !isGameOver && !isPaused) {
            boolean droppedTier = multiplierManager.onMissClicked();
            if (droppedTier) {
                playSound(soundMultiplierDown);
                showToast("❌ Swipe-Fehlklick! Multiplikator gesunken", "❌ Swipe miss! Multiplier dropped");
            } else {
                playSound(soundMultiplierProgress);
                showToast("❌ Swipe-Fehlklick! Fortschritt verloren", "❌ Swipe miss! Progress lost");
            }
            updateMultiplierHud();

            resetCombo();
        }
        swiperCaughtAnyThisGesture = false;
        swipeMosquitoCatchCountInGesture = 0;
    }

    public boolean intersectLineCircle(float x1, float y1, float x2, float y2, float cx, float cy, float r) {
        float dx = x2 - x1;
        float dy = y2 - y1;
        float len = (float) Math.hypot(dx, dy);
        if (len == 0) {
            return Math.hypot(cx - x1, cy - y1) <= r;
        }
        float u = ((cx - x1) * dx + (cy - y1) * dy) / (len * len);
        u = Math.max(0f, Math.min(1f, u));
        float nearestX = x1 + u * dx;
        float nearestY = y1 + u * dy;
        return Math.hypot(cx - nearestX, cy - nearestY) <= r;
    }
}

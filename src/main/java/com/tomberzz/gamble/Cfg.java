package com.tomberzz.gamble;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

/** All settings. Every public field is saved to config/tomberzzgamble.json. */
public final class Cfg {
    public static Cfg I = new Cfg();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    // ---- detection
    public String sidebarRegex = "(?i)(?:money|balance|bal)\\D{0,8}\\$?\\s*([\\d,]*\\.?\\d+)\\s*([kmbt]?)";
    public String paidRegex = "^([.\\w]{1,32}) paid you \\$\\s?([\\d,]*\\.?\\d+)\\s?([KkMmBbTt]?)\\s*$";
    public String sentRegex = "^You paid ([.\\w]{1,32}) \\$\\s?([\\d,]*\\.?\\d+)\\s?([KkMmBbTt]?)\\s*$";
    public boolean anyServer = false;

    // ---- settings UI
    public int uiAccent = 0xFFFFC400;
    public boolean uiRainbow = false;
    public String uiBgStyle = "gradient";
    public int uiBgTop = 0xFF0B0B18, uiBgBottom = 0xFF1B1033;
    public float uiBgOpacity = 0.94f, uiDim = 0.45f;
    public String uiIntro = "pop";
    public float uiSpeed = 1f;
    public String uiParticleStyle = "dots";
    public float uiParticleCount = 60;
    public String uiHeaderStyle = "wave";
    public boolean uiRainbowLine = true, uiGlowBorder = true, uiBorderRainbow = false, uiHoverGlow = true,
            uiShine = true, uiScanlines = false, uiTabColors = true;
    public float uiCardOpacity = 0.6f;

    // ---- chat
    public boolean chatColors = true, nameBold = true, amountBold = true, showTaxText = true, colorTax = true;
    public int nameColor = 0xFFFFA500, receivedColor = 0xFF7CFF3A, sentColor = 0xFFFF6B6B, taxColor = 0xFFAAAAAA;
    public boolean filterEnabled = false, filterReceived = true, filterSent = true;
    public long filterAmount = 1_000_000L;

    // ---- profit
    public boolean profitEnabled = true, profitPaused = false, profitAccentBar = true, profitBorder = true,
            profitShowPaused = true, countTaxInProfit = true;
    public String profitTitle = "PROFIT";
    public long profitValue = 0;
    public float profitX = 0.5f, profitY = 0.10f, profitScale = 1f, profitBgOpacity = 0.8f;
    public int profitTitleColor = 0xFFB8B8C8, profitGainColor = 0xFF4ADE80, profitLossColor = 0xFFF87171,
            profitZeroColor = 0xFFFFFFFF, profitBgColor = 0xFF12121C, profitAccentColor = 0xFFFFAA00;

    // ---- tax
    public boolean taxTrack = true, taxHud = false, taxHudRainbow = false, taxHudAccentBar = true;
    public float taxPercent = 2f;
    public String taxHudTitle = "TAX LOST";
    public long taxLost = 0;
    public float taxHudX = 0.12f, taxHudY = 0.46f, taxHudScale = 1f, taxHudBgOpacity = 0.8f;
    public int taxHudColor = 0xFFFF6B6B, taxHudTitleColor = 0xFFB8B8C8, taxHudZeroColor = 0xFFFFFFFF,
            taxHudBgColor = 0xFF12121C, taxHudAccent = 0xFFFF6B6B;

    // ---- streak (positive = win streak, negative = loss streak)
    public boolean showStreak = true, streakAlwaysOn = true, streakCommands = true;
    public String winRegex = "^([.\\w]{1,32}) paid you \\$\\s?([\\d,]*\\.?\\d+)\\s?([KkMmBbTt]?)\\s*$";
    public String lossRegex = "^You paid ([.\\w]{1,32}) \\$\\s?([\\d,]*\\.?\\d+)\\s?([KkMmBbTt]?)\\s*$";
    public long streakMin = 0;
    public int streak = 0, bestStreak = 0, wins = 0, losses = 0;
    public float streakX = 0.12f, streakY = 0.30f, streakScale = 1f;
    public int streakHot = 0xFFFF9F43;

    // ---- payment popup
    public boolean popupEnabled = true, popupShowFace = true, popupFaceBounce = true, popupShowPlus = true,
            popupCountUp = true, popupTimerBar = true, popupTitleOn = true, popupMessageOn = true,
            popupRecordTag = true, popupBgGradient = true, popupGlow = true, popupShine = true,
            popupSparkles = true, popupRainbow = false, popupAmountRainbow = false, popupAmountPulse = true,
            popupTextShadow = true, popupShake = true, popupTiers = true, popupCompactQueued = true;
    public long popupMin = 1_000_000_000L, popupBest = 0;
    public float popupSeconds = 5f, popupScale = 1f, popupX = 0.5f, popupY = 0.06f, popupFaceSize = 1f,
            popupNameScale = 1.2f, popupAmountScale = 2.4f, popupBgOpacity = 0.92f, popupBorderWidth = 2,
            popupGlowStrength = 1f, popupSparkleCount = 24, popupInMs = 450, popupOutMs = 350;
    public String popupPreset = "top", popupStyle = "classic", popupAnimIn = "pop", popupAnimOut = "fade",
            popupIdle = "pulse", popupTitleText = "PAYMENT RECEIVED", popupMessageText = "paid you",
            popupRecordText = "NEW RECORD!";
    public int popupNameColor = 0xFFFFA500, popupAmountColor = 0xFFFFD700, popupBorderColor = 0xFFFFC400,
            popupBgColor = 0xFF12121C, popupBgColor2 = 0xFF2A1450, popupBarColor = 0xFFFFC400,
            popupTitleColor = 0xFFB8B8C8, popupRecordColor = 0xFFFF4DFF;

    // ---- popup effects
    public boolean fxShockwave = true, fxFlash = true, fxVignette = true, fxLightning = true, fxStars = true,
            fxConfetti = true, fxMoneyRain = true, fxFireworks = true, fxFireworkTrail = true,
            fxFireworkCrackle = true, fxFireworkSound = true;
    public float fxFlashStrength = 0.6f, fxConfettiCount = 120, fxMoneyCount = 40, fxFireworkBursts = 4,
            fxFireworkSize = 1f;
    public String fxConfettiFrom = "top", fxFireworkShape = "sphere", fxFireworkWhere = "around",
            fxFireworkColors = "rainbow";
    public int fxVignetteColor = 0xFFFFC400, fxMoneyColor = 0xFF4ADE80, fxFireworkColor = 0xFFFFD700;

    // ---- sounds
    public boolean soundEnabled = true, soundForQueued = true, confirmSoundEnabled = true;
    public String soundId = "entity.player.levelup", soundId2 = "none", confirmSoundId = "block.note_block.pling";
    public float soundVolume = 1f, soundPitch = 1f, soundRepeat = 1, sound2DelayMs = 300;

    // ---- confirm /pay
    public boolean confirmEnabled = false, confirmShowTax = true, confirmShowFace = true, confirmRainbow = false,
            confirmDim = true;
    public long confirmMin = 100_000_000L;
    public float confirmDelaySec = 1;
    public int confirmAccent = 0xFFFFC400, confirmBg = 0xFF12121C, confirmNameColor = 0xFFFFA500,
            confirmAmountColor = 0xFFFFD700, confirmOkColor = 0xFF2ECC71, confirmCancelColor = 0xFFE74C3C;

    // ---- earnings pill / auction panel / toasts
    public String dayKey = "";
    public long dayStart = -1;
    public boolean showPill = true, pillAlwaysOn = false, showPanel = true, showToasts = true;
    public float pillSeconds = 4, toastSeconds = 4;
    public String auctionItem = "Shard";
    public long auctionMinBid = 1_000_000L;
    public float auctionSeconds = 60, auctionCount = 1, antiSnipeSeconds = 10;
    public boolean addUpBids = true, antiSnipe = true;
    public int pillBg = 0xFF14141F, pillText = 0xFFFFFFFF, positive = 0xFF4ADE80, negative = 0xFFF87171,
            panelBg = 0xFF12121C, panelAccent = 0xFFFFB347, snipeColor = 0xFFFF5D73;
    public float pillOpacity = 0.85f, panelOpacity = 0.85f;
    public float pillX = 0.5f, pillY = 0.04f, pillScale = 1f;
    public float panelX = 0.84f, panelY = 0.30f, panelScale = 1f;
    public float toastX = 0.5f, toastY = 0.20f, toastScale = 1f;

    private static Path file() {
        return FabricLoader.getInstance().getConfigDir().resolve("tomberzzgamble.json");
    }

    public static void load() {
        try {
            Path f = file();
            if (Files.exists(f)) {
                try (BufferedReader r = Files.newBufferedReader(f)) {
                    Cfg c = GSON.fromJson(r, Cfg.class);
                    if (c != null) I = c;
                }
            }
        } catch (Exception e) {
            System.err.println("[Tomberzz's Gamble Mod] could not load config: " + e);
        }
        save();
    }

    public static void save() {
        try (BufferedWriter w = Files.newBufferedWriter(file())) {
            GSON.toJson(I, w);
        } catch (Exception e) {
            System.err.println("[Tomberzz's Gamble Mod] could not save config: " + e);
        }
    }
}

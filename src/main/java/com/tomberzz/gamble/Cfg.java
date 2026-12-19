package com.tomberzz.gamble;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.nio.file.Files;
import java.nio.file.Path;
import net.fabricmc.loader.api.FabricLoader;

/** Persistent settings, stored as config/tomberzzgamble.json. */
public final class Cfg {
    public static Cfg I = new Cfg();
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

    // detection
    public String sidebarRegex = "(?i)(?:money|balance|bal)\\D{0,8}\\$?\\s*([\\d,]*\\.?\\d+)\\s*([kmbt]?)";
    public String paidRegex = "^([.\\w]{1,32}) paid you \\$\\s?([\\d,]*\\.?\\d+)\\s?([KkMmBbTt]?)\\s*$";
    public boolean anyServer = false; // debug: run on any server, not only DonutSMP

    // day tracking
    public String dayKey = "";
    public long dayStart = -1;

    // what to show
    public boolean showPill = true, showPanel = true, showStreak = true, showToasts = true;
    public boolean pillAlwaysOn = false;
    public int pillSeconds = 4, toastSeconds = 4;

    // effects
    public boolean nukesEnabled = true, flashEnabled = true, confettiEnabled = true, embersEnabled = true;
    public long nukeBase = 1_000_000_000L; // tier 1 threshold; higher tiers are 5x, 10x, 25x, 50x, 100x

    // streak (positive = win streak, negative = loss streak)
    public boolean streakAlwaysOn = true;
    public String winRegex = "^([.\\w]{1,32}) paid you \\$\\s?([\\d,]*\\.?\\d+)\\s?([KkMmBbTt]?)\\s*$";
    public String lossRegex = "^You paid ([.\\w]{1,32}) \\$\\s?([\\d,]*\\.?\\d+)\\s?([KkMmBbTt]?)\\s*$";
    public long streakMin = 0;
    public int streak = 0, bestStreak = 0, wins = 0, losses = 0;

    // auction defaults
    public String auctionItem = "Shard";
    public long auctionMinBid = 1_000_000L;
    public int auctionSeconds = 60;
    public int auctionCount = 1;
    public boolean addUpBids = true;
    public boolean antiSnipe = true;
    public int antiSnipeSeconds = 10;

    // colours (ARGB)
    public int pillBg = 0xFF14141F;
    public int pillText = 0xFFFFFFFF;
    public int positive = 0xFF4ADE80;
    public int negative = 0xFFF87171;
    public int panelBg = 0xFF12121C;
    public int panelAccent = 0xFFFFB347;
    public int snipeColor = 0xFFFF5D73;
    public int streakHot = 0xFFFF9F43;

    // opacity / layout (positions are fractions of the screen, x = centre, y = top)
    public float pillOpacity = 0.85f;
    public float panelOpacity = 0.85f;
    public float pillX = 0.5f, pillY = 0.04f, pillScale = 1.0f;
    public float panelX = 0.84f, panelY = 0.30f, panelScale = 1.0f;
    public float toastX = 0.5f, toastY = 0.16f, toastScale = 1.0f;
    public float streakX = 0.12f, streakY = 0.30f, streakScale = 1.0f;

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

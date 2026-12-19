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

    // pill
    public boolean pillAlwaysOn = false;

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

    // opacity / layout (positions are fractions of the screen)
    public float pillOpacity = 0.85f;
    public float panelOpacity = 0.85f;
    public float pillX = 0.5f, pillY = 0.04f, pillScale = 1.0f;
    public float panelX = 0.84f, panelY = 0.30f, panelScale = 1.0f;
    public float toastX = 0.5f, toastY = 0.16f, toastScale = 1.0f;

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

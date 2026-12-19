package com.tomberzz.gamble;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ServerData;
import net.minecraft.network.chat.Component;
import net.minecraft.world.scores.DisplaySlot;
import net.minecraft.world.scores.Objective;
import net.minecraft.world.scores.PlayerScoreEntry;
import net.minecraft.world.scores.PlayerTeam;
import net.minecraft.world.scores.Scoreboard;

/** Reads the sidebar balance and keeps "today's earnings". */
public final class Tracker {
    public static long balance = -1;
    public static long pillUntil, pillShownAt;
    public static float shownEarned; // animated count-up value
    private static int ticks;
    private static Pattern pattern;
    private static String patternSrc = "";

    private Tracker() {}

    public static boolean onDonutSmp(Minecraft mc) {
        if (Cfg.I.anyServer) return mc.level != null;
        ServerData s = mc.getCurrentServer();
        return mc.level != null && s != null && s.ip.toLowerCase(Locale.ROOT).contains("donutsmp");
    }

    public static long earned() {
        return (balance < 0 || Cfg.I.dayStart < 0) ? 0 : balance - Cfg.I.dayStart;
    }

    public static void showPill() {
        long now = System.currentTimeMillis();
        if (now > pillUntil) pillShownAt = now;
        pillUntil = now + (long) (Cfg.I.pillSeconds * 1000f);
    }

    public static boolean pillVisible() {
        return Cfg.I.pillAlwaysOn || System.currentTimeMillis() < pillUntil;
    }

    public static void resetDay() {
        if (balance >= 0) Cfg.I.dayStart = balance;
        Cfg.I.dayKey = LocalDate.now().toString();
        Cfg.save();
    }

    public static void tick(Minecraft mc) {
        if (!onDonutSmp(mc)) return;
        String today = LocalDate.now().toString();
        if (!today.equals(Cfg.I.dayKey) && balance >= 0) resetDay();
        if (++ticks % 20 == 0) readSidebar(mc);
    }

    private static void readSidebar(Minecraft mc) {
        Scoreboard sb = mc.level.getScoreboard();
        Objective obj = sb.getDisplayObjective(DisplaySlot.SIDEBAR);
        if (obj == null) return;

        List<String> lines = new ArrayList<>();
        lines.add(obj.getDisplayName().getString());
        for (PlayerScoreEntry e : sb.listPlayerScores(obj)) {
            Component d = e.display();
            String line = d != null ? d.getString()
                    : PlayerTeam.formatNameForTeam(sb.getPlayersTeam(e.owner()), Component.literal(e.owner())).getString();
            lines.add(line);
        }

        String src = Cfg.I.sidebarRegex;
        if (pattern == null || !src.equals(patternSrc)) {
            try { pattern = Pattern.compile(src); patternSrc = src; } catch (Exception ex) { return; }
        }
        for (String line : lines) {
            Matcher m = pattern.matcher(line);
            if (m.find() && m.groupCount() >= 1) {
                try {
                    long v = Money.parse(m.group(1), m.groupCount() >= 2 && m.group(2) != null ? m.group(2) : "");
                    if (v != balance) {
                        boolean first = balance < 0;
                        balance = v;
                        if (Cfg.I.dayStart < 0) { Cfg.I.dayStart = v; Cfg.I.dayKey = LocalDate.now().toString(); Cfg.save(); }
                        if (!first) showPill();
                    }
                    return;
                } catch (NumberFormatException ignored) { }
            }
        }
    }
}

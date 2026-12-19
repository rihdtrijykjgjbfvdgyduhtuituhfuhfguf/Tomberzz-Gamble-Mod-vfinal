package com.tomberzz.gamble;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Win/loss streak tracking. Wins and losses come from chat patterns or from keybinds. */
public final class Streak {
    public static long changedAt;
    private static Pattern win, loss;
    private static String winSrc = null, lossSrc = null;

    private Streak() {}

    private static Pattern compile(String src) {
        try { return Pattern.compile(src); } catch (Exception e) { return null; }
    }

    private static boolean test(Pattern p, String s) {
        if (p == null) return false;
        Matcher m = p.matcher(s);
        if (!m.matches()) return false;
        if (m.groupCount() >= 3) {
            try {
                long amount = Money.parse(m.group(2), m.group(3) == null ? "" : m.group(3));
                return amount >= Cfg.I.streakMin;
            } catch (Exception ignored) { return true; }
        }
        return true;
    }

    public static void onMessage(String clean) {
        Cfg c = Cfg.I;
        if (winSrc == null || !winSrc.equals(c.winRegex)) { winSrc = c.winRegex; win = compile(winSrc); }
        if (lossSrc == null || !lossSrc.equals(c.lossRegex)) { lossSrc = c.lossRegex; loss = compile(lossSrc); }
        if (test(win, clean)) { win(); return; }
        if (test(loss, clean)) loss();
    }

    public static void win() {
        Cfg c = Cfg.I;
        c.streak = c.streak > 0 ? c.streak + 1 : 1;
        c.wins++;
        c.bestStreak = Math.max(c.bestStreak, c.streak);
        changedAt = System.currentTimeMillis();
        if (c.streak == 3 || (c.streak >= 5 && c.streak % 5 == 0)) {
            Fx.toast(c.streak + " win streak!");
            if (c.streak >= 5) Fx.confetti(40, true);
        }
        Cfg.save();
    }

    public static void loss() {
        Cfg c = Cfg.I;
        c.streak = c.streak < 0 ? c.streak - 1 : -1;
        c.losses++;
        changedAt = System.currentTimeMillis();
        Cfg.save();
    }

    public static void resetStreak() {
        Cfg.I.streak = 0;
        changedAt = System.currentTimeMillis();
        Cfg.save();
    }

    public static void resetAll() {
        Cfg c = Cfg.I;
        c.streak = 0; c.wins = 0; c.losses = 0; c.bestStreak = 0;
        changedAt = System.currentTimeMillis();
        Cfg.save();
    }
}

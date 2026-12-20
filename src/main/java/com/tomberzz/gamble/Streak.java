package com.tomberzz.gamble;

/** Win streak: /win or the keybind adds 1, /lose or the keybind resets it to 0. */
public final class Streak {
    private Streak() {}

    public static void win() {
        Cfg.I.streak++;
        Cfg.save();
    }

    public static void loss() {
        Cfg.I.streak = 0;
        Cfg.save();
    }
}

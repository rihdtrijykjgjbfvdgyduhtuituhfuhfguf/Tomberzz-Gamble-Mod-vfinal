package com.tomberzz.gamble;

/** Profit and tax-lost tracking from payment messages. */
public final class Profit {
    private Profit() {}

    public static void onReceived(long amount) {
        Cfg c = Cfg.I;
        if (c.profitPaused) return;
        c.profitValue += amount;
        Cfg.save();
    }

    public static void onSent(long amount) {
        Cfg c = Cfg.I;
        long tax = c.taxTrack ? Math.round(amount * c.taxPercent / 100.0) : 0;
        if (!c.profitPaused) c.profitValue -= amount + (c.countTaxInProfit ? tax : 0);
        c.taxLost += tax;
        Cfg.save();
    }

    public static void togglePause() {
        Cfg.I.profitPaused = !Cfg.I.profitPaused;
        Cfg.save();
    }

    public static void resetProfit() { Cfg.I.profitValue = 0; Cfg.save(); }
    public static void resetTax() { Cfg.I.taxLost = 0; Cfg.save(); }
}

package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** HUD drawing: earnings pill, auction panel, profit / tax / streak HUDs, toasts and simple confetti. */
public final class Fx {
    private static final Random RNG = new Random();

    private static final class P {
        float x, y, vx, vy, life, max, size;
        int color;
        boolean ember;
    }

    private static final List<P> parts = new ArrayList<>();
    private static long lastFrame = System.nanoTime();

    private static String toastText = "";
    private static long toastStart, toastUntil;

    private Fx() {}

    public static void toast(String text) {
        if (!Cfg.I.showToasts) return;
        toastText = text;
        toastStart = System.currentTimeMillis();
        toastUntil = toastStart + (long) (Cfg.I.toastSeconds * 1000f);
    }

    public static void confetti(int n, boolean burst) {
        if (!Cfg.I.fxConfetti) return;
        Minecraft mc = Minecraft.getInstance();
        int w = mc.getWindow().getGuiScaledWidth(), h = mc.getWindow().getGuiScaledHeight();
        for (int i = 0; i < n; i++) {
            P p = new P();
            if (burst) { p.x = w / 2f; p.y = h / 2f; double a = RNG.nextDouble() * Math.PI * 2; float s = 60 + RNG.nextFloat() * 220; p.vx = (float) Math.cos(a) * s; p.vy = (float) Math.sin(a) * s - 80; }
            else { p.x = RNG.nextFloat() * w; p.y = -10 - RNG.nextFloat() * 60; p.vx = (RNG.nextFloat() - 0.5f) * 60; p.vy = 40 + RNG.nextFloat() * 120; }
            p.life = p.max = 2.2f + RNG.nextFloat() * 1.8f;
            p.size = 2 + RNG.nextInt(3);
            p.color = Ui.rainbow(RNG.nextFloat());
            parts.add(p);
        }
    }

    public static void clear() { parts.clear(); toastUntil = 0; PaymentPopup.clear(); }

    public static void render(GuiGraphicsExtractor g, Minecraft mc) {
        if (mc.level == null) return;
        boolean ds = Tracker.onDonutSmp(mc);
        long nowN = System.nanoTime();
        float dt = Math.min(0.1f, (nowN - lastFrame) / 1e9f);
        lastFrame = nowN;
        Font font = mc.font;
        int W = mc.getWindow().getGuiScaledWidth(), H = mc.getWindow().getGuiScaledHeight();
        Cfg c = Cfg.I;

        if (ds && c.showPill) drawPill(g, font, c, W, H, dt);
        if (c.showPanel) drawPanel(g, font, c, W, H);
        if (ds && c.showStreak) drawStreak(g, font, c, W, H);
        if (ds && c.profitEnabled && (!c.profitPaused || c.profitShowPaused)) drawProfit(g, font, c, W, H);
        if (ds && c.taxHud) drawTax(g, font, c, W, H);
        drawToast(g, font, c, W, H);
        PaymentPopup.render(g, font, W, H, dt);
        drawParticles(g, dt, H);
    }

    private static void drawProfit(GuiGraphicsExtractor g, Font font, Cfg c, int W, int H) {
        long v = c.profitValue;
        String val = c.profitPaused ? "PAUSED" : Money.signed(v);
        int vc = c.profitPaused ? 0xFF8888A0 : v > 0 ? c.profitGainColor : v < 0 ? c.profitLossColor : c.profitZeroColor;
        card(g, font, W, H, c.profitX, c.profitY, c.profitScale, c.profitTitle, c.profitTitleColor, val, vc,
                c.profitBgColor, c.profitBgOpacity, c.profitAccentColor, c.profitAccentBar, c.profitBorder, false);
    }

    private static void drawTax(GuiGraphicsExtractor g, Font font, Cfg c, int W, int H) {
        String val = c.taxLost == 0 ? "$0" : "-$" + Money.format(c.taxLost);
        int vc = c.taxLost == 0 ? c.taxHudZeroColor : c.taxHudColor;
        card(g, font, W, H, c.taxHudX, c.taxHudY, c.taxHudScale, c.taxHudTitle, c.taxHudTitleColor, val, vc,
                c.taxHudBgColor, c.taxHudBgOpacity, c.taxHudAccent, c.taxHudAccentBar, true, c.taxHudRainbow);
    }

    /** Shared small "title + value" HUD card. */
    private static void card(GuiGraphicsExtractor g, Font font, int W, int H, float px, float py, float scale,
                             String title, int titleCol, String value, int valueCol, int bgCol, float bgOp,
                             int accent, boolean accentBar, boolean border, boolean rainbow) {
        long now = System.currentTimeMillis();
        int w = Math.max(font.width(title), font.width(value) + 8) + 20, h = 28;
        int vcol = rainbow ? Ui.rainbow(now / 1200f) : valueCol;
        float x = W * px - w * scale / 2f, y = H * py;
        Ui.scaled(g, x, y, scale, () -> {
            Ui.rrect(g, 0, 0, w, h, Ui.alpha(bgCol, bgOp));
            if (border) Ui.outline(g, 0, 0, w, h, Ui.alpha(accent, 0.8f));
            if (accentBar) g.fill(1, 3, 3, h - 3, accent);
            g.text(font, title, (w - font.width(title)) / 2 + 2, 4, titleCol, true);
            g.text(font, value, (w - font.width(value)) / 2 + 2, 15, vcol, true);
        });
    }

    private static void drawStreak(GuiGraphicsExtractor g, Font font, Cfg c, int W, int H) {
        long now = System.currentTimeMillis();
        float since = now - Streak.changedAt;
        if (!c.streakAlwaysOn && since > 6000f) return;
        float fade = c.streakAlwaysOn ? 1f : Ui.clamp((6000f - since) / 400f, 0, 1);
        int s = c.streak;
        String l1 = s > 0 ? s + " WIN STREAK" : s < 0 ? (-s) + " LOSS STREAK" : "NO STREAK";
        String l2 = "W " + c.wins + "   L " + c.losses + "   BEST " + c.bestStreak;
        int w = Math.max(font.width(l1) + 24, font.width(l2)) + 16, h = 32;
        int base = s >= 0 ? c.positive : c.negative;
        int col = base;
        if (s >= 5) col = Ui.mix(base, c.streakHot, 0.5f + 0.5f * (float) Math.sin(now / 150.0));
        float pop = 1f + 0.35f * (1f - Ui.easeOut(since / 450f));
        int layers = Math.min(5, 1 + Math.abs(s) / 3);
        final int fcol = col;
        float x = W * c.streakX - w * c.streakScale / 2f, y = H * c.streakY;
        Ui.scaled(g, x, y, c.streakScale, () -> {
            Ui.glow(g, 0, 0, w, h, fcol, layers, fade);
            Ui.rrect(g, 0, 0, w, h, Ui.alpha(c.panelBg, c.panelOpacity * fade));
            g.fill(1, 1, w - 1, 3, Ui.alpha(fcol, fade));
            int tw = font.width(l1);
            Ui.scaled(g, (w - tw * pop) / 2f, 7, pop, () -> g.text(font, l1, 0, 0, Ui.alpha(fcol, fade), true));
            g.text(font, l2, (w - font.width(l2)) / 2, 20, Ui.alpha(0xFFB8B8C8, fade), true);
        });
    }

    private static void drawPill(GuiGraphicsExtractor g, Font font, Cfg c, int W, int H, float dt) {
        boolean vis = Tracker.pillVisible();
        long now = System.currentTimeMillis();
        float in = Ui.easeBack((now - Tracker.pillShownAt) / 350f);
        float out = Cfg.I.pillAlwaysOn ? 1f : Ui.clamp((Tracker.pillUntil - now) / 350f, 0, 1);
        float a = vis ? Math.min(in > 0 ? 1f : 0f, out) : 0f;
        if (a <= 0.01f) return;

        long target = Tracker.earned();
        Tracker.shownEarned += (target - Tracker.shownEarned) * Math.min(1f, dt * 6f); // count-up animation
        long shown = Math.abs(target - Tracker.shownEarned) < 1 ? target : (long) Tracker.shownEarned;

        String label = "Today ";
        String val = Money.signed(shown);
        int w = font.width(label) + font.width(val) + 18, h = 16;
        int valCol = shown >= 0 ? c.positive : c.negative;
        float slide = (1f - Ui.clamp(in, 0, 1.2f)) * -14f;
        float x = W * c.pillX - w * c.pillScale / 2f, y = H * c.pillY + slide;

        Ui.scaled(g, x, y, c.pillScale, () -> {
            Ui.glow(g, 0, 0, w, h, valCol, 3, a);
            Ui.rrect(g, 0, 0, w, h, Ui.alpha(c.pillBg, c.pillOpacity * a));
            g.fill(2, h - 2, w - 2, h - 1, Ui.alpha(valCol, 0.8f * a));
            g.text(font, label, 9, 4, Ui.alpha(c.pillText, a), true);
            g.text(font, val, 9 + font.width(label), 4, Ui.alpha(valCol, a), true);
        });
    }

    private static void drawPanel(GuiGraphicsExtractor g, Font font, Cfg c, int W, int H) {
        long now = System.currentTimeMillis();
        boolean live = AuctionState.active;
        boolean res = AuctionState.resultShown && now < AuctionState.resultUntil;
        if (!live && !res) return;

        List<String> lines = new ArrayList<>();
        List<Integer> cols = new ArrayList<>();
        int accent = c.panelAccent;
        int w = 150;

        if (live) {
            boolean flash = now < AuctionState.snipeFlashUntil;
            if (flash) accent = Ui.mix(c.panelAccent, c.snipeColor, 0.5f + 0.5f * (float) Math.sin(now / 60.0));
            lines.add(AuctionState.count + "x " + AuctionState.item); cols.add(0xFFFFFFFF);
            lines.add("Min bid: $" + Money.format(AuctionState.minBid)); cols.add(0xFFB8B8C8);
            lines.add(AuctionState.leader.isEmpty() ? "No bids yet" : AuctionState.leader + "  $" + Money.format(AuctionState.leaderAmount));
            cols.add(AuctionState.leader.isEmpty() ? 0xFF8888A0 : c.positive);
            if (flash) { lines.add("ANTI-SNIPE! +" + AuctionState.extendSeconds + "s"); cols.add(c.snipeColor); }
        } else {
            lines.add(AuctionState.winner.isEmpty() ? "Auction ended - no winner" : "SOLD to " + AuctionState.winner); cols.add(0xFFFFFFFF);
            lines.add(AuctionState.resultCount + "x " + AuctionState.resultItem); cols.add(0xFFB8B8C8);
            if (!AuctionState.winner.isEmpty()) { lines.add("$" + Money.format(AuctionState.winAmount)); cols.add(c.positive); }
            int shown = 0;
            for (String[] r : AuctionState.refunds) {
                if (shown++ >= 5) break;
                lines.add("Refund " + r[0] + " $" + r[1]); cols.add(0xFFFFA8A8);
            }
        }
        for (String s : lines) w = Math.max(w, font.width(s) + 16);
        int h = 26 + lines.size() * 11 + (live ? 8 : 4);
        final int fw = w, fh = h, fa = accent;

        float appear = Ui.easeBack((now - (live ? AuctionState.endAt - AuctionState.totalMs : AuctionState.resultStart)) / 400f);
        appear = Ui.clamp(appear, 0, 1);
        float x = W * c.panelX - w * c.panelScale / 2f + (1 - appear) * 40f, y = H * c.panelY;
        final float ap = appear;

        Ui.scaled(g, x, y, c.panelScale, () -> {
            Ui.glow(g, 0, 0, fw, fh, fa, 3, ap);
            Ui.rrect(g, 0, 0, fw, fh, Ui.alpha(c.panelBg, c.panelOpacity * ap));
            g.fill(1, 1, fw - 1, 3, Ui.alpha(fa, ap));
            g.text(font, live ? "LIVE AUCTION" : "RESULT", 8, 7, Ui.alpha(fa, ap), true);
            if (live) {
                String t = AuctionState.secondsLeft() + "s";
                g.text(font, t, fw - 8 - font.width(t), 7, Ui.alpha(0xFFFFFFFF, ap), true);
            }
            int ly = 20;
            for (int i = 0; i < lines.size(); i++) {
                g.text(font, lines.get(i), 8, ly, Ui.alpha(cols.get(i), ap), true);
                ly += 11;
            }
            if (live) { // timer bar
                int bw = fw - 16;
                g.fill(8, fh - 8, 8 + bw, fh - 4, Ui.alpha(0xFF2A2A3C, ap));
                int fillW = (int) (bw * AuctionState.progress());
                g.fill(8, fh - 8, 8 + fillW, fh - 4, Ui.alpha(AuctionState.secondsLeft() <= 5 ? c.snipeColor : fa, ap));
            }
        });
    }

    private static void drawToast(GuiGraphicsExtractor g, Font font, Cfg c, int W, int H) {
        long now = System.currentTimeMillis();
        if (now >= toastUntil) return;
        float in = Ui.easeBack((now - toastStart) / 400f);
        float out = Ui.clamp((toastUntil - now) / 400f, 0, 1);
        float a = Math.min(Ui.clamp(in, 0, 1), out);
        int w = font.width(toastText) + 24, h = 22;
        float x = W * c.toastX - w * c.toastScale / 2f, y = H * c.toastY + (1 - Ui.clamp(in, 0, 1)) * -20f;
        Ui.scaled(g, x, y, c.toastScale, () -> {
            Ui.glow(g, 0, 0, w, h, c.panelAccent, 4, a);
            Ui.rrect(g, 0, 0, w, h, Ui.alpha(c.panelBg, 0.92f * a));
            g.fill(0, 3, 2, h - 3, Ui.alpha(c.panelAccent, a));
            g.text(font, toastText, 12, 7, Ui.alpha(0xFFFFFFFF, a), true);
        });
    }

    private static void drawParticles(GuiGraphicsExtractor g, float dt, int H) {
        for (int i = parts.size() - 1; i >= 0; i--) {
            P p = parts.get(i);
            p.life -= dt;
            if (p.life <= 0 || p.y > H + 20 || p.y < -80) { parts.remove(i); continue; }
            p.x += p.vx * dt; p.y += p.vy * dt;
            if (!p.ember) p.vy += 90f * dt;
            float a = Ui.clamp(p.life / p.max * 1.5f, 0, 1);
            int x = (int) p.x, y = (int) p.y, s = (int) p.size;
            g.fill(x, y, x + s, y + s, Ui.alpha(p.color, a));
        }
    }
}

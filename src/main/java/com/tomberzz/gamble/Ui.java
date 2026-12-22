package com.tomberzz.gamble;

import java.awt.Color;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Small drawing + animation helpers shared by the HUD and the menu. */
public final class Ui {
    private Ui() {}

    public static float clamp(float v, float lo, float hi) { return Math.max(lo, Math.min(hi, v)); }
    public static float lerp(float a, float b, float t) { return a + (b - a) * t; }
    public static float easeOut(float t) { t = clamp(t, 0, 1); float u = 1 - t; return 1 - u * u * u; }
    public static float easeBack(float t) {
        t = clamp(t, 0, 1);
        float c1 = 1.70158f, c3 = c1 + 1;
        return 1 + c3 * (float) Math.pow(t - 1, 3) + c1 * (float) Math.pow(t - 1, 2);
    }

    /** Multiplies the alpha channel of an ARGB colour. */
    public static int alpha(int argb, float a) {
        int al = (int) (((argb >>> 24) & 0xFF) * clamp(a, 0, 1));
        return (al << 24) | (argb & 0xFFFFFF);
    }

    public static int mix(int a, int b, float t) {
        t = clamp(t, 0, 1);
        int ar = (a >> 16) & 255, ag = (a >> 8) & 255, ab = a & 255, aa = (a >>> 24) & 255;
        int br = (b >> 16) & 255, bg = (b >> 8) & 255, bb = b & 255, ba = (b >>> 24) & 255;
        return ((int) lerp(aa, ba, t) << 24) | ((int) lerp(ar, br, t) << 16)
                | ((int) lerp(ag, bg, t) << 8) | (int) lerp(ab, bb, t);
    }

    public static int rainbow(float t) { return 0xFF000000 | (Color.HSBtoRGB(t - (float) Math.floor(t), 0.75f, 1f) & 0xFFFFFF); }

    /** Rounded-ish rectangle (corners cut by one pixel). */
    public static void rrect(GuiGraphicsExtractor g, int x, int y, int w, int h, int c) {
        g.fill(x + 1, y, x + w - 1, y + h, c);
        g.fill(x, y + 1, x + w, y + h - 1, c);
    }

    public static void outline(GuiGraphicsExtractor g, int x, int y, int w, int h, int c) {
        g.fill(x + 1, y, x + w - 1, y + 1, c);
        g.fill(x + 1, y + h - 1, x + w - 1, y + h, c);
        g.fill(x, y + 1, x + 1, y + h - 1, c);
        g.fill(x + w - 1, y + 1, x + w, y + h - 1, c);
    }

    /** Soft glow made of stacked translucent outlines. */
    public static void glow(GuiGraphicsExtractor g, int x, int y, int w, int h, int c, int layers, float strength) {
        for (int i = 1; i <= layers; i++) {
            float a = strength * (1f - (i - 1f) / layers) * 0.35f;
            outline(g, x - i, y - i, w + i * 2, h + i * 2, alpha(c, a));
        }
    }

    /** Runs a draw call with translate + uniform scale applied. */
    public static void scaled(GuiGraphicsExtractor g, float x, float y, float s, Runnable draw) {
        g.pose().pushMatrix();
        g.pose().translate(x, y);
        g.pose().scale(s, s);
        draw.run();
        g.pose().popMatrix();
    }

    public static void vgrad(GuiGraphicsExtractor g, int x, int y, int w, int h, int top, int bottom) {
        for (int i = 0; i < h; i += 2) {
            float t = h <= 1 ? 0 : i / (float) (h - 1);
            g.fill(x, y + i, x + w, Math.min(y + h, y + i + 2), mix(top, bottom, t));
        }
    }

    /** A soft diagonal-ish highlight that sweeps across a box as t goes 0..1. */
    public static void shine(GuiGraphicsExtractor g, int x, int y, int w, int h, float t, float a) {
        int bw = Math.max(10, w / 6);
        int sx = x - bw + (int) ((w + bw * 2) * clamp(t, 0, 1));
        for (int i = 0; i < bw; i++) {
            int cx = sx + i;
            if (cx < x || cx >= x + w) continue;
            float k = 1f - Math.abs(i - bw / 2f) / (bw / 2f);
            g.fill(cx, y, cx + 1, y + h, alpha(0xFFFFFFFF, a * k));
        }
    }

    public static String hex(int c) { return String.format("#%06X", c & 0xFFFFFF); }

    public static float bounceOut(float t) {
        t = clamp(t, 0, 1);
        if (t < 1 / 2.75f) return 7.5625f * t * t;
        if (t < 2 / 2.75f) { t -= 1.5f / 2.75f; return 7.5625f * t * t + 0.75f; }
        if (t < 2.5 / 2.75f) { t -= 2.25f / 2.75f; return 7.5625f * t * t + 0.9375f; }
        t -= 2.625f / 2.75f;
        return 7.5625f * t * t + 0.984375f;
    }

    /** Mixes a button tint with the menu accent so every button matches the chosen theme. */
    public static int theme(int tint) {
        int ac = Cfg.I.uiRainbow ? rainbow(System.nanoTime() / 4.0e9f) : Cfg.I.uiAccent;
        return mix(tint, ac, 0.28f);
    }

    /** Themed button: gradient body, top highlight, glow + shine on hover, small press animation. */
    public static void button(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h, String label,
                              int color, float hover, float press, float alpha) {
        int dy = Math.round(press);
        float lift = hover * 0.12f;
        int top = mix(color, 0xFFFFFFFF, 0.20f + lift);
        int bot = mix(color, 0xFF000000, 0.28f - lift);
        if (Cfg.I.uiHoverGlow && hover > 0.01f) glow(g, x, y + dy, w, h, color, 3, hover * 0.9f * alpha);
        rrect(g, x, y + dy, w, h, alpha(bot, alpha));
        vgrad(g, x + 1, y + dy + 1, w - 2, h - 2, alpha(top, alpha), alpha(bot, alpha));
        g.fill(x + 2, y + dy + 1, x + w - 2, y + dy + 2, alpha(0xFFFFFFFF, 0.28f * alpha));
        outline(g, x, y + dy, w, h, alpha(mix(color, 0xFFFFFFFF, 0.45f + 0.3f * hover), 0.85f * alpha));
        if (hover > 0.05f && Cfg.I.uiShine) shine(g, x + 1, y + dy + 1, w - 2, h - 2, (System.currentTimeMillis() % 1000) / 1000f, 0.16f * hover * alpha);
        fitText(g, f, label, x + 4, y + dy + (h - 8) / 2, w - 8, alpha(0xFFFFFFFF, alpha), true, true);
    }

    /** Draws text that is shrunk (down to 62%) or trimmed so it never leaves maxW. center = centre it inside maxW. */
    public static void fitText(GuiGraphicsExtractor g, Font f, String text, int x, int y, int maxW, int color,
                               boolean shadow, boolean center) {
        if (maxW < 6) return;
        int w = f.width(text);
        float s = w <= maxW ? 1f : Math.max(0.62f, (float) maxW / w);
        String t = text;
        while (f.width(t) * s > maxW && t.length() > 2) t = t.substring(0, t.length() - 1);
        final String ft = t;
        final float fs = s;
        float tw = f.width(ft) * fs;
        float tx = center ? x + (maxW - tw) / 2f : x;
        float ty = y + (8 - 8 * fs) / 2f;
        if (fs == 1f) g.text(f, ft, Math.round(tx), y, color, shadow);
        else scaled(g, tx, ty, fs, () -> g.text(f, ft, 0, 0, color, shadow));
    }

    private static int inset(int dy, int h, int r) {
        if (r <= 0) return 0;
        int d = dy < r ? r - dy : (dy >= h - r ? dy - (h - r - 1) : 0);
        if (d <= 0) return 0;
        return r - (int) Math.round(Math.sqrt(Math.max(0, (double) r * r - (d - 0.5) * (d - 0.5))));
    }

    /** Filled rectangle with rounded corners (radius r). */
    public static void roundRect(GuiGraphicsExtractor g, int x, int y, int w, int h, int r, int color) {
        for (int dy = 0; dy < h; dy++) {
            int in = inset(dy, h, r);
            g.fill(x + in, y + dy, x + w - in, y + dy + 1, color);
        }
    }

    /** Rounded vertical gradient. */
    public static void roundGrad(GuiGraphicsExtractor g, int x, int y, int w, int h, int r, int top, int bottom) {
        for (int dy = 0; dy < h; dy++) {
            int in = inset(dy, h, r);
            g.fill(x + in, y + dy, x + w - in, y + dy + 1, mix(top, bottom, h <= 1 ? 0f : dy / (float) (h - 1)));
        }
    }

    /** 1px rounded outline. */
    public static void roundRing(GuiGraphicsExtractor g, int x, int y, int w, int h, int r, int color) {
        for (int dy = 0; dy < h; dy++) {
            int o = inset(dy, h, r);
            if (dy == 0 || dy == h - 1) { g.fill(x + o, y + dy, x + w - o, y + dy + 1, color); continue; }
            int i = inset(dy - 1, h - 2, Math.max(0, r - 1)) + 1;
            if (i <= o) i = o + 1;
            g.fill(x + o, y + dy, x + i, y + dy + 1, color);
            g.fill(x + w - i, y + dy, x + w - o, y + dy + 1, color);
        }
    }

    /** HUD card: soft shadow, rounded translucent body, top sheen, glowing border and a bright accent bar on the left. */
    public static void panel(GuiGraphicsExtractor g, int x, int y, int w, int h, int bg, float bgA, int accent,
                             int bar, boolean border, float glow, float a) {
        roundRect(g, x + 2, y + 3, w, h, 4, alpha(0xFF000000, 0.30f * a));
        if (glow > 0.01f) glow(g, x, y, w, h, accent, 3, glow * a);
        roundRect(g, x, y, w, h, 4, alpha(bg, bgA * a));
        roundRect(g, x + 1, y + 1, w - 2, Math.max(3, h / 3), 3, alpha(0xFFFFFFFF, 0.07f * a));
        if (border) roundRing(g, x, y, w, h, 4, alpha(mix(accent, 0xFFFFFFFF, 0.25f), 0.9f * a));
        if (bar > 0) {
            g.fill(x + 3 + bar, y + 5, x + 6 + bar, y + h - 5, alpha(accent, 0.14f * a));
            roundRect(g, x + 3, y + 4, bar, h - 8, Math.min(2, bar / 2), alpha(accent, a));
        }
    }
}

package com.tomberzz.gamble;

import java.awt.Color;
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
}

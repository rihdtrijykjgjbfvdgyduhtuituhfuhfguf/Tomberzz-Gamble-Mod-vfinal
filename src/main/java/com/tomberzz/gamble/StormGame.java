package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** A safe circle shrinks. Players orbit at fixed distances, so the circle passes them in a pre-planned order. */
final class StormGame extends Minigame {
    private final float[] rad, ang, spd, outAt, zt, zr;
    private final boolean[] out;
    private float zoneNow = 1.1f, endT = -1;
    private boolean burstWin;
    private final List<Integer> pendingOut = new ArrayList<>();

    StormGame(GameDef d, List<String> names, int winner, Random rng) {
        super(d, names, winner, rng);
        int n = names.size();
        int m = n - 1;
        rad = new float[n]; ang = new float[n]; spd = new float[n]; outAt = new float[n]; out = new boolean[n];
        List<Integer> others = new ArrayList<>();
        for (int i = 0; i < n; i++) if (i != winner) others.add(i);
        Collections.shuffle(others, rng);
        for (int k = 0; k < m; k++) rad[others.get(k)] = 0.38f + 0.57f * (k + 0.5f) / Math.max(1, m);
        rad[winner] = 0.10f + rng.nextFloat() * 0.18f;
        for (int i = 0; i < n; i++) {
            ang[i] = rng.nextFloat() * 6.2832f;
            spd[i] = (0.15f + rng.nextFloat() * 0.35f) * (rng.nextBoolean() ? 1 : -1);
        }
        zt = new float[m + 3];
        zr = new float[m + 3];
        zt[0] = 0; zr[0] = 1.1f;
        zt[1] = 2.2f; zr[1] = 1.1f;
        float gap = Math.max(0.55f, 11f / Math.max(1, m));
        for (int j = 0; j < m; j++) {
            int idx = others.get(m - 1 - j);
            zt[2 + j] = 2.8f + j * gap;
            zr[2 + j] = rad[idx] - 0.008f;
        }
        zt[m + 2] = zt[m + 1] + 3f;
        zr[m + 2] = rad[winner] + 0.06f;
        caption = "The storm is coming...";
    }

    private float zoneAt(float time) {
        for (int s = 0; s < zt.length - 1; s++) {
            if (time < zt[s + 1]) {
                float u = Ui.clamp((time - zt[s]) / Math.max(0.0001f, zt[s + 1] - zt[s]), 0, 1);
                return zr[s] + (zr[s + 1] - zr[s]) * u;
            }
        }
        return zr[zr.length - 1];
    }

    @Override
    protected void step(float dt) {
        zoneNow = zoneAt(t);
        int left = 0;
        for (int i = 0; i < rad.length; i++) {
            if (!out[i]) {
                ang[i] += spd[i] * dt;
                if (zoneNow < rad[i] - 0.004f) { out[i] = true; outAt[i] = t; pendingOut.add(i); sound("entity.generic.hurt", 0.2f, 1.3f); }
            }
            if (!out[i]) left++;
        }
        float end = zt[zt.length - 1];
        if (t >= end) {
            caption = names.get(winner) + " is the last one standing!";
            if (endT < 0) { endT = t; burstWin = true; sound("entity.player.levelup", 0.8f, 1f); }
            if (t > end + 2.6f) done = true;
        } else {
            caption = left + " left in the circle";
        }
    }

    @Override
    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h) {
        stage(g, x, y, w, h);
        int cx = x + w / 2, cy = y + h / 2 + 8;
        int R0 = Math.max(30, Math.min(w / 2 - 10, (h - 34) / 2));
        float Rz = zoneNow * R0;
        int storm = Ui.alpha(Ui.mix(def.c2(), 0xFF000000, 0.2f), 0.62f);
        for (int yy = y + 22; yy < y + h - 4; yy += 2) {
            float dy = yy - cy;
            if (Math.abs(dy) >= Rz) { g.fill(x + 2, yy, x + w - 2, yy + 2, storm); continue; }
            int dx = (int) Math.sqrt(Rz * Rz - dy * dy);
            g.fill(x + 2, yy, Math.max(x + 2, cx - dx), yy + 2, storm);
            g.fill(Math.min(x + w - 2, cx + dx), yy, x + w - 2, yy + 2, storm);
        }
        for (int k = 0; k < 120; k++) {
            double a = k * Math.PI * 2 / 120;
            g.fill((int) (cx + Math.cos(a) * Rz), (int) (cy + Math.sin(a) * Rz), (int) (cx + Math.cos(a) * Rz) + 2, (int) (cy + Math.sin(a) * Rz) + 2, Ui.alpha(0xFFFFFFFF, 0.8f));
        }
        icon(g, def.item(), x + 6, y + 6, 1f);
        int av = 11;
        for (int i = 0; i < rad.length; i++) {
            if (out[i] && t - outAt[i] > 0.7f) continue;
            float px = cx + (float) Math.cos(ang[i]) * rad[i] * R0, py = cy + (float) Math.sin(ang[i]) * rad[i] * R0;
            if (pendingOut.contains(i)) { fx.add(px, py, 14, 0xFFFF6060, 90); pendingOut.remove((Integer) i); }
            int size = out[i] ? Math.max(3, (int) (av * (1f - (t - outAt[i]) / 0.7f))) : av;
            Avatar.draw(g, names.get(i), (int) px - size / 2, (int) py - size / 2, size);
            if (!out[i] && (i == winner && endT >= 0)) tag(g, f, names.get(i), (int) px, (int) py - 17, 80, 0xFFFFD700);
            if (burstWin && i == winner) { fx.add(px, py, 45, 0xFFFFD700, 130); fx.confetti(x, y + 4, w, 70); burstWin = false; }
        }
        fx.draw(g);
    }
}

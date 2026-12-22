package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Everyone attacks a boss. The damage numbers are planned so the chosen winner lands the very last hit. */
final class BossGame extends Minigame {
    private static final float FLIGHT = 0.35f;

    private final int m;
    private final float[] evT;
    private final int[] who;
    private final long[] dmg;
    private final long hpMax;
    private long hp;
    private int applied;
    private float hitFlash, deadAt = -1;
    private boolean burstBoss;
    private final List<float[]> pops = new ArrayList<>();

    BossGame(GameDef d, List<String> names, int winner, Random rng) {
        super(d, names, winner, rng);
        int n = names.size();
        m = Math.max(14, n * 3);
        hpMax = 1000L * Math.max(4, n);
        hp = hpMax;
        dmg = new long[m];
        who = new int[m];
        evT = new float[m];
        double sum = 0;
        double[] wgt = new double[m - 1];
        for (int k = 0; k < m - 1; k++) { wgt[k] = 0.5 + rng.nextDouble(); sum += wgt[k]; }
        long used = 0;
        for (int k = 0; k < m - 1; k++) { dmg[k] = Math.max(1, (long) (hpMax * 0.94 * wgt[k] / sum)); used += dmg[k]; }
        dmg[m - 1] = hpMax - used;
        float sp = Math.max(0.3f, 11f / m);
        int prev = -1;
        for (int k = 0; k < m; k++) {
            evT[k] = 1.8f + k * sp + rng.nextFloat() * 0.06f;
            if (k < m - 1) {
                int a = rng.nextInt(n);
                if (n > 1 && a == prev) a = (a + 1) % n;
                who[k] = a;
                prev = a;
            } else {
                who[k] = winner;
                evT[k] += 0.5f;
            }
        }
        caption = "Attack the " + d.a() + "!";
    }

    @Override
    protected void step(float dt) {
        hitFlash = Math.max(0f, hitFlash - dt);
        while (applied < m && t >= evT[applied] + FLIGHT) {
            hp -= dmg[applied];
            hitFlash = 0.18f;
            pops.add(new float[]{t, dmg[applied], rng.nextFloat()});
            sound("entity.player.attack.strong", 0.35f, 0.9f + rng.nextFloat() * 0.3f);
            if (applied == m - 1) { deadAt = t; burstBoss = true; hp = 0; sound("entity.generic.explode", 0.8f, 0.8f); }
            applied++;
        }
        if (deadAt >= 0) {
            caption = "Last hit: " + names.get(winner) + "!";
            if (t > deadAt + 3.5f) done = true;
        } else {
            caption = def.a() + " HP: " + Math.max(0, hp * 100 / hpMax) + "%";
        }
    }

    private static void box(GuiGraphicsExtractor g, float x1, float y1, float x2, float y2, int c) {
        g.fill((int) x1, (int) y1, (int) x2, (int) y2, c);
    }

    private void drawBoss(GuiGraphicsExtractor g, float bx, float by, float S) {
        switch (def.id()) {
            case "wither_raid" -> {
                box(g, bx - S * 0.08f, by - S * 0.1f, bx + S * 0.08f, by + S * 0.5f, 0xFF2A2A30);
                box(g, bx - S * 0.45f, by + S * 0.02f, bx + S * 0.45f, by + S * 0.12f, 0xFF2A2A30);
                for (int k = -1; k <= 1; k++) {
                    float hs = k == 0 ? 0.26f : 0.2f;
                    float hx = bx + k * S * 0.42f, hy = by - (k == 0 ? S * 0.32f : S * 0.18f);
                    box(g, hx - S * hs, hy - S * hs, hx + S * hs, hy + S * hs, 0xFF3C3C44);
                    box(g, hx - S * hs * 0.6f, hy - S * hs * 0.3f, hx - S * hs * 0.2f, hy, 0xFFE8E8E8);
                    box(g, hx + S * hs * 0.2f, hy - S * hs * 0.3f, hx + S * hs * 0.6f, hy, 0xFFE8E8E8);
                    box(g, hx - S * hs * 0.5f, hy + S * hs * 0.3f, hx + S * hs * 0.5f, hy + S * hs * 0.55f, 0xFF1A1A1E);
                }
            }
            case "warden_hunt" -> {
                box(g, bx - S * 0.5f, by - S * 0.1f, bx + S * 0.5f, by + S * 0.5f, 0xFF16343A);
                box(g, bx - S * 0.3f, by - S * 0.4f, bx + S * 0.3f, by - S * 0.08f, 0xFF1E4A52);
                box(g, bx - S * 0.2f, by - S * 0.28f, bx - S * 0.08f, by - S * 0.2f, 0xFF40F0E0);
                box(g, bx + S * 0.08f, by - S * 0.28f, bx + S * 0.2f, by - S * 0.2f, 0xFF40F0E0);
                box(g, bx - S * 0.22f, by + S * 0.05f, bx + S * 0.22f, by + S * 0.3f, Ui.alpha(0xFF40F0E0, 0.55f + 0.25f * (float) Math.sin(t * 6)));
                box(g, bx - S * 0.75f, by - S * 0.05f, bx - S * 0.5f, by + S * 0.4f, 0xFF16343A);
                box(g, bx + S * 0.5f, by - S * 0.05f, bx + S * 0.75f, by + S * 0.4f, 0xFF16343A);
            }
            case "giant_slime" -> {
                float sq = 1f + 0.06f * (float) Math.sin(t * 4);
                box(g, bx - S * 0.5f * sq, by - S * 0.35f / sq, bx + S * 0.5f * sq, by + S * 0.45f, 0xFF4FA83A);
                box(g, bx - S * 0.4f * sq, by - S * 0.25f / sq, bx + S * 0.4f * sq, by + S * 0.35f, 0xFF7FD05A);
                box(g, bx - S * 0.25f, by - S * 0.1f, bx - S * 0.1f, by + S * 0.05f, 0xFF0E2A0A);
                box(g, bx + S * 0.1f, by - S * 0.1f, bx + S * 0.25f, by + S * 0.05f, 0xFF0E2A0A);
                box(g, bx - S * 0.12f, by + S * 0.18f, bx + S * 0.12f, by + S * 0.24f, 0xFF0E2A0A);
            }
            case "elder_guardian" -> {
                box(g, bx - S * 0.45f, by - S * 0.35f, bx + S * 0.45f, by + S * 0.35f, 0xFF4FA5A0);
                box(g, bx - S * 0.35f, by - S * 0.25f, bx + S * 0.35f, by + S * 0.25f, 0xFF6FC5BE);
                for (int k = 0; k < 8; k++) {
                    float a = k * 0.785f;
                    float sx = bx + (float) Math.cos(a) * S * 0.55f, sy = by + (float) Math.sin(a) * S * 0.45f;
                    box(g, sx - S * 0.06f, sy - S * 0.06f, sx + S * 0.06f, sy + S * 0.06f, 0xFFC8B070);
                }
                box(g, bx - S * 0.18f, by - S * 0.18f, bx + S * 0.18f, by + S * 0.18f, 0xFFF4F4F4);
                box(g, bx - S * 0.08f, by - S * 0.08f, bx + S * 0.08f, by + S * 0.08f, 0xFFE08A2A);
            }
            default -> { // ender dragon
                box(g, bx - S * 0.9f, by - S * 0.02f, bx - S * 0.5f, by + S * 0.1f, 0xFF15151C);
                box(g, bx - S * 0.55f, by - S * 0.2f, bx + S * 0.45f, by + S * 0.22f, 0xFF15151C);
                box(g, bx + S * 0.45f, by - S * 0.22f, bx + S * 0.78f, by + S * 0.12f, 0xFF1D1D26);
                box(g, bx + S * 0.62f, by - S * 0.14f, bx + S * 0.72f, by - S * 0.06f, 0xFFE040FF);
                for (int k = 0; k < 6; k++)
                    box(g, bx - S * 0.45f + k * S * 0.06f, by - S * 0.2f - (k + 1) * S * 0.08f, bx + S * 0.1f + k * S * 0.06f, by - S * 0.2f - k * S * 0.08f, 0xFF22222E);
                box(g, bx - S * 0.2f, by + S * 0.2f, bx + S * 0.2f, by + S * 0.4f, 0xFF15151C);
            }
        }
    }

    @Override
    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h) {
        stage(g, x, y, w, h);
        int n = names.size();
        float bx = x + w / 2f, by = y + h * 0.36f, S = Math.min(h * 0.42f, w * 0.28f);
        boolean dead = deadAt >= 0;
        float shake = hitFlash > 0 || (dead && t - deadAt < 0.6f) ? (float) Math.sin(t * 90) * 3f : 0f;
        if (!dead || t - deadAt < 0.7f) drawBoss(g, bx + shake, by, S);
        if (burstBoss) {
            burstBoss = false;
            fx.add(bx, by, 80, 0xFFFFD700, 170);
            fx.add(bx, by, 60, 0xFFFF6040, 140);
            fx.confetti(x, y + 4, w, 80);
        }
        // hp bar
        int bw = (int) (w * 0.6f), bxl = (int) (bx - bw / 2f);
        g.fill(bxl - 1, y + 11, bxl + bw + 1, y + 21, Ui.alpha(0xFF000000, 0.7f));
        float frac = Ui.clamp(hp / (float) hpMax, 0, 1);
        int barCol = hitFlash > 0 ? 0xFFFFFFFF : frac < 0.25f && Math.sin(t * 12) > 0 ? 0xFFFF9040 : 0xFFE03030;
        g.fill(bxl, y + 12, bxl + (int) (bw * frac), y + 20, barCol);
        center(g, f, def.a(), (int) bx, y + 2, 0xFFFFFFFF, 1f);
        icon(g, def.item(), x + 6, y + 6, 1f);

        int slotW = Math.max(14, w / n);
        int av = Math.max(8, Math.min(16, slotW - 3));
        int ay = y + h - av - 16;
        int curK = -1;
        for (int k = 0; k < m; k++) if (t >= evT[k] && t < evT[k] + 0.5f) curK = k;
        for (int i = 0; i < n; i++) {
            float ax = x + (i + 0.5f) * w / n;
            float bounce = curK >= 0 && who[curK] == i ? -4f * (float) Math.abs(Math.sin((t - evT[curK]) * 9)) : 0f;
            Avatar.draw(g, names.get(i), (int) ax - av / 2, (int) (ay + bounce), av);
            if (slotW >= 38) tag(g, f, names.get(i), (int) ax, ay + av + 2, slotW - 2, i == winner && dead ? 0xFFFFD700 : 0xFFFFFFFF);
        }
        for (int k = 0; k < m; k++) {
            if (t >= evT[k] && t < evT[k] + FLIGHT) {
                float u = (t - evT[k]) / FLIGHT;
                float ax = x + (who[k] + 0.5f) * w / n, ayy = ay + av / 2f;
                float px = ax + (bx - ax) * u, py = ayy + (by - ayy) * u;
                g.fill((int) px - 2, (int) py - 2, (int) px + 3, (int) py + 3, 0xFFFFE066);
                g.fill((int) (px - (bx - ax) * 0.05f) - 1, (int) (py - (by - ayy) * 0.05f) - 1, (int) (px - (bx - ax) * 0.05f) + 2, (int) (py - (by - ayy) * 0.05f) + 2, Ui.alpha(0xFFFFE066, 0.6f));
            }
        }
        for (float[] p : pops) {
            float age = t - p[0];
            if (age < 1f) {
                String s = "-" + (long) p[1];
                g.text(f, s, (int) (bx + (p[2] - 0.5f) * S) - f.width(s) / 2, (int) (by - S * 0.65f - age * 34), Ui.alpha(Ui.mix(0xFFFFE066, 0xFFFF5050, age), 1f - age * 0.6f), true);
            }
        }
        if (dead) center(g, f, "DEFEATED", (int) bx, (int) (by - 8), 0xFFFFD700, 2f);
        fx.draw(g);
    }
}

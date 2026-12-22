package com.tomberzz.gamble;

import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Horizontal races and vertical climbs. Every runner gets a finish time; the chosen winner's is the lowest. */
final class RaceGame extends Minigame {
    private static final float COUNTDOWN = 1.8f;

    private final boolean vertical;
    private final float[] total, phase, amp, prog;
    private final int[] rank;
    private int finished, leader;
    private float winnerAt = -1;
    private boolean burstPending;

    RaceGame(GameDef d, List<String> names, int winner, Random rng, boolean vertical) {
        super(d, names, winner, rng);
        this.vertical = vertical;
        int n = names.size();
        total = new float[n];
        phase = new float[n];
        amp = new float[n];
        prog = new float[n];
        rank = new int[n];
        float minOther = 99f;
        for (int i = 0; i < n; i++) {
            total[i] = 9.5f + rng.nextFloat() * 4f;
            phase[i] = rng.nextFloat() * 6.28f;
            amp[i] = 0.05f + rng.nextFloat() * 0.07f;
            if (i != winner) minOther = Math.min(minOther, total[i]);
        }
        total[winner] = n == 1 ? 10f : minOther - 1.1f;
        caption = "On your marks...";
    }

    @Override
    protected void step(float dt) {
        float r = Math.max(0f, t - COUNTDOWN);
        leader = 0;
        for (int i = 0; i < prog.length; i++) {
            float u = r / total[i];
            float base = Ui.clamp(u, 0, 1);
            float wob = amp[i] * (float) Math.sin(u * Math.PI * 5 + phase[i]) * u * (1 - u) * 4f;
            prog[i] = Ui.clamp(base + wob, 0, 1);
            if (u >= 1f && rank[i] == 0) {
                rank[i] = ++finished;
                if (i == winner) { winnerAt = t; burstPending = true; sound("entity.player.levelup", 0.8f, 1f); }
            }
            if (prog[i] > prog[leader]) leader = i;
        }
        if (winnerAt > 0) caption = names.get(winner) + " wins!";
        else if (t < COUNTDOWN) caption = "Get ready...";
        else caption = "In front: " + names.get(leader);
        if (winnerAt > 0 && t > winnerAt + 3f) done = true;
    }

    @Override
    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h) {
        stage(g, x, y, w, h);
        int n = names.size();
        if (!vertical) drawHorizontal(g, f, x, y, w, h, n); else drawVertical(g, f, x, y, w, h, n);
        if (t < COUNTDOWN + 0.7f) {
            String s = t < 0.6f ? "3" : t < 1.2f ? "2" : t < COUNTDOWN ? "1" : "GO!";
            center(g, f, s, x + w / 2, y + h / 2 - 12, 0xFFFFFFFF, 3f);
        }
        fx.draw(g);
    }

    private void drawHorizontal(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h, int n) {
        int laneH = Math.max(12, Math.min(26, (h - 36) / n));
        int totalH = laneH * n;
        int sy = y + (h - totalH) / 2 + 6;
        int x0 = x + 10, xf = x + w - 26;
        int av = Math.min(laneH - 2, 14);
        for (int i = 0; i < n; i++) {
            int ly = sy + i * laneH;
            g.fill(x + 2, ly, x + w - 2, ly + laneH - 1, Ui.alpha(0xFF000000, i % 2 == 0 ? 0.14f : 0.06f));
        }
        for (int yy = sy, k = 0; yy < sy + totalH; yy += 4, k++) {
            g.fill(xf, yy, xf + 3, yy + 4, k % 2 == 0 ? 0xFFFFFFFF : 0xFF111111);
            g.fill(xf + 3, yy, xf + 6, yy + 4, k % 2 == 0 ? 0xFF111111 : 0xFFFFFFFF);
        }
        for (int i = 0; i < n; i++) {
            int ly = sy + i * laneH;
            int rx = (int) (x0 + av + 2 + prog[i] * (xf - x0 - av * 2 - 4));
            int ry = ly + (laneH - av) / 2;
            g.fill(x0, ly + laneH / 2, rx, ly + laneH / 2 + 1, Ui.alpha(0xFFFFFFFF, 0.15f));
            icon(g, def.item(), rx - av - 1, ry, av / 16f);
            Avatar.draw(g, names.get(i), rx, ry, av);
            if (laneH >= 10) {
                String nm = trim(f, names.get(i), Math.max(0, xf - (rx + av + 3) - 4));
                if (!nm.isEmpty()) g.text(f, nm, rx + av + 3, ly + (laneH - 8) / 2, i == leader && winnerAt < 0 ? 0xFFFFD700 : 0xFFFFFFFF, true);
            }
            if (rank[i] > 0) g.text(f, "#" + rank[i], xf + 8, ly + (laneH - 8) / 2, rank[i] == 1 ? 0xFFFFD700 : 0xFFDDDDDD, true);
            if (burstPending && i == winner) {
                fx.add(rx + av / 2f, ry + av / 2f, 40, 0xFFFFD700, 130);
                fx.confetti(x, y + 4, w, 70);
                burstPending = false;
            }
        }
    }

    private void drawVertical(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h, int n) {
        int laneW = Math.max(16, Math.min(60, (w - 24) / n));
        int totalW = laneW * n;
        int sx = x + (w - totalW) / 2;
        int yTop = y + 34, yBot = y + h - 12;
        int av = Math.min(laneW - 4, 16);
        for (int i = 0; i < n; i++) {
            int lx = sx + i * laneW;
            g.fill(lx, yTop, lx + laneW - 1, yBot, Ui.alpha(0xFF000000, i % 2 == 0 ? 0.14f : 0.06f));
            icon(g, def.item(), lx + (laneW - 12) / 2f, yBot - 12, 0.75f);
        }
        for (int xx = sx, k = 0; xx < sx + totalW; xx += 4, k++) {
            g.fill(xx, yTop - 6, xx + 4, yTop - 3, k % 2 == 0 ? 0xFFFFFFFF : 0xFF111111);
            g.fill(xx, yTop - 3, xx + 4, yTop, k % 2 == 0 ? 0xFF111111 : 0xFFFFFFFF);
        }
        for (int i = 0; i < n; i++) {
            int lx = sx + i * laneW;
            int ry = (int) (yBot - av - 12 - prog[i] * (yBot - yTop - av - 14));
            int rx = lx + (laneW - av) / 2;
            Avatar.draw(g, names.get(i), rx, ry, av);
            tag(g, f, names.get(i), lx + laneW / 2, ry - 11, laneW - 1, i == leader && winnerAt < 0 ? 0xFFFFD700 : 0xFFFFFFFF);
            if (rank[i] > 0) g.text(f, "#" + rank[i], lx + laneW / 2 - 6, yTop - 16, rank[i] == 1 ? 0xFFFFD700 : 0xFFDDDDDD, true);
            if (burstPending && i == winner) {
                fx.add(rx + av / 2f, ry + av / 2f, 40, 0xFFFFD700, 130);
                fx.confetti(x, y + 4, w, 70);
                burstPending = false;
            }
        }
    }
}

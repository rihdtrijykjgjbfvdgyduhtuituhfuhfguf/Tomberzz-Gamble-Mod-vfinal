package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Contestants perform one by one and get a score; the chosen winner always has the highest. */
final class MeterGame extends Minigame {
    private static final float START = 1.3f, SLOT = 2.0f, FILL_AT = 0.35f, FILL_FOR = 1.15f;

    private final float[] score;
    private final int[] order;
    private final boolean[] revealed;
    private final int n;
    private int lastSlot = -1;
    private float endT = -1;
    private boolean burstWin;

    MeterGame(GameDef d, List<String> names, int winner, Random rng) {
        super(d, names, winner, rng);
        n = names.size();
        score = new float[n];
        revealed = new boolean[n];
        float max = 0;
        for (int i = 0; i < n; i++) {
            if (i == winner) continue;
            score[i] = 35f + rng.nextFloat() * 52f;
            max = Math.max(max, score[i]);
        }
        score[winner] = Math.min(99f, max + 4f + rng.nextFloat() * 6f);
        List<Integer> others = new ArrayList<>();
        for (int i = 0; i < n; i++) if (i != winner) others.add(i);
        Collections.shuffle(others, rng);
        order = new int[n];
        for (int k = 0; k < others.size(); k++) order[k] = others.get(k);
        order[n - 1] = winner;
        caption = "Get ready!";
    }

    private String shown(int i) { return Math.round(score[i] * 1.4f) + " " + def.a(); }

    @Override
    protected void step(float dt) {
        float total = START + n * SLOT;
        int slot = t < START ? -1 : (int) ((t - START) / SLOT);
        if (slot >= 0 && slot < n && slot != lastSlot) {
            lastSlot = slot;
            sound(def.b(), 0.8f, 0.7f + score[order[slot]] / 130f);
        }
        for (int k = 0; k < n; k++) {
            float ph = t - START - k * SLOT;
            if (ph >= FILL_AT + FILL_FOR) revealed[order[k]] = true;
        }
        if (t >= total) {
            caption = names.get(winner) + " wins with " + shown(winner) + "!";
            if (endT < 0) { endT = t; burstWin = true; sound("entity.player.levelup", 0.8f, 1f); }
            if (t > total + 3.2f) done = true;
        } else if (slot >= 0) {
            caption = names.get(order[slot]) + " is up!";
        }
    }

    @Override
    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h) {
        stage(g, x, y, w, h);
        int slot = t < START ? -1 : Math.min(n - 1, (int) ((t - START) / SLOT));
        float ph = slot < 0 ? 0f : t - START - slot * SLOT;
        boolean finale = endT >= 0;
        int leftW = (int) (w * 0.56f);
        int cx = x + leftW / 2;
        icon(g, def.item(), x + 6, y + 6, 1f);

        if (slot < 0) {
            center(g, f, "GET READY", cx, y + h / 2 - 10, 0xFFFFFFFF, 2f);
        } else if (!finale) {
            int who = order[slot];
            float slide = Ui.easeOut(ph / 0.3f);
            int av = 44;
            int ay = (int) (y + h * 0.18f + (1 - slide) * -30 + Math.abs((float) Math.sin(t * 8)) * -3f);
            Avatar.draw(g, names.get(who), cx - av / 2, ay, av);
            center(g, f, trim(f, names.get(who), leftW - 20), cx, ay + av + 6, 0xFFFFFFFF, 1.3f);
            float fill = Ui.easeOut(Ui.clamp((ph - FILL_AT) / FILL_FOR, 0, 1)) * score[who] / 100f;
            fill += (float) Math.sin(t * 40) * 0.01f * (ph > FILL_AT && ph < FILL_AT + FILL_FOR ? 1 : 0);
            int gw = leftW - 40, gx = x + 20, gy = ay + av + 26;
            g.fill(gx - 1, gy - 1, gx + gw + 1, gy + 13, Ui.alpha(0xFF000000, 0.7f));
            int col = Ui.mix(0xFF4ADE80, 0xFFFF4040, Ui.clamp(fill, 0, 1));
            g.fill(gx, gy, gx + (int) (gw * Ui.clamp(fill, 0, 1)), gy + 12, col);
            for (int k = 1; k < 10; k++) g.fill(gx + gw * k / 10, gy, gx + gw * k / 10 + 1, gy + 12, Ui.alpha(0xFFFFFFFF, 0.2f));
            String val = Math.round(fill * 100f * 1.4f) + " " + def.a();
            center(g, f, val, cx, gy + 18, 0xFFFFE066, 1.6f);
        } else {
            center(g, f, "CHAMPION", cx, y + 24, 0xFFFFD700, 2f);
            Avatar.draw(g, names.get(winner), cx - 26, y + 50, 52);
            center(g, f, trim(f, names.get(winner), leftW - 20), cx, y + 108, 0xFFFFFFFF, 1.5f);
            center(g, f, shown(winner), cx, y + 128, 0xFFFFE066, 1.4f);
            if (burstWin) { burstWin = false; fx.add(cx, y + 76, 60, 0xFFFFD700, 150); fx.confetti(x, y + 4, w, 90); }
        }

        // leaderboard of everyone revealed so far
        List<Integer> board = new ArrayList<>();
        for (int i = 0; i < n; i++) if (revealed[i]) board.add(i);
        board.sort((a, b) -> Float.compare(score[b], score[a]));
        int rowH = Math.max(11, Math.min(18, (h - 34) / Math.max(1, n)));
        int lx = x + leftW + 6, lw = w - leftW - 12;
        g.text(f, "LEADERBOARD", lx, y + 8, 0xFFFFFFFF, true);
        for (int r = 0; r < board.size(); r++) {
            int i = board.get(r);
            int ry = y + 22 + r * rowH;
            boolean top = r == 0;
            g.fill(lx, ry, lx + lw, ry + rowH - 1, Ui.alpha(top ? 0xFFFFD700 : 0xFF000000, top ? 0.3f : 0.3f));
            g.fill(lx, ry, lx + (int) (lw * score[i] / 100f), ry + rowH - 1, Ui.alpha(0xFFFFFFFF, 0.12f));
            int av = Math.min(rowH - 2, 12);
            Avatar.draw(g, names.get(i), lx + 2, ry + (rowH - av) / 2, av);
            g.text(f, "#" + (r + 1), lx + av + 5, ry + (rowH - 8) / 2, top ? 0xFFFFD700 : 0xFFBBBBBB, false);
            String sc = shown(i);
            int nx = lx + av + 22;
            String nm = trim(f, names.get(i), Math.max(0, lw - (nx - lx) - f.width(sc) - 8));
            g.text(f, nm, nx, ry + (rowH - 8) / 2, 0xFFFFFFFF, false);
            g.text(f, sc, lx + lw - f.width(sc) - 3, ry + (rowH - 8) / 2, 0xFFFFE066, false);
        }
        fx.draw(g);
    }
}

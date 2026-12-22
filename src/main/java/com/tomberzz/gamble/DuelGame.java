package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** A knockout bracket. Every match result is planned so the chosen winner wins all of theirs. */
final class DuelGame extends Minigame {
    private static final float START = 1.6f, DUR = 1.7f;
    private static final String[] RPS_ITEM = {"stone", "paper", "shears"};
    private static final String[] RPS_NAME = {"ROCK", "PAPER", "SHEARS"};

    private final List<int[]> matches = new ArrayList<>(); // {a, b, winner, round, winnerChoice}
    private final boolean[] eliminated;
    private final boolean rps;
    private int doneMatches, lastHitSlot = -1;
    private float endT = -1;
    private boolean burstWin;

    DuelGame(GameDef d, List<String> names, int winner, Random rng) {
        super(d, names, winner, rng);
        rps = d.a().equals("rps");
        int n = names.size();
        eliminated = new boolean[n];
        List<Integer> cur = new ArrayList<>();
        for (int i = 0; i < n; i++) cur.add(i);
        Collections.shuffle(cur, rng);
        int round = 1;
        while (cur.size() > 1) {
            List<Integer> next = new ArrayList<>();
            for (int i = 0; i < cur.size(); i += 2) {
                if (i + 1 >= cur.size()) { next.add(cur.get(i)); continue; }
                int a = cur.get(i), b = cur.get(i + 1);
                int w = (a == winner || b == winner) ? winner : (rng.nextBoolean() ? a : b);
                matches.add(new int[]{a, b, w, round, rng.nextInt(3)});
                next.add(w);
            }
            cur = next;
            round++;
        }
        caption = n > 1 ? "The bracket is set!" : names.get(0) + " wins by default!";
    }

    @Override
    protected void step(float dt) {
        int k = t < START ? -1 : (int) ((t - START) / DUR);
        while (doneMatches < matches.size() && t >= START + (doneMatches + 1) * DUR - 0.05f) {
            int[] m = matches.get(doneMatches);
            eliminated[m[0] == m[2] ? m[1] : m[0]] = true;
            doneMatches++;
        }
        if (k >= 0 && k < matches.size()) {
            int[] m = matches.get(k);
            caption = "Round " + m[3] + ": " + names.get(m[0]) + " vs " + names.get(m[1]);
            float ph = t - START - k * DUR;
            int slot = k * 10 + (int) (ph / 0.28f);
            if (!rps && ph > 0.4f && ph < 1.3f && slot != lastHitSlot) { lastHitSlot = slot; sound("entity.player.attack.sweep", 0.3f, 1f); }
        }
        if (doneMatches >= matches.size()) {
            caption = names.get(winner) + " is the champion!";
            if (endT < 0) { endT = t; burstWin = true; sound("entity.player.levelup", 0.9f, 1f); }
            if (t > endT + 3.2f) done = true;
        }
    }

    @Override
    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h) {
        stage(g, x, y, w, h);
        int n = names.size();
        icon(g, def.item(), x + 6, y + 6, 1f);
        int k = t < START ? -1 : Math.min(matches.size() - 1, (int) ((t - START) / DUR));
        int cxL = x + (int) (w * 0.26f), cxR = x + (int) (w * 0.74f), cy = y + h / 2 - 14;
        int av = Math.max(24, Math.min(44, h / 5));

        if (k < 0 || matches.isEmpty()) {
            center(g, f, "FIGHT NIGHT", x + w / 2, y + h / 2 - 20, 0xFFFFFFFF, 2f);
        } else if (endT >= 0) {
            center(g, f, "CHAMPION", x + w / 2, y + 28, 0xFFFFD700, 2f);
            Avatar.draw(g, names.get(winner), x + w / 2 - 28, y + 54, 56);
            center(g, f, trim(f, names.get(winner), w - 30), x + w / 2, y + 118, 0xFFFFFFFF, 1.5f);
            if (burstWin) { burstWin = false; fx.add(x + w / 2f, y + 82, 70, 0xFFFFD700, 160); fx.confetti(x, y + 4, w, 90); }
        } else {
            int[] m = matches.get(k);
            float ph = t - START - k * DUR;
            float intro = Ui.easeOut(ph / 0.35f);
            boolean result = ph > 1.25f;
            center(g, f, "ROUND " + m[3], x + w / 2, y + 8, 0xFFFFFFFF, 1.2f);
            int ax = (int) (cxL - (1 - intro) * 60), bx = (int) (cxR + (1 - intro) * 60);
            float lungeA = !rps && ph > 0.4f && !result ? (float) Math.sin(ph * 20) * 10f : 0f;
            float lungeB = !rps && ph > 0.4f && !result ? (float) Math.sin(ph * 20 + 3) * -10f : 0f;
            boolean aLost = m[2] != m[0], bLost = m[2] != m[1];
            int ay = cy + (result && aLost ? (int) ((ph - 1.25f) * 60) : 0);
            int by = cy + (result && bLost ? (int) ((ph - 1.25f) * 60) : 0);
            Avatar.draw(g, names.get(m[0]), (int) (ax - av / 2 + lungeA), ay, av);
            Avatar.draw(g, names.get(m[1]), (int) (bx - av / 2 + lungeB), by, av);
            tag(g, f, names.get(m[0]), ax, cy + av + 4, w / 2 - 20, result && !aLost ? 0xFFFFD700 : 0xFFFFFFFF);
            tag(g, f, names.get(m[1]), bx, cy + av + 4, w / 2 - 20, result && !bLost ? 0xFFFFD700 : 0xFFFFFFFF);
            if (rps) {
                String[] words = {"ROCK...", "PAPER...", "SHEARS...", "SHOOT!"};
                int wi = ph < 0.4f ? -1 : (int) Math.min(3, (ph - 0.4f) / 0.22f);
                if (wi >= 0 && ph < 1.1f) center(g, f, words[wi], x + w / 2, cy + 2, 0xFFFFE066, 1.6f);
                if (ph >= 1.05f) {
                    int wc = m[4], lc = (wc + 2) % 3;
                    int ca = aLost ? lc : wc, cb = bLost ? lc : wc;
                    icon(g, RPS_ITEM[ca], ax - 16, cy - 40, 2f);
                    icon(g, RPS_ITEM[cb], bx - 16, cy - 40, 2f);
                    center(g, f, RPS_NAME[ca], ax, cy - 52, 0xFFFFFFFF, 1f);
                    center(g, f, RPS_NAME[cb], bx, cy - 52, 0xFFFFFFFF, 1f);
                }
            } else {
                float hpA = result ? (aLost ? 0f : 0.45f) : 1f - Ui.clamp((ph - 0.4f) / 0.85f, 0, 1) * (aLost ? 1f : 0.55f);
                float hpB = result ? (bLost ? 0f : 0.45f) : 1f - Ui.clamp((ph - 0.4f) / 0.85f, 0, 1) * (bLost ? 1f : 0.55f);
                hpBar(g, ax - 34, cy - 14, 68, hpA);
                hpBar(g, bx - 34, cy - 14, 68, hpB);
                if (ph > 0.4f && ph < 1.25f && Math.sin(ph * 20) > 0.7) fx.add(x + w / 2f, cy + av / 2f, 4, 0xFFFFE066, 90);
                center(g, f, "VS", x + w / 2, cy + av / 2 - 6, 0xFFFFFFFF, 1.5f);
            }
            if (result) center(g, f, names.get(m[2]) + " advances!", x + w / 2, y + h - 52, 0xFFFFD700, 1.2f);
        }

        // bracket strip
        int sw = Math.max(9, Math.min(14, (w - 16) / Math.max(1, n) - 2));
        int sx = x + (w - n * (sw + 2)) / 2, sy = y + h - 22;
        for (int i = 0; i < n; i++) {
            Avatar.draw(g, names.get(i), sx + i * (sw + 2), sy, sw);
            if (eliminated[i]) {
                g.fill(sx + i * (sw + 2), sy, sx + i * (sw + 2) + sw, sy + sw, Ui.alpha(0xFF000000, 0.6f));
                g.fill(sx + i * (sw + 2) + 1, sy + sw / 2, sx + i * (sw + 2) + sw - 1, sy + sw / 2 + 1, 0xFFFF4040);
            } else if (endT >= 0 && i == winner) {
                Ui.outline(g, sx + i * (sw + 2) - 1, sy - 1, sw + 2, sw + 2, 0xFFFFD700);
            }
        }
        fx.draw(g);
    }

    private void hpBar(GuiGraphicsExtractor g, int x, int y, int w, float frac) {
        g.fill(x - 1, y - 1, x + w + 1, y + 5, Ui.alpha(0xFF000000, 0.7f));
        g.fill(x, y, x + (int) (w * Ui.clamp(frac, 0, 1)), y + 4, frac > 0.5f ? 0xFF4ADE80 : frac > 0.2f ? 0xFFFFC030 : 0xFFE03030);
    }
}

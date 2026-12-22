package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** A bomb is passed around a circle. The explosions are planned so the chosen winner is the last one left. */
final class PotatoGame extends Minigame {
    private static final float START = 1.8f, EXPLODE = 0.9f, GAP = 0.6f;

    private final boolean[] out;
    private final float[] outAt;
    private final List<int[]> rounds = new ArrayList<>(); // each round: holders in order, last one explodes
    private final List<float[]> times = new ArrayList<>(); // pass start times (+ explosion time as last)
    private float endT = -1, lastBoom;
    private boolean burstWin;
    private final List<int[]> boomPending = new ArrayList<>();
    private int boomIdx;

    PotatoGame(GameDef d, List<String> names, int winner, Random rng) {
        super(d, names, winner, rng);
        int n = names.size();
        out = new boolean[n];
        outAt = new float[n];
        List<Integer> victims = new ArrayList<>();
        for (int i = 0; i < n; i++) if (i != winner) victims.add(i);
        Collections.shuffle(victims, rng);
        List<Integer> aliveList = new ArrayList<>();
        for (int i = 0; i < n; i++) aliveList.add(i);
        float clock = START;
        int holder = rng.nextInt(n);
        for (int v : victims) {
            int passes = 4 + rng.nextInt(5);
            int[] seq = new int[passes + 1];
            float[] tm = new float[passes + 2];
            seq[0] = holder;
            tm[0] = clock;
            float pd = 0.45f;
            for (int k = 1; k <= passes; k++) {
                int next;
                if (k == passes) next = v;
                else {
                    do { next = aliveList.get(rng.nextInt(aliveList.size())); } while (next == seq[k - 1] && aliveList.size() > 1);
                }
                seq[k] = next;
                clock += pd;
                tm[k] = clock;
                pd = Math.max(0.22f, pd - 0.03f);
            }
            clock += 0.5f;
            tm[passes + 1] = clock; // explosion time
            rounds.add(seq);
            times.add(tm);
            clock += EXPLODE + GAP;
            aliveList.remove((Integer) v);
            holder = aliveList.get(rng.nextInt(aliveList.size()));
        }
        lastBoom = victims.isEmpty() ? 0f : clock - GAP;
        caption = "Pass it on!";
    }

    @Override
    protected void step(float dt) {
        while (boomIdx < rounds.size() && t >= times.get(boomIdx)[times.get(boomIdx).length - 1]) {
            int[] seq = rounds.get(boomIdx);
            int v = seq[seq.length - 1];
            out[v] = true;
            outAt[v] = t;
            boomPending.add(new int[]{v});
            sound("entity.generic.explode", 0.7f, 1f);
            boomIdx++;
        }
        if (boomIdx >= rounds.size()) {
            caption = names.get(winner) + " survives!";
            if (endT < 0) { endT = t; burstWin = true; sound("entity.player.levelup", 0.8f, 1f); }
            if (t > endT + 3f) done = true;
        } else {
            int left = names.size() - boomIdx;
            caption = left + " left - the fuse is lit!";
        }
    }

    private float[] pos(int i, int cx, int cy, int rx, int ry) {
        double a = -Math.PI / 2 + i * Math.PI * 2 / names.size();
        return new float[]{cx + (float) Math.cos(a) * rx, cy + (float) Math.sin(a) * ry};
    }

    @Override
    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h) {
        stage(g, x, y, w, h);
        int n = names.size();
        int cx = x + w / 2, cy = y + h / 2 + 6;
        int rx = Math.max(40, w / 2 - 40), ry = Math.max(30, h / 2 - 34);
        int av = Math.max(10, Math.min(20, (int) (2 * Math.PI * Math.min(rx, ry) / n) - 4));
        icon(g, def.item(), x + 6, y + 6, 1f);

        // where is the bomb?
        float bxp = cx, byp = cy;
        boolean flying = false;
        float flick = 0.5f + 0.5f * (float) Math.sin(t * 30);
        if (boomIdx < rounds.size()) {
            int[] seq = rounds.get(boomIdx);
            float[] tm = times.get(boomIdx);
            if (t >= tm[0]) {
                int k = 0;
                while (k + 1 < seq.length && t >= tm[k + 1]) k++;
                float[] a = pos(seq[k], cx, cy, rx, ry);
                if (k + 1 < seq.length) {
                    float[] b = pos(seq[k + 1], cx, cy, rx, ry);
                    float dur = tm[k + 1] - tm[k];
                    float u = Ui.clamp((t - tm[k]) / Math.max(0.05f, dur * 0.7f), 0, 1);
                    bxp = a[0] + (b[0] - a[0]) * u;
                    byp = a[1] + (b[1] - a[1]) * u - (float) Math.sin(u * Math.PI) * 14f;
                    flying = true;
                } else { bxp = a[0]; byp = a[1]; }
            } else {
                int[] s0 = rounds.get(boomIdx);
                float[] a = pos(s0[0], cx, cy, rx, ry);
                bxp = a[0]; byp = a[1];
            }
        }
        for (int i = 0; i < n; i++) {
            float[] p = pos(i, cx, cy, rx, ry);
            if (out[i] && t - outAt[i] > 0.9f) continue;
            int size = out[i] ? Math.max(3, (int) (av * (1f - (t - outAt[i]) / 0.9f))) : av;
            Avatar.draw(g, names.get(i), (int) p[0] - size / 2, (int) p[1] - size / 2, size);
            if (!out[i]) tag(g, f, names.get(i), (int) p[0], (int) p[1] + av / 2 + 2, 70, i == winner && endT >= 0 ? 0xFFFFD700 : 0xFFFFFFFF);
            if (burstWin && i == winner) { fx.add(p[0], p[1], 45, 0xFFFFD700, 130); fx.confetti(x, y + 4, w, 70); burstWin = false; }
        }
        if (boomIdx < rounds.size()) {
            disk(g, (int) bxp, (int) byp, 11, Ui.alpha(flick > 0.5f ? 0xFFFF5030 : 0xFFFFC030, 0.25f + 0.2f * flick));
            icon(g, def.item(), bxp - 8, byp - 8, 1f);
            g.fill((int) bxp + 5, (int) byp - 10, (int) bxp + 8, (int) byp - 7, flick > 0.5f ? 0xFFFFE060 : 0xFFFF6020);
        }
        for (int[] bp : boomPending) {
            float[] p = pos(bp[0], cx, cy, rx, ry);
            fx.add(p[0], p[1], 70, 0xFFFF8030, 190);
            fx.add(p[0], p[1], 30, 0xFFFFE060, 120);
            Ui.glow(g, (int) p[0] - 14, (int) p[1] - 14, 28, 28, 0xFFFFA030, 4, 1f);
        }
        boomPending.clear();
        fx.draw(g);
    }
}

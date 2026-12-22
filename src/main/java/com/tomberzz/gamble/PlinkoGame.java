package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Players drop through a peg board. Every path is planned so only the chosen winner ends in the WIN slot. */
final class PlinkoGame extends Minigame {
    private static final int ROWS = 8;
    private static final float ROW_T = 0.27f;

    private final int n, winBin;
    private final int[][] dir;
    private final int[] bin;
    private final float[] dropAt;
    private final boolean[] landed;
    private final int[] stack;
    private float endT = -1;
    private boolean burstWin;

    PlinkoGame(GameDef d, List<String> names, int winner, Random rng) {
        super(d, names, winner, rng);
        n = names.size();
        winBin = 1 + rng.nextInt(ROWS - 1);
        dir = new int[n][ROWS];
        bin = new int[n];
        dropAt = new float[n];
        landed = new boolean[n];
        stack = new int[ROWS + 1];
        List<Integer> others = new ArrayList<>();
        for (int i = 0; i < n; i++) if (i != winner) others.add(i);
        Collections.shuffle(others, rng);
        List<Integer> seq = new ArrayList<>(others);
        seq.add(winner);
        for (int k = 0; k < seq.size(); k++) dropAt[seq.get(k)] = 1.6f + k * 0.85f;
        for (int i = 0; i < n; i++) {
            if (i == winner) {
                List<Integer> bits = new ArrayList<>();
                for (int k = 0; k < ROWS; k++) bits.add(k < winBin ? 1 : 0);
                Collections.shuffle(bits, rng);
                for (int k = 0; k < ROWS; k++) dir[i][k] = bits.get(k);
                bin[i] = winBin;
            } else {
                int rights;
                do {
                    rights = 0;
                    for (int k = 0; k < ROWS; k++) { dir[i][k] = rng.nextBoolean() ? 1 : 0; rights += dir[i][k]; }
                } while (rights == winBin);
                bin[i] = rights;
            }
        }
        caption = "Drop it like it's hot...";
    }

    @Override
    protected void step(float dt) {
        String last = "";
        for (int i = 0; i < n; i++) {
            float tau = t - dropAt[i];
            if (tau >= 0 && tau < ROWS * ROW_T) last = names.get(i);
            if (!landed[i] && tau >= ROWS * ROW_T) {
                landed[i] = true;
                stack[bin[i]]++;
                sound("block.gravel.hit", 0.3f, 1f);
                if (i == winner) { endT = t; burstWin = true; sound("entity.player.levelup", 0.9f, 1f); }
            }
        }
        if (endT >= 0) {
            caption = names.get(winner) + " hit the WIN slot!";
            if (t > endT + 3f) done = true;
        } else if (!last.isEmpty()) {
            caption = last + " is dropping...";
        }
    }

    @Override
    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h) {
        stage(g, x, y, w, h);
        int sx = Math.max(14, Math.min(34, (w - 30) / (ROWS + 2)));
        int sy = Math.max(12, (h - 70) / (ROWS + 1));
        int cx = x + w / 2, top = y + 26;
        icon(g, def.item(), x + 6, y + 6, 1f);
        for (int r = 0; r < ROWS; r++) {
            for (int j = 0; j <= r; j++) {
                int px = cx + (int) ((j - r / 2f) * sx), py = top + r * sy;
                g.fill(px - 1, py - 1, px + 2, py + 2, 0xFFE8E8E8);
            }
        }
        int binY = top + ROWS * sy + 4;
        for (int b = 0; b <= ROWS; b++) {
            int bxp = cx + (int) ((b - ROWS / 2f) * sx);
            boolean win = b == winBin;
            g.fill(bxp - sx / 2 + 1, binY, bxp + sx / 2, binY + 40, Ui.alpha(win ? 0xFFFFD700 : 0xFF000000, win ? 0.28f : 0.25f));
            g.fill(bxp - sx / 2, binY, bxp - sx / 2 + 1, binY + 40, Ui.alpha(0xFFFFFFFF, 0.3f));
            if (win) center(g, f, "WIN", bxp, binY + 2, 0xFFFFD700, 1f);
        }
        int av = Math.max(8, Math.min(14, sx - 4));
        for (int i = 0; i < n; i++) {
            float tau = t - dropAt[i];
            if (tau < 0) continue;
            float px, py;
            if (tau >= ROWS * ROW_T) {
                int b = bin[i];
                int placed = 0;
                for (int j = 0; j < i; j++) if (landed[j] && bin[j] == b) placed++;
                px = cx + (b - ROWS / 2f) * sx;
                py = binY + 38 - av - placed * (av - 2) % 34;
            } else {
                int k = (int) (tau / ROW_T);
                float u = (tau - k * ROW_T) / ROW_T;
                int rr = 0;
                for (int q = 0; q < k; q++) rr += dir[i][q];
                float ax = cx + (rr - k / 2f) * sx, ay = top + k * sy - (k == 0 ? sy * 0.7f : 0);
                int rr2 = k < ROWS ? rr + dir[i][k] : rr;
                float bx2 = cx + (rr2 - (k + 1) / 2f) * sx, by2 = k + 1 >= ROWS ? binY + 4 : top + (k + 1) * sy;
                if (k == 0) { ax = cx; }
                px = ax + (bx2 - ax) * u;
                py = ay + (by2 - ay) * u - (float) Math.sin(u * Math.PI) * 5f;
            }
            Avatar.draw(g, names.get(i), (int) px - av / 2, (int) py - av / 2, av);
            if (tau < ROWS * ROW_T) tag(g, f, names.get(i), (int) px, (int) py - av / 2 - 11, 70, i == winner ? 0xFFFFD700 : 0xFFFFFFFF);
            if (burstWin && i == winner) { burstWin = false; fx.add(px, py, 60, 0xFFFFD700, 160); fx.confetti(x, y + 4, w, 80); }
        }
        fx.draw(g);
    }
}

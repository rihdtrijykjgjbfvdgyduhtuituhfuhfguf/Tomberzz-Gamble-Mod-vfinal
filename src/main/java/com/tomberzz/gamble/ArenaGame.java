package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** Players stand on a tile floor that crumbles. The elimination order is fixed up front with the winner last. */
final class ArenaGame extends Minigame {
    private final int cols, rows;
    private final boolean[][] alive, warned;
    private final int[] tx, ty;
    private final float[] posX, posY, moveTimer, fall;
    private final boolean[] out, frozen;
    private final int[] order;
    private final float[] evT;
    private final List<int[]> doomed = new ArrayList<>();
    private final List<int[]> dust = new ArrayList<>();
    private int nextEv;
    private boolean warnStarted, burstWin;
    private float endT = -1;

    ArenaGame(GameDef d, List<String> names, int winner, Random rng) {
        super(d, names, winner, rng);
        int n = names.size();
        cols = Math.max(6, (int) Math.ceil(Math.sqrt(n * 3.0)));
        rows = Math.max(4, (int) Math.ceil(n * 2.2 / cols));
        alive = new boolean[rows][cols];
        warned = new boolean[rows][cols];
        for (boolean[] r : alive) java.util.Arrays.fill(r, true);
        tx = new int[n]; ty = new int[n];
        posX = new float[n]; posY = new float[n];
        moveTimer = new float[n]; fall = new float[n];
        out = new boolean[n]; frozen = new boolean[n];
        List<int[]> tiles = new ArrayList<>();
        for (int r = 0; r < rows; r++) for (int c = 0; c < cols; c++) tiles.add(new int[]{c, r});
        Collections.shuffle(tiles, rng);
        for (int i = 0; i < n; i++) {
            tx[i] = tiles.get(i)[0]; ty[i] = tiles.get(i)[1];
            posX[i] = tx[i] + 0.5f; posY[i] = ty[i] + 0.5f;
            moveTimer[i] = rng.nextFloat() * 1.2f;
        }
        List<Integer> others = new ArrayList<>();
        for (int i = 0; i < n; i++) if (i != winner) others.add(i);
        Collections.shuffle(others, rng);
        order = new int[others.size()];
        evT = new float[order.length];
        float gap = Math.max(0.55f, 10f / Math.max(1, order.length));
        for (int k = 0; k < order.length; k++) { order[k] = others.get(k); evT[k] = 2.8f + k * gap; }
        caption = n + " players";
    }

    private boolean occupied(int c, int r, int except) {
        for (int j = 0; j < tx.length; j++) if (j != except && !out[j] && tx[j] == c && ty[j] == r) return true;
        return false;
    }

    @Override
    protected void step(float dt) {
        if (nextEv < order.length) {
            int v = order[nextEv];
            float te = evT[nextEv];
            if (!warnStarted && t >= te - 0.8f) {
                warnStarted = true;
                frozen[v] = true;
                doomed.clear();
                doomed.add(new int[]{tx[v], ty[v]});
                warned[ty[v]][tx[v]] = true;
                for (int k = 0; k < 2; k++) {
                    for (int tries = 0; tries < 12; tries++) {
                        int c = rng.nextInt(cols), r = rng.nextInt(rows);
                        if (alive[r][c] && !warned[r][c] && !occupied(c, r, -1)) { warned[r][c] = true; doomed.add(new int[]{c, r}); break; }
                    }
                }
            }
            if (t >= te) {
                for (int[] dd : doomed) { alive[dd[1]][dd[0]] = false; warned[dd[1]][dd[0]] = false; dust.add(dd); }
                doomed.clear();
                out[v] = true;
                fall[v] = 0.001f;
                nextEv++;
                warnStarted = false;
                sound("entity.generic.explode", 0.25f, 1.4f);
            }
        }
        for (int i = 0; i < tx.length; i++) {
            if (out[i]) { fall[i] += dt; continue; }
            if (!frozen[i]) {
                moveTimer[i] -= dt;
                if (moveTimer[i] <= 0) {
                    moveTimer[i] = 0.7f + rng.nextFloat();
                    int[][] dirs = {{1, 0}, {-1, 0}, {0, 1}, {0, -1}};
                    List<int[]> opts = new ArrayList<>();
                    for (int[] dd : dirs) {
                        int nc = tx[i] + dd[0], nr = ty[i] + dd[1];
                        if (nc >= 0 && nr >= 0 && nc < cols && nr < rows && alive[nr][nc] && !warned[nr][nc] && !occupied(nc, nr, i)) opts.add(new int[]{nc, nr});
                    }
                    if (!opts.isEmpty()) { int[] pick = opts.get(rng.nextInt(opts.size())); tx[i] = pick[0]; ty[i] = pick[1]; }
                }
            }
            posX[i] += (tx[i] + 0.5f - posX[i]) * Math.min(1f, dt * 6f);
            posY[i] += (ty[i] + 0.5f - posY[i]) * Math.min(1f, dt * 6f);
        }
        if (nextEv >= order.length) {
            caption = names.get(winner) + " survives!";
            if (endT < 0) { endT = t; burstWin = true; sound("entity.player.levelup", 0.8f, 1f); }
            if (t > endT + 3f) done = true;
        } else {
            caption = (names.size() - nextEv) + " left";
        }
    }

    @Override
    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h) {
        stage(g, x, y, w, h);
        int cs = Math.max(10, Math.min(38, Math.min((w - 16) / cols, (h - 40) / rows)));
        int bw = cs * cols, bh = cs * rows;
        int ox = x + (w - bw) / 2, oy = y + (h - bh) / 2 + 6;
        g.fill(ox - 2, oy - 2, ox + bw + 2, oy + bh + 2, Ui.alpha(0xFF000000, 0.28f));
        for (int r = 0; r < rows; r++) {
            for (int c = 0; c < cols; c++) {
                if (!alive[r][c]) continue;
                int col = (r + c) % 2 == 0 ? Ui.mix(def.c1(), 0xFFFFFFFF, 0.08f) : Ui.mix(def.c1(), 0xFF000000, 0.08f);
                g.fill(ox + c * cs, oy + r * cs, ox + (c + 1) * cs - 1, oy + (r + 1) * cs - 1, col);
                if (warned[r][c]) {
                    boolean blink = Math.sin(t * 16) > 0;
                    g.fill(ox + c * cs, oy + r * cs, ox + (c + 1) * cs - 1, oy + (r + 1) * cs - 1, Ui.alpha(blink ? 0xFFFF4040 : 0xFFFFFFFF, 0.55f));
                }
            }
        }
        for (int[] dd : dust) fx.add(ox + (dd[0] + 0.5f) * cs, oy + (dd[1] + 0.5f) * cs, 10, def.c1(), 70);
        dust.clear();
        icon(g, def.item(), x + 6, y + 6, 1f);
        int av = Math.max(8, (int) (cs * 0.7f));
        for (int i = 0; i < tx.length; i++) {
            float sx = ox + posX[i] * cs, sy = oy + posY[i] * cs;
            float scale = 1f, yoff = 0f;
            if (out[i]) { yoff = fall[i] * fall[i] * 120f; scale = Math.max(0.1f, 1f - fall[i] * 0.7f); }
            if (yoff > h) continue;
            int size = Math.max(4, (int) (av * scale));
            Avatar.draw(g, names.get(i), (int) (sx - size / 2f), (int) (sy - size / 2f + yoff), size);
            if (!out[i] && (cs >= 24 || (i == winner && endT >= 0))) tag(g, f, names.get(i), (int) sx, (int) (sy - av / 2f - 11), cs + 14, i == winner && endT >= 0 ? 0xFFFFD700 : 0xFFFFFFFF);
            if (burstWin && i == winner) { fx.add(sx, sy, 45, 0xFFFFD700, 130); fx.confetti(x, y + 4, w, 70); burstWin = false; }
        }
        fx.draw(g);
    }
}

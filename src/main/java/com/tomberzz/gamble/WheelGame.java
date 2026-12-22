package com.tomberzz.gamble;

import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** A spinning wheel of players. The end angle is computed so the pointer stops on the chosen winner. */
final class WheelGame extends Minigame {
    private static final float DELAY = 0.8f, SPIN = 9f;

    private final int seg;
    private final float segA, endAngle;
    private float angle;
    private int cur = -1;
    private boolean burstPending = true;

    WheelGame(GameDef d, List<String> names, int winner, Random rng) {
        super(d, names, winner, rng);
        seg = names.size();
        segA = 360f / seg;
        float jitter = (rng.nextFloat() - 0.5f) * segA * 0.6f;
        endAngle = 360f * (5 + rng.nextInt(3)) - (winner + 0.5f) * segA + jitter;
        caption = "Spinning...";
    }

    @Override
    protected void step(float dt) {
        float u = Ui.clamp((t - DELAY) / SPIN, 0, 1);
        float e = 1f - (float) Math.pow(1f - u, 4);
        angle = endAngle * e;
        float pos = ((-angle) % 360f + 360f) % 360f;
        int c = Math.min(seg - 1, (int) (pos / segA));
        if (c != cur) {
            cur = c;
            if (u < 1f) sound("block.note_block.hat", 0.25f, 1.2f);
        }
        if (u >= 1f) {
            caption = names.get(winner) + " wins!";
            if (t > DELAY + SPIN + 2.6f) done = true;
        } else {
            caption = names.get(Math.max(0, cur));
        }
    }

    private int segColor(int i) { return Ui.mix(0xFF000000 | java.awt.Color.HSBtoRGB((i * 0.61803f) % 1f, 0.6f, 0.9f), def.c2(), 0.25f); }

    @Override
    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h) {
        stage(g, x, y, w, h);
        int cx = x + w / 2, cy = y + h / 2 + 8;
        int R = Math.max(30, Math.min(w / 2 - 14, (h - 44) / 2));
        int r0 = (int) (R * 0.34f);
        float stepDeg = Math.max(1.4f, (float) Math.toDegrees(3.5f / R));
        boolean finished = t > DELAY + SPIN;
        for (int s = 0; s < seg; s++) {
            int col = segColor(s);
            float a0 = s * segA + angle;
            for (float a = a0 + 0.4f; a < a0 + segA - 0.4f; a += stepDeg) {
                double rad = Math.toRadians(a);
                float sn = (float) Math.sin(rad), cs = (float) Math.cos(rad);
                for (int r = r0; r < R; r += 4) {
                    int px = (int) (cx + sn * r), py = (int) (cy - cs * r);
                    g.fill(px - 2, py - 2, px + 2, py + 2, col);
                }
            }
        }
        int rm = (r0 + R) / 2, av = Math.max(8, Math.min(14, (int) (2 * Math.PI * rm / seg) - 2));
        for (int s = 0; s < seg; s++) {
            double rad = Math.toRadians(s * segA + angle + segA / 2f);
            Avatar.draw(g, names.get(s), (int) (cx + Math.sin(rad) * rm) - av / 2, (int) (cy - Math.cos(rad) * rm) - av / 2, av);
        }
        disk(g, cx, cy, (int) (r0 * 0.85f), Ui.alpha(0xFF0A0A12, 0.95f));
        int hubAv = Math.max(12, (int) (r0 * 0.9f));
        Avatar.draw(g, names.get(Math.max(0, cur)), cx - hubAv / 2, cy - hubAv / 2, hubAv);
        // pointer
        for (int k = 0; k < 9; k++) g.fill(cx - (8 - k), cy - R - 14 + k, cx + (8 - k) + 1, cy - R - 13 + k, 0xFFFFFFFF);
        if (finished) {
            Ui.glow(g, cx - R, cy - R, R * 2, R * 2, 0xFFFFD700, 4, 0.7f);
            if (burstPending) { burstPending = false; fx.add(cx, cy, 50, 0xFFFFD700, 150); fx.confetti(x, y + 4, w, 80); sound("entity.player.levelup", 0.9f, 1f); }
        }
        fx.draw(g);
    }
}

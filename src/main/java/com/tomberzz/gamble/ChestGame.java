package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/** A row of chests, opened one by one. The chosen winner's chest is always opened last and holds the prize. */
final class ChestGame extends Minigame {
    private static final String[] DUDS = {"rotten_flesh", "stick", "dirt", "cobweb", "bone", "poisonous_potato", "string", "gravel"};
    private static final String[] DUD_TEXT = {"Empty!", "Just a stick", "Dirt...", "Cobweb", "Bones", "Yuck!", "String", "Gravel"};

    private final float[] openAt;
    private final int[] dud;
    private final int n;
    private float endT = -1;
    private boolean burstWin;
    private float lastOpen;

    ChestGame(GameDef d, List<String> names, int winner, Random rng) {
        super(d, names, winner, rng);
        n = names.size();
        openAt = new float[n];
        dud = new int[n];
        List<Integer> others = new ArrayList<>();
        for (int i = 0; i < n; i++) { dud[i] = rng.nextInt(DUDS.length); if (i != winner) others.add(i); }
        Collections.shuffle(others, rng);
        float interval = Math.max(0.7f, 10f / n);
        float clock = 1.8f;
        for (int idx : others) { openAt[idx] = clock; clock += interval; }
        clock += 0.5f;
        openAt[winner] = clock;
        lastOpen = clock;
        caption = "Pick a chest...";
    }

    @Override
    protected void step(float dt) {
        int current = -1;
        float best = -1;
        for (int i = 0; i < n; i++) if (t >= openAt[i] && openAt[i] > best) { best = openAt[i]; current = i; }
        if (t >= lastOpen) {
            caption = names.get(winner) + " found the prize!";
            if (endT < 0) { endT = t; burstWin = true; sound("entity.player.levelup", 0.9f, 1f); sound("block.chest.open", 0.8f, 1f); }
            if (t > lastOpen + 3.4f) done = true;
        } else if (current >= 0) {
            caption = names.get(current) + " opens a chest...";
        }
    }

    @Override
    public void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h) {
        stage(g, x, y, w, h);
        int perRow = Math.min(n, 6);
        int cw = Math.max(30, Math.min(56, (w - 28) / perRow));
        int chh = (int) (cw * 0.7f);
        int rowsN = (n + perRow - 1) / perRow;
        int gapY = Math.max(30, Math.min(60, (h - 20) / rowsN));
        int startY = y + (h - rowsN * gapY) / 2 + 12;
        icon(g, def.item(), x + 6, y + 6, 1f);
        int wood = Ui.mix(0xFF9A6A32, def.c1(), 0.2f);
        for (int i = 0; i < n; i++) {
            int row = i / perRow, col = i % perRow;
            int inRow = Math.min(perRow, n - row * perRow);
            int cx = x + w / 2 - (inRow * (cw + 8)) / 2 + col * (cw + 8) + (cw + 8) / 2;
            int cy = startY + row * gapY + 12;
            float ph = Ui.clamp((t - openAt[i]) / 0.5f, 0, 1);
            boolean isOpen = t >= openAt[i];
            boolean prize = i == winner;
            if (isOpen && prize) Ui.glow(g, cx - cw / 2, cy - 4, cw, chh + 4, 0xFFFFD700, 5, ph);
            g.fill(cx - cw / 2, cy + chh / 3, cx + cw / 2, cy + chh, Ui.mix(wood, 0xFF000000, 0.2f));
            g.fill(cx - cw / 2 + 2, cy + chh / 3 + 2, cx + cw / 2 - 2, cy + chh - 2, wood);
            g.fill(cx - cw / 2, cy + chh * 2 / 3, cx + cw / 2, cy + chh * 2 / 3 + 2, 0xFF3A2A12);
            int lid = (int) (ph * 8);
            if (isOpen) g.fill(cx - cw / 2 + 2, cy + chh / 3 - 1, cx + cw / 2 - 2, cy + chh / 3 + 3, 0xFF150C04);
            g.fill(cx - cw / 2, cy - lid, cx + cw / 2, cy + chh / 3 - lid, Ui.mix(wood, 0xFFFFFFFF, 0.1f));
            g.fill(cx - cw / 2, cy - lid, cx + cw / 2, cy - lid + 2, Ui.alpha(0xFFFFFFFF, 0.25f));
            g.fill(cx - 3, cy + chh / 3 - 3 - lid / 2, cx + 3, cy + chh / 3 + 4, 0xFFFFD060);
            if (isOpen) {
                float rise = Ui.easeOut((t - openAt[i]) / 0.6f);
                String it = prize ? def.item() : DUDS[dud[i]];
                float sc = prize ? 1.8f : 1.1f;
                icon(g, it, cx - 8 * sc, cy - 12 - rise * (prize ? 26 : 16) - lid / 2f, sc);
                if (ph >= 1f) {
                    String label = prize ? "PRIZE!" : DUD_TEXT[dud[i]];
                    center(g, f, label, cx, cy - 34 - (prize ? 14 : 0), prize ? 0xFFFFD700 : 0xFFDDDDDD, prize ? 1.2f : 0.9f);
                }
            }
            tag(g, f, names.get(i), cx, cy + chh + 4, cw + 6, prize && endT >= 0 ? 0xFFFFD700 : 0xFFFFFFFF);
            if (burstWin && prize) { burstWin = false; fx.add(cx, cy, 70, 0xFFFFD700, 170); fx.confetti(x, y + 4, w, 90); }
        }
        fx.draw(g);
    }
}

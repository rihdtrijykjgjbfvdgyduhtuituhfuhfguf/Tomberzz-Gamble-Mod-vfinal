package com.tomberzz.gamble;

import java.util.List;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * One animated round. The winner is chosen before the animation starts, so the show is only a show:
 * every engine is written so that the chosen player really does win it.
 */
public abstract class Minigame {
    protected final GameDef def;
    protected final List<String> names;
    protected final int winner;
    protected final Random rng;
    protected final Burst fx = new Burst();
    protected float t;
    protected boolean done;
    protected String caption = "";
    /** Set while the host skips ahead so the fast-forward does not play every sound at once. */
    static boolean muted;

    protected Minigame(GameDef def, List<String> names, int winner, Random rng) {
        this.def = def;
        this.names = names;
        this.winner = winner;
        this.rng = rng;
    }

    public final void update(float dt) {
        if (!done) { t += dt; step(dt); }
        fx.update(dt);
    }

    protected abstract void step(float dt);

    public abstract void draw(GuiGraphicsExtractor g, Font f, int x, int y, int w, int h);

    public boolean isDone() { return done; }
    public String winnerName() { return names.get(winner); }
    public String caption() { return caption; }

    // ---------------------------------------------------------------- shared drawing helpers
    protected void stage(GuiGraphicsExtractor g, int x, int y, int w, int h) {
        Ui.vgrad(g, x, y, w, h, Ui.alpha(def.c1(), 0.96f), Ui.alpha(def.c2(), 0.96f));
        Ui.outline(g, x, y, w, h, Ui.alpha(0xFFFFFFFF, 0.28f));
    }

    protected static String trim(Font f, String s, int maxW) {
        String t = s;
        while (f.width(t) > maxW && t.length() > 2) t = t.substring(0, t.length() - 1);
        return t;
    }

    protected static void center(GuiGraphicsExtractor g, Font f, String s, int cx, int y, int color, float scale) {
        float w = f.width(s) * scale;
        Ui.scaled(g, cx - w / 2f, y, scale, () -> g.text(f, s, 0, 0, color, true));
    }

    protected static void icon(GuiGraphicsExtractor g, String item, float x, float y, float scale) {
        Ui.scaled(g, x, y, scale, () -> ItemIcon.draw(g, item, 0, 0));
    }

    protected static void disk(GuiGraphicsExtractor g, int cx, int cy, int r, int color) {
        for (int dy = -r; dy <= r; dy += 2) {
            int w = (int) Math.sqrt(Math.max(0, (double) r * r - (double) dy * dy));
            g.fill(cx - w, cy + dy, cx + w, cy + dy + 2, color);
        }
    }

    protected static void tag(GuiGraphicsExtractor g, Font f, String name, int cx, int y, int maxW, int color) {
        String s = trim(f, name, maxW);
        int w = f.width(s);
        g.fill(cx - w / 2 - 2, y - 1, cx + w / 2 + 2, y + 9, Ui.alpha(0xFF000000, 0.55f));
        g.text(f, s, cx - w / 2, y, color, false);
    }

    protected void sound(String id, float vol, float pitch) {
        if (Cfg.I.gwSounds && !muted) Sounds.play(id, vol, pitch);
    }
}

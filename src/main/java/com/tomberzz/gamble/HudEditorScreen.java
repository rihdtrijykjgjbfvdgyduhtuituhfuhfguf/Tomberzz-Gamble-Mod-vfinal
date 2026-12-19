package com.tomberzz.gamble;

import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Click an element to pick it up, move the mouse, click again to drop it. Scroll to resize. */
public class HudEditorScreen extends Screen {
    private enum El {
        PILL("Earnings pill", 96, 16), PANEL("Auction panel", 150, 72),
        TOAST("Toast popup", 170, 22), STREAK("Streak HUD", 110, 32),
        PROFIT("Profit HUD", 90, 28), TAX("Tax HUD", 90, 28), POPUP("Payment popup", 220, 76);
        final String label;
        final int w, h;
        El(String label, int w, int h) { this.label = label; this.w = w; this.h = h; }
    }

    private final Screen parent;
    private El held;

    public HudEditorScreen(Screen parent) {
        super(Component.literal(TomberzzGamble.NAME + " - HUD editor"));
        this.parent = parent;
    }

    private static float scaleOf(El e) {
        Cfg c = Cfg.I;
        return switch (e) { case PILL -> c.pillScale; case PANEL -> c.panelScale; case TOAST -> c.toastScale; case STREAK -> c.streakScale; case PROFIT -> c.profitScale; case TAX -> c.taxHudScale; case POPUP -> c.popupScale; };
    }

    private static void setScale(El e, float v) {
        Cfg c = Cfg.I;
        v = Ui.clamp(v, 0.5f, 3f);
        switch (e) { case PILL -> c.pillScale = v; case PANEL -> c.panelScale = v; case TOAST -> c.toastScale = v; case STREAK -> c.streakScale = v; case PROFIT -> c.profitScale = v; case TAX -> c.taxHudScale = v; case POPUP -> c.popupScale = v; }
    }

    private static float posX(El e) {
        Cfg c = Cfg.I;
        return switch (e) { case PILL -> c.pillX; case PANEL -> c.panelX; case TOAST -> c.toastX; case STREAK -> c.streakX; case PROFIT -> c.profitX; case TAX -> c.taxHudX; case POPUP -> PaymentPopup.fracs(c)[0]; };
    }

    private static float posY(El e) {
        Cfg c = Cfg.I;
        return switch (e) { case PILL -> c.pillY; case PANEL -> c.panelY; case TOAST -> c.toastY; case STREAK -> c.streakY; case PROFIT -> c.profitY; case TAX -> c.taxHudY; case POPUP -> PaymentPopup.fracs(c)[1]; };
    }

    private static void setPos(El e, float x, float y) {
        Cfg c = Cfg.I;
        x = Ui.clamp(x, 0f, 1f);
        y = Ui.clamp(y, 0f, 1f);
        switch (e) {
            case PILL -> { c.pillX = x; c.pillY = y; }
            case PANEL -> { c.panelX = x; c.panelY = y; }
            case TOAST -> { c.toastX = x; c.toastY = y; }
            case STREAK -> { c.streakX = x; c.streakY = y; }
            case PROFIT -> { c.profitX = x; c.profitY = y; }
            case TAX -> { c.taxHudX = x; c.taxHudY = y; }
            case POPUP -> { c.popupPreset = "custom"; c.popupX = x; c.popupY = y; }
        }
    }

    private int bx(El e) { return (int) (width * posX(e) - e.w * scaleOf(e) / 2f); }
    private int by(El e) { return (int) (height * posY(e)); }
    private int bw(El e) { return (int) (e.w * scaleOf(e)); }
    private int bh(El e) { return (int) (e.h * scaleOf(e)); }

    private El at(double mx, double my) {
        El[] all = El.values();
        for (int i = all.length - 1; i >= 0; i--) {
            El e = all[i];
            if (mx >= bx(e) && mx < bx(e) + bw(e) && my >= by(e) && my < by(e) + bh(e)) return e;
        }
        return null;
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) {
            if (held != null) { held = null; Cfg.save(); return true; }
            El e = at(event.x(), event.y());
            if (e != null) { held = e; return true; }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        El e = held != null ? held : at(mx, my);
        if (e != null) {
            setScale(e, scaleOf(e) + (float) Math.signum(sy) * 0.1f);
            Cfg.save();
            return true;
        }
        return super.mouseScrolled(mx, my, sx, sy);
    }

    @Override
    public void onClose() {
        Cfg.save();
        minecraft.setScreenAndShow(parent);
    }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float delta) {
        g.fill(0, 0, width, height, 0x66000000);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        super.extractRenderState(g, mx, my, delta);
        Cfg c = Cfg.I;
        if (held != null) setPos(held, mx / (float) width, (my - bh(held) / 2f) / height);

        g.fill(width / 2, 0, width / 2 + 1, height, 0x33FFFFFF); // centre guides
        g.fill(0, height / 2, width, height / 2 + 1, 0x33FFFFFF);

        El hover = held != null ? held : at(mx, my);
        for (El e : El.values()) {
            int x = bx(e), y = by(e), w = bw(e), h = bh(e);
            boolean active = e == hover;
            int col = e == held ? c.positive : c.panelAccent;
            if (active) Ui.glow(g, x, y, w, h, col, 3, 1f);
            Ui.rrect(g, x, y, w, h, Ui.alpha(c.panelBg, 0.9f));
            Ui.outline(g, x, y, w, h, Ui.alpha(col, active ? 1f : 0.6f));
            String t = e.label + String.format("  %.1fx", scaleOf(e));
            g.text(font, t, x + (w - font.width(t)) / 2, y + (h - 8) / 2, 0xFFFFFFFF, true);
        }

        String[] help = {
                "HUD EDITOR",
                held == null ? "Click an element to pick it up" : "Move the mouse, then click to place it",
                "Scroll over an element to resize it   |   ESC to finish"
        };
        for (int i = 0; i < help.length; i++) {
            g.text(font, help[i], (width - font.width(help[i])) / 2, 8 + i * 11, i == 0 ? c.panelAccent : 0xFFDDDDEE, true);
        }
    }
}

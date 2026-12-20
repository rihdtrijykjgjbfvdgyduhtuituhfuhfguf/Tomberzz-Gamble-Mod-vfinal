package com.tomberzz.gamble;

import java.awt.Color;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** "Are you sure?" popup shown before big /pay commands. */
public class ConfirmPayScreen extends Screen {
    private final String name, command;
    private final long amount;
    private final long openedAt = System.currentTimeMillis();
    private int okX, okY, okW, okH, noX, noY, noW, noH;

    public ConfirmPayScreen(String name, long amount, String command) {
        super(Component.literal("Confirm payment"));
        this.name = name;
        this.amount = amount;
        this.command = command;
    }

    private boolean ready() { return (System.currentTimeMillis() - openedAt) >= Cfg.I.confirmDelaySec * 1000f; }

    private void confirm() {
        if (!ready()) return;
        Sounds.confirm();
        Minecraft mc = Minecraft.getInstance();
        minecraft.setScreenAndShow(null);
        TomberzzGamble.sendBypassed(mc, command);
    }

    private void cancel() { minecraft.setScreenAndShow(null); }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public boolean mouseClicked(MouseButtonEvent e, boolean dbl) {
        if (e.button() == 0) {
            if (e.x() >= okX && e.x() < okX + okW && e.y() >= okY && e.y() < okY + okH) { confirm(); return true; }
            if (e.x() >= noX && e.x() < noX + noW && e.y() >= noY && e.y() < noY + noH) { cancel(); return true; }
        }
        return super.mouseClicked(e, dbl);
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float delta) {
        if (Cfg.I.confirmDim) g.fill(0, 0, width, height, 0x88000000);
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        super.extractRenderState(g, mx, my, delta);
        Cfg c = Cfg.I;
        long now = System.currentTimeMillis();
        float open = Ui.easeBack((now - openedAt) / 300f);
        int w = 250, h = 124;
        int accent = c.confirmRainbow ? Ui.rainbow(now / 1500f) : c.confirmAccent;
        float a = Ui.clamp(open, 0, 1);
        Ui.scaled(g, width / 2f, height / 2f, Math.max(0.05f, open), () -> {
            int x0 = -w / 2, y0 = -h / 2;
            Ui.glow(g, x0, y0, w, h, accent, 4, a);
            Ui.rrect(g, x0, y0, w, h, Ui.alpha(c.confirmBg, 0.97f));
            Ui.outline(g, x0, y0, w, h, accent);
            String title = "SEND PAYMENT?";
            g.text(font, title, -font.width(title) / 2, y0 + 8, accent, true);
            int ty = y0 + 24, tx = x0 + 14;
            if (c.confirmShowFace) {
                if (!Face.draw(g, name, tx, ty, 30)) {
                    int hue = Color.HSBtoRGB((name.hashCode() & 0x7FFFFFFF) % 360 / 360f, 0.55f, 0.85f);
                    Ui.rrect(g, tx, ty, 30, 30, 0xFF000000 | hue);
                    String init = name.isEmpty() ? "?" : name.substring(0, 1).toUpperCase();
                    final int fx = tx, fy = ty;
                    Ui.scaled(g, fx + (30 - font.width(init) * 2f) / 2f, fy + 7, 2f, () -> g.text(font, init, 0, 0, 0xFFFFFFFF, true));
                }
                Ui.outline(g, tx - 1, ty - 1, 32, 32, accent);
                tx += 40;
            }
            g.text(font, "to  " + name, tx, ty + 2, c.confirmNameColor, true);
            final String amt = "$" + Money.format(amount);
            Ui.scaled(g, tx, ty + 14, 1.7f, () -> g.text(font, amt, 0, 0, c.confirmAmountColor, true));
            if (c.confirmShowTax && c.taxPercent > 0) {
                long tax = Math.round(amount * c.taxPercent / 100.0);
                String t = "Tax " + String.format("%.1f", c.taxPercent) + "%: $" + Money.format(tax)
                        + "   They get $" + Money.format(Math.max(0, amount - tax));
                g.text(font, t, -font.width(t) / 2, y0 + 62, 0xFFAAAAAA, false);
            }
            okW = 100; okH = 20; noW = 100; noH = 20;
            int bx1 = -okW - 6, bx2 = 6, by = y0 + h - 30;
            boolean rdy = ready();
            String okLabel = rdy ? "CONFIRM" : "WAIT " + (int) Math.ceil(Math.max(0, c.confirmDelaySec - (now - openedAt) / 1000f));
            Ui.rrect(g, bx1, by, okW, okH, rdy ? c.confirmOkColor : Ui.alpha(c.confirmOkColor, 0.35f));
            g.text(font, okLabel, bx1 + (okW - font.width(okLabel)) / 2, by + 6, 0xFF101018, false);
            Ui.rrect(g, bx2, by, noW, noH, c.confirmCancelColor);
            g.text(font, "CANCEL", bx2 + (noW - font.width("CANCEL")) / 2, by + 6, 0xFFFFFFFF, false);
            // screen-space hit boxes
            okX = (int) (width / 2f + bx1); okY = (int) (height / 2f + by);
            noX = (int) (width / 2f + bx2); noY = (int) (height / 2f + by);
        });
    }
}

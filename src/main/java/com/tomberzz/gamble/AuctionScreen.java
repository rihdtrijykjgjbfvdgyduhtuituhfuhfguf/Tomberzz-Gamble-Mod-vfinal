package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** Auction menu: pick an item, set count / time / min bid, start or stop. */
public class AuctionScreen extends Screen {
    private interface Click { void run(); }

    private record Hit(int x, int y, int w, int h, Click c) {
        boolean in(double mx, double my) { return mx >= x && mx < x + w && my >= y && my < y + h; }
    }

    private static final int PW = 420, PH = 270, ROWS = 9;

    private final Screen parent;
    private final List<Hit> hits = new ArrayList<>();
    private final Map<String, Float> hov = new HashMap<>();
    private long openedAt = System.nanoTime(), lastFrame = System.nanoTime();
    private EditBox search, countBox, secondsBox, minBidBox, snipeBox;
    private List<String> filtered = new ArrayList<>();
    private String selected = Cfg.I.auctionItem;
    private int scroll;

    public AuctionScreen(Screen parent) {
        super(Component.literal("Auction"));
        this.parent = parent;
    }

    private int px() { return (width - PW) / 2; }
    private int py() { return (height - PH) / 2; }

    @Override
    protected void init() {
        Cfg c = Cfg.I;
        int x = px(), y = py() + 56;
        search = box(x + 16, y, 180, "Search items...", "");
        search.setResponder(s -> { filtered = Items.search(s); scroll = 0; });
        filtered = Items.search("");
        int rx = x + 222;
        countBox = box(rx, y + 12, 180, "", Integer.toString(Math.round(c.auctionCount)));
        secondsBox = box(rx, y + 46, 180, "", Integer.toString(Math.round(c.auctionSeconds)));
        minBidBox = box(rx, y + 80, 180, "", Money.format(c.auctionMinBid));
        snipeBox = box(rx, y + 114, 180, "", Integer.toString(Math.round(c.antiSnipeSeconds)));
    }

    private EditBox box(int x, int y, int w, String hint, String val) {
        EditBox b = new EditBox(font, x, y, w, 16, Component.literal(hint));
        b.setValue(val);
        addRenderableWidget(b);
        return b;
    }

    private void apply() {
        Cfg c = Cfg.I;
        try { c.auctionCount = Math.max(1, Integer.parseInt(countBox.getValue().trim())); } catch (Exception ignored) { }
        try { c.auctionSeconds = Math.max(5, Integer.parseInt(secondsBox.getValue().trim())); } catch (Exception ignored) { }
        try { c.antiSnipeSeconds = Math.max(1, Integer.parseInt(snipeBox.getValue().trim())); } catch (Exception ignored) { }
        long mb = Money.parseLoose(minBidBox.getValue());
        if (mb >= 0) c.auctionMinBid = mb;
        c.auctionItem = selected;
        Cfg.save();
    }

    @Override
    public void onClose() {
        apply();
        minecraft.setScreenAndShow(parent);
    }

    @Override
    public boolean isPauseScreen() { return false; }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) {
            for (Hit h : new ArrayList<>(hits)) if (h.in(event.x(), event.y())) { h.c.run(); return true; }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        int max = Math.max(0, filtered.size() - ROWS);
        scroll = (int) Ui.clamp(scroll - (float) Math.signum(sy) * 2, 0, max);
        return true;
    }

    private float open() { return Ui.easeOut((System.nanoTime() - openedAt) / 3.0e8f); }
    private int accent() { return Cfg.I.uiRainbow ? Ui.rainbow(System.nanoTime() / 4.0e9f) : Cfg.I.uiAccent; }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float delta) {
        float o = open();
        g.fill(0, 0, width, height, Ui.alpha(0xFF000000, Cfg.I.uiDim * o));
        int x = px(), y = py() + (int) ((1 - o) * 20);
        int ac = accent();
        Ui.glow(g, x, y, PW, PH, ac, 4, o * 0.8f);
        g.fill(x, y, x + PW, y + PH, Ui.alpha(0xFF15151C, Math.max(0.85f, Cfg.I.uiBgOpacity) * o));
        for (int i = 0; i < PW; i += 2)
            g.fill(x + i, y + 33, x + i + 2, y + 35, Ui.alpha(Ui.rainbow(System.nanoTime() / 5.0e9f + i / (float) PW), 0.95f * o));
    }

    private float hover(String id, int mx, int my, int x, int y, int w, int h, float dt) {
        boolean in = mx >= x && mx < x + w && my >= y && my < y + h;
        float v = hov.getOrDefault(id, 0f);
        v = Ui.clamp(v + (in ? 1 : -1) * dt * 9f, 0, 1);
        hov.put(id, v);
        return v;
    }

    private void button(GuiGraphicsExtractor g, String id, int x, int y, int w, int h, String label, int color,
                        int mx, int my, float dt, Click click) {
        float hv = hover(id, mx, my, x, y, w, h, dt);
        Ui.glow(g, x, y, w, h, color, 2, hv);
        Ui.rrect(g, x, y, w, h, Ui.mix(Ui.alpha(color, 0.8f), color, hv));
        g.text(font, label, x + (w - font.width(label)) / 2, y + (h - 8) / 2, 0xFFFFFFFF, true);
        hits.add(new Hit(x, y, w, h, click));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        long now = System.nanoTime();
        float dt = Math.min(0.1f, (now - lastFrame) / 1e9f);
        lastFrame = now;
        hits.clear();
        super.extractRenderState(g, mx, my, delta);

        Font f = font;
        Cfg c = Cfg.I;
        float o = open();
        int x = px(), y = py() + (int) ((1 - o) * 20);
        int ac = accent();

        Ui.scaled(g, x + 16, y + 10, 1.6f, () -> g.text(f, "Auction", 0, 0, Ui.alpha(ac, o), true));
        button(g, "back", x + PW - 72, y + 7, 62, 20, "Back", 0xFF8A4A4A, mx, my, dt, this::onClose);

        int cy = y + 56;
        g.text(f, "Item  (" + filtered.size() + ")", x + 16, y + 40, 0xFFAAAAB8, false);
        int ly = cy + 22;
        for (int i = 0; i < ROWS; i++) {
            int idx = scroll + i;
            if (idx >= filtered.size()) break;
            String name = filtered.get(idx);
            int ry = ly + i * 15;
            boolean sel = name.equals(selected);
            float hv = hover("item" + i, mx, my, x + 16, ry, 180, 14, dt);
            if (sel) Ui.rrect(g, x + 16, ry, 180, 14, Ui.alpha(ac, 0.85f));
            else if (hv > 0) Ui.rrect(g, x + 16, ry, 180, 14, Ui.alpha(0xFF454554, hv));
            g.text(f, name, x + 21, ry + 3, sel ? 0xFF14141F : 0xFFE6E6F2, false);
            hits.add(new Hit(x + 16, ry, 180, 14, () -> selected = name));
        }
        if (filtered.size() > ROWS) {
            int trackH = ROWS * 15 - 1;
            int barH = Math.max(12, trackH * ROWS / filtered.size());
            int barY = ly + (int) ((trackH - barH) * (scroll / (float) (filtered.size() - ROWS)));
            g.fill(x + 200, ly, x + 202, ly + trackH, 0xFF2A2A38);
            g.fill(x + 200, barY, x + 202, barY + barH, ac);
        }

        int rx = x + 222;
        g.text(f, "Selected: " + selected, rx, y + 40, 0xFFFFFFFF, false);
        g.text(f, "Item count", rx, cy + 1, 0xFFAAAAB8, false);
        g.text(f, "Duration (seconds)", rx, cy + 35, 0xFFAAAAB8, false);
        g.text(f, "Minimum bid  (e.g. 1.5M, 2B)", rx, cy + 69, 0xFFAAAAB8, false);
        g.text(f, "Anti-snipe extend (seconds)", rx, cy + 103, 0xFFAAAAB8, false);

        toggle(g, "addup", rx, cy + 138, "Add up bids", c.addUpBids, mx, my, dt, () -> { c.addUpBids = !c.addUpBids; Cfg.save(); });
        toggle(g, "anti", rx, cy + 158, "Anti-snipe", c.antiSnipe, mx, my, dt, () -> { c.antiSnipe = !c.antiSnipe; Cfg.save(); });

        int by = y + PH - 32;
        button(g, "start", rx, by, 88, 20, "START", 0xFF2E9E5B, mx, my, dt, () -> {
            apply();
            Settings.startAuction();
            onClose();
        });
        button(g, "stop", rx + 96, by, 84, 20, "STOP", 0xFFB5413A, mx, my, dt, () -> { AuctionState.stop(); Fx.toast("Auction stopped"); });
    }

    private void toggle(GuiGraphicsExtractor g, String id, int x, int y, String label, boolean on, int mx, int my,
                        float dt, Click flip) {
        float hv = hover(id, mx, my, x, y, 180, 14, dt);
        Ui.rrect(g, x, y, 30, 14, Ui.mix(0xFF101014, Cfg.I.positive, on ? 0.9f : 0));
        Ui.rrect(g, on ? x + 17 : x + 1, y + 1, 12, 12, 0xFFFFFFFF);
        g.text(font, label, x + 38, y + 3, Ui.mix(0xFFCCCCDD, 0xFFFFFFFF, hv), false);
        hits.add(new Hit(x, y, 38 + font.width(label), 14, flip));
    }
}

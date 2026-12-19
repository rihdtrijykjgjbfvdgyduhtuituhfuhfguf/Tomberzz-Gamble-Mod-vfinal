package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** The animated settings + auction menu. */
public class MenuScreen extends Screen {
    private enum Tab { AUCTION("Auction"), DISPLAY("Display"), ABOUT("About"); final String label; Tab(String l) { label = l; } }

    private record Hit(int x, int y, int w, int h, Runnable action) {
        boolean in(double mx, double my) { return mx >= x && mx < x + w && my >= y && my < y + h; }
    }

    private static final int PW = 392, PH = 250;
    private static final int[] PALETTE = {0xFFFFB347, 0xFF4ADE80, 0xFF60A5FA, 0xFFF472B6, 0xFFA78BFA,
            0xFFF87171, 0xFF2DD4BF, 0xFFFACC15, 0xFFFFFFFF, 0xFF14141F};

    private final Screen parent;
    private final List<Hit> hits = new ArrayList<>();
    private final Map<String, Float> hov = new HashMap<>();
    private Tab tab = Tab.AUCTION;
    private long openedAt = System.nanoTime(), tabAt = System.nanoTime(), lastFrame = System.nanoTime();

    private EditBox search, countBox, secondsBox, minBidBox, snipeBox;
    private List<String> filtered = new ArrayList<>();
    private String selected = Cfg.I.auctionItem;
    private int scroll;

    public MenuScreen(Screen parent) {
        super(Component.literal(TomberzzGamble.NAME));
        this.parent = parent;
    }

    private int px() { return (width - PW) / 2; }
    private int py() { return (height - PH) / 2; }

    @Override
    protected void init() {
        search = countBox = secondsBox = minBidBox = snipeBox = null;
        int x = px(), y = py() + 50;
        if (tab == Tab.AUCTION) {
            search = box(x + 16, y, 166, "Search items...", "");
            search.setResponder(s -> { filtered = Items.search(s); scroll = 0; });
            filtered = Items.search(search.getValue());
            int rx = x + 208;
            countBox = box(rx, y + 10, 160, "", Integer.toString(Cfg.I.auctionCount));
            secondsBox = box(rx, y + 40, 160, "", Integer.toString(Cfg.I.auctionSeconds));
            minBidBox = box(rx, y + 70, 160, "", Money.format(Cfg.I.auctionMinBid));
            snipeBox = box(rx, y + 100, 160, "", Integer.toString(Cfg.I.antiSnipeSeconds));
        }
    }

    private EditBox box(int x, int y, int w, String hint, String val) {
        EditBox b = new EditBox(font, x, y, w, 16, Component.literal(hint));
        b.setValue(val);
        addRenderableWidget(b);
        return b;
    }

    private void applyBoxes() {
        if (countBox == null) return;
        Cfg c = Cfg.I;
        try { c.auctionCount = Math.max(1, Integer.parseInt(countBox.getValue().trim())); } catch (Exception ignored) { }
        try { c.auctionSeconds = Math.max(5, Integer.parseInt(secondsBox.getValue().trim())); } catch (Exception ignored) { }
        try { c.antiSnipeSeconds = Math.max(1, Integer.parseInt(snipeBox.getValue().trim())); } catch (Exception ignored) { }
        long mb = Money.parseLoose(minBidBox.getValue());
        if (mb >= 0) c.auctionMinBid = mb;
        c.auctionItem = selected;
        Cfg.save();
    }

    private void switchTab(Tab t) {
        applyBoxes();
        tab = t;
        tabAt = System.nanoTime();
        rebuildWidgets();
    }

    @Override
    public void onClose() {
        applyBoxes();
        Cfg.save();
        minecraft.setScreenAndShow(parent);
    }

    @Override
    public boolean isPauseScreen() { return false; }

    // ------------------------------------------------------------- input
    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() == 0) {
            for (Hit h : new ArrayList<>(hits)) {
                if (h.in(event.x(), event.y())) { h.action.run(); return true; }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        if (tab == Tab.AUCTION) {
            int max = Math.max(0, filtered.size() - 8);
            scroll = (int) Ui.clamp(scroll - (float) Math.signum(sy) * 2, 0, max);
            return true;
        }
        return super.mouseScrolled(mx, my, sx, sy);
    }

    // ------------------------------------------------------------- drawing
    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float delta) {
        float open = Ui.easeOut((System.nanoTime() - openedAt) / 3.0e8f);
        g.fill(0, 0, width, height, Ui.alpha(0xFF000000, 0.55f * open));
        int x = px(), y = py() + (int) ((1 - open) * 24);
        Cfg c = Cfg.I;
        Ui.glow(g, x, y, PW, PH, c.panelAccent, 5, open);
        Ui.rrect(g, x, y, PW, PH, Ui.alpha(0xFF101018, 0.97f * open));
        g.fill(x + 1, y + 1, x + PW - 1, y + 3, Ui.alpha(c.panelAccent, open));
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        long now = System.nanoTime();
        float dt = Math.min(0.1f, (now - lastFrame) / 1e9f);
        lastFrame = now;
        hits.clear();
        float open = Ui.easeOut((now - openedAt) / 3.0e8f);
        float tabIn = Ui.easeOut((now - tabAt) / 2.5e8f);

        super.extractRenderState(g, mx, my, delta); // background + text boxes

        Font f = font;
        Cfg c = Cfg.I;
        int x = px(), y = py() + (int) ((1 - open) * 24);
        int accent = c.panelAccent;

        // header
        Ui.scaled(g, x + 16, y + 10, 1.5f, () -> g.text(f, TomberzzGamble.NAME, 0, 0, Ui.alpha(accent, open), true));
        String bal = Tracker.balance >= 0 ? "$" + Money.format(Tracker.balance) : "balance: -";
        g.text(f, bal, x + PW - 16 - f.width(bal), y + 14, Ui.alpha(0xFFB8B8C8, open), true);

        // tabs
        int tx = x + 16;
        for (Tab t : Tab.values()) {
            int tw = f.width(t.label) + 20;
            boolean act = t == tab;
            float h = hover("tab" + t, mx, my, tx, y + 30, tw, 16, dt);
            int bg = act ? Ui.alpha(accent, 0.9f * open) : Ui.mix(0xFF1D1D2B, 0xFF2B2B40, h);
            Ui.rrect(g, tx, y + 30, tw, 16, bg);
            g.text(f, t.label, tx + 10, y + 34, act ? 0xFF14141F : 0xFFDDDDEE, false);
            final Tab tt = t;
            hits.add(new Hit(tx, y + 30, tw, 16, () -> switchTab(tt)));
            tx += tw + 6;
        }

        int cy = y + 50 - (int) ((1 - tabIn) * -8);
        switch (tab) {
            case AUCTION -> drawAuction(g, f, c, mx, my, dt, x, cy, y);
            case DISPLAY -> drawDisplay(g, f, c, mx, my, dt, x, cy);
            case ABOUT -> drawAbout(g, f, c, x, cy);
        }
    }

    private float hover(String id, int mx, int my, int x, int y, int w, int h, float dt) {
        boolean in = mx >= x && mx < x + w && my >= y && my < y + h;
        float v = hov.getOrDefault(id, 0f);
        v = Ui.clamp(v + (in ? 1 : -1) * dt * 8f, 0, 1);
        hov.put(id, v);
        return v;
    }

    private void button(GuiGraphicsExtractor g, String id, int x, int y, int w, int h, String label,
                        int color, int mx, int my, float dt, Runnable action) {
        float hv = hover(id, mx, my, x, y, w, h, dt);
        Ui.glow(g, x, y, w, h, color, 2, hv);
        Ui.rrect(g, x, y, w, h, Ui.mix(Ui.alpha(color, 0.75f), color, hv));
        g.text(font, label, x + (w - font.width(label)) / 2, y + (h - 8) / 2, 0xFF14141F, false);
        hits.add(new Hit(x, y, w, h, action));
    }

    private void toggle(GuiGraphicsExtractor g, String id, int x, int y, String label, boolean on,
                        int mx, int my, float dt, Runnable flip) {
        float hv = hover(id, mx, my, x, y, 200, 14, dt);
        int tw = 26, th = 12;
        Ui.rrect(g, x, y, tw, th, Ui.mix(0xFF30303F, Cfg.I.positive, on ? 1 : 0));
        int knobX = on ? x + tw - th + 1 : x + 1;
        Ui.rrect(g, knobX, y + 1, th - 2, th - 2, 0xFFFFFFFF);
        g.text(font, label, x + tw + 8, y + 2, Ui.mix(0xFFCCCCDD, 0xFFFFFFFF, hv), false);
        hits.add(new Hit(x, y, tw + 8 + font.width(label), th, flip));
    }

    private void stepper(GuiGraphicsExtractor g, String id, int x, int y, String label, String value,
                         int mx, int my, float dt, Runnable minus, Runnable plus) {
        g.text(font, label, x, y + 3, 0xFFCCCCDD, false);
        int bx = x + 130;
        button(g, id + "m", bx, y, 14, 14, "-", 0xFF8888A8, mx, my, dt, minus);
        g.text(font, value, bx + 20 + (34 - font.width(value)) / 2, y + 3, 0xFFFFFFFF, false);
        button(g, id + "p", bx + 58, y, 14, 14, "+", 0xFF8888A8, mx, my, dt, plus);
    }

    private void swatch(GuiGraphicsExtractor g, String id, int x, int y, String label, int color,
                        int mx, int my, float dt, java.util.function.IntConsumer set) {
        float hv = hover(id, mx, my, x, y, 90, 14, dt);
        Ui.outline(g, x - 1, y - 1, 16, 14, Ui.alpha(0xFFFFFFFF, 0.3f + 0.7f * hv));
        g.fill(x, y, x + 14, y + 12, color);
        g.text(font, label, x + 20, y + 2, 0xFFCCCCDD, false);
        hits.add(new Hit(x, y, 20 + font.width(label), 14, () -> {
            int next = PALETTE[0];
            for (int i = 0; i < PALETTE.length; i++) if (PALETTE[i] == color) { next = PALETTE[(i + 1) % PALETTE.length]; break; }
            set.accept(next);
            Cfg.save();
        }));
    }

    private void drawAuction(GuiGraphicsExtractor g, Font f, Cfg c, int mx, int my, float dt, int x, int cy, int top) {
        g.text(f, "Item  (" + filtered.size() + ")", x + 16, cy - 10 + 0, 0xFF9999B0, false);
        // item list
        int ly = cy + 22;
        for (int i = 0; i < 8; i++) {
            int idx = scroll + i;
            if (idx >= filtered.size()) break;
            String name = filtered.get(idx);
            int ry = ly + i * 14;
            boolean sel = name.equals(selected);
            float hv = hover("item" + i, mx, my, x + 16, ry, 166, 13, dt);
            if (sel) Ui.rrect(g, x + 16, ry, 166, 13, Ui.alpha(c.panelAccent, 0.85f));
            else if (hv > 0) Ui.rrect(g, x + 16, ry, 166, 13, Ui.alpha(0xFF3A3A55, hv));
            g.text(f, name, x + 21, ry + 3, sel ? 0xFF14141F : 0xFFE6E6F2, false);
            hits.add(new Hit(x + 16, ry, 166, 13, () -> selected = name));
        }
        if (filtered.size() > 8) { // scrollbar
            int trackH = 8 * 14 - 2;
            int barH = Math.max(12, trackH * 8 / filtered.size());
            int barY = ly + (int) ((trackH - barH) * (scroll / (float) (filtered.size() - 8)));
            g.fill(x + 184, ly, x + 186, ly + trackH, 0xFF22222F);
            g.fill(x + 184, barY, x + 186, barY + barH, c.panelAccent);
        }
        int rx = x + 208;
        g.text(f, "Selected: " + selected, rx, cy - 10, 0xFFFFFFFF, false);
        g.text(f, "Item count", rx, cy + 1, 0xFF9999B0, false);
        g.text(f, "Duration (seconds)", rx, cy + 31, 0xFF9999B0, false);
        g.text(f, "Minimum bid  (e.g. 1.5M, 2B)", rx, cy + 61, 0xFF9999B0, false);
        g.text(f, "Anti-snipe extend (seconds)", rx, cy + 91, 0xFF9999B0, false);

        toggle(g, "addup", rx, cy + 124, "Add up bids", c.addUpBids, mx, my, dt, () -> { c.addUpBids = !c.addUpBids; Cfg.save(); });
        toggle(g, "anti", rx, cy + 142, "Anti-snipe", c.antiSnipe, mx, my, dt, () -> { c.antiSnipe = !c.antiSnipe; Cfg.save(); });

        int by = top + PH - 32;
        button(g, "start", rx, by, 78, 18, "START", c.positive, mx, my, dt, () -> {
            applyBoxes();
            AuctionState.start(selected, c.auctionCount, c.auctionMinBid, c.auctionSeconds, c.addUpBids, c.antiSnipe, c.antiSnipeSeconds);
            Fx.toast("Auction started: " + c.auctionCount + "x " + selected);
            onClose();
        });
        button(g, "stop", rx + 86, by, 74, 18, "STOP", c.negative, mx, my, dt, () -> {
            AuctionState.stop();
            Fx.toast("Auction stopped");
        });
    }

    private void drawDisplay(GuiGraphicsExtractor g, Font f, Cfg c, int mx, int my, float dt, int x, int cy) {
        int lx = x + 16, rx = x + 214;
        toggle(g, "always", lx, cy, "Earnings pill always on", c.pillAlwaysOn, mx, my, dt, () -> { c.pillAlwaysOn = !c.pillAlwaysOn; Cfg.save(); });
        toggle(g, "anysrv", rx, cy, "Run on any server", c.anyServer, mx, my, dt, () -> { c.anyServer = !c.anyServer; Cfg.save(); });

        stepper(g, "ps", lx, cy + 24, "Pill size", String.format("%.1fx", c.pillScale), mx, my, dt,
                () -> { c.pillScale = Ui.clamp(c.pillScale - 0.1f, 0.5f, 3f); Cfg.save(); },
                () -> { c.pillScale = Ui.clamp(c.pillScale + 0.1f, 0.5f, 3f); Cfg.save(); });
        stepper(g, "pn", lx, cy + 44, "Panel size", String.format("%.1fx", c.panelScale), mx, my, dt,
                () -> { c.panelScale = Ui.clamp(c.panelScale - 0.1f, 0.5f, 3f); Cfg.save(); },
                () -> { c.panelScale = Ui.clamp(c.panelScale + 0.1f, 0.5f, 3f); Cfg.save(); });
        stepper(g, "ts", lx, cy + 64, "Toast size", String.format("%.1fx", c.toastScale), mx, my, dt,
                () -> { c.toastScale = Ui.clamp(c.toastScale - 0.1f, 0.5f, 3f); Cfg.save(); },
                () -> { c.toastScale = Ui.clamp(c.toastScale + 0.1f, 0.5f, 3f); Cfg.save(); });
        stepper(g, "po", lx, cy + 84, "Pill opacity", (int) (c.pillOpacity * 100) + "%", mx, my, dt,
                () -> { c.pillOpacity = Ui.clamp(c.pillOpacity - 0.05f, 0.1f, 1f); Cfg.save(); },
                () -> { c.pillOpacity = Ui.clamp(c.pillOpacity + 0.05f, 0.1f, 1f); Cfg.save(); });
        stepper(g, "pp", lx, cy + 104, "Panel opacity", (int) (c.panelOpacity * 100) + "%", mx, my, dt,
                () -> { c.panelOpacity = Ui.clamp(c.panelOpacity - 0.05f, 0.1f, 1f); Cfg.save(); },
                () -> { c.panelOpacity = Ui.clamp(c.panelOpacity + 0.05f, 0.1f, 1f); Cfg.save(); });

        g.text(f, "Colours (click to cycle)", rx, cy + 26, 0xFF9999B0, false);
        swatch(g, "c1", rx, cy + 40, "Accent", c.panelAccent, mx, my, dt, v -> c.panelAccent = v);
        swatch(g, "c2", rx, cy + 58, "Positive", c.positive, mx, my, dt, v -> c.positive = v);
        swatch(g, "c3", rx, cy + 76, "Negative", c.negative, mx, my, dt, v -> c.negative = v);
        swatch(g, "c4", rx, cy + 94, "Pill background", c.pillBg, mx, my, dt, v -> c.pillBg = v);
        swatch(g, "c5", rx, cy + 112, "Pill text", c.pillText, mx, my, dt, v -> c.pillText = v);

        button(g, "resetday", lx, cy + 134, 110, 18, "RESET TODAY", c.panelAccent, mx, my, dt, () -> { Tracker.resetDay(); Tracker.shownEarned = 0; Fx.toast("Today's earnings reset"); });
        button(g, "testnuke", lx + 118, cy + 134, 110, 18, "TEST NUKE", c.snipeColor, mx, my, dt, () -> { Fx.nuke("Tomberzz", 10_000_000_000L); onClose(); });
        button(g, "testpill", lx + 236, cy + 134, 110, 18, "TEST PILL", c.positive, mx, my, dt, Tracker::showPill);
    }

    private void drawAbout(GuiGraphicsExtractor g, Font f, Cfg c, int x, int cy) {
        String[] lines = {
                TomberzzGamble.NAME + "  v1.0.0",
                "",
                "Earnings pill: tracks today's profit from your sidebar balance.",
                "Auctions: players /pay you to bid, highest bid wins.",
                "Add-up bids: a player's payments stack together.",
                "Anti-snipe: late bids extend the timer.",
                "Nukes: huge payments (1B+) trigger tiered screen effects.",
                "",
                "Keys (rebindable in Controls): Right Shift = menu, K = pill",
                "Config: config/tomberzzgamble.json",
        };
        int ly = cy;
        for (String s : lines) { g.text(f, s, x + 16, ly, s.startsWith(TomberzzGamble.NAME) ? c.panelAccent : 0xFFCCCCDD, false); ly += 13; }
    }
}

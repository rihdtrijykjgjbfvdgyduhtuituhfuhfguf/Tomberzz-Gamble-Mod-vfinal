package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Random;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

/** The themed, animated settings screen: sidebar of pages, scrollable option rows. */
public class SettingsScreen extends Screen {
    public static SettingsScreen last;

    private interface Click { void run(int button, double mx); }

    private record Hit(int x, int y, int w, int h, Click c) {
        boolean in(double mx, double my) { return mx >= x && mx < x + w && my >= y && my < y + h; }
    }

    private static final class Pt { float x, y, vx, vy, ph, size; }

    private static final int SIDE = 118, HEAD = 36, FOOT = 28, ROW = 20, TAB = 20;
    private static final int[] PALETTE = {0xFFFFC400, 0xFFFFA500, 0xFFFF6B6B, 0xFFFF4DA6, 0xFFFF4DFF, 0xFFB46BFF,
            0xFF7C6BFF, 0xFF4D8CFF, 0xFF4DD2FF, 0xFF2DD4BF, 0xFF4ADE80, 0xFF7CFF3A, 0xFFFACC15, 0xFFFFD700,
            0xFFFFFFFF, 0xFFAAAAAA, 0xFF555566, 0xFF14141F, 0xFF000000, 0xFF2ECC71, 0xFFE74C3C, 0xFFFF9F43};

    private final Screen parent;
    private final List<Settings.Page> pages = Settings.pages();
    private final List<Hit> hits = new ArrayList<>();
    private final Map<String, Float> hov = new HashMap<>();
    private final List<Pt> pts = new ArrayList<>();
    private final Random rnd = new Random();
    private int page, scroll;
    private float indicatorY = -1;
    private boolean resetArmed;
    private long openedAt = System.nanoTime(), lastFrame = System.nanoTime();
    private String ptStyle = "";
    private int ptCount = -1;
    private EditBox edit;
    private Opt editing;

    public SettingsScreen(Screen parent) {
        super(Component.literal(TomberzzGamble.NAME));
        this.parent = parent;
        last = this;
    }

    // ------------------------------------------------------------ geometry
    private int pw() { return Math.min(520, width - 16); }
    private int ph() { return Math.min(330, height - 16); }
    private int px() { return (width - pw()) / 2; }
    private int py() { return (height - ph()) / 2; }
    private int visibleRows() { return Math.max(3, (ph() - HEAD - FOOT - 14) / ROW); }

    private float open() {
        String s = Cfg.I.uiIntro;
        if (s.equals("none")) return 1f;
        return Ui.easeOut((System.nanoTime() - openedAt) / 3.0e8f * Cfg.I.uiSpeed);
    }

    private int oy() {
        float o = open();
        return switch (Cfg.I.uiIntro) {
            case "pop" -> (int) ((1 - o) * 18);
            case "slide" -> (int) ((1 - o) * 60);
            default -> 0;
        };
    }

    private int accent() { return Cfg.I.uiRainbow ? Ui.rainbow(System.nanoTime() / 4.0e9f) : Cfg.I.uiAccent; }

    // ------------------------------------------------------------ editing
    private void commitEdit() {
        if (edit == null) return;
        String v = edit.getValue();
        if (editing.kind == Opt.Kind.AMOUNT) {
            long m = Money.parseLoose(v);
            if (m >= 0) editing.setAmount(m);
        } else {
            editing.setS(v);
        }
        removeWidget(edit);
        edit = null;
        editing = null;
        Cfg.save();
    }

    private void beginEdit(Opt o, int x, int y, int w) {
        commitEdit();
        edit = new EditBox(font, x, y, w, 14, Component.literal(o.label));
        edit.setMaxLength(512);
        edit.setValue(o.kind == Opt.Kind.AMOUNT ? Money.format(o.amount()) : o.s());
        addRenderableWidget(edit);
        setFocused(edit);
        edit.setFocused(true);
        editing = o;
    }

    private void selectPage(int i) {
        commitEdit();
        page = i;
        scroll = 0;
        resetArmed = false;
    }

    private void cycleColor(Opt o, int dir) {
        int cur = o.color(), idx = -1;
        for (int i = 0; i < PALETTE.length; i++) if (PALETTE[i] == cur) { idx = i; break; }
        int n = PALETTE.length;
        o.setColor(PALETTE[((idx + dir) % n + n) % n]);
        Cfg.save();
    }

    @Override
    public void onClose() {
        commitEdit();
        Cfg.save();
        minecraft.setScreenAndShow(parent);
    }

    @Override
    public boolean isPauseScreen() { return false; }

    // ------------------------------------------------------------ input
    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        if (edit != null) {
            boolean inside = mx >= edit.getX() && mx < edit.getX() + edit.getWidth() && my >= edit.getY() && my < edit.getY() + edit.getHeight();
            if (inside) return super.mouseClicked(event, doubleClick);
            commitEdit();
        }
        for (int i = hits.size() - 1; i >= 0; i--) {
            Hit h = hits.get(i);
            if (h.in(mx, my)) { h.c.run(event.button(), mx); return true; }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mx, double my, double sx, double sy) {
        int max = Math.max(0, pages.get(page).opts().length - visibleRows());
        scroll = (int) Ui.clamp(scroll - (float) Math.signum(sy) * 2, 0, max);
        return true;
    }

    // ------------------------------------------------------------ background + panel
    private void ensureParticles(int W, int H) {
        Cfg c = Cfg.I;
        int want = Math.round(c.uiParticleCount);
        if (!ptStyle.equals(c.uiParticleStyle) || ptCount != want) {
            ptStyle = c.uiParticleStyle;
            ptCount = want;
            pts.clear();
            if (!ptStyle.equals("none")) {
                for (int i = 0; i < want; i++) {
                    Pt p = new Pt();
                    p.x = rnd.nextFloat() * W; p.y = rnd.nextFloat() * H; p.ph = rnd.nextFloat() * 6.28f;
                    p.size = 1 + rnd.nextInt(2);
                    p.vx = (rnd.nextFloat() - 0.5f) * 10;
                    p.vy = switch (ptStyle) { case "snow" -> 15 + rnd.nextFloat() * 25; case "embers" -> -(20 + rnd.nextFloat() * 40); case "dots" -> -(5 + rnd.nextFloat() * 12); default -> 0; };
                    pts.add(p);
                }
            }
        }
    }

    @Override
    public void extractBackground(GuiGraphicsExtractor g, int mx, int my, float delta) {
        Cfg c = Cfg.I;
        long nowN = System.nanoTime();
        float dt = Math.min(0.1f, (nowN - lastFrame) / 1e9f);
        float t = nowN / 1e9f;
        float o = open();
        int oy = oy();
        int top = c.uiBgTop, bot = c.uiBgBottom;
        if (c.uiBgStyle.equals("aurora")) {
            top = Ui.mix(c.uiBgTop, accent(), 0.12f + 0.1f * (float) Math.sin(t * 0.7));
            bot = Ui.mix(c.uiBgBottom, 0xFF2D6BFF, 0.15f + 0.1f * (float) Math.cos(t * 0.5));
        }
        if (c.uiBgStyle.equals("solid")) g.fill(0, 0, width, height, Ui.alpha(top, c.uiBgOpacity * o));
        else Ui.vgrad(g, 0, 0, width, height, Ui.alpha(top, c.uiBgOpacity * o), Ui.alpha(bot, c.uiBgOpacity * o));
        if (c.uiDim > 0) g.fill(0, 0, width, height, Ui.alpha(0xFF000000, c.uiDim * o));

        ensureParticles(width, height);
        for (Pt p : pts) {
            p.x += p.vx * dt; p.y += p.vy * dt;
            if (p.y < -4) p.y = height + 4;
            if (p.y > height + 4) p.y = -4;
            if (p.x < -4) p.x = width + 4;
            if (p.x > width + 4) p.x = -4;
            int sx = (int) p.x, sy = (int) p.y, s = (int) p.size;
            switch (ptStyle) {
                case "stars" -> {
                    float a = (0.3f + 0.7f * (0.5f + 0.5f * (float) Math.sin(t * 2 + p.ph))) * o;
                    int col = Ui.alpha(0xFFFFF2B0, a);
                    g.fill(sx - 1, sy, sx + 2, sy + 1, col);
                    g.fill(sx, sy - 1, sx + 1, sy + 2, col);
                }
                case "snow" -> g.fill(sx + (int) (Math.sin(t + p.ph) * 3), sy, sx + (int) (Math.sin(t + p.ph) * 3) + s, sy + s, Ui.alpha(0xFFFFFFFF, 0.6f * o));
                case "embers" -> g.fill(sx, sy, sx + s, sy + s, Ui.alpha(0xFFFF9F43, (0.4f + 0.4f * (float) Math.sin(t * 3 + p.ph)) * o));
                default -> g.fill(sx, sy, sx + s, sy + s, Ui.alpha(accent(), 0.35f * o));
            }
        }

        int x = px(), y = py() + oy, w = pw(), h = ph();
        int ac = accent();
        if (c.uiGlowBorder) Ui.glow(g, x, y, w, h, c.uiBorderRainbow ? Ui.rainbow(t * 0.25f) : ac, 5, o);
        Ui.rrect(g, x, y, w, h, Ui.alpha(0xFF0E0E1A, 0.97f * o));
        Ui.vgrad(g, x + 1, y + 1, w - 2, HEAD - 2, Ui.alpha(Ui.mix(0xFF1A1A2E, ac, 0.12f), o), Ui.alpha(0xFF12121F, o));
        g.fill(x + 1, y + HEAD, x + SIDE, y + h - 1, Ui.alpha(0xFF0A0A14, 0.9f * o));
        Ui.outline(g, x, y, w, h, Ui.alpha(c.uiBorderRainbow ? Ui.rainbow(t * 0.25f) : ac, o));
        if (c.uiRainbowLine) {
            for (int i = 0; i < w - 2; i += 2)
                g.fill(x + 1 + i, y + HEAD - 2, x + 3 + i, y + HEAD, Ui.alpha(Ui.rainbow(t * 0.2f + i / (float) w), 0.9f * o));
        }
        if (c.uiScanlines) for (int i = 0; i < h; i += 3) g.fill(x + 1, y + i, x + w - 1, y + i + 1, Ui.alpha(0xFF000000, 0.12f * o));
    }

    // ------------------------------------------------------------ foreground
    private float hover(String id, int mx, int my, int x, int y, int w, int h, float dt) {
        boolean in = mx >= x && mx < x + w && my >= y && my < y + h;
        float v = hov.getOrDefault(id, 0f);
        v = Ui.clamp(v + (in ? 1 : -1) * dt * 9f, 0, 1);
        hov.put(id, v);
        return v;
    }

    @Override
    public void extractRenderState(GuiGraphicsExtractor g, int mx, int my, float delta) {
        long nowN = System.nanoTime();
        float dt = Math.min(0.1f, (nowN - lastFrame) / 1e9f);
        lastFrame = nowN;
        hits.clear();
        super.extractRenderState(g, mx, my, delta);

        Cfg c = Cfg.I;
        Font f = font;
        float t = nowN / 1e9f;
        float o = open();
        int oy = oy();
        int x = px(), y = py() + oy, w = pw(), h = ph();
        int ac = accent();

        drawHeader(g, f, c, x, y, t, o, ac);
        drawSidebar(g, f, c, mx, my, dt, x, y, o, ac);

        Settings.Page pg = pages.get(page);
        int cx = x + SIDE + 10, cw = w - SIDE - 22, cy = y + HEAD + 8;
        int vis = visibleRows();
        Opt[] opts = pg.opts();
        int max = Math.max(0, opts.length - vis);
        scroll = (int) Ui.clamp(scroll, 0, max);

        for (int i = 0; i < vis; i++) {
            int idx = scroll + i;
            if (idx >= opts.length) break;
            drawRow(g, f, c, opts[idx], "r" + page + "_" + idx, cx, cy + i * ROW, cw, mx, my, dt, o, pg.color(), t);
        }
        if (max > 0) { // scrollbar
            int trackH = vis * ROW - 2;
            int barH = Math.max(14, trackH * vis / opts.length);
            int barY = cy + (int) ((trackH - barH) * (scroll / (float) max));
            g.fill(x + w - 9, cy, x + w - 6, cy + trackH, Ui.alpha(0xFF22222F, o));
            g.fill(x + w - 9, barY, x + w - 6, barY + barH, Ui.alpha(pg.color(), o));
        }

        // footer
        int fy = y + h - FOOT + 5;
        footerButton(g, f, "done", x + w - 84, fy, 72, 18, "DONE", ac, mx, my, dt, o, (b, m) -> onClose());
        footerButton(g, f, "reset", x + SIDE + 10, fy, 96, 18, resetArmed ? "CLICK AGAIN" : "RESET PAGE", 0xFFE74C3C, mx, my, dt, o, (b, m) -> {
            if (!resetArmed) { resetArmed = true; return; }
            for (Opt op : pages.get(page).opts()) op.reset();
            Cfg.save();
            resetArmed = false;
        });
        footerButton(g, f, "hud", x + SIDE + 112, fy, 90, 18, "HUD EDITOR", 0xFF60A5FA, mx, my, dt, o, (b, m) -> {
            commitEdit();
            minecraft.setScreenAndShow(new HudEditorScreen(this));
        });
        if (max > 0) g.text(f, "Scroll for more", x + w - 84 - f.width("Scroll for more") - 8, fy + 5, Ui.alpha(0xFF777790, o), false);
    }

    private void footerButton(GuiGraphicsExtractor g, Font f, String id, int x, int y, int w, int h, String label,
                              int color, int mx, int my, float dt, float o, Click click) {
        float hv = hover(id, mx, my, x, y, w, h, dt);
        if (Cfg.I.uiHoverGlow) Ui.glow(g, x, y, w, h, color, 2, hv * o);
        Ui.rrect(g, x, y, w, h, Ui.alpha(Ui.mix(Ui.alpha(color, 0.75f), color, hv), o));
        g.text(f, label, x + (w - f.width(label)) / 2, y + (h - 8) / 2, Ui.alpha(0xFF101018, o), false);
        hits.add(new Hit(x, y, w, h, click));
    }

    private void drawHeader(GuiGraphicsExtractor g, Font f, Cfg c, int x, int y, float t, float o, int ac) {
        String title = TomberzzGamble.NAME;
        Ui.scaled(g, x + 14, y + 9, 1.5f, () -> {
            int cx = 0;
            for (int i = 0; i < title.length(); i++) {
                String ch = title.substring(i, i + 1);
                int col = ac, dy = 0;
                switch (c.uiHeaderStyle) {
                    case "rainbow" -> col = Ui.rainbow(t * 0.3f + i * 0.06f);
                    case "wave" -> { dy = (int) Math.round(Math.sin(t * 3 + i * 0.5) * 1.5); col = Ui.mix(ac, 0xFFFFFFFF, 0.5f + 0.5f * (float) Math.sin(t * 3 + i * 0.5)); }
                    default -> { }
                }
                g.text(f, ch, cx, dy, Ui.alpha(col, o), true);
                cx += f.width(ch);
            }
        });
        String bal = Tracker.balance >= 0 ? "$" + Money.format(Tracker.balance) : "";
        if (!bal.isEmpty()) g.text(f, bal, x + pw() - 14 - f.width(bal), y + 14, Ui.alpha(0xFFB8B8C8, o), true);
    }

    private void drawSidebar(GuiGraphicsExtractor g, Font f, Cfg c, int mx, int my, float dt, int x, int y, float o, int ac) {
        int ty = y + HEAD + 4;
        float target = ty + page * TAB;
        if (indicatorY < 0) indicatorY = target;
        indicatorY += (target - indicatorY) * Math.min(1f, dt * 14f);
        g.fill(x + 1, (int) indicatorY, x + 4, (int) indicatorY + TAB - 2, Ui.alpha(pages.get(page).color(), o));
        for (int i = 0; i < pages.size(); i++) {
            Settings.Page pg = pages.get(i);
            int by = ty + i * TAB;
            boolean sel = i == page;
            float hv = hover("tab" + i, mx, my, x + 4, by, SIDE - 8, TAB - 2, dt);
            int col = c.uiTabColors ? pg.color() : ac;
            if (sel) Ui.rrect(g, x + 6, by, SIDE - 12, TAB - 2, Ui.alpha(col, 0.22f * o));
            else if (hv > 0.01f) Ui.rrect(g, x + 6, by, SIDE - 12, TAB - 2, Ui.alpha(col, 0.12f * hv * o));
            g.fill(x + 12, by + 6, x + 16, by + 10, Ui.alpha(col, o));
            g.text(f, pg.name(), x + 22, by + 5, Ui.alpha(sel ? 0xFFFFFFFF : Ui.mix(0xFFAAAAC0, 0xFFFFFFFF, hv), o), false);
            final int fi = i;
            hits.add(new Hit(x + 4, by, SIDE - 8, TAB - 2, (b, m) -> selectPage(fi)));
        }
    }

    private void drawRow(GuiGraphicsExtractor g, Font f, Cfg c, Opt o2, String id, int rx, int ry, int rw,
                         int mx, int my, float dt, float o, int pageColor, float t) {
        if (o2.kind == Opt.Kind.HEADER) {
            g.text(f, o2.label.toUpperCase(), rx + 2, ry + 7, Ui.alpha(pageColor, o), false);
            int lw = f.width(o2.label.toUpperCase());
            g.fill(rx + lw + 8, ry + 11, rx + rw, ry + 12, Ui.alpha(pageColor, 0.35f * o));
            return;
        }
        float hv = hover(id, mx, my, rx, ry, rw, ROW - 2, dt);
        boolean isEditing = editing == o2 && edit != null;
        int cardW = isEditing ? rw - 146 : rw;
        int cardCol = Ui.mix(0xFF181830, 0xFF24243F, hv);
        Ui.rrect(g, rx, ry, cardW, ROW - 2, Ui.alpha(cardCol, c.uiCardOpacity * o));
        if (c.uiHoverGlow && hv > 0.01f) Ui.outline(g, rx, ry, cardW, ROW - 2, Ui.alpha(pageColor, 0.7f * hv * o));
        if (c.uiShine && hv > 0.01f && !isEditing) Ui.shine(g, rx + 1, ry + 1, cardW - 2, ROW - 4, (System.currentTimeMillis() % 1100) / 1100f, 0.12f * hv * o);
        g.text(f, o2.label, rx + 8, ry + 5, Ui.alpha(0xFFE6E6F2, o), false);
        if (!o2.ok() && o2.kind != Opt.Kind.BUTTON) return;

        int right = rx + rw - 6;
        switch (o2.kind) {
            case TOGGLE -> {
                boolean on = o2.b();
                int sx = right - 28, sy = ry + 3;
                Ui.rrect(g, sx, sy, 28, 12, Ui.alpha(Ui.mix(0xFF30303F, pageColor, on ? 1 : 0), o));
                Ui.rrect(g, on ? sx + 17 : sx + 1, sy + 1, 10, 10, Ui.alpha(0xFFFFFFFF, o));
                hits.add(new Hit(rx, ry, rw, ROW - 2, (b, m) -> { o2.flip(); Cfg.save(); }));
            }
            case STEP -> {
                int minusX = right - 92, plusX = right - 14, by = ry + 2;
                miniButton(g, f, id + "m", minusX, by, "-", pageColor, mx, my, dt, o);
                miniButton(g, f, id + "p", plusX, by, "+", pageColor, mx, my, dt, o);
                String v = o2.valueText();
                g.text(f, v, minusX + 14 + (plusX - minusX - 14 - f.width(v)) / 2, ry + 5, Ui.alpha(0xFFFFFFFF, o), false);
                hits.add(new Hit(minusX, by, 14, 14, (b, m) -> { o2.nudge(-1); Cfg.save(); }));
                hits.add(new Hit(plusX, by, 14, 14, (b, m) -> { o2.nudge(1); Cfg.save(); }));
            }
            case CYCLE -> {
                int bx = right - 122, bw = 122;
                String v = o2.cycleName();
                Ui.rrect(g, bx, ry + 2, bw, 14, Ui.alpha(0xFF0C0C18, 0.8f * o));
                g.text(f, "<", bx + 4, ry + 5, Ui.alpha(pageColor, o), false);
                g.text(f, ">", bx + bw - 4 - f.width(">"), ry + 5, Ui.alpha(pageColor, o), false);
                g.text(f, v, bx + (bw - f.width(v)) / 2, ry + 5, Ui.alpha(0xFFFFFFFF, o), false);
                hits.add(new Hit(bx, ry + 2, bw, 14, (b, m) -> { o2.cycle(b == 1 || m < bx + bw / 2.0 ? -1 : 1); Cfg.save(); }));
            }
            case COLOR -> {
                int bx = right - 92, col = o2.color();
                Ui.rrect(g, bx, ry + 2, 92, 14, Ui.alpha(0xFF0C0C18, 0.8f * o));
                g.fill(bx + 3, ry + 4, bx + 17, ry + 14, col | 0xFF000000);
                Ui.outline(g, bx + 2, ry + 3, 16, 12, Ui.alpha(0xFFFFFFFF, 0.5f * o));
                g.text(f, Ui.hex(col), bx + 24, ry + 5, Ui.alpha(0xFFDDDDEE, o), false);
                hits.add(new Hit(bx, ry + 2, 92, 14, (b, m) -> cycleColor(o2, b == 1 ? -1 : 1)));
            }
            case TEXT, AMOUNT -> {
                int bx = right - 140, bw = 140;
                if (isEditing) {
                    edit.setX(bx); edit.setY(ry + 2); edit.setWidth(bw);
                } else {
                    String v = o2.kind == Opt.Kind.AMOUNT ? "$" + Money.format(o2.amount()) : o2.s();
                    while (f.width(v) > bw - 12 && v.length() > 1) v = v.substring(0, v.length() - 1);
                    Ui.rrect(g, bx, ry + 2, bw, 14, Ui.alpha(0xFF0C0C18, 0.8f * o));
                    g.text(f, v, bx + 5, ry + 5, Ui.alpha(0xFFFFFFFF, o), false);
                    Ui.outline(g, bx, ry + 2, bw, 14, Ui.alpha(pageColor, 0.5f * hv * o));
                    hits.add(new Hit(bx, ry + 2, bw, 14, (b, m) -> beginEdit(o2, bx, ry + 2, bw)));
                }
            }
            case BUTTON -> {
                int bx = right - 130, bw = 130;
                float bh = hover(id + "b", mx, my, bx, ry + 1, bw, 16, dt);
                if (c.uiHoverGlow) Ui.glow(g, bx, ry + 1, bw, 16, pageColor, 2, bh * o);
                Ui.rrect(g, bx, ry + 1, bw, 16, Ui.alpha(Ui.mix(Ui.alpha(pageColor, 0.7f), pageColor, bh), o));
                g.text(f, o2.label, bx + (bw - f.width(o2.label)) / 2, ry + 5, Ui.alpha(0xFF101018, o), false);
                hits.add(new Hit(bx, ry + 1, bw, 16, (b, m) -> { if (o2.action != null) o2.action.run(); }));
            }
            default -> { }
        }
    }

    private void miniButton(GuiGraphicsExtractor g, Font f, String id, int x, int y, String label, int color,
                            int mx, int my, float dt, float o) {
        float hv = hover(id, mx, my, x, y, 14, 14, dt);
        Ui.rrect(g, x, y, 14, 14, Ui.alpha(Ui.mix(0xFF2A2A40, color, hv * 0.8f), o));
        g.text(f, label, x + (14 - f.width(label)) / 2, y + 3, Ui.alpha(0xFFFFFFFF, o), false);
    }
}

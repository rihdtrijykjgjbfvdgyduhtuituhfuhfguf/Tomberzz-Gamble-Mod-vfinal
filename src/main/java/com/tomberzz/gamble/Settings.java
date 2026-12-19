package com.tomberzz.gamble;

import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.Minecraft;

/** Defines every page and option shown in the settings screen. */
public final class Settings {
    public record Page(String name, int color, Opt[] opts) {}

    private static final String[] BG = {"gradient", "solid", "aurora"};
    private static final String[] PARTICLES = {"none", "dots", "stars", "snow", "embers"};
    private static final String[] INTRO = {"none", "fade", "pop", "slide"};
    private static final String[] HEADER = {"plain", "rainbow", "wave"};
    private static final String[] PRESETS = {"top", "center", "bottom", "topleft", "topright", "custom"};
    private static final String[] PRESET_NAMES = {"Top", "Center", "Bottom", "Top left", "Top right", "Custom"};
    private static final String[] STYLES = {"classic", "neon", "minimal", "gradient"};
    private static final String[] ANIM_IN = {"pop", "slide", "drop", "zoom", "fade", "bounce"};
    private static final String[] ANIM_OUT = {"fade", "slide", "shrink", "none"};
    private static final String[] IDLE = {"none", "pulse", "float", "wobble"};
    private static final String[] CONF_FROM = {"top", "center", "sides"};
    private static final String[] SHAPES = {"sphere", "ring", "star"};
    private static final String[] WHERE = {"around", "top", "center"};
    private static final String[] FWCOL = {"rainbow", "gold", "custom"};

    private Settings() {}

    private static String[] cap(String[] v) {
        String[] o = new String[v.length];
        for (int i = 0; i < v.length; i++) o[i] = v[i].substring(0, 1).toUpperCase() + v[i].substring(1);
        return o;
    }

    private static Opt cyc(String label, String field, String[] v) { return Opt.cycle(label, field, v, cap(v)); }
    private static Opt pct(String label, String field, double min, double max) { return Opt.step(label, field, min, max, 0.05, "%.0f%%", 100); }
    private static Opt size(String label, String field) { return Opt.step(label, field, 0.5, 3, 0.1, "%.1fx"); }

    public static List<Page> pages() {
        List<Page> p = new ArrayList<>();

        p.add(new Page("Appearance", 0xFFFFC400, new Opt[]{
                Opt.header("Theme"),
                Opt.color("Accent", "uiAccent"), Opt.toggle("Rainbow accent", "uiRainbow"),
                cyc("Background", "uiBgStyle", BG), Opt.color("Top color", "uiBgTop"), Opt.color("Bottom color", "uiBgBottom"),
                pct("Opacity", "uiBgOpacity", 0.2, 1), pct("Dim game", "uiDim", 0, 0.9),
                Opt.header("Motion"),
                cyc("Open animation", "uiIntro", INTRO), Opt.step("Anim speed", "uiSpeed", 0.5, 3, 0.1, "%.1fx"),
                cyc("Particles", "uiParticleStyle", PARTICLES), Opt.step("Particle count", "uiParticleCount", 0, 200, 10, "%.0f"),
                cyc("Title style", "uiHeaderStyle", HEADER), Opt.toggle("Rainbow line", "uiRainbowLine"),
                Opt.header("Details"),
                Opt.toggle("Glow border", "uiGlowBorder"), Opt.toggle("Rainbow border", "uiBorderRainbow"),
                Opt.toggle("Hover glow", "uiHoverGlow"), Opt.toggle("Shine on hover", "uiShine"),
                Opt.toggle("Scanlines", "uiScanlines"), Opt.toggle("Colored tabs", "uiTabColors"),
                pct("Card strength", "uiCardOpacity", 0.1, 1),
        }));

        p.add(new Page("Chat", 0xFF7CFF3A, new Opt[]{
                Opt.header("Colors"),
                Opt.toggle("Chat colors", "chatColors"),
                Opt.color("Name", "nameColor"), Opt.color("Received $", "receivedColor"), Opt.color("Sent $", "sentColor"),
                Opt.toggle("Bold names", "nameBold"), Opt.toggle("Bold amounts", "amountBold"),
                Opt.toggle("Show tax text", "showTaxText"), Opt.toggle("Color the tax", "colorTax"), Opt.color("Tax text", "taxColor"),
                Opt.header("Filter"),
                Opt.toggle("Hide small", "filterEnabled"), Opt.amount("Minimum", "filterAmount"),
                Opt.toggle("Hide received", "filterReceived"), Opt.toggle("Hide sent", "filterSent"),
                Opt.header("Patterns (regex)"),
                Opt.text("Received", "paidRegex"), Opt.text("Sent", "sentRegex"),
        }));

        p.add(new Page("Profit", 0xFF4ADE80, new Opt[]{
                Opt.header("HUD"),
                Opt.toggle("Show HUD", "profitEnabled"), Opt.text("Title", "profitTitle"),
                size("Size", "profitScale"), pct("Opacity", "profitBgOpacity", 0.1, 1),
                Opt.toggle("Accent bar", "profitAccentBar"), Opt.toggle("Border", "profitBorder"),
                Opt.toggle("Show paused", "profitShowPaused"),
                Opt.header("Colors"),
                Opt.color("Title", "profitTitleColor"), Opt.color("Gain", "profitGainColor"), Opt.color("Loss", "profitLossColor"),
                Opt.color("Zero", "profitZeroColor"), Opt.color("Background", "profitBgColor"), Opt.color("Accent", "profitAccentColor"),
                Opt.header("Tracking"),
                Opt.toggle("Count tax in profit", "countTaxInProfit"),
                Opt.button("PAUSE / RESUME", Profit::togglePause),
                Opt.button("RESET PROFIT", Profit::resetProfit),
        }));

        p.add(new Page("Tax", 0xFFFF6B6B, new Opt[]{
                Opt.header("Tracking"),
                Opt.toggle("Track tax lost", "taxTrack"), Opt.step("Tax %", "taxPercent", 0, 20, 0.5, "%.1f%%"),
                Opt.header("Tax HUD"),
                Opt.toggle("Show tax HUD", "taxHud"), Opt.text("Title text", "taxHudTitle"),
                size("Size", "taxHudScale"), pct("Opacity", "taxHudBgOpacity", 0.1, 1),
                Opt.toggle("Rainbow", "taxHudRainbow"), Opt.toggle("Accent bar", "taxHudAccentBar"),
                Opt.color("Amount color", "taxHudColor"), Opt.color("Title color", "taxHudTitleColor"),
                Opt.color("Zero color", "taxHudZeroColor"), Opt.color("Background", "taxHudBgColor"), Opt.color("Accent", "taxHudAccent"),
                Opt.button("RESET TAX", Profit::resetTax),
        }));

        p.add(new Page("Streak", 0xFFFF9F43, new Opt[]{
                Opt.header("HUD"),
                Opt.toggle("Show streak", "showStreak"), Opt.toggle("Always visible", "streakAlwaysOn"),
                Opt.toggle("/win and /lose", "streakCommands"), size("Size", "streakScale"), Opt.color("Hot color", "streakHot"),
                Opt.header("Detection (regex)"),
                Opt.text("Win message", "winRegex"), Opt.text("Loss message", "lossRegex"), Opt.amount("Minimum amount", "streakMin"),
                Opt.header("Manual"),
                Opt.button("+ WIN", Streak::win), Opt.button("+ LOSS", Streak::loss),
                Opt.button("RESET STREAK", Streak::resetStreak), Opt.button("RESET ALL", Streak::resetAll),
        }));

        p.add(new Page("Popup", 0xFFFFD700, new Opt[]{
                Opt.header("Popup"),
                Opt.toggle("Show popup", "popupEnabled"), Opt.amount("Popup min", "popupMin"),
                Opt.step("Duration", "popupSeconds", 1, 15, 0.5, "%.1fs"), size("Size", "popupScale"),
                Opt.cycle("Position", "popupPreset", PRESETS, PRESET_NAMES), cyc("Style", "popupStyle", STYLES),
                Opt.header("Content"),
                Opt.toggle("Avatar", "popupShowFace"), Opt.step("Avatar size", "popupFaceSize", 0.5, 2, 0.1, "%.1fx"),
                Opt.toggle("Avatar bounce", "popupFaceBounce"), Opt.toggle("+ before amount", "popupShowPlus"),
                Opt.toggle("Count-up amount", "popupCountUp"), Opt.toggle("Timer bar", "popupTimerBar"), Opt.color("Timer color", "popupBarColor"),
                Opt.toggle("Title on top", "popupTitleOn"), Opt.text("Title", "popupTitleText"), Opt.color("Title color", "popupTitleColor"),
                Opt.toggle("Message after name", "popupMessageOn"), Opt.text("Message", "popupMessageText"),
                Opt.toggle("Record tag", "popupRecordTag"), Opt.text("Record text", "popupRecordText"), Opt.color("Record color", "popupRecordColor"),
                Opt.header("Behaviour"),
                Opt.toggle("Bigger = cooler", "popupTiers"), Opt.toggle("Compact queued", "popupCompactQueued"),
                Opt.button("RESET BEST RECORD", () -> { Cfg.I.popupBest = 0; Cfg.save(); }),
                Opt.button("TEST POPUP", () -> PaymentPopup.test(Math.max(Cfg.I.popupMin, 1_000_000_000L))),
                Opt.button("TEST BIG POPUP", () -> PaymentPopup.test(Math.max(Cfg.I.popupMin, 1_000_000_000L) * 25)),
        }));

        p.add(new Page("Popup look", 0xFFFFA500, new Opt[]{
                Opt.header("Colors"),
                Opt.color("Name color", "popupNameColor"), Opt.color("Amount color", "popupAmountColor"),
                Opt.color("Border", "popupBorderColor"), Opt.color("Background", "popupBgColor"),
                Opt.toggle("Gradient", "popupBgGradient"), Opt.color("Gradient end", "popupBgColor2"),
                pct("Background opacity", "popupBgOpacity", 0.1, 1),
                Opt.header("Border and glow"),
                Opt.step("Border width", "popupBorderWidth", 1, 6, 1, "%.0fpx"), Opt.toggle("Rainbow border", "popupRainbow"),
                Opt.toggle("Glow", "popupGlow"), Opt.step("Glow strength", "popupGlowStrength", 0.2, 2, 0.1, "%.1fx"),
                Opt.toggle("Shine", "popupShine"), Opt.toggle("Sparkles", "popupSparkles"),
                Opt.step("Sparkle count", "popupSparkleCount", 0, 60, 4, "%.0f"),
                Opt.header("Text"),
                Opt.step("Name size", "popupNameScale", 0.8, 3, 0.1, "%.1fx"), Opt.step("Amount size", "popupAmountScale", 1, 5, 0.1, "%.1fx"),
                Opt.toggle("Text shadow", "popupTextShadow"), Opt.toggle("Rainbow amount", "popupAmountRainbow"),
                Opt.toggle("Pulsing amount", "popupAmountPulse"),
                Opt.header("Animation"),
                cyc("Come in", "popupAnimIn", ANIM_IN), Opt.step("Come in time", "popupInMs", 100, 1500, 50, "%.0fms"),
                cyc("Go out", "popupAnimOut", ANIM_OUT), Opt.step("Go out time", "popupOutMs", 100, 1500, 50, "%.0fms"),
                cyc("While showing", "popupIdle", IDLE), Opt.toggle("Shake on arrival", "popupShake"),
        }));

        p.add(new Page("Effects", 0xFFB46BFF, new Opt[]{
                Opt.header("Screen"),
                Opt.toggle("Shockwave", "fxShockwave"), Opt.toggle("Screen flash", "fxFlash"), pct("Flash power", "fxFlashStrength", 0.1, 1),
                Opt.toggle("Vignette", "fxVignette"), Opt.color("Vignette color", "fxVignetteColor"),
                Opt.toggle("Lightning", "fxLightning"), Opt.toggle("Twinkle stars", "fxStars"),
                Opt.header("Falling"),
                Opt.toggle("Confetti", "fxConfetti"), Opt.step("Confetti amount", "fxConfettiCount", 10, 400, 10, "%.0f"),
                cyc("Confetti from", "fxConfettiFrom", CONF_FROM),
                Opt.toggle("Money rain", "fxMoneyRain"), Opt.step("Money amount", "fxMoneyCount", 5, 150, 5, "%.0f"), Opt.color("Money color", "fxMoneyColor"),
                Opt.header("Fireworks"),
                Opt.toggle("Fireworks", "fxFireworks"), Opt.step("Rockets", "fxFireworkBursts", 1, 12, 1, "%.0f"),
                cyc("Shape", "fxFireworkShape", SHAPES), Opt.step("Size", "fxFireworkSize", 0.5, 2.5, 0.1, "%.1fx"),
                cyc("Where", "fxFireworkWhere", WHERE), cyc("Colors", "fxFireworkColors", FWCOL), Opt.color("Custom color", "fxFireworkColor"),
                Opt.toggle("Sparkle trails", "fxFireworkTrail"), Opt.toggle("Crackle", "fxFireworkCrackle"), Opt.toggle("Firework sounds", "fxFireworkSound"),
                Opt.button("TEST BIG POPUP", () -> PaymentPopup.test(Math.max(Cfg.I.popupMin, 1_000_000_000L) * 25)),
        }));

        p.add(new Page("Sounds", 0xFF4DD2FF, new Opt[]{
                Opt.header("Popup sound"),
                Opt.toggle("Popup sound", "soundEnabled"), Opt.cycle("Sound", "soundId", Sounds.IDS, Sounds.NAMES),
                Opt.step("Volume", "soundVolume", 0, 2, 0.1, "%.0f%%", 100), Opt.step("Pitch", "soundPitch", 0.5, 2, 0.05, "%.2f"),
                Opt.step("Repeat", "soundRepeat", 1, 5, 1, "%.0fx"), Opt.toggle("Also when queued", "soundForQueued"),
                Opt.cycle("2nd sound", "soundId2", Sounds.IDS, Sounds.NAMES), Opt.step("2nd delay", "sound2DelayMs", 0, 2000, 50, "%.0fms"),
                Opt.header("Confirm sound"),
                Opt.toggle("Confirm sound", "confirmSoundEnabled"), Opt.cycle("Sound", "confirmSoundId", Sounds.IDS, Sounds.NAMES),
                Opt.button("TEST SOUND", () -> Sounds.play(Cfg.I.soundId, Cfg.I.soundVolume, Cfg.I.soundPitch)),
        }));

        p.add(new Page("Confirm /pay", 0xFF2ECC71, new Opt[]{
                Opt.header("Ask before paying"),
                Opt.toggle("Ask before /pay", "confirmEnabled"), Opt.amount("Ask from", "confirmMin"),
                Opt.step("Delay", "confirmDelaySec", 0, 5, 1, "%.0fs"),
                Opt.toggle("Show tax", "confirmShowTax"), Opt.toggle("Avatar", "confirmShowFace"),
                Opt.toggle("Rainbow", "confirmRainbow"), Opt.toggle("Dim screen", "confirmDim"),
                Opt.header("Colors"),
                Opt.color("Accent", "confirmAccent"), Opt.color("Background", "confirmBg"),
                Opt.color("Name", "confirmNameColor"), Opt.color("Amount", "confirmAmountColor"),
                Opt.color("Confirm btn", "confirmOkColor"), Opt.color("Cancel btn", "confirmCancelColor"),
        }));

        p.add(new Page("Auction", 0xFFFFB347, new Opt[]{
                Opt.header("Setup"),
                Opt.text("Item", "auctionItem"), Opt.step("Count", "auctionCount", 1, 2304, 1, "%.0f"),
                Opt.step("Duration", "auctionSeconds", 5, 600, 5, "%.0fs"), Opt.amount("Min bid", "auctionMinBid"),
                Opt.toggle("Add up bids", "addUpBids"), Opt.toggle("Anti-snipe", "antiSnipe"),
                Opt.step("Extend by", "antiSnipeSeconds", 1, 60, 1, "%.0fs"),
                Opt.header("Control"),
                Opt.button("START AUCTION", Settings::startAuction), Opt.button("STOP AUCTION", () -> { AuctionState.stop(); Fx.toast("Auction stopped"); }),
        }));

        p.add(new Page("HUD", 0xFF60A5FA, new Opt[]{
                Opt.header("Earnings pill"),
                Opt.toggle("Show pill", "showPill"), Opt.toggle("Always on", "pillAlwaysOn"),
                Opt.step("Stays", "pillSeconds", 1, 30, 1, "%.0fs"), size("Size", "pillScale"), pct("Opacity", "pillOpacity", 0.1, 1),
                Opt.color("Background", "pillBg"), Opt.color("Text", "pillText"),
                Opt.header("Auction panel"),
                Opt.toggle("Show panel", "showPanel"), size("Size", "panelScale"), pct("Opacity", "panelOpacity", 0.1, 1),
                Opt.color("Accent", "panelAccent"), Opt.color("Anti-snipe", "snipeColor"),
                Opt.header("Toasts"),
                Opt.toggle("Show toasts", "showToasts"), Opt.step("Stays", "toastSeconds", 1, 30, 1, "%.0fs"), size("Size", "toastScale"),
                Opt.header("Colors"),
                Opt.color("Positive", "positive"), Opt.color("Negative", "negative"),
                Opt.header("Other"),
                Opt.toggle("Run on any server", "anyServer"),
                Opt.button("RESET TODAY", () -> { Tracker.resetDay(); Tracker.shownEarned = 0; Fx.toast("Today's earnings reset"); }),
                Opt.button("HUD EDITOR", () -> Minecraft.getInstance().setScreenAndShow(new HudEditorScreen(SettingsScreen.last))),
        }));
        return p;
    }

    public static void startAuction() {
        Cfg c = Cfg.I;
        AuctionState.start(c.auctionItem, Math.round(c.auctionCount), c.auctionMinBid, Math.round(c.auctionSeconds),
                c.addUpBids, c.antiSnipe, Math.round(c.antiSnipeSeconds));
        Fx.toast("Auction started: " + Math.round(c.auctionCount) + "x " + c.auctionItem);
    }
}

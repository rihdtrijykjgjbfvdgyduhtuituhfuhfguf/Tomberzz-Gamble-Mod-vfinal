package com.tomberzz.gamble;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class TomberzzGamble implements ClientModInitializer {
    public static final String ID = "tomberzzgamble";
    public static final String NAME = "Tomberzz's Gamble Mod";

    private static final int NONE = GLFW.GLFW_KEY_UNKNOWN;

    private KeyMapping menuKey, pillKey, pillToggleKey, hudEditorKey, streakToggleKey, streakResetKey,
            addWinKey, addLossKey, auctionStartKey, auctionStopKey, resetDayKey, nukeToggleKey;

    private static Pattern paid;
    private static String paidSrc = "";
    private boolean wasInWorld;

    private static KeyMapping key(String id, int code, KeyMapping.Category cat) {
        return KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.tomberzzgamble." + id, InputConstants.Type.KEYSYM, code, cat));
    }

    @Override
    public void onInitializeClient() {
        Cfg.load();

        KeyMapping.Category cat = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(ID, "main"));
        menuKey = key("menu", GLFW.GLFW_KEY_RIGHT_SHIFT, cat);
        pillKey = key("pill", GLFW.GLFW_KEY_K, cat);
        pillToggleKey = key("pillToggle", NONE, cat);
        hudEditorKey = key("hudEditor", NONE, cat);
        streakToggleKey = key("streakToggle", NONE, cat);
        streakResetKey = key("streakReset", NONE, cat);
        addWinKey = key("addWin", NONE, cat);
        addLossKey = key("addLoss", NONE, cat);
        auctionStartKey = key("auctionStart", NONE, cat);
        auctionStopKey = key("auctionStop", NONE, cat);
        resetDayKey = key("resetDay", NONE, cat);
        nukeToggleKey = key("nukeToggle", NONE, cat);

        ClientTickEvents.END_CLIENT_TICK.register(this::tick);

        ClientReceiveMessageEvents.ALLOW_GAME.register((message, overlay) -> {
            if (!overlay) onChat(message.getString());
            return true; // never hide chat
        });

        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath(ID, "hud"),
                (graphics, delta) -> Fx.render(graphics, Minecraft.getInstance()));
    }

    private static String onOff(boolean b) { return b ? "ON" : "OFF"; }

    private void tick(Minecraft mc) {
        if (mc.level == null) { Fx.clear(); wasInWorld = false; return; }
        if (!wasInWorld) {
            wasInWorld = true;
            Fx.toast(NAME + " loaded - open the menu with your Menu key (Right Shift)");
        }
        Cfg c = Cfg.I;

        while (menuKey.consumeClick()) mc.setScreenAndShow(new MenuScreen(null));
        while (hudEditorKey.consumeClick()) mc.setScreenAndShow(new HudEditorScreen(null));
        while (pillKey.consumeClick()) Tracker.showPill();
        while (pillToggleKey.consumeClick()) { c.pillAlwaysOn = !c.pillAlwaysOn; Cfg.save(); Fx.toast("Pill always on: " + onOff(c.pillAlwaysOn)); }
        while (streakToggleKey.consumeClick()) { c.showStreak = !c.showStreak; Cfg.save(); Fx.toast("Streak HUD: " + onOff(c.showStreak)); }
        while (streakResetKey.consumeClick()) { Streak.resetStreak(); Fx.toast("Streak reset"); }
        while (addWinKey.consumeClick()) Streak.win();
        while (addLossKey.consumeClick()) Streak.loss();
        while (nukeToggleKey.consumeClick()) { c.nukesEnabled = !c.nukesEnabled; Cfg.save(); Fx.toast("Nuke effects: " + onOff(c.nukesEnabled)); }
        while (resetDayKey.consumeClick()) { Tracker.resetDay(); Tracker.shownEarned = 0; Fx.toast("Today's earnings reset"); }
        while (auctionStartKey.consumeClick()) {
            AuctionState.start(c.auctionItem, c.auctionCount, c.auctionMinBid, c.auctionSeconds, c.addUpBids, c.antiSnipe, c.antiSnipeSeconds);
            Fx.toast("Auction started: " + c.auctionCount + "x " + c.auctionItem);
        }
        while (auctionStopKey.consumeClick()) { AuctionState.stop(); Fx.toast("Auction stopped"); }

        Tracker.tick(mc);
        AuctionState.tick();
    }

    private void onChat(String raw) {
        Minecraft mc = Minecraft.getInstance();
        if (!Tracker.onDonutSmp(mc)) return;
        String clean = raw.replaceAll("\u00A7.", "").trim();

        Streak.onMessage(clean);

        String src = Cfg.I.paidRegex;
        if (paid == null || !src.equals(paidSrc)) {
            try { paid = Pattern.compile(src); paidSrc = src; } catch (Exception e) { return; }
        }
        Matcher m = paid.matcher(clean);
        if (!m.matches()) return;
        try {
            String who = m.group(1);
            long amount = Money.parse(m.group(2), m.group(3));
            AuctionState.onPayment(who, amount);
            Fx.nuke(who, amount);
            Tracker.showPill();
        } catch (Exception ignored) { }
    }
}

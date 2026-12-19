package com.tomberzz.gamble;

import com.mojang.blaze3d.platform.InputConstants;
import java.util.Locale;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.message.v1.ClientReceiveMessageEvents;
import net.fabricmc.fabric.api.client.message.v1.ClientSendMessageEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class TomberzzGamble implements ClientModInitializer {
    public static final String ID = "tomberzzgamble";
    public static final String NAME = "Tomberzz's Gamble Mod";

    private static final int NONE = GLFW.GLFW_KEY_UNKNOWN;
    private static boolean bypass;

    private KeyMapping menuKey, pillKey, pillToggleKey, hudEditorKey, streakToggleKey, streakResetKey,
            addWinKey, addLossKey, auctionStartKey, auctionStopKey, resetDayKey, popupToggleKey,
            profitToggleKey, profitResetKey;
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
        popupToggleKey = key("popupToggle", NONE, cat);
        profitToggleKey = key("profitToggle", NONE, cat);
        profitResetKey = key("profitReset", NONE, cat);

        ClientTickEvents.END_CLIENT_TICK.register(this::tick);

        ClientReceiveMessageEvents.ALLOW_GAME.register((message, overlay) -> allow(message, overlay));
        ClientReceiveMessageEvents.MODIFY_GAME.register((message, overlay) -> modify(message, overlay));
        ClientSendMessageEvents.ALLOW_COMMAND.register(command -> onCommand(command));

        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath(ID, "hud"),
                (graphics, delta) -> Fx.render(graphics, Minecraft.getInstance()));
    }

    private static String onOff(boolean b) { return b ? "ON" : "OFF"; }

    private void tick(Minecraft mc) {
        if (mc.level == null) { Fx.clear(); wasInWorld = false; return; }
        if (!wasInWorld) {
            wasInWorld = true;
            Fx.toast(NAME + " loaded - press Right Shift for settings");
        }
        Cfg c = Cfg.I;

        while (menuKey.consumeClick()) mc.setScreenAndShow(new SettingsScreen(null));
        while (hudEditorKey.consumeClick()) mc.setScreenAndShow(new HudEditorScreen(null));
        while (pillKey.consumeClick()) Tracker.showPill();
        while (pillToggleKey.consumeClick()) { c.pillAlwaysOn = !c.pillAlwaysOn; Cfg.save(); Fx.toast("Pill always on: " + onOff(c.pillAlwaysOn)); }
        while (streakToggleKey.consumeClick()) { c.showStreak = !c.showStreak; Cfg.save(); Fx.toast("Streak HUD: " + onOff(c.showStreak)); }
        while (streakResetKey.consumeClick()) { Streak.resetStreak(); Fx.toast("Streak reset"); }
        while (addWinKey.consumeClick()) Streak.win();
        while (addLossKey.consumeClick()) Streak.loss();
        while (popupToggleKey.consumeClick()) { c.popupEnabled = !c.popupEnabled; Cfg.save(); Fx.toast("Payment popup: " + onOff(c.popupEnabled)); }
        while (profitToggleKey.consumeClick()) { Profit.togglePause(); Fx.toast("Profit tracking: " + onOff(!c.profitPaused)); }
        while (profitResetKey.consumeClick()) { Profit.resetProfit(); Fx.toast("Profit reset"); }
        while (resetDayKey.consumeClick()) { Tracker.resetDay(); Tracker.shownEarned = 0; Fx.toast("Today's earnings reset"); }
        while (auctionStartKey.consumeClick()) Settings.startAuction();
        while (auctionStopKey.consumeClick()) { AuctionState.stop(); Fx.toast("Auction stopped"); }

        Tracker.tick(mc);
        AuctionState.tick();
        Sounds.tick();
    }

    /** Runs once per incoming message: updates trackers, then decides whether the line is shown. */
    private boolean allow(Component message, boolean overlay) {
        if (overlay) return true;
        Minecraft mc = Minecraft.getInstance();
        if (!Tracker.onDonutSmp(mc)) return true;
        String clean = ChatFormat.strip(message.getString());
        Streak.onMessage(clean);
        ChatFormat.Payment p = ChatFormat.parse(clean);
        if (p == null) return true;
        if (p.received()) {
            Profit.onReceived(p.amount());
            AuctionState.onPayment(p.name(), p.amount());
            PaymentPopup.add(p.name(), p.amount());
            Tracker.showPill();
        } else {
            Profit.onSent(p.amount());
        }
        return !ChatFormat.hidden(p);
    }

    private Component modify(Component message, boolean overlay) {
        if (overlay || !Cfg.I.chatColors) return message;
        Minecraft mc = Minecraft.getInstance();
        if (!Tracker.onDonutSmp(mc)) return message;
        ChatFormat.Payment p = ChatFormat.parse(ChatFormat.strip(message.getString()));
        return p == null ? message : ChatFormat.recolor(p);
    }

    /** Handles /win, /lose and the "ask before /pay" confirmation. Returns false to cancel the command. */
    private boolean onCommand(String command) {
        if (bypass) return true;
        Minecraft mc = Minecraft.getInstance();
        Cfg c = Cfg.I;
        String cmd = command.trim();
        String lower = cmd.toLowerCase(Locale.ROOT);
        if (c.streakCommands) {
            if (lower.equals("win")) { Streak.win(); return false; }
            if (lower.equals("lose") || lower.equals("loss")) { Streak.loss(); return false; }
        }
        if (c.confirmEnabled && lower.startsWith("pay ")) {
            String[] parts = cmd.split("\\s+");
            if (parts.length >= 3) {
                final long amt = Money.parseLoose(parts[2]);
                final String name = parts[1];
                if (amt >= 0 && amt >= c.confirmMin) {
                    mc.execute(() -> mc.setScreenAndShow(new ConfirmPayScreen(name, amt, cmd)));
                    return false;
                }
            }
        }
        return true;
    }

    /** Sends a command without our own command hook intercepting it again. */
    public static void sendBypassed(Minecraft mc, String command) {
        if (mc.player == null) return;
        bypass = true;
        try { mc.player.connection.sendCommand(command); }
        finally { bypass = false; }
    }
}

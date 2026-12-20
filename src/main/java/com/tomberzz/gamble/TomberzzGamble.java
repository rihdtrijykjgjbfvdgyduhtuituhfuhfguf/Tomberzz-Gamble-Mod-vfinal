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
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public class TomberzzGamble implements ClientModInitializer {
    public static final String ID = "tomberzzgamble";
    public static final String NAME = "Tomberzz's Gamble Mod";

    private static final int NONE = GLFW.GLFW_KEY_UNKNOWN;
    private static boolean bypass;
    private static Screen pending;
    private static long reopenAt;

    private KeyMapping menuKey, hudEditorKey, auctionMenuKey, auctionStartKey, auctionStopKey, profitToggleKey,
            profitResetKey, addWinKey, addLossKey, streakToggleKey, popupToggleKey;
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
        hudEditorKey = key("hudEditor", NONE, cat);
        auctionMenuKey = key("auctionMenu", NONE, cat);
        auctionStartKey = key("auctionStart", NONE, cat);
        auctionStopKey = key("auctionStop", NONE, cat);
        profitToggleKey = key("profitToggle", NONE, cat);
        profitResetKey = key("profitReset", NONE, cat);
        addWinKey = key("addWin", NONE, cat);
        addLossKey = key("addLoss", NONE, cat);
        streakToggleKey = key("streakToggle", NONE, cat);
        popupToggleKey = key("popupToggle", NONE, cat);

        ClientTickEvents.END_CLIENT_TICK.register(this::tick);

        ClientReceiveMessageEvents.ALLOW_GAME.register((message, overlay) -> allow(message, overlay));
        ClientReceiveMessageEvents.MODIFY_GAME.register((message, overlay) -> modify(message, overlay));
        ClientSendMessageEvents.ALLOW_COMMAND.register(command -> onCommand(command));

        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath(ID, "hud"),
                (graphics, delta) -> Fx.render(graphics, Minecraft.getInstance()));
    }

    /** Reopen a screen once the popup and its effects have finished (used by the settings TEST buttons). */
    public static void reopenWhenIdle(Screen s) {
        pending = s;
        reopenAt = 0;
    }

    private static String onOff(boolean b) { return b ? "ON" : "OFF"; }

    private void tick(Minecraft mc) {
        if (mc.level == null) { Fx.clear(); wasInWorld = false; pending = null; return; }
        if (!wasInWorld) {
            wasInWorld = true;
            Fx.toast(NAME + " loaded - press Right Shift for settings");
        }
        Cfg c = Cfg.I;

        while (menuKey.consumeClick()) mc.setScreenAndShow(new SettingsScreen(null));
        while (hudEditorKey.consumeClick()) mc.setScreenAndShow(new HudEditorScreen(null));
        while (auctionMenuKey.consumeClick()) mc.setScreenAndShow(new AuctionScreen(null));
        while (auctionStartKey.consumeClick()) Settings.startAuction();
        while (auctionStopKey.consumeClick()) { AuctionState.stop(); Fx.toast("Auction stopped"); }
        while (profitToggleKey.consumeClick()) { Profit.togglePause(); Fx.toast("Profit of the day: " + (c.profitPaused ? "paused" : "running")); }
        while (profitResetKey.consumeClick()) { Profit.resetProfit(); Fx.toast("Profit reset"); }
        while (addWinKey.consumeClick()) Streak.win();
        while (addLossKey.consumeClick()) Streak.loss();
        while (streakToggleKey.consumeClick()) { c.showStreak = !c.showStreak; Cfg.save(); Fx.toast("Win streak: " + onOff(c.showStreak)); }
        while (popupToggleKey.consumeClick()) { c.popupEnabled = !c.popupEnabled; Cfg.save(); Fx.toast("Payment popup: " + onOff(c.popupEnabled)); }

        if (pending != null) {
            if (PaymentPopup.busy()) reopenAt = 0;
            else {
                long now = System.currentTimeMillis();
                if (reopenAt == 0) reopenAt = now + 600;
                else if (now >= reopenAt) { Screen s = pending; pending = null; reopenAt = 0; mc.setScreenAndShow(s); }
            }
        }

        Profit.tick();
        AuctionState.tick();
        Sounds.tick();
    }

    /** Runs once per incoming message: updates trackers, then decides whether the line is shown. */
    private boolean allow(Component message, boolean overlay) {
        if (overlay) return true;
        Minecraft mc = Minecraft.getInstance();
        if (!Tracker.onDonutSmp(mc)) return true;
        String clean = ChatFormat.strip(message.getString());

        ChatFormat.Payment p = ChatFormat.parse(clean);
        if (p != null) {
            if (p.received()) {
                Face.remember(p.name());
                Profit.onReceived(p.amount());
                AuctionState.onPayment(p.name(), p.amount());
                PaymentPopup.add(p.name(), p.amount());
            } else {
                Profit.onSent(p.amount(), p.tax());
            }
            return !ChatFormat.hidden(p);
        }
        long sell = ChatFormat.parseSell(clean);
        if (sell >= 0) { Profit.onSell(sell); return true; }
        long buy = ChatFormat.parseBuy(clean);
        if (buy >= 0) Profit.onBuy(buy);
        return true;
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

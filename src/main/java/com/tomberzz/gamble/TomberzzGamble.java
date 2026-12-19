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

    public static KeyMapping menuKey, pillKey;
    private static Pattern paid;
    private static String paidSrc = "";

    @Override
    public void onInitializeClient() {
        Cfg.load();

        KeyMapping.Category cat = KeyMapping.Category.register(Identifier.fromNamespaceAndPath(ID, "main"));
        menuKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.tomberzzgamble.menu", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_RIGHT_SHIFT, cat));
        pillKey = KeyMappingHelper.registerKeyMapping(
                new KeyMapping("key.tomberzzgamble.pill", InputConstants.Type.KEYSYM, GLFW.GLFW_KEY_K, cat));

        ClientTickEvents.END_CLIENT_TICK.register(this::tick);

        ClientReceiveMessageEvents.ALLOW_GAME.register((message, overlay) -> {
            if (!overlay) onChat(message.getString());
            return true; // never hide chat
        });

        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath(ID, "hud"),
                (graphics, delta) -> Fx.render(graphics, Minecraft.getInstance()));
    }

    private void tick(Minecraft mc) {
        if (mc.level == null) { Fx.clear(); return; }
        while (menuKey.consumeClick()) {
            if (Tracker.onDonutSmp(mc) || Cfg.I.anyServer) mc.setScreenAndShow(new MenuScreen(mc.screen));
        }
        while (pillKey.consumeClick()) Tracker.showPill();
        Tracker.tick(mc);
        AuctionState.tick();
    }

    private void onChat(String raw) {
        Minecraft mc = Minecraft.getInstance();
        if (!Tracker.onDonutSmp(mc)) return;
        String src = Cfg.I.paidRegex;
        if (paid == null || !src.equals(paidSrc)) {
            try { paid = Pattern.compile(src); paidSrc = src; } catch (Exception e) { return; }
        }
        String clean = raw.replaceAll("\u00A7.", "").trim();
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

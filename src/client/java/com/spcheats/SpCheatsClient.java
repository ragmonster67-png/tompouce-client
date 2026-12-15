package com.spcheats;

import com.mojang.blaze3d.platform.InputConstants;

import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.event.lifecycle.v1.ServerTickEvents;

import com.spcheats.gui.CheatMenuScreen;
import com.spcheats.render.EspHud;

public class SpCheatsClient implements ClientModInitializer {
	public static final String MOD_ID = "spcheats";

	private static KeyMapping openMenuKey;

	@Override
	public void onInitializeClient() {
		Config.load();

		// Keybind (changeable under Options > Controls > Key Binds). Default: Right Shift.
		KeyMapping.Category category = KeyMapping.Category.register(id("main"));
		openMenuKey = KeyMappingHelper.registerKeyMapping(new KeyMapping(
			"key.spcheats.open_menu",
			InputConstants.Type.KEYBOARD,
			InputConstants.KEY_RSHIFT,
			category
		));

		ClientTickEvents.END_CLIENT_TICK.register(SpCheatsClient::onClientTick);
		ServerTickEvents.END_SERVER_TICK.register(Movement::onServerTick);
		HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT, id("esp"), EspHud.INSTANCE);
	}

	private static void onClientTick(Minecraft mc) {
		Movement.tick(mc);

		while (openMenuKey.consumeClick()) {
			if (mc.player == null) continue;

			if (!SinglePlayer.active(mc)) {
				mc.player.sendSystemMessage(Component.literal("[SP Cheats] Only available in singleplayer."));
				continue;
			}
			mc.gui.setScreen(new CheatMenuScreen());
		}
	}

	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}

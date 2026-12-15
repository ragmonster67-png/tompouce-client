package com.spcheats;

import net.minecraft.client.Minecraft;

/**
 * Safety guard: every module only works while you are the host of a local
 * (integrated) server, i.e. in a singleplayer world. On a multiplayer server
 * there is no integrated server, so everything switches itself off.
 */
public final class SinglePlayer {
	private SinglePlayer() {
	}

	public static boolean active(Minecraft mc) {
		return mc.player != null && mc.level != null && mc.getSingleplayerServer() != null;
	}
}

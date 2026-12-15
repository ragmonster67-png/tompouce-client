package com.spcheats;

import java.util.UUID;

import net.minecraft.client.Minecraft;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.server.MinecraftServer;
import net.minecraft.server.level.ServerPlayer;

/**
 * Flight, NoFall and AutoSprint.
 *
 * Because this only runs in singleplayer, the integrated server lives in the
 * same process: besides changing the client player we also update the server
 * side copy of the player (via the server tick) so the game does not undo it.
 */
public final class Movement {
	private static final float VANILLA_FLY_SPEED = 0.05f;

	// Shared between the client thread and the integrated server thread.
	private static volatile UUID localPlayer;
	private static volatile boolean serverNoFall;
	private static volatile boolean serverFlight;
	private static volatile boolean serverRestoreFlight;

	private static boolean flightApplied;

	private Movement() {
	}

	/** Runs every client tick. */
	public static void tick(Minecraft mc) {
		LocalPlayer p = mc.player;
		if (p == null) {
			flightApplied = false;
			localPlayer = null;
			serverNoFall = false;
			serverFlight = false;
			return;
		}
		localPlayer = p.getUUID();

		boolean allowed = SinglePlayer.active(mc);

		// --- NoFall ---
		serverNoFall = allowed && Config.noFall;
		if (serverNoFall) {
			p.fallDistance = 0;
		}

		// --- Flight (creative-style flying in survival) ---
		boolean wantFlight = allowed && Config.flight && !p.isSpectator();
		if (wantFlight) {
			var abilities = p.getAbilities();
			abilities.mayfly = true;
			abilities.setFlyingSpeed(Config.flightSpeed);
			// Start flying when airborne or when jump is held; vanilla clears the
			// flag again on landing, so don't force it on the ground.
			if (!p.onGround() || mc.options.keyJump.isDown()) {
				abilities.flying = true;
			}
			serverFlight = true;
			flightApplied = true;
		} else if (flightApplied) {
			var abilities = p.getAbilities();
			abilities.flying = false;
			abilities.mayfly = abilities.instabuild || p.isSpectator();
			abilities.setFlyingSpeed(VANILLA_FLY_SPEED);
			serverFlight = false;
			serverRestoreFlight = true;
			flightApplied = false;
		}

		// --- AutoSprint ---
		if (allowed && Config.autoSprint && mc.options.keyUp.isDown() && !mc.options.keyShift.isDown()) {
			p.setSprinting(true);
		}
	}

	/** Runs at the end of every integrated server tick. */
	public static void onServerTick(MinecraftServer server) {
		UUID id = localPlayer;
		if (id == null) return;

		ServerPlayer sp = server.getPlayerList().getPlayer(id);
		if (sp == null) return;

		if (serverNoFall) {
			sp.fallDistance = 0;
		}

		if (serverFlight) {
			// Keeps the server from kicking you for "floating too long".
			sp.getAbilities().mayfly = true;
		} else if (serverRestoreFlight) {
			var abilities = sp.getAbilities();
			abilities.flying = false;
			abilities.mayfly = abilities.instabuild || sp.isSpectator();
			serverRestoreFlight = false;
		}
	}
}

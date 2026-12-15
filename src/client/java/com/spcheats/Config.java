package com.spcheats;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

import net.fabricmc.loader.api.FabricLoader;

/** Module switches and settings. Saved to config/spcheats.properties. */
public final class Config {
	// Modules
	public static boolean espBox = false;
	public static boolean espGlow = false;
	public static boolean tracers = false;
	public static boolean noFall = false;
	public static boolean flight = false;
	public static boolean autoSprint = false;

	// ESP / tracer targets
	public static boolean targetPlayers = true;
	public static boolean targetHostile = true;
	public static boolean targetPassive = false;
	public static boolean targetItems = false;

	// Settings
	public static float flightSpeed = 0.10f; // vanilla creative = 0.05
	public static int espRange = 64;         // blocks

	private Config() {
	}

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("spcheats.properties");
	}

	public static void load() {
		Properties p = new Properties();
		try (var in = Files.newInputStream(file())) {
			p.load(in);
		} catch (IOException e) {
			return; // first run: keep defaults
		}

		espBox = bool(p, "espBox", espBox);
		espGlow = bool(p, "espGlow", espGlow);
		tracers = bool(p, "tracers", tracers);
		noFall = bool(p, "noFall", noFall);
		flight = bool(p, "flight", flight);
		autoSprint = bool(p, "autoSprint", autoSprint);
		targetPlayers = bool(p, "targetPlayers", targetPlayers);
		targetHostile = bool(p, "targetHostile", targetHostile);
		targetPassive = bool(p, "targetPassive", targetPassive);
		targetItems = bool(p, "targetItems", targetItems);

		try {
			flightSpeed = Math.max(0.05f, Math.min(0.5f, Float.parseFloat(p.getProperty("flightSpeed", String.valueOf(flightSpeed)))));
			espRange = Math.max(16, Math.min(256, Integer.parseInt(p.getProperty("espRange", String.valueOf(espRange)))));
		} catch (NumberFormatException ignored) {
			// keep defaults
		}
	}

	public static void save() {
		Properties p = new Properties();
		p.setProperty("espBox", String.valueOf(espBox));
		p.setProperty("espGlow", String.valueOf(espGlow));
		p.setProperty("tracers", String.valueOf(tracers));
		p.setProperty("noFall", String.valueOf(noFall));
		p.setProperty("flight", String.valueOf(flight));
		p.setProperty("autoSprint", String.valueOf(autoSprint));
		p.setProperty("targetPlayers", String.valueOf(targetPlayers));
		p.setProperty("targetHostile", String.valueOf(targetHostile));
		p.setProperty("targetPassive", String.valueOf(targetPassive));
		p.setProperty("targetItems", String.valueOf(targetItems));
		p.setProperty("flightSpeed", String.valueOf(flightSpeed));
		p.setProperty("espRange", String.valueOf(espRange));

		try (var out = Files.newOutputStream(file())) {
			p.store(out, "SP Cheat Client settings");
		} catch (IOException ignored) {
			// not fatal
		}
	}

	private static boolean bool(Properties p, String key, boolean def) {
		String v = p.getProperty(key);
		return v == null ? def : Boolean.parseBoolean(v);
	}
}

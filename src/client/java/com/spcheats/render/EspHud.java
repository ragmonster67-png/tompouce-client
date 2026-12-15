package com.spcheats.render;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Entity;

import com.spcheats.Config;
import com.spcheats.SinglePlayer;
import com.spcheats.Targets;

/** Draws ESP boxes (with name + distance) and tracers on the HUD layer. */
public final class EspHud implements HudElement {
	public static final EspHud INSTANCE = new EspHud();

	private float partialTick = 1.0f;

	private static final int MAX_BOXES = 48;
	private static final int MAX_TRACERS = 24;

	private record Hit(Entity entity, double distance, int color) {
	}

	private EspHud() {
	}

	@Override
	public void update(DeltaTracker deltaTracker) {
		this.partialTick = deltaTracker.getGameTimeDeltaPartialTick(true);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor g) {
		render(g, this.partialTick);
	}

	private static void render(GuiGraphicsExtractor g, float pt) {
		if (!Config.espBox && !Config.tracers) return;

		Minecraft mc = Minecraft.getInstance();
		if (!SinglePlayer.active(mc)) return;

		LocalPlayer p = mc.player;
		int w = g.guiWidth();
		int h = g.guiHeight();
		Projector pr = new Projector(p, pt, mc.options.fov().get(), w, h);

		// Collect targets in range, nearest first.
		double maxSq = (double) Config.espRange * Config.espRange;
		List<Hit> hits = new ArrayList<>();
		for (Entity e : mc.level.entitiesForRendering()) {
			int color = Targets.color(mc, e);
			if (color == 0) continue;

			double dx = e.getX() - p.getX();
			double dy = e.getY() - p.getY();
			double dz = e.getZ() - p.getZ();
			double dSq = dx * dx + dy * dy + dz * dz;
			if (dSq > maxSq) continue;

			hits.add(new Hit(e, Math.sqrt(dSq), color));
		}
		hits.sort(Comparator.comparingDouble(Hit::distance));

		double[] out = new double[3];

		// Tracers
		if (Config.tracers) {
			int count = 0;
			for (Hit hit : hits) {
				if (count++ >= MAX_TRACERS) break;

				Entity e = hit.entity();
				double x = Mth.lerp(pt, e.xo, e.getX());
				double y = Mth.lerp(pt, e.yo, e.getY()) + e.getBbHeight() / 2.0;
				double z = Mth.lerp(pt, e.zo, e.getZ());

				boolean onScreen = pr.project(x, y, z, out)
					&& out[0] >= 0 && out[0] <= w && out[1] >= 0 && out[1] <= h;
				if (!onScreen) {
					pr.edgePoint(x, y, z, out);
				}
				line(g, w / 2, h / 2, (int) out[0], (int) out[1], hit.color());
			}
		}

		// ESP boxes
		if (Config.espBox) {
			int count = 0;
			for (Hit hit : hits) {
				if (count++ >= MAX_BOXES) break;
				drawBox(g, mc, pr, hit, pt, out);
			}
		}
	}

	private static void drawBox(GuiGraphicsExtractor g, Minecraft mc, Projector pr, Hit hit, float pt, double[] out) {
		Entity e = hit.entity();
		double x = Mth.lerp(pt, e.xo, e.getX());
		double y = Mth.lerp(pt, e.yo, e.getY());
		double z = Mth.lerp(pt, e.zo, e.getZ());
		double halfW = e.getBbWidth() / 2.0;
		double height = e.getBbHeight();

		double minX = Double.MAX_VALUE, minY = Double.MAX_VALUE;
		double maxX = -Double.MAX_VALUE, maxY = -Double.MAX_VALUE;

		for (int i = 0; i < 8; i++) {
			double cx = x + ((i & 1) == 0 ? -halfW : halfW);
			double cy = y + ((i & 2) == 0 ? 0 : height);
			double cz = z + ((i & 4) == 0 ? -halfW : halfW);

			if (!pr.project(cx, cy, cz, out)) return; // partly behind the camera

			minX = Math.min(minX, out[0]);
			maxX = Math.max(maxX, out[0]);
			minY = Math.min(minY, out[1]);
			maxY = Math.max(maxY, out[1]);
		}

		int bx = (int) minX;
		int by = (int) minY;
		int bw = (int) (maxX - minX);
		int bh = (int) (maxY - minY);
		if (bw < 2 || bh < 2 || bw > pr.width * 2 || bh > pr.height * 2) return;

		g.outline(bx, by, bw, bh, hit.color());

		String label = e.getName().getString() + " " + (int) hit.distance() + "m";
		int textX = bx + (bw - mc.font.width(label)) / 2;
		g.text(mc.font, label, textX, by - 10, hit.color(), true);
	}

	/** Draws a line out of small squares (the GUI API has no diagonal lines). */
	private static void line(GuiGraphicsExtractor g, int x0, int y0, int x1, int y1, int color) {
		int dx = x1 - x0;
		int dy = y1 - y0;
		int steps = Math.max(Math.abs(dx), Math.abs(dy));
		if (steps == 0) return;

		for (int i = 0; i <= steps; i += 2) {
			int x = x0 + (int) Math.round((double) dx * i / steps);
			int y = y0 + (int) Math.round((double) dy * i / steps);
			g.fill(x, y, x + 2, y + 2, color);
		}
	}
}

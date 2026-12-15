package com.spcheats.gui;

import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Supplier;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import com.spcheats.Config;

/** The cheat menu: toggles for every module plus a few settings. */
public class CheatMenuScreen extends Screen {
	private static final int COLUMN_WIDTH = 150;
	private static final int ROW_HEIGHT = 24;
	private static final int GAP = 10;

	private int leftX;
	private int rightX;
	private int topY;

	public CheatMenuScreen() {
		super(Component.literal("SP Cheat Menu"));
	}

	@Override
	protected void init() {
		this.leftX = this.width / 2 - COLUMN_WIDTH - GAP / 2;
		this.rightX = this.width / 2 + GAP / 2;
		this.topY = Math.max(8, (this.height - 190) / 2);

		int rowStart = this.topY + 36;

		// Left column: modules
		int y = rowStart;
		toggle(leftX, y, "ESP Boxes", () -> Config.espBox, v -> Config.espBox = v);
		y += ROW_HEIGHT;
		toggle(leftX, y, "ESP Glow", () -> Config.espGlow, v -> Config.espGlow = v);
		y += ROW_HEIGHT;
		toggle(leftX, y, "Tracers", () -> Config.tracers, v -> Config.tracers = v);
		y += ROW_HEIGHT;
		toggle(leftX, y, "NoFall", () -> Config.noFall, v -> Config.noFall = v);
		y += ROW_HEIGHT;
		toggle(leftX, y, "Flight", () -> Config.flight, v -> Config.flight = v);
		y += ROW_HEIGHT;
		toggle(leftX, y, "AutoSprint", () -> Config.autoSprint, v -> Config.autoSprint = v);

		// Right column: targets + settings
		y = rowStart;
		toggle(rightX, y, "Players", () -> Config.targetPlayers, v -> Config.targetPlayers = v);
		y += ROW_HEIGHT;
		toggle(rightX, y, "Hostile mobs", () -> Config.targetHostile, v -> Config.targetHostile = v);
		y += ROW_HEIGHT;
		toggle(rightX, y, "Passive mobs", () -> Config.targetPassive, v -> Config.targetPassive = v);
		y += ROW_HEIGHT;
		toggle(rightX, y, "Items", () -> Config.targetItems, v -> Config.targetItems = v);
		y += ROW_HEIGHT;
		stepper(rightX, y,
			() -> String.format(Locale.ROOT, "Fly speed: %.2f", Config.flightSpeed),
			() -> Config.flightSpeed = Math.max(0.05f, Math.round((Config.flightSpeed - 0.05f) * 100f) / 100f),
			() -> Config.flightSpeed = Math.min(0.50f, Math.round((Config.flightSpeed + 0.05f) * 100f) / 100f));
		y += ROW_HEIGHT;
		stepper(rightX, y,
			() -> "ESP range: " + Config.espRange,
			() -> Config.espRange = Math.max(16, Config.espRange - 16),
			() -> Config.espRange = Math.min(256, Config.espRange + 16));

		// Close button
		int closeY = rowStart + 6 * ROW_HEIGHT + 6;
		this.addRenderableWidget(
			Button.builder(Component.literal("Close"), b -> this.onClose())
				.bounds(this.width / 2 - 50, closeY, 100, 20)
				.build());
	}

	private void toggle(int x, int y, String name, BooleanSupplier getter, Consumer<Boolean> setter) {
		Button button = Button.builder(toggleLabel(name, getter.getAsBoolean()), b -> {
			setter.accept(!getter.getAsBoolean());
			b.setMessage(toggleLabel(name, getter.getAsBoolean()));
			Config.save();
		}).bounds(x, y, COLUMN_WIDTH, 20).build();
		this.addRenderableWidget(button);
	}

	private void stepper(int x, int y, Supplier<String> text, Runnable decrease, Runnable increase) {
		Button value = Button.builder(Component.literal(text.get()), b -> {
		}).bounds(x + 22, y, COLUMN_WIDTH - 44, 20).build();
		value.active = false;

		Button minus = Button.builder(Component.literal("-"), b -> {
			decrease.run();
			value.setMessage(Component.literal(text.get()));
			Config.save();
		}).bounds(x, y, 20, 20).build();

		Button plus = Button.builder(Component.literal("+"), b -> {
			increase.run();
			value.setMessage(Component.literal(text.get()));
			Config.save();
		}).bounds(x + COLUMN_WIDTH - 20, y, 20, 20).build();

		this.addRenderableWidget(minus);
		this.addRenderableWidget(value);
		this.addRenderableWidget(plus);
	}

	private static Component toggleLabel(String name, boolean on) {
		return Component.literal(name + ": " + (on ? "ON" : "OFF"))
			.withStyle(on ? ChatFormatting.GREEN : ChatFormatting.RED);
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor graphics) {
		super.extractRenderState(graphics);

		drawCentered(graphics, "SP Cheat Menu", this.width / 2, this.topY, 0xFFFFFFFF);
		drawCentered(graphics, "Only works in singleplayer", this.width / 2, this.topY + 12, 0xFF888888);

		graphics.text(this.font, "Modules", leftX, this.topY + 26, 0xFFAAAAAA, true);
		graphics.text(this.font, "Targets & settings", rightX, this.topY + 26, 0xFFAAAAAA, true);
	}

	private void drawCentered(GuiGraphicsExtractor graphics, String text, int centerX, int y, int color) {
		graphics.text(this.font, text, centerX - this.font.width(text) / 2, y, color, true);
	}
}

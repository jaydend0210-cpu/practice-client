package com.practiceclient.gui;

import com.practiceclient.Config;
import com.practiceclient.Hud;
import com.practiceclient.PracticeClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.function.DoubleConsumer;
import java.util.function.Supplier;

public class SettingsScreen extends Screen {
	private final Screen parent;
	private final Page page;
	private int row;

	public SettingsScreen(Screen parent, Page page) {
		super(Text.literal(page.title));
		this.parent = parent;
		this.page = page;
	}

	@Override
	protected void init() {
		Config c = PracticeClient.config;
		row = 30;
		switch (page) {
			case AIM -> {
				slider("Strength", 0.05, 1, c.aimStrength, v -> c.aimStrength = (float) v, true);
				slider("Range (blocks)", 3, 10, c.aimRange, v -> c.aimRange = (float) v, false);
				slider("Angle (degrees)", 10, 120, c.aimAngle, v -> c.aimAngle = (float) v, false);
				button(() -> "Only while holding attack: " + onOff(c.aimOnlyClicking),
						() -> c.aimOnlyClicking = !c.aimOnlyClicking);
				targets(c);
			}
			case MACE -> {
				slider("Strength", 0.05, 1, c.maceStrength, v -> c.maceStrength = (float) v, true);
				slider("Range (blocks)", 4, 40, c.maceRange, v -> c.maceRange = (float) v, false);
				slider("Angle (degrees)", 10, 150, c.maceAngle, v -> c.maceAngle = (float) v, false);
				button(() -> "Only while falling: " + onOff(c.maceOnlyFalling),
						() -> c.maceOnlyFalling = !c.maceOnlyFalling);
				targets(c);
			}
			case CROSSHAIR -> {
				button(() -> "Style: " + Hud.CROSSHAIR_STYLES[Math.floorMod(c.crosshairStyle, 3)],
						() -> c.crosshairStyle = (c.crosshairStyle + 1) % Hud.CROSSHAIR_STYLES.length);
				button(() -> "Color: " + Hud.COLOR_NAMES[Math.floorMod(c.crosshairColor, Hud.COLORS.length)],
						() -> c.crosshairColor = (c.crosshairColor + 1) % Hud.COLORS.length);
				slider("Size", 2, 12, c.crosshairSize, v -> c.crosshairSize = (int) Math.round(v), false);
				slider("Gap", 0, 8, c.crosshairGap, v -> c.crosshairGap = (int) Math.round(v), false);
			}
			case HIT -> {
				button(() -> "Color: " + Hud.COLOR_NAMES[Math.floorMod(c.hitColor, Hud.COLORS.length)],
						() -> c.hitColor = (c.hitColor + 1) % Hud.COLORS.length);
				button(() -> "Sound: " + onOff(c.hitSound), () -> c.hitSound = !c.hitSound);
			}
			case ZOOM -> slider("Zoom", 2, 10, c.zoomAmount, v -> c.zoomAmount = (float) v, false);
			case SKY -> {
				slider("Red", 0, 255, c.skyRed, v -> c.skyRed = (int) Math.round(v), false);
				slider("Green", 0, 255, c.skyGreen, v -> c.skyGreen = (int) Math.round(v), false);
				slider("Blue", 0, 255, c.skyBlue, v -> c.skyBlue = (int) Math.round(v), false);
			}
			case FREECAM -> slider("Speed", 2, 40, c.freecamSpeed, v -> c.freecamSpeed = (float) v, false);
		}
		addDrawableChild(ButtonWidget.builder(Text.literal("Back"), b -> close())
				.dimensions(width / 2 - 100, row + 4, 200, 20).build());
	}

	private void targets(Config c) {
		button(() -> "Target players (bots): " + onOff(c.targetPlayers), () -> c.targetPlayers = !c.targetPlayers);
		button(() -> "Target mobs: " + onOff(c.targetMobs), () -> c.targetMobs = !c.targetMobs);
	}

	private void slider(String name, double min, double max, double current, DoubleConsumer setter, boolean percent) {
		addDrawableChild(new ValueSlider(width / 2 - 100, row, name, min, max, current, setter,
				v -> percent ? Math.round(v * 100) + "%" : String.valueOf(Math.round(v))));
		row += 22;
	}

	private void button(Supplier<String> label, Runnable action) {
		addDrawableChild(ButtonWidget.builder(Text.literal(label.get()), b -> {
			action.run();
			b.setMessage(Text.literal(label.get()));
		}).dimensions(width / 2 - 100, row, 200, 20).build());
		row += 22;
	}

	private static String onOff(boolean value) {
		return value ? "ON" : "OFF";
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);
		context.drawCenteredTextWithShadow(textRenderer, page.title, width / 2, 12, 0xFFFFFFFF);
		Config c = PracticeClient.config;
		if (page == Page.CROSSHAIR) {
			Hud.drawCrosshair(context, width / 2, row + 44);
		} else if (page == Page.SKY) {
			int color = 0xFF000000 | (c.skyRed << 16) | (c.skyGreen << 8) | c.skyBlue;
			context.fill(width / 2 - 100, row + 30, width / 2 + 100, row + 50, color);
		}
	}

	@Override
	public void close() {
		PracticeClient.config.save();
		client.setScreen(parent);
	}

	@Override
	public boolean shouldPause() {
		return false;
	}
}

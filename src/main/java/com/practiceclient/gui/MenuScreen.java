package com.practiceclient.gui;

import com.practiceclient.Config;
import com.practiceclient.Freecam;
import com.practiceclient.Lock;
import com.practiceclient.PracticeClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.text.Text;

import java.util.function.BooleanSupplier;

public class MenuScreen extends Screen {
	private static final int COLUMN = 150;
	private static final int ROW = 22;
	private int index;

	public MenuScreen() {
		super(Text.literal("Practice Client"));
	}

	@Override
	protected void init() {
		Config c = PracticeClient.config;
		index = 0;
		module("Aim Assist", () -> c.aimAssist, () -> c.aimAssist = !c.aimAssist, Page.AIM);
		module("Mace Assist", () -> c.maceAssist, () -> c.maceAssist = !c.maceAssist, Page.MACE);
		module("Crosshair", () -> c.crosshair, () -> c.crosshair = !c.crosshair, Page.CROSSHAIR);
		module("Hit Feedback", () -> c.hitFeedback, () -> c.hitFeedback = !c.hitFeedback, Page.HIT);
		module("Zoom", () -> c.zoom, () -> c.zoom = !c.zoom, Page.ZOOM);
		module("Sky Color", () -> c.sky, () -> c.sky = !c.sky, Page.SKY);
		module("Freecam", Freecam::isActive, () -> {
			Freecam.toggle();
			if (Freecam.isActive()) close();
		}, Page.FREECAM);
		module("Armor HUD", () -> c.armorHud, () -> c.armorHud = !c.armorHud, null);
		module("Potion Status", () -> c.potionHud, () -> c.potionHud = !c.potionHud, null);
		module("FPS Counter", () -> c.fpsHud, () -> c.fpsHud = !c.fpsHud, null);
		module("Keystrokes", () -> c.keystrokes, () -> c.keystrokes = !c.keystrokes, null);

		int bottom = 30 + 6 * ROW + 6;
		addDrawableChild(ButtonWidget.builder(Text.literal("Move HUD"), b -> client.setScreen(new HudEditScreen(this)))
				.dimensions(width / 2 - 103, bottom, 100, 20).build());
		addDrawableChild(ButtonWidget.builder(Text.literal("Done"), b -> close())
				.dimensions(width / 2 + 3, bottom, 100, 20).build());
	}

	private void module(String name, BooleanSupplier on, Runnable toggle, Page page) {
		int x = width / 2 - COLUMN - 3 + (index % 2) * (COLUMN + 6);
		int y = 30 + (index / 2) * ROW;
		index++;

		ButtonWidget main = ButtonWidget.builder(label(name, on), button -> {
			toggle.run();
			button.setMessage(label(name, on));
		}).dimensions(x, y, page == null ? COLUMN : COLUMN - 24, 20).build();
		addDrawableChild(main);

		if (page != null) {
			addDrawableChild(ButtonWidget.builder(Text.literal("..."),
							b -> client.setScreen(new SettingsScreen(this, page)))
					.dimensions(x + COLUMN - 22, y, 22, 20).build());
		}
	}

	private static Text label(String name, BooleanSupplier on) {
		return Text.literal(name + ": " + (on.getAsBoolean() ? "\u00a7aON" : "\u00a7cOFF"));
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);
		context.drawCenteredTextWithShadow(textRenderer, "Practice Client", width / 2, 8, 0xFFFFFFFF);
		if (!Lock.allowed()) {
			context.drawCenteredTextWithShadow(textRenderer, "Locked: singleplayer only, with LAN off",
					width / 2, 19, 0xFFFF5050);
		}
	}

	@Override
	public void removed() {
		PracticeClient.config.save();
	}

	@Override
	public boolean shouldPause() {
		return false;
	}
}

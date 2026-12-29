package com.practiceclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.item.ItemStack;

import java.util.ArrayDeque;
import java.util.Deque;

public final class Hud {
	public static final int[] COLORS = {
			0xFFFFFFFF, 0xFFFF4040, 0xFF40FF40, 0xFF40A0FF, 0xFFFFFF40, 0xFF40FFFF, 0xFFFF70C0, 0xFFB060FF, 0xFFFFA020
	};
	public static final String[] COLOR_NAMES = {
			"White", "Red", "Green", "Blue", "Yellow", "Cyan", "Pink", "Purple", "Orange"
	};
	public static final String[] CROSSHAIR_STYLES = {"Cross", "Dot", "Square"};

	private static final Deque<Long> leftClicks = new ArrayDeque<>();
	private static final Deque<Long> rightClicks = new ArrayDeque<>();
	private static boolean leftWasDown;
	private static boolean rightWasDown;
	private static long lastHit;

	private Hud() {}

	public static void markHit() {
		lastHit = System.currentTimeMillis();
	}

	public static boolean usesCustomCrosshair() {
		MinecraftClient mc = MinecraftClient.getInstance();
		return PracticeClient.config.crosshair && Lock.allowed() && !Freecam.isActive()
				&& mc.options.getPerspective().isFirstPerson() && !mc.player.isSpectator();
	}

	public static void render(DrawContext context, RenderTickCounter tickCounter) {
		if (!Lock.allowed()) return;
		MinecraftClient mc = MinecraftClient.getInstance();
		if (mc.currentScreen instanceof com.practiceclient.gui.HudEditScreen) return;

		for (HudPart part : HudPart.values()) {
			if (part.enabled()) draw(context, part);
		}

		int centerX = context.getScaledWindowWidth() / 2;
		int centerY = context.getScaledWindowHeight() / 2;

		if (System.currentTimeMillis() - lastHit < 200) {
			int color = COLORS[Math.floorMod(PracticeClient.config.hitColor, COLORS.length)];
			for (int i = 4; i < 8; i++) {
				dot(context, centerX - i, centerY - i, color);
				dot(context, centerX + i, centerY - i, color);
				dot(context, centerX - i, centerY + i, color);
				dot(context, centerX + i, centerY + i, color);
			}
		}

		// Small reminder of what is helping you right now.
		StringBuilder active = new StringBuilder();
		if (PracticeClient.config.aimAssist) active.append("AIM  ");
		if (PracticeClient.config.maceAssist) active.append("MACE  ");
		if (Freecam.isActive()) active.append("FREECAM");
		if (!active.isEmpty()) {
			context.drawCenteredTextWithShadow(mc.textRenderer, active.toString().trim(), centerX, 4, 0xFFFFD040);
		}
	}

	private static void dot(DrawContext context, int x, int y, int color) {
		context.fill(x, y, x + 1, y + 1, color);
	}

	public static void drawCrosshair(DrawContext context, int x, int y) {
		Config c = PracticeClient.config;
		int color = COLORS[Math.floorMod(c.crosshairColor, COLORS.length)];
		int size = c.crosshairSize;
		int gap = c.crosshairGap;
		switch (c.crosshairStyle) {
			case 1 -> context.fill(x - 1, y - 1, x + 1, y + 1, color);
			case 2 -> {
				int r = size;
				context.fill(x - r, y - r, x + r + 1, y - r + 1, color);
				context.fill(x - r, y + r, x + r + 1, y + r + 1, color);
				context.fill(x - r, y - r, x - r + 1, y + r + 1, color);
				context.fill(x + r, y - r, x + r + 1, y + r + 1, color);
			}
			default -> {
				context.fill(x - gap - size, y, x - gap, y + 1, color);
				context.fill(x + gap + 1, y, x + gap + 1 + size, y + 1, color);
				context.fill(x, y - gap - size, x + 1, y - gap, color);
				context.fill(x, y + gap + 1, x + 1, y + gap + 1 + size, color);
			}
		}
	}

	private static void draw(DrawContext context, HudPart part) {
		MinecraftClient mc = MinecraftClient.getInstance();
		int x = part.x();
		int y = part.y();
		switch (part) {
			case FPS -> context.drawTextWithShadow(mc.textRenderer, mc.getCurrentFps() + " FPS", x + 2, y + 2, 0xFFFFFFFF);
			case ARMOR -> armor(context, mc, x, y);
			case POTIONS -> potions(context, mc, x, y);
			case KEYS -> keys(context, mc, x, y);
		}
	}

	private static void armor(DrawContext context, MinecraftClient mc, int x, int y) {
		EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
		int row = y;
		for (EquipmentSlot slot : slots) {
			ItemStack stack = mc.player.getEquippedStack(slot);
			if (!stack.isEmpty()) {
				context.drawItem(stack, x, row);
				context.drawStackOverlay(mc.textRenderer, stack, x, row);
				if (stack.isDamageable()) {
					int left = stack.getMaxDamage() - stack.getDamage();
					float ratio = left / (float) stack.getMaxDamage();
					int color = ratio > 0.5f ? 0xFF60FF60 : ratio > 0.2f ? 0xFFFFD040 : 0xFFFF5050;
					context.drawTextWithShadow(mc.textRenderer, String.valueOf(left), x + 20, row + 5, color);
				}
			}
			row += 18;
		}
	}

	private static void potions(DrawContext context, MinecraftClient mc, int x, int y) {
		int row = y;
		for (StatusEffectInstance effect : mc.player.getStatusEffects()) {
			String name = effect.getEffectType().value().getName().getString();
			if (effect.getAmplifier() > 0) name += " " + (effect.getAmplifier() + 1);
			int seconds = effect.getDuration() / 20;
			String time = effect.isInfinite() ? "no limit" : String.format("%d:%02d", seconds / 60, seconds % 60);
			context.drawTextWithShadow(mc.textRenderer, name + "  " + time, x + 2, row + 2, 0xFFFFFFFF);
			row += 11;
		}
	}

	private static void keys(DrawContext context, MinecraftClient mc, int x, int y) {
		boolean left = mc.options.attackKey.isPressed();
		boolean right = mc.options.useKey.isPressed();
		long now = System.currentTimeMillis();
		if (left && !leftWasDown) leftClicks.add(now);
		if (right && !rightWasDown) rightClicks.add(now);
		leftWasDown = left;
		rightWasDown = right;
		while (!leftClicks.isEmpty() && now - leftClicks.peek() > 1000) leftClicks.poll();
		while (!rightClicks.isEmpty() && now - rightClicks.peek() > 1000) rightClicks.poll();

		box(context, mc, x + 22, y, 20, 20, "W", mc.options.forwardKey.isPressed());
		box(context, mc, x, y + 22, 20, 20, "A", mc.options.leftKey.isPressed());
		box(context, mc, x + 22, y + 22, 20, 20, "S", mc.options.backKey.isPressed());
		box(context, mc, x + 44, y + 22, 20, 20, "D", mc.options.rightKey.isPressed());
		box(context, mc, x, y + 44, 31, 20, "L " + leftClicks.size(), left);
		box(context, mc, x + 33, y + 44, 31, 20, "R " + rightClicks.size(), right);
		box(context, mc, x, y + 66, 64, 12, "SPACE", mc.options.jumpKey.isPressed());
	}

	private static void box(DrawContext context, MinecraftClient mc, int x, int y, int w, int h, String label,
			boolean down) {
		context.fill(x, y, x + w, y + h, down ? 0xC0FFFFFF : 0x80000000);
		context.drawCenteredTextWithShadow(mc.textRenderer, label, x + w / 2, y + (h - 8) / 2,
				down ? 0xFF202020 : 0xFFFFFFFF);
	}
}

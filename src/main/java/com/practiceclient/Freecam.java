package com.practiceclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.input.Input;
import net.minecraft.client.input.KeyboardInput;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.Perspective;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** Flies the camera while your character stands still. Singleplayer only. */
public final class Freecam {
	private static boolean active;
	private static ClientPlayerEntity owner;
	private static Perspective previousPerspective = Perspective.FIRST_PERSON;
	private static long lastFrame;

	public static double x, y, z;
	public static float yaw, pitch;

	private Freecam() {}

	public static boolean isActive() {
		return active;
	}

	public static void toggle() {
		if (active) {
			disable();
			return;
		}
		if (!Lock.allowed()) return;

		MinecraftClient mc = MinecraftClient.getInstance();
		owner = mc.player;
		Vec3d eye = owner.getEyePos();
		x = eye.x;
		y = eye.y;
		z = eye.z;
		yaw = owner.getYaw();
		pitch = owner.getPitch();
		previousPerspective = mc.options.getPerspective();
		mc.options.setPerspective(Perspective.THIRD_PERSON_BACK);
		owner.input = new Input();
		mc.chunkCullingEnabled = false;
		lastFrame = System.nanoTime();
		active = true;
	}

	public static void disable() {
		if (!active) return;
		active = false;
		MinecraftClient mc = MinecraftClient.getInstance();
		if (mc.player != null && mc.player == owner) {
			mc.player.input = new KeyboardInput(mc.options);
		}
		mc.options.setPerspective(previousPerspective);
		mc.chunkCullingEnabled = true;
		owner = null;
	}

	/** Runs at the start of each game tick. */
	public static void tick(MinecraftClient mc) {
		if (!active) return;
		if (!Lock.allowed() || mc.player != owner || !owner.isAlive()) {
			disable();
			return;
		}
		mc.options.setPerspective(Perspective.THIRD_PERSON_BACK);
		// Throw away clicks so your character does not attack or place while you are away.
		while (mc.options.attackKey.wasPressed()) { }
		while (mc.options.useKey.wasPressed()) { }
		mc.options.attackKey.setPressed(false);
		mc.options.useKey.setPressed(false);
	}

	public static void turn(double cursorDeltaX, double cursorDeltaY) {
		yaw += (float) cursorDeltaX * 0.15f;
		pitch = MathHelper.clamp(pitch + (float) cursorDeltaY * 0.15f, -90f, 90f);
	}

	/** Runs once per frame to move the camera. */
	public static void move() {
		long now = System.nanoTime();
		float seconds = Math.min((now - lastFrame) / 1.0e9f, 0.1f);
		lastFrame = now;

		MinecraftClient mc = MinecraftClient.getInstance();
		if (mc.currentScreen != null) return;

		double forward = (mc.options.forwardKey.isPressed() ? 1 : 0) - (mc.options.backKey.isPressed() ? 1 : 0);
		double side = (mc.options.leftKey.isPressed() ? 1 : 0) - (mc.options.rightKey.isPressed() ? 1 : 0);
		double up = (mc.options.jumpKey.isPressed() ? 1 : 0) - (mc.options.sneakKey.isPressed() ? 1 : 0);
		double speed = PracticeClient.config.freecamSpeed * seconds * (mc.options.sprintKey.isPressed() ? 3 : 1);

		double radians = Math.toRadians(yaw);
		double sin = Math.sin(radians);
		double cos = Math.cos(radians);
		x += (-sin * forward + cos * side) * speed;
		z += (cos * forward + sin * side) * speed;
		y += up * speed;
	}
}

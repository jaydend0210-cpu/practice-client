package com.practiceclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Items;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

/** Aim assist and mace assist. It only turns your view; it never clicks. */
public final class Aim {
	private static long lastFrame = System.nanoTime();

	private Aim() {}

	public static void frame(float tickProgress) {
		long now = System.nanoTime();
		float seconds = Math.min((now - lastFrame) / 1.0e9f, 0.1f);
		lastFrame = now;

		MinecraftClient mc = MinecraftClient.getInstance();
		if (!Lock.allowed() || mc.currentScreen != null || Freecam.isActive()) return;

		Config config = PracticeClient.config;
		ClientPlayerEntity player = mc.player;
		if (!player.isAlive() || player.isSpectator()) return;

		float strength;
		float range;
		float maxAngle;
		if (config.maceAssist && player.getMainHandStack().isOf(Items.MACE)) {
			if (config.maceOnlyFalling && (player.isOnGround() || player.getVelocity().y > -0.1)) return;
			strength = config.maceStrength;
			range = config.maceRange;
			maxAngle = config.maceAngle;
		} else {
			if (!config.aimAssist) return;
			if (config.aimOnlyClicking && !mc.options.attackKey.isPressed()) return;
			strength = config.aimStrength;
			range = config.aimRange;
			maxAngle = config.aimAngle;
		}

		Vec3d eye = player.getCameraPosVec(tickProgress);
		float bestAngle = maxAngle;
		float bestYaw = 0;
		float bestPitch = 0;
		boolean found = false;

		for (Entity entity : mc.world.getEntities()) {
			if (!isTarget(entity, player, range)) continue;

			Vec3d base = entity.getLerpedPos(tickProgress);
			double dx = base.x - eye.x;
			double dy = base.y + entity.getHeight() * 0.7 - eye.y;
			double dz = base.z - eye.z;

			float yaw = (float) Math.toDegrees(Math.atan2(dz, dx)) - 90f;
			float pitch = (float) -Math.toDegrees(Math.atan2(dy, Math.sqrt(dx * dx + dz * dz)));
			float yawDiff = MathHelper.wrapDegrees(yaw - player.getYaw());
			float pitchDiff = pitch - player.getPitch();
			float angle = (float) Math.sqrt(yawDiff * yawDiff + pitchDiff * pitchDiff);

			if (angle < bestAngle) {
				bestAngle = angle;
				bestYaw = yawDiff;
				bestPitch = pitchDiff;
				found = true;
			}
		}

		if (!found) return;

		float step = 1f - (float) Math.exp(-strength * 15f * seconds);
		// changeLookDirection takes mouse units (1 unit = 0.15 degrees), the same path the mouse uses.
		player.changeLookDirection(bestYaw * step / 0.15, bestPitch * step / 0.15);
	}

	private static boolean isTarget(Entity entity, ClientPlayerEntity player, float range) {
		Config config = PracticeClient.config;
		if (entity == player || !(entity instanceof LivingEntity)) return false;
		if (!entity.isAlive() || entity.isSpectator() || entity.isInvisible()) return false;
		boolean wanted = (config.targetPlayers && entity instanceof PlayerEntity)
				|| (config.targetMobs && entity instanceof MobEntity);
		return wanted && player.distanceTo(entity) <= range && player.canSee(entity);
	}
}

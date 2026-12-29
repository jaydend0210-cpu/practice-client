package com.practiceclient.mixin;

import com.practiceclient.Aim;
import com.practiceclient.Freecam;
import net.minecraft.client.render.Camera;
import net.minecraft.entity.Entity;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public abstract class CameraMixin {
	@Shadow
	protected abstract void setPos(double x, double y, double z);

	@Shadow
	protected abstract void setRotation(float yaw, float pitch);

	@Inject(method = "update", at = @At("HEAD"))
	private void practiceclient$assist(World area, Entity focusedEntity, boolean thirdPerson, boolean inverseView,
			float tickProgress, CallbackInfo ci) {
		Aim.frame(tickProgress);
	}

	@Inject(method = "update", at = @At("RETURN"))
	private void practiceclient$freecam(World area, Entity focusedEntity, boolean thirdPerson, boolean inverseView,
			float tickProgress, CallbackInfo ci) {
		if (!Freecam.isActive()) return;
		Freecam.move();
		setRotation(Freecam.yaw, Freecam.pitch);
		setPos(Freecam.x, Freecam.y, Freecam.z);
	}
}

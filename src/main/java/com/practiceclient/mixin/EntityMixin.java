package com.practiceclient.mixin;

import com.practiceclient.Freecam;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Entity.class)
public abstract class EntityMixin {
	@Inject(method = "changeLookDirection", at = @At("HEAD"), cancellable = true)
	private void practiceclient$turnFreecam(double cursorDeltaX, double cursorDeltaY, CallbackInfo ci) {
		if (Freecam.isActive() && (Object) this == MinecraftClient.getInstance().player) {
			Freecam.turn(cursorDeltaX, cursorDeltaY);
			ci.cancel();
		}
	}
}

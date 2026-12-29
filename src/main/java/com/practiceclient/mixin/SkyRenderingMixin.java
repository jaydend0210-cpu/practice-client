package com.practiceclient.mixin;

import com.practiceclient.Config;
import com.practiceclient.Lock;
import com.practiceclient.PracticeClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.SkyRendering;
import net.minecraft.client.render.state.SkyRenderState;
import net.minecraft.client.world.ClientWorld;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(SkyRendering.class)
public abstract class SkyRenderingMixin {
	@Inject(method = "updateRenderState", at = @At("RETURN"))
	private void practiceclient$skyColor(ClientWorld world, float tickProgress, Camera camera, SkyRenderState state,
			CallbackInfo ci) {
		Config config = PracticeClient.config;
		if (config.sky && Lock.allowed()) {
			state.skyColor = 0xFF000000 | (config.skyRed << 16) | (config.skyGreen << 8) | config.skyBlue;
		}
	}
}

package com.practiceclient;

import com.practiceclient.gui.MenuScreen;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.fabricmc.fabric.api.event.player.AttackEntityCallback;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

public class PracticeClient implements ClientModInitializer {
	public static Config config = new Config();

	private static KeyBinding menuKey;
	private static KeyBinding zoomKey;
	private static KeyBinding freecamKey;
	private static KeyBinding aimKey;

	@Override
	public void onInitializeClient() {
		config = Config.load();

		KeyBinding.Category category = KeyBinding.Category.create(Identifier.of("practiceclient", "main"));
		menuKey = key("key.practiceclient.menu", GLFW.GLFW_KEY_RIGHT_SHIFT, category);
		zoomKey = key("key.practiceclient.zoom", GLFW.GLFW_KEY_C, category);
		freecamKey = key("key.practiceclient.freecam", GLFW.GLFW_KEY_V, category);
		aimKey = key("key.practiceclient.aim", GLFW.GLFW_KEY_R, category);

		ClientTickEvents.START_CLIENT_TICK.register(Freecam::tick);
		ClientTickEvents.END_CLIENT_TICK.register(PracticeClient::handleKeys);

		HudElementRegistry.addLast(Identifier.of("practiceclient", "hud"), Hud::render);
		HudElementRegistry.replaceElement(VanillaHudElements.CROSSHAIR, vanilla -> (context, tickCounter) -> {
			if (Hud.usesCustomCrosshair()) {
				Hud.drawCrosshair(context, context.getScaledWindowWidth() / 2, context.getScaledWindowHeight() / 2);
			} else {
				vanilla.render(context, tickCounter);
			}
		});

		AttackEntityCallback.EVENT.register((player, world, hand, entity, hitResult) -> {
			if (world.isClient() && config.hitFeedback && Lock.allowed()
					&& player == MinecraftClient.getInstance().player) {
				Hud.markHit();
				if (config.hitSound) {
					player.playSound(SoundEvents.ENTITY_EXPERIENCE_ORB_PICKUP, 0.4f, 1.4f);
				}
			}
			return ActionResult.PASS;
		});
	}

	private static KeyBinding key(String id, int code, KeyBinding.Category category) {
		return KeyBindingHelper.registerKeyBinding(new KeyBinding(id, code, category));
	}

	private static void handleKeys(MinecraftClient client) {
		while (menuKey.wasPressed()) {
			if (client.currentScreen == null) client.setScreen(new MenuScreen());
		}
		while (freecamKey.wasPressed()) {
			Freecam.toggle();
		}
		while (aimKey.wasPressed()) {
			if (!Lock.allowed()) continue;
			config.aimAssist = !config.aimAssist;
			config.save();
			client.player.sendMessage(Text.literal("Aim assist: " + (config.aimAssist ? "ON" : "OFF")), true);
		}
	}

	public static boolean isZooming() {
		return config.zoom && zoomKey != null && zoomKey.isPressed()
				&& MinecraftClient.getInstance().currentScreen == null && Lock.allowed();
	}
}

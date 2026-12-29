package com.practiceclient;

import net.minecraft.client.MinecraftClient;

/**
 * Every feature asks this first. It is true only in your own singleplayer world
 * that is not open to LAN, so no other real person can be in it.
 */
public final class Lock {
	private Lock() {}

	public static boolean allowed() {
		MinecraftClient mc = MinecraftClient.getInstance();
		return mc.world != null
				&& mc.player != null
				&& mc.isInSingleplayer()
				&& mc.getServer() != null
				&& !mc.getServer().isRemote();
	}
}

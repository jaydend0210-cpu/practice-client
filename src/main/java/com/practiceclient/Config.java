package com.practiceclient;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;

import java.nio.file.Files;
import java.nio.file.Path;

public class Config {
	public boolean aimAssist = false;
	public float aimStrength = 0.35f;
	public float aimRange = 5f;
	public float aimAngle = 45f;
	public boolean aimOnlyClicking = false;

	public boolean maceAssist = false;
	public float maceStrength = 0.45f;
	public float maceRange = 12f;
	public float maceAngle = 60f;
	public boolean maceOnlyFalling = false;

	public boolean targetPlayers = true;
	public boolean targetMobs = false;

	public boolean armorHud = true;
	public boolean potionHud = true;
	public boolean fpsHud = true;
	public boolean keystrokes = true;

	public boolean crosshair = false;
	public int crosshairStyle = 0;
	public int crosshairColor = 0;
	public int crosshairSize = 5;
	public int crosshairGap = 2;

	public boolean hitFeedback = true;
	public boolean hitSound = true;
	public int hitColor = 1;

	public boolean zoom = true;
	public float zoomAmount = 4f;

	public boolean sky = false;
	public int skyRed = 130;
	public int skyGreen = 70;
	public int skyBlue = 200;

	public float freecamSpeed = 10f;

	public int fpsX = 4, fpsY = 4;
	public int armorX = 4, armorY = 20;
	public int potionX = 100, potionY = 4;
	public int keysX = 4, keysY = 110;

	private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();

	private static Path file() {
		return FabricLoader.getInstance().getConfigDir().resolve("practiceclient.json");
	}

	public static Config load() {
		try {
			if (Files.exists(file())) {
				Config loaded = GSON.fromJson(Files.readString(file()), Config.class);
				if (loaded != null) return loaded;
			}
		} catch (Exception e) {
			System.err.println("[Practice Client] Could not read settings: " + e.getMessage());
		}
		return new Config();
	}

	public void save() {
		try {
			Files.writeString(file(), GSON.toJson(this));
		} catch (Exception e) {
			System.err.println("[Practice Client] Could not save settings: " + e.getMessage());
		}
	}
}

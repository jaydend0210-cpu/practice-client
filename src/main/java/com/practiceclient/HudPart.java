package com.practiceclient;

/** The HUD pieces that can be dragged around. */
public enum HudPart {
	FPS("FPS", 52, 12),
	ARMOR("Armor", 72, 72),
	POTIONS("Potions", 110, 44),
	KEYS("Keystrokes", 64, 78);

	public final String label;
	public final int width;
	public final int height;

	HudPart(String label, int width, int height) {
		this.label = label;
		this.width = width;
		this.height = height;
	}

	public boolean enabled() {
		Config c = PracticeClient.config;
		return switch (this) {
			case FPS -> c.fpsHud;
			case ARMOR -> c.armorHud;
			case POTIONS -> c.potionHud;
			case KEYS -> c.keystrokes;
		};
	}

	public int x() {
		Config c = PracticeClient.config;
		return switch (this) {
			case FPS -> c.fpsX;
			case ARMOR -> c.armorX;
			case POTIONS -> c.potionX;
			case KEYS -> c.keysX;
		};
	}

	public int y() {
		Config c = PracticeClient.config;
		return switch (this) {
			case FPS -> c.fpsY;
			case ARMOR -> c.armorY;
			case POTIONS -> c.potionY;
			case KEYS -> c.keysY;
		};
	}

	public void moveTo(int x, int y) {
		Config c = PracticeClient.config;
		switch (this) {
			case FPS -> { c.fpsX = x; c.fpsY = y; }
			case ARMOR -> { c.armorX = x; c.armorY = y; }
			case POTIONS -> { c.potionX = x; c.potionY = y; }
			case KEYS -> { c.keysX = x; c.keysY = y; }
		}
	}
}

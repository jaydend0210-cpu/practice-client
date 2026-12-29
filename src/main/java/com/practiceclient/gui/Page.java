package com.practiceclient.gui;

/** The settings pages. */
public enum Page {
	AIM("Aim Assist"),
	MACE("Mace Assist"),
	CROSSHAIR("Crosshair"),
	HIT("Hit Feedback"),
	ZOOM("Zoom"),
	SKY("Sky Color"),
	FREECAM("Freecam");

	public final String title;

	Page(String title) {
		this.title = title;
	}
}

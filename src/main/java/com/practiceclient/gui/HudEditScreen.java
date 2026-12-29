package com.practiceclient.gui;

import com.practiceclient.HudPart;
import com.practiceclient.PracticeClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/** Drag the HUD boxes where you want them. */
public class HudEditScreen extends Screen {
	private final Screen parent;
	private HudPart dragging;
	private double grabX;
	private double grabY;

	public HudEditScreen(Screen parent) {
		super(Text.literal("Move HUD"));
		this.parent = parent;
	}

	@Override
	public void renderBackground(DrawContext context, int mouseX, int mouseY, float delta) {
		// No blur, so you can see where things will sit.
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);
		context.drawCenteredTextWithShadow(textRenderer, "Drag the boxes. Press Esc when done.",
				width / 2, height / 2 - 30, 0xFFFFFFFF);
		for (HudPart part : HudPart.values()) {
			if (!part.enabled()) continue;
			context.fill(part.x(), part.y(), part.x() + part.width, part.y() + part.height, 0x80000000);
			context.drawTextWithShadow(textRenderer, part.label, part.x() + 2, part.y() + 2, 0xFFFFD040);
		}
	}

	@Override
	public boolean mouseClicked(Click click, boolean doubled) {
		for (HudPart part : HudPart.values()) {
			if (part.enabled()
					&& click.x() >= part.x() && click.x() < part.x() + part.width
					&& click.y() >= part.y() && click.y() < part.y() + part.height) {
				dragging = part;
				grabX = click.x() - part.x();
				grabY = click.y() - part.y();
				return true;
			}
		}
		return super.mouseClicked(click, doubled);
	}

	@Override
	public boolean mouseDragged(Click click, double offsetX, double offsetY) {
		if (dragging == null) return super.mouseDragged(click, offsetX, offsetY);
		int x = (int) Math.max(0, Math.min(width - dragging.width, click.x() - grabX));
		int y = (int) Math.max(0, Math.min(height - dragging.height, click.y() - grabY));
		dragging.moveTo(x, y);
		return true;
	}

	@Override
	public boolean mouseReleased(Click click) {
		dragging = null;
		return super.mouseReleased(click);
	}

	@Override
	public void close() {
		PracticeClient.config.save();
		client.setScreen(parent);
	}

	@Override
	public boolean shouldPause() {
		return false;
	}
}

package com.practiceclient.gui;

import net.minecraft.client.gui.widget.SliderWidget;
import net.minecraft.text.Text;

import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;

class ValueSlider extends SliderWidget {
	private final String name;
	private final double min;
	private final double max;
	private final DoubleConsumer setter;
	private final DoubleFunction<String> format;

	ValueSlider(int x, int y, String name, double min, double max, double current, DoubleConsumer setter,
			DoubleFunction<String> format) {
		super(x, y, 200, 20, Text.literal(name), Math.max(0, Math.min(1, (current - min) / (max - min))));
		this.name = name;
		this.min = min;
		this.max = max;
		this.setter = setter;
		this.format = format;
		updateMessage();
	}

	private double current() {
		return min + value * (max - min);
	}

	@Override
	protected void updateMessage() {
		setMessage(Text.literal(name + ": " + format.apply(current())));
	}

	@Override
	protected void applyValue() {
		setter.accept(current());
	}
}

package dev.taintedmike.betterpvphitboxes.gui;

import dev.taintedmike.betterpvphitboxes.config.BetterPvpHitboxesConfig;
import net.minecraft.client.gui.components.AbstractSliderButton;
import net.minecraft.network.chat.Component;

import java.util.function.DoubleConsumer;
import java.util.function.DoubleFunction;

/**
 * Vanilla slider that maps its own normalised 0..1 value onto [min, max], shows the mapped value in
 * its label and reports every change through {@code onChange}.
 *
 * <p>In 26.x the class is still {@code AbstractSliderButton}; only the constructor's message
 * argument is a {@code Component} rather than a {@code Text}.
 */
final class ValueSlider extends AbstractSliderButton {
	private final Component label;
	private final double min;
	private final double max;
	private final DoubleFunction<String> format;
	private final DoubleConsumer onChange;

	ValueSlider(int x, int y, int width, int height, Component label, double min, double max,
			double value, DoubleFunction<String> format, DoubleConsumer onChange) {
		super(x, y, width, height, label, toSliderValue(value, min, max));
		this.label = label;
		this.min = min;
		this.max = max;
		this.format = format;
		this.onChange = onChange;
		this.refreshMessage();
	}

	private static double toSliderValue(double value, double min, double max) {
		double clamped = BetterPvpHitboxesConfig.clamp(value, min, max, min);
		return max <= min ? 0.0D : (clamped - min) / (max - min);
	}

	private double currentValue() {
		return this.min + this.value * (this.max - this.min);
	}

	private void refreshMessage() {
		this.setMessage(Component.translatable("betterpvphitboxes.config.labelValue", this.label,
			this.format.apply(this.currentValue())));
	}

	/** Moves the handle to a value that was chosen somewhere else, without reporting it back. */
	void syncFromConfig(double value) {
		this.value = toSliderValue(value, this.min, this.max);
		this.refreshMessage();
	}

	@Override
	protected void updateMessage() {
		// The superclass constructor calls this before our fields are assigned, so guard it.
		if (this.label == null) {
			return;
		}

		this.refreshMessage();
	}

	@Override
	protected void applyValue() {
		this.onChange.accept(this.currentValue());
	}
}

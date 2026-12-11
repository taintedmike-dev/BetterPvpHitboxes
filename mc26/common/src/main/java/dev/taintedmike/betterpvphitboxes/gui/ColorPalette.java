package dev.taintedmike.betterpvphitboxes.gui;

import dev.taintedmike.betterpvphitboxes.config.BetterPvpHitboxesConfig;
import net.minecraft.network.chat.Component;

/**
 * The names of the colours Minecraft itself uses for dyes and chat.
 *
 * <p>The wheel the picker draws can produce any colour at all, so this is only used for labelling:
 * a colour matching one of these sixteen is shown as "Lime", and anything else by its hex code.
 * {@link #isPreset} exists next to {@link #nameFor} so the settings screen can show the code as
 * well for a named colour without printing it twice for everything else.
 */
public final class ColorPalette {
	/** Preset colours as {@code 0xRRGGBB} values, in Minecraft's own dye order. */
	public static final int[] PRESETS = {
		0xFFFFFF, 0xAAAAAA, 0x000000, 0xFF5555, 0xAA0000, 0xFFAA00, 0xAA5500, 0xFFFF55,
		0x55FF55, 0x00AA00, 0x55FFFF, 0x00AAAA, 0x5555FF, 0x0000AA, 0xFF55FF, 0xAA00AA,
	};

	/** Translation key suffixes naming {@link #PRESETS}, element for element. */
	private static final String[] NAMES = {
		"white", "gray", "black", "red", "dark_red", "orange", "brown", "yellow",
		"lime", "green", "aqua", "cyan", "blue", "dark_blue", "magenta", "purple",
	};

	private ColorPalette() {
	}

	/**
	 * @param rgb a {@code 0xRRGGBB} colour
	 * @return the name of the preset it matches, or its hex code when it matches none of them
	 */
	public static Component nameFor(int rgb) {
		int value = rgb & 0xFFFFFF;

		for (int i = 0; i < PRESETS.length; i++) {
			if (PRESETS[i] == value) {
				return Component.translatable("betterpvphitboxes.color." + NAMES[i]);
			}
		}

		return Component.literal(BetterPvpHitboxesConfig.toHex(value));
	}

	/**
	 * @param rgb a {@code 0xRRGGBB} colour
	 * @return {@code true} if {@link #nameFor} has a name for it rather than a hex code, so callers
	 *         can show "Lime #55FF55" without the code appearing twice for anything else
	 */
	public static boolean isPreset(int rgb) {
		int value = rgb & 0xFFFFFF;

		for (int preset : PRESETS) {
			if (preset == value) {
				return true;
			}
		}

		return false;
	}
}

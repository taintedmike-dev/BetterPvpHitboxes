package dev.taintedmike.betterpvphitboxes.keybind;

import dev.taintedmike.betterpvphitboxes.BetterPvpHitboxesMod;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import org.lwjgl.glfw.GLFW;

/**
 * The key that switches the overlay on and off.
 *
 * <p>This is the version of the class used by Minecraft 1.21.1 through 1.21.8, where a key binding's
 * category is a translation key passed as a plain string. From 1.21.9 the category is a
 * {@code KeyBinding.Category} built around an identifier instead, which is why the same class lives
 * again in {@code keybinds/modern} — only the target's {@code inputEra} decides which of the two
 * gets compiled in. The two eras line up exactly: the mouse-input change and the category change
 * both landed in 1.21.9.
 *
 * <p>Either way the category reads {@code key.category.betterpvphitboxes.main}, so one language entry
 * names the group of keys on both sides of the split.
 */
public final class ToggleKey {
	/** Translatable name of the keybinding, shown in Options &gt; Controls. */
	private static final String KEY_TOGGLE = "key.betterpvphitboxes.toggle";

	/** Translation key of the group the key is listed under. */
	private static final String CATEGORY = "key.category." + BetterPvpHitboxesMod.MOD_ID + ".main";

	private ToggleKey() {
	}

	/**
	 * Registers the toggle key and hands it back to be polled every client tick.
	 *
	 * <p>It starts unbound, so it does nothing until the player assigns a key to it.
	 */
	public static KeyBinding register() {
		return KeyBindingHelper.registerKeyBinding(new KeyBinding(
			KEY_TOGGLE, InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN, CATEGORY));
	}
}

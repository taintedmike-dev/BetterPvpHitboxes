package dev.taintedmike.betterpvphitboxes.keybind;

import dev.taintedmike.betterpvphitboxes.BetterPvpHitboxesMod;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.util.Identifier;
import org.lwjgl.glfw.GLFW;

/**
 * The key that switches the overlay on and off.
 *
 * <p>This is the version of the class used by Minecraft 1.21.9 and newer, where a key binding's
 * category is a {@code KeyBinding.Category} built around an identifier rather than a translation key
 * passed as a plain string. {@code Category.create} both builds it and registers it, so the group
 * shows up in Options &gt; Controls with the other categories, and it reads
 * {@code key.category.betterpvphitboxes.main}.
 *
 * <p>The 1.21.1 - 1.21.8 shape of this class lives in {@code keybinds/legacy}; only the target's
 * {@code inputEra} decides which of the two gets compiled in.
 */
public final class ToggleKey {
	/** Translatable name of the keybinding, shown in Options &gt; Controls. */
	private static final String KEY_TOGGLE = "key.betterpvphitboxes.toggle";

	/** Identifier whose translation key names the group the key is listed under. */
	private static final Identifier CATEGORY_ID =
		Identifier.of(BetterPvpHitboxesMod.MOD_ID, "main");

	private ToggleKey() {
	}

	/**
	 * Registers the toggle key and hands it back to be polled every client tick.
	 *
	 * <p>It starts unbound, so it does nothing until the player assigns a key to it.
	 */
	public static KeyBinding register() {
		return KeyBindingHelper.registerKeyBinding(new KeyBinding(
			KEY_TOGGLE, InputUtil.Type.KEYSYM, GLFW.GLFW_KEY_UNKNOWN,
			KeyBinding.Category.create(CATEGORY_ID)));
	}
}

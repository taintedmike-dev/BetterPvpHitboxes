package dev.taintedmike.betterpvphitboxes.keybind;

import dev.taintedmike.betterpvphitboxes.BetterPvpHitboxesMod;
import dev.taintedmike.betterpvphitboxes.Mc26Platform;
import net.fabricmc.fabric.api.client.keymapping.v1.KeyMappingHelper;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.resources.Identifier;

/**
 * The key that switches the overlay on and off.
 *
 * <p>26.x is close to Yarn's 1.21.9 shape here: a key binding's category is a
 * {@code KeyMapping.Category} built around an identifier rather than a translation key passed as a
 * plain string. {@code Category.register} both builds it and registers it, so the group shows up in
 * Options &gt; Controls with the other categories.
 *
 * <p>The only rename that matters is the helper: Fabric's {@code KeyBindingHelper} became
 * {@code KeyMappingHelper} and moved into the key-mapping module.
 */
public final class ToggleKey {
	/** Translatable name of the keybinding, shown in Options &gt; Controls. */
	private static final String KEY_TOGGLE = "key.betterpvphitboxes.toggle";

	/** Identifier whose translation key names the group the key is listed under. */
	private static final Identifier CATEGORY_ID =
		Identifier.fromNamespaceAndPath(BetterPvpHitboxesMod.MOD_ID, "main");

	private ToggleKey() {
	}

	/**
	 * Registers the toggle key and hands it back to be polled every client tick.
	 *
	 * <p>It starts unbound, so it does nothing until the player assigns a key to it.
	 */
	public static KeyMapping register() {
		return KeyMappingHelper.registerKeyMapping(new KeyMapping(
			KEY_TOGGLE, Mc26Platform.keyboardType(), InputConstants.UNKNOWN.getValue(),
			KeyMapping.Category.register(CATEGORY_ID)));
	}
}

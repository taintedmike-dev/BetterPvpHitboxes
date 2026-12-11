package dev.taintedmike.betterpvphitboxes.keybind;

import dev.taintedmike.betterpvphitboxes.BetterPvpHitboxesMod;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;

/**
 * What the settings screen needs to know about the toggle key: how to name it, and how to change it.
 *
 * <p>Assigning a key is not just a field write. Vanilla routes a key press to the binding that owns
 * it through a lookup table built from every binding's key, and {@link KeyMapping#setKey} only
 * writes the field, so that table has to be rebuilt afterwards - otherwise the new key would look
 * correct in a menu and never reach {@link KeyMapping#consumeClick()}.
 *
 * <p>The choice is also written to {@code options.txt} straight away, so it survives the game being
 * killed rather than closed, and the key is cleared from any other binding that had it, which is
 * exactly what vanilla's own Controls screen does when one key is given to two actions.
 */
public final class ToggleKeyBinding {
	/** Language key naming the binding on the settings screen's button. */
	private static final String KEY_LABEL = "betterpvphitboxes.config.key";

	private ToggleKeyBinding() {
	}

	/** The bound key, named the way vanilla names keys ("F9", or "Not bound"). */
	public static Component label() {
		return Component.translatable("betterpvphitboxes.config.labelValue",
			Component.translatable(KEY_LABEL),
			BetterPvpHitboxesMod.getToggleKey().getTranslatedKeyMessage());
	}

	/**
	 * Binds one key to the overlay toggle.
	 *
	 * @param client the client, for its option set
	 * @param key    the key to bind, or {@link InputConstants#UNKNOWN} to unbind
	 */
	public static void bind(Minecraft client, InputConstants.Key key) {
		KeyMapping toggle = BetterPvpHitboxesMod.getToggleKey();
		String translationKey = key.getName();

		if (!InputConstants.UNKNOWN.equals(key)) {
			for (KeyMapping other : client.options.keyMappings) {
				if (other != toggle && translationKey.equals(other.saveString())) {
					other.setKey(InputConstants.UNKNOWN);
				}
			}
		}

		toggle.setKey(key);
		KeyMapping.resetMapping();
		client.options.save();
	}
}

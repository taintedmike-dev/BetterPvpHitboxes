package dev.taintedmike.betterpvphitboxes.keybind;

import dev.taintedmike.betterpvphitboxes.BetterPvpHitboxesMod;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;

/**
 * What the settings screen needs to know about the toggle key: how to name it, and how to change it.
 *
 * <p>Assigning a key is not just a field write. Vanilla routes a key press to the binding that owns
 * it through a lookup table built from every binding's key, and {@link KeyBinding#setBoundKey} only
 * writes the field, so that table has to be rebuilt afterwards — otherwise the new key would look
 * correct in a menu and never reach {@link KeyBinding#wasPressed()}.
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
	public static Text label() {
		return Text.translatable("betterpvphitboxes.config.labelValue",
			Text.translatable(KEY_LABEL),
			BetterPvpHitboxesMod.getToggleKey().getBoundKeyLocalizedText());
	}

	/**
	 * Binds one key to the overlay toggle.
	 *
	 * @param client the client, for its option set
	 * @param key    the key to bind, or {@link InputUtil#UNKNOWN_KEY} to unbind
	 */
	public static void bind(MinecraftClient client, InputUtil.Key key) {
		KeyBinding toggle = BetterPvpHitboxesMod.getToggleKey();
		String translationKey = key.getTranslationKey();

		if (!InputUtil.UNKNOWN_KEY.equals(key)) {
			for (KeyBinding other : client.options.allKeys) {
				if (other != toggle && translationKey.equals(other.getBoundKeyTranslationKey())) {
					other.setBoundKey(InputUtil.UNKNOWN_KEY);
				}
			}
		}

		toggle.setBoundKey(key);
		KeyBinding.updateKeysByCode();
		client.options.write();
	}
}

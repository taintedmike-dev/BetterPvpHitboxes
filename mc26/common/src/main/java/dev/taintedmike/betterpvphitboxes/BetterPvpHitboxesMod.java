package dev.taintedmike.betterpvphitboxes;

import dev.taintedmike.betterpvphitboxes.config.BetterPvpHitboxesConfig;
import dev.taintedmike.betterpvphitboxes.config.ConfigManager;
import dev.taintedmike.betterpvphitboxes.keybind.ToggleKey;
import dev.taintedmike.betterpvphitboxes.render.BetterPvpHitboxesRenderer;
import dev.taintedmike.betterpvphitboxes.tracker.HighlightTracker;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.network.chat.Component;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Client entrypoint for taintedmikes better pvphitboxes.
 *
 * <p>The mod is entirely client side and entirely visual: it draws the outline of another player's
 * real hitbox while that player is in a cobweb, swimming, crawling or gliding - or, with the walking
 * switch on, whenever that player is not in one of those states. It never changes a bounding box,
 * never changes what can be targeted or hit, and never talks to the server.
 *
 * <p>This is the 26.x copy. Minecraft 26.1 was the first unobfuscated release, so everything here
 * is named the way Mojang names it rather than the way Yarn did.
 */
public final class BetterPvpHitboxesMod implements ClientModInitializer {
	public static final String MOD_ID = "betterpvphitboxes";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	/** The key that switches the whole overlay on and off; set once, from the client entrypoint. */
	private static KeyMapping toggleKey;

	@Override
	public void onInitializeClient() {
		ConfigManager.load();
		BetterPvpHitboxesRenderer.register();

		// Unbound by default: the key only does something once the player assigns it in Options >
		// Controls, which is also where it is discovered.
		toggleKey = ToggleKey.register();
		ClientTickEvents.END_CLIENT_TICK.register(BetterPvpHitboxesMod::onEndClientTick);

		LOGGER.info("taintedmikes better pvphitboxes loaded (enabled={}, cobweb color={}, swimming color={}, crawling color={}, gliding color={}, line width={}, distance={}, fill={}, fill opacity={})",
			ConfigManager.get().isEnabled(),
			BetterPvpHitboxesConfig.toHex(ConfigManager.get().getCobwebColor()),
			BetterPvpHitboxesConfig.toHex(ConfigManager.get().getSwimmingColor()),
			BetterPvpHitboxesConfig.toHex(ConfigManager.get().getCrawlingColor()),
			BetterPvpHitboxesConfig.toHex(ConfigManager.get().getGlidingColor()),
			ConfigManager.get().getLineWidth(),
			ConfigManager.get().getMaxDistance(),
			ConfigManager.get().isFill(),
			ConfigManager.get().getFillOpacity());
	}

	/**
	 * The toggle key, for the settings screen to show and to change. It is registered during
	 * initialisation, so it is never null by the time a screen can ask for it.
	 */
	public static KeyMapping getToggleKey() {
		return toggleKey;
	}

	/**
	 * A key binding is polled rather than pushed: pressing it makes {@code consumeClick} true until
	 * it has been read, which is why it is read in a loop.
	 */
	private static void onEndClientTick(Minecraft client) {
		while (toggleKey.consumeClick()) {
			toggle(client);
		}
	}

	/** Flips the master switch, saves it, and says in the action bar what it was flipped to. */
	private static void toggle(Minecraft client) {
		BetterPvpHitboxesConfig config = ConfigManager.get();
		boolean enabled = !config.isEnabled();

		config.setEnabled(enabled);
		HighlightTracker.invalidateCache();
		ConfigManager.save();

		if (client.player != null) {
			client.player.sendOverlayMessage(Component.translatable(
				enabled ? "betterpvphitboxes.toggle.on" : "betterpvphitboxes.toggle.off"));
		}
	}
}

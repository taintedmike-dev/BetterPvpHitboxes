package dev.taintedmike.betterpvphitboxes.compat.modmenu;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import dev.taintedmike.betterpvphitboxes.gui.BetterPvpHitboxesConfigScreen;
import net.minecraft.client.gui.screens.Screen;

/**
 * Puts the mod's settings behind the "Config" button in Mod Menu.
 *
 * <p>Mod Menu 21, the build for 26.3, is shaped the same as the ones before it: the factory takes
 * the screen it was opened from - which is Mod Menu's own list - and returns the screen to show.
 */
public final class ModMenuIntegration implements ModMenuApi {
	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		return parent -> new BetterPvpHitboxesConfigScreen(parent);
	}
}

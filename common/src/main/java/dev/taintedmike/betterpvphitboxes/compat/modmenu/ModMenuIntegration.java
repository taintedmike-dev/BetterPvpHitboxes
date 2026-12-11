package dev.taintedmike.betterpvphitboxes.compat.modmenu;

import com.terraformersmc.modmenu.api.ConfigScreenFactory;
import com.terraformersmc.modmenu.api.ModMenuApi;
import dev.taintedmike.betterpvphitboxes.gui.BetterPvpHitboxesConfigScreen;

/**
 * Mod Menu integration. This class is only ever loaded by Mod Menu itself, which is why the mod
 * declares Mod Menu as a recommendation rather than a hard requirement.
 */
public final class ModMenuIntegration implements ModMenuApi {
	@Override
	public ConfigScreenFactory<?> getModConfigScreenFactory() {
		return BetterPvpHitboxesConfigScreen::new;
	}
}

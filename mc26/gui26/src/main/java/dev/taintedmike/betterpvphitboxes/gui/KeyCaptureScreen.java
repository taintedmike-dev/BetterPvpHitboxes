package dev.taintedmike.betterpvphitboxes.gui;

import dev.taintedmike.betterpvphitboxes.Mc26Platform;
import dev.taintedmike.betterpvphitboxes.keybind.ToggleKeyBinding;
import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.KeyEvent;
import net.minecraft.network.chat.Component;

/**
 * Asks for one key and binds it to the overlay toggle, so the shortcut can be set without leaving
 * the mod's own settings for Options &gt; Controls.
 *
 * <p>A keystroke arrives as a {@code KeyEvent} record, which is what 26.x uses for every screen.
 *
 * <p>Any key binds; Escape backs out without changing anything, and Backspace or Delete unbind.
 */
public final class KeyCaptureScreen extends Screen {
	private final Screen parent;

	public KeyCaptureScreen(Screen parent) {
		super(Component.translatable("betterpvphitboxes.keybind.title"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		this.addRenderableWidget(Button.builder(
				Component.translatable("gui.cancel"),
				button -> this.onClose())
			.bounds(this.width / 2 - 100, this.height - 42, 200, 20)
			.build());
	}

	@Override
	public boolean keyPressed(KeyEvent input) {
		if (input.key() == InputConstants.KEY_ESCAPE) {
			this.onClose();
			return true;
		}

		if (input.key() == InputConstants.KEY_BACKSPACE || input.key() == InputConstants.KEY_DELETE) {
			return this.apply(InputConstants.UNKNOWN);
		}

		return this.apply(InputConstants.getKey(input));
	}

	/** Binds the key, returns to the settings screen, and tells the caller the press was used up. */
	private boolean apply(InputConstants.Key key) {
		ToggleKeyBinding.bind(this.minecraft, key);
		this.onClose();
		return true;
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
		super.extractRenderState(context, mouseX, mouseY, delta);

		context.centeredText(this.font, this.title, this.width / 2, 16, 0xFFFFFFFF);
		context.centeredText(this.font,
			Component.translatable("betterpvphitboxes.keybind.prompt"), this.width / 2, this.height / 2 - 24, 0xFFFFFFFF);
		context.centeredText(this.font,
			Component.translatable("betterpvphitboxes.keybind.hint"), this.width / 2, this.height / 2 - 10, 0xFFA0A0A0);
	}

	@Override
	public void onClose() {
		Mc26Platform.openScreen(this.minecraft, this.parent);
	}
}

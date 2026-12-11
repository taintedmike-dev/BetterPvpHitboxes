package dev.taintedmike.betterpvphitboxes.gui;

import dev.taintedmike.betterpvphitboxes.keybind.ToggleKeyBinding;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/**
 * Asks for one key and binds it to the overlay toggle, so the shortcut can be set without leaving
 * the mod's own settings for Options &gt; Controls.
 *
 * <p>This is the version of the screen used by Minecraft 1.21.1 - 1.21.8, where a keystroke arrives
 * as a key code, a scan code and a modifier mask. 1.21.9 replaced that triple with a single
 * {@code KeyInput} record, which is why {@code keyinput/modern} holds the 1.21.9+ copy of this file;
 * only the target's {@code inputEra} decides which of the two is compiled in.
 *
 * <p>Any key binds; Escape backs out without changing anything, and Backspace or Delete unbinds.
 */
public final class KeyCaptureScreen extends Screen {
	private final Screen parent;

	public KeyCaptureScreen(Screen parent) {
		super(Text.translatable("betterpvphitboxes.keybind.title"));
		this.parent = parent;
	}

	@Override
	protected void init() {
		this.addDrawableChild(ButtonWidget.builder(
				Text.translatable("gui.cancel"),
				button -> this.close())
			.dimensions(this.width / 2 - 100, this.height - 42, 200, 20)
			.build());
	}

	@Override
	public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
		if (keyCode == GLFW.GLFW_KEY_ESCAPE) {
			this.close();
			return true;
		}

		if (keyCode == GLFW.GLFW_KEY_BACKSPACE || keyCode == GLFW.GLFW_KEY_DELETE) {
			return this.apply(InputUtil.UNKNOWN_KEY);
		}

		return this.apply(InputUtil.fromKeyCode(keyCode, scanCode));
	}

	/** Binds the key, returns to the settings screen, and tells the caller the press was used up. */
	private boolean apply(InputUtil.Key key) {
		ToggleKeyBinding.bind(this.client, key);
		this.close();
		return true;
	}

	@Override
	public void render(DrawContext context, int mouseX, int mouseY, float delta) {
		super.render(context, mouseX, mouseY, delta);

		context.drawCenteredTextWithShadow(this.textRenderer, this.title, this.width / 2, 16, 0xFFFFFFFF);
		context.drawCenteredTextWithShadow(this.textRenderer,
			Text.translatable("betterpvphitboxes.keybind.prompt"), this.width / 2, this.height / 2 - 24, 0xFFFFFFFF);
		context.drawCenteredTextWithShadow(this.textRenderer,
			Text.translatable("betterpvphitboxes.keybind.hint"), this.width / 2, this.height / 2 - 10, 0xFFA0A0A0);
	}

	@Override
	public void close() {
		this.client.setScreen(this.parent);
	}
}

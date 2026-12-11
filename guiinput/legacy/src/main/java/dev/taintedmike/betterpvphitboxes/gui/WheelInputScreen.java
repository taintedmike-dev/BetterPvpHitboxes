package dev.taintedmike.betterpvphitboxes.gui;

import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/**
 * A screen that also reacts to the mouse outside its widgets, with the pointer handed over as plain
 * coordinates.
 *
 * <p>This is the version of the class used by Minecraft 1.21.1 through 1.21.8, where the mouse
 * methods on a screen take {@code (double x, double y, int button)}. From 1.21.9 they take a
 * {@code Click} record instead, which is why the same class lives again in {@code guiinput/modern}
 * — only the target's {@code inputEra} decides which of the two gets compiled in.
 *
 * <p>{@link HitboxColorScreen} needs this because the colour wheel is drawn straight into the
 * screen rather than being wrapped in a widget: a wheel that is a few thousand rectangles wide
 * would be a few thousand widgets.
 */
public abstract class WheelInputScreen extends Screen {
	protected WheelInputScreen(Text title) {
		super(title);
	}

	/**
	 * Called when the mouse is pressed somewhere that is not a widget.
	 *
	 * @return {@code true} if the screen consumed the press
	 */
	protected abstract boolean onWheelPressed(double mouseX, double mouseY, int button);

	/** Called while the mouse is held down and moved. */
	protected abstract boolean onWheelDragged(double mouseX, double mouseY);

	/** Called when the mouse button comes back up. */
	protected abstract void onWheelReleased();

	@Override
	public boolean mouseClicked(double mouseX, double mouseY, int button) {
		// Widgets first, so the Done button always wins over anything drawn behind it.
		if (super.mouseClicked(mouseX, mouseY, button)) {
			return true;
		}

		return this.onWheelPressed(mouseX, mouseY, button);
	}

	@Override
	public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
		// Nothing was registered as dragging, which means the press landed on the wheel.
		if (super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY)) {
			return true;
		}

		return this.onWheelDragged(mouseX, mouseY);
	}

	@Override
	public boolean mouseReleased(double mouseX, double mouseY, int button) {
		this.onWheelReleased();
		return super.mouseReleased(mouseX, mouseY, button);
	}
}

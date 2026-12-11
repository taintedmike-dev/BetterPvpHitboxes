package dev.taintedmike.betterpvphitboxes.gui;

import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;

/**
 * A screen that also reacts to the mouse outside its widgets, with the pointer handed over as a
 * {@code Click} record.
 *
 * <p>This is the version of the class used by Minecraft 1.21.9 and newer. Up to 1.21.8 the same
 * methods take {@code (double x, double y, int button)}; that older shape lives in
 * {@code guiinput/legacy}. Only the target's {@code inputEra} decides which of the two gets
 * compiled in, so the picker itself is written once.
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
	public boolean mouseClicked(Click click, boolean doubled) {
		// Widgets first, so the Done button always wins over anything drawn behind it.
		if (super.mouseClicked(click, doubled)) {
			return true;
		}

		return this.onWheelPressed(click.x(), click.y(), click.button());
	}

	@Override
	public boolean mouseDragged(Click click, double offsetX, double offsetY) {
		// Nothing was registered as dragging, which means the press landed on the wheel.
		if (super.mouseDragged(click, offsetX, offsetY)) {
			return true;
		}

		return this.onWheelDragged(click.x(), click.y());
	}

	@Override
	public boolean mouseReleased(Click click) {
		this.onWheelReleased();
		return super.mouseReleased(click);
	}
}

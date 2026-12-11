package dev.taintedmike.betterpvphitboxes.gui;

import dev.taintedmike.betterpvphitboxes.Mc26Platform;
import dev.taintedmike.betterpvphitboxes.config.BetterPvpHitboxesConfig;
import dev.taintedmike.betterpvphitboxes.config.ConfigManager;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.IntConsumer;

/**
 * The colour chooser opened from one of the two colour rows in {@link BetterPvpHitboxesConfigScreen}.
 *
 * <p>It is the wheel any drawing program has: a ring carrying every hue, with a square inside it
 * holding the light and dark shades of the hue currently chosen. Pressing or dragging either one
 * moves the selection, and a small marker on each shows where the selection sits. Everything else
 * on screen - the triggers, the line width, the reset - is untouched; this screen only ever reports
 * one colour back.
 *
 * <p>The colour is written into the live configuration as the wheel is turned, so the outline in
 * the world follows the picker while it is open. The file is written when the screen closes.
 *
 * <h2>Why it is drawn by hand</h2>
 *
 * <p>The wheel is thousands of individual rectangles, painted with {@code GuiGraphicsExtractor.fill}.
 * The alternative - one small button per shade - would be thousands of widgets, and the other
 * alternative - a generated texture - needs texture-upload and texture-drawing calls that differ
 * between Minecraft versions. Filling rectangles is the one drawing call that is identical on all
 * of them, so the wheel keeps working on every version the mod supports. The rectangles are worked
 * out once per window size (and once more per hue change) and cached, so a frame only replays them.
 *
 * <p>26.x has only one shape for receiving the mouse, the record-style {@code MouseButtonEvent}, so
 * there is a single {@link WheelInputScreen} and nothing to pick between.
 */
public final class HitboxColorScreen extends WheelInputScreen {
	/** Half the wheel is this many pixels at most, so the number of rectangles stays sane. */
	private static final int MAX_RADIUS = 50;
	private static final int MIN_RADIUS = 18;

	/** Thickness of the hue ring as a fraction of the wheel radius. */
	private static final float RING_THICKNESS = 0.24F;

	/** How much of the inner circle the shade square is allowed to take up. */
	private static final float SQUARE_FILL = 1.30F;

	private static final int PREVIEW_HEIGHT = 12;
	private static final int MARKER = 8;
	private static final int LABEL_BLOCK = 30;

	private final Screen parent;
	private final IntConsumer onColorChanged;

	/**
	 * The selection, held in HSV rather than RGB. Hue is kept even while the colour is grey or
	 * black, so dragging the brightness back up returns the hue that was there before.
	 */
	private float hue;
	private float saturation;
	private float brightness;

	private int color;
	private boolean dirty;

	private int centerX;
	private int centerY;
	private int radius;
	private int innerRadius;
	private int squareX;
	private int squareY;
	private int squareSize;
	private int previewX;
	private int previewY;
	private int previewWidth;
	private int labelY;

	private boolean draggingRing;
	private boolean draggingSquare;

	/** Ring colours, laid out row by row; 0 marks a pixel that is not part of the ring. */
	private int[] ring;
	/** Shade square colours; rebuilt only when the hue they depend on changes. */
	private int[] square;
	private float squareHue = Float.NaN;

	HitboxColorScreen(Screen parent, Component title, int initialColor, IntConsumer onColorChanged) {
		super(title);
		this.parent = parent;
		this.onColorChanged = onColorChanged;
		this.select(initialColor & 0xFFFFFF);
	}

	@Override
	protected void init() {
		int buttonY = this.height - 28;
		int gap = 10;
		int wheelBottom = buttonY - gap - LABEL_BLOCK;
		int top = 28;
		int room = Math.max(2 * MIN_RADIUS, wheelBottom - top);

		this.radius = Math.max(MIN_RADIUS,
			Math.min(MAX_RADIUS, Math.min((this.width - 40) / 2, room / 2)));
		this.centerX = this.width / 2;
		this.centerY = top + room / 2;
		this.innerRadius = Math.max(4, Math.round(this.radius * (1.0F - RING_THICKNESS)));
		this.squareSize = Math.max(1, (int) (this.innerRadius * SQUARE_FILL));
		this.squareX = this.centerX - this.squareSize / 2;
		this.squareY = this.centerY - this.squareSize / 2;

		this.previewWidth = Math.min(120, this.width - 60);
		this.previewX = this.centerX - this.previewWidth / 2;
		this.previewY = wheelBottom + gap;
		this.labelY = this.previewY + PREVIEW_HEIGHT + 4;

		this.draggingRing = false;
		this.draggingSquare = false;
		this.square = null;

		this.buildRing();

		this.addRenderableWidget(Button.builder(
				Component.translatable("betterpvphitboxes.config.done"),
				button -> this.onClose())
			.bounds((this.width - 100) / 2, buttonY, 100, 20)
			.build());
	}

	// ---------------------------------------------------------------- picking

	@Override
	protected boolean onWheelPressed(double mouseX, double mouseY, int button) {
		if (button != 0) {
			return false;
		}

		double dx = mouseX - this.centerX;
		double dy = mouseY - this.centerY;
		double distance = Math.sqrt(dx * dx + dy * dy);

		// A few pixels of slack on each side of the ring, so a click that lands just off it still
		// does what it looks like it should.
		if (distance >= this.innerRadius - 3.0D && distance <= this.radius + 4.0D) {
			this.draggingRing = true;
			this.pickHue(dx, dy);
			return true;
		}

		if (mouseX >= this.squareX && mouseX < this.squareX + this.squareSize
				&& mouseY >= this.squareY && mouseY < this.squareY + this.squareSize) {
			this.draggingSquare = true;
			this.pickShade(mouseX, mouseY);
			return true;
		}

		return false;
	}

	@Override
	protected boolean onWheelDragged(double mouseX, double mouseY) {
		if (this.draggingRing) {
			this.pickHue(mouseX - this.centerX, mouseY - this.centerY);
			return true;
		}

		if (this.draggingSquare) {
			this.pickShade(mouseX, mouseY);
			return true;
		}

		return false;
	}

	@Override
	protected void onWheelReleased() {
		this.draggingRing = false;
		this.draggingSquare = false;
	}

	/** Turns the pointer's offset from the middle of the wheel into a hue. */
	private void pickHue(double dx, double dy) {
		if (Math.abs(dx) < 0.5D && Math.abs(dy) < 0.5D) {
			// Dead centre: there is no direction to read, so leave the hue alone.
			return;
		}

		this.hue = wrap((float) (Math.toDegrees(Math.atan2(dy, dx)) + 90.0D));
		this.apply();
	}

	/** Turns a point inside the shade square into a saturation and a brightness. */
	private void pickShade(double mouseX, double mouseY) {
		this.saturation = clamp((float) ((mouseX - this.squareX) / this.squareSize));
		this.brightness = clamp((float) (1.0D - (mouseY - this.squareY) / this.squareSize));
		this.apply();
	}

	private void apply() {
		this.color = hsv(this.hue, this.saturation, this.brightness) & 0xFFFFFF;
		this.onColorChanged.accept(this.color);
		this.dirty = true;
	}

	/** Splits an RGB colour into HSV. The hue survives a colour that has none of its own. */
	private void select(int rgb) {
		float r = ((rgb >> 16) & 0xFF) / 255.0F;
		float g = ((rgb >> 8) & 0xFF) / 255.0F;
		float b = (rgb & 0xFF) / 255.0F;
		float max = Math.max(r, Math.max(g, b));
		float range = max - Math.min(r, Math.min(g, b));

		this.brightness = max;
		this.saturation = max <= 0.0F ? 0.0F : range / max;

		if (range > 0.0F) {
			if (max == r) {
				this.hue = wrap(60.0F * (((g - b) / range) % 6.0F));
			} else if (max == g) {
				this.hue = wrap(60.0F * ((b - r) / range + 2.0F));
			} else {
				this.hue = wrap(60.0F * ((r - g) / range + 4.0F));
			}
		}

		this.color = rgb & 0xFFFFFF;
	}

	// ---------------------------------------------------------------- drawing

	@Override
	public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
		super.extractRenderState(context, mouseX, mouseY, delta);

		context.nextStratum();
		context.centeredText(this.font, this.title, this.width / 2, 12, 0xFFFFFFFF);

		this.drawRing(context);
		this.ensureSquare();
		this.drawSquare(context);
		this.drawMarkers(context);
		this.drawPreview(context);
	}

	private void drawRing(GuiGraphicsExtractor context) {
		if (this.ring == null) {
			return;
		}

		int size = this.radius * 2 + 1;
		int left = this.centerX - this.radius;
		int top = this.centerY - this.radius;

		for (int row = 0; row < size; row++) {
			int y = top + row;
			int offset = row * size;

			for (int column = 0; column < size; column++) {
				int argb = this.ring[offset + column];

				if (argb != 0) {
					int x = left + column;
					context.fill(x, y, x + 1, y + 1, argb);
				}
			}
		}
	}

	private void drawSquare(GuiGraphicsExtractor context) {
		if (this.square == null) {
			return;
		}

		for (int row = 0; row < this.squareSize; row++) {
			int y = this.squareY + row;
			int offset = row * this.squareSize;

			for (int column = 0; column < this.squareSize; column++) {
				int x = this.squareX + column;
				context.fill(x, y, x + 1, y + 1, this.square[offset + column]);
			}
		}
	}

	/** Shows where on the ring the hue sits, and where in the square the shade sits. */
	private void drawMarkers(GuiGraphicsExtractor context) {
		double middle = (this.innerRadius + this.radius) / 2.0D;
		double angle = Math.toRadians(this.hue - 90.0F);
		marker(context,
			this.centerX + (int) Math.round(Math.cos(angle) * middle),
			this.centerY + (int) Math.round(Math.sin(angle) * middle));

		marker(context,
			this.squareX + Math.round(this.saturation * this.squareSize),
			this.squareY + Math.round((1.0F - this.brightness) * this.squareSize));
	}

	private void drawPreview(GuiGraphicsExtractor context) {
		context.fill(this.previewX - 1, this.previewY - 1,
			this.previewX + this.previewWidth + 1, this.previewY + PREVIEW_HEIGHT + 1, 0xFF000000);
		context.fill(this.previewX, this.previewY,
			this.previewX + this.previewWidth, this.previewY + PREVIEW_HEIGHT,
			0xFF000000 | this.color);

		String label = BetterPvpHitboxesConfig.toHex(this.color);

		// Named colours also show the code, so an exact palette colour can be read off the screen;
		// for everything else the name *is* the code, and printing it twice would look like a bug.
		if (ColorPalette.isPreset(this.color)) {
			label = ColorPalette.nameFor(this.color).getString() + "  " + label;
		}

		context.centeredText(this.font, Component.literal(label), this.centerX, this.labelY, 0xFFFFFFFF);
	}

	/** A small square outline, black under white, so it reads whatever colour is behind it. */
	private static void marker(GuiGraphicsExtractor context, int x, int y) {
		int half = MARKER / 2;
		int left = x - half;
		int top = y - half;
		int right = left + MARKER;
		int bottom = top + MARKER;

		frame(context, left - 1, top - 1, right + 1, bottom + 1, 0xFF000000);
		frame(context, left, top, right, bottom, 0xFFFFFFFF);
	}

	private static void frame(GuiGraphicsExtractor context, int left, int top, int right, int bottom, int argb) {
		context.fill(left, top, right, top + 1, argb);
		context.fill(left, bottom - 1, right, bottom, argb);
		context.fill(left, top + 1, left + 1, bottom - 1, argb);
		context.fill(right - 1, top + 1, right, bottom - 1, argb);
	}

	// ---------------------------------------------------------------- cache

	/** Works out the ring once: every pixel in it holds the hue at its own angle. */
	private void buildRing() {
		int size = this.radius * 2 + 1;
		this.ring = new int[size * size];

		for (int row = 0; row < size; row++) {
			double dy = row - this.radius;

			for (int column = 0; column < size; column++) {
				double dx = column - this.radius;
				double distance = Math.sqrt(dx * dx + dy * dy);

				if (distance < this.innerRadius || distance > this.radius) {
					continue;
				}

				this.ring[row * size + column] =
					hsv((float) (Math.toDegrees(Math.atan2(dy, dx)) + 90.0D), 1.0F, 1.0F);
			}
		}
	}

	/** Works out the shade square if the hue has moved since it was last built. */
	private void ensureSquare() {
		int size = this.squareSize;

		if (this.square == null || this.square.length != size * size) {
			this.square = new int[size * size];
			this.squareHue = Float.NaN;
		}

		if (this.squareHue == this.hue) {
			return;
		}

		for (int row = 0; row < size; row++) {
			float value = 1.0F - (row + 0.5F) / size;

			for (int column = 0; column < size; column++) {
				float saturation = (column + 0.5F) / size;
				this.square[row * size + column] = hsv(this.hue, saturation, value);
			}
		}

		this.squareHue = this.hue;
	}

	// ---------------------------------------------------------------- maths

	/** @return an opaque ARGB colour; hue in degrees, saturation and brightness in 0..1 */
	private static int hsv(float hue, float saturation, float brightness) {
		float h = wrap(hue);
		float chroma = brightness * saturation;
		float second = chroma * (1.0F - Math.abs((h / 60.0F) % 2.0F - 1.0F));
		float floor = brightness - chroma;
		float r;
		float g;
		float b;

		if (h < 60.0F) {
			r = chroma;
			g = second;
			b = 0.0F;
		} else if (h < 120.0F) {
			r = second;
			g = chroma;
			b = 0.0F;
		} else if (h < 180.0F) {
			r = 0.0F;
			g = chroma;
			b = second;
		} else if (h < 240.0F) {
			r = 0.0F;
			g = second;
			b = chroma;
		} else if (h < 300.0F) {
			r = second;
			g = 0.0F;
			b = chroma;
		} else {
			r = chroma;
			g = 0.0F;
			b = second;
		}

		return 0xFF000000 | (channel(r + floor) << 16) | (channel(g + floor) << 8) | channel(b + floor);
	}

	private static int channel(float value) {
		int scaled = Math.round(value * 255.0F);
		return scaled < 0 ? 0 : Math.min(scaled, 255);
	}

	private static float clamp(float value) {
		return value < 0.0F ? 0.0F : Math.min(value, 1.0F);
	}

	private static float wrap(float degrees) {
		float wrapped = degrees % 360.0F;
		return wrapped < 0.0F ? wrapped + 360.0F : wrapped;
	}

	// ---------------------------------------------------------------- screen

	@Override
	public void removed() {
		if (this.dirty) {
			this.dirty = false;
			ConfigManager.save();
		}
	}

	@Override
	public void onClose() {
		Mc26Platform.openScreen(this.minecraft, this.parent);
	}
}

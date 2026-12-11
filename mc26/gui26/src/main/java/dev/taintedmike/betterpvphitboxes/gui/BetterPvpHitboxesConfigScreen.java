package dev.taintedmike.betterpvphitboxes.gui;

import dev.taintedmike.betterpvphitboxes.Mc26Platform;
import dev.taintedmike.betterpvphitboxes.config.BetterPvpHitboxesConfig;
import dev.taintedmike.betterpvphitboxes.config.ConfigManager;
import dev.taintedmike.betterpvphitboxes.keybind.ToggleKeyBinding;
import dev.taintedmike.betterpvphitboxes.preview.PreviewPlayer;
import dev.taintedmike.betterpvphitboxes.preview.PreviewPlayerGlide;
import dev.taintedmike.betterpvphitboxes.preview.PreviewRenderer;
import dev.taintedmike.betterpvphitboxes.preview.PreviewView;
import dev.taintedmike.betterpvphitboxes.tracker.HighlightTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.CycleButton;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import org.joml.Quaternionf;
import org.joml.Vector3f;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.IntConsumer;
import java.util.function.IntSupplier;

/**
 * The configuration screen shown by Mod Menu.
 *
 * <p>It is built entirely from vanilla widgets so that no extra configuration library has to be
 * shipped with the mod. Changes are written into the live {@link BetterPvpHitboxesConfig} as soon as
 * they are made, so they take effect on the next frame, and are persisted to disk when the screen
 * is closed.
 *
 * <p>The settings are split over two pages, because nine rows do not fit above the buttons on the
 * shortest window the game allows. <em>Triggers</em> holds the master switch and its key, then one row
 * per trigger: the switch that turns it on and the button holding the colour its outline is drawn in.
 * <em>Overlay</em> holds the settings that decide how any box is drawn - line width, draw distance,
 * the tint and its strength, and the target highlight.
 *
 * <p>The margin beside the rows carries a sample on both pages: the player's own skin, dressed in
 * nothing but an elytra where one belongs, posed the way it is in each of the five states, inside a
 * box in that trigger's live colour, width and tint. A button per state switches between them.
 *
 * <p>This is the 26.x copy. Screens there have no {@code render} method: they fill in an extractor
 * and the game draws the result, so {@code render(DrawContext, ...)} becomes
 * {@code extractRenderState(GuiGraphicsExtractor, ...)} and {@code renderBackground} becomes
 * {@code extractBackground}.
 */
public final class BetterPvpHitboxesConfigScreen extends Screen {
	private static final int WIDGET_WIDTH = 220;
	private static final int WIDGET_HEIGHT = 20;

	/** Side of the colour preview painted onto each colour button. */
	private static final int SWATCH_SIZE = 10;

	/** Gap between a trigger's switch and its colour button, and between reset and done. */
	private static final int PAIR_GAP = 8;

	/** The two buttons of a trigger row share the width of a row between them. */
	private static final int TRIGGER_BUTTON_WIDTH = (WIDGET_WIDTH - PAIR_GAP) / 2;

	/** Every option row; the reset and done buttons share a bar of their own below them. */
	private static final int ROWS = 7;

	/** Row spacing at its widest, reached on a window tall enough to afford it. */
	private static final int MAX_ROW_PITCH = 30;

	/** Where the first row sits, with the title above it. */
	private static final int TOP = 40;

	private static final String KEY_COBWEB = "betterpvphitboxes.config.cobweb";
	private static final String KEY_SWIMMING = "betterpvphitboxes.config.swimming";
	private static final String KEY_CRAWLING = "betterpvphitboxes.config.crawling";
	private static final String KEY_GLIDING = "betterpvphitboxes.config.gliding";
	private static final String KEY_WALKING = "betterpvphitboxes.config.walking";
	private static final String KEY_WALKING_SHORT = "betterpvphitboxes.config.walkingShort";
	private static final String KEY_COBWEB_COLOR = "betterpvphitboxes.config.cobwebColor";
	private static final String KEY_SWIMMING_COLOR = "betterpvphitboxes.config.swimmingColor";
	private static final String KEY_CRAWLING_COLOR = "betterpvphitboxes.config.crawlingColor";
	private static final String KEY_GLIDING_COLOR = "betterpvphitboxes.config.glidingColor";
	private static final String KEY_WALKING_COLOR = "betterpvphitboxes.config.walkingColor";
	private static final String KEY_TARGET = "betterpvphitboxes.config.target";
	private static final String KEY_TARGET_COLOR = "betterpvphitboxes.config.targetColor";

	/** The two pages: the triggers, and the settings that decide how any box is drawn. */
	private static final int PAGE_TRIGGERS = 0;
	private static final int PAGE_OVERLAY = 1;

	/** The five states the sample can show, in the order its buttons are stacked. */
	private static final int PREVIEW_COBWEB = 0;
	private static final int PREVIEW_CRAWLING = 1;
	private static final int PREVIEW_SWIMMING = 2;
	private static final int PREVIEW_GLIDING = 3;
	private static final int PREVIEW_WALKING = 4;
	private static final int PREVIEW_STATES = 5;

	private static final String[] PREVIEW_KEYS = {
		KEY_COBWEB, KEY_CRAWLING, KEY_SWIMMING, KEY_GLIDING, KEY_WALKING_SHORT
	};

	/**
	 * The buttons under the sample: one state each, small enough that five of them still leave the
	 * model strip the room it had when there were four.
	 */
	private static final int PREVIEW_BUTTON_HEIGHT = 14;
	private static final int PREVIEW_BUTTON_GAP = 1;
	private static final int PREVIEW_BUTTONS_HEIGHT =
		PREVIEW_STATES * PREVIEW_BUTTON_HEIGHT + (PREVIEW_STATES - 1) * PREVIEW_BUTTON_GAP;

	/** The angle a lying sample is turned to, and how far the cursor may turn it either way. */
	private static final float LYING_YAW = 102.0F;
	private static final float LYING_SWING = 24.0F;

	/** How far the view is pitched over a lying sample, in degrees. */
	private static final float LYING_PITCH = -12.0F;

	/** A lying player's box, in blocks from their feet. */
	private static final float LYING_BOX = 0.3F;
	private static final float LYING_BOX_HEIGHT = 0.6F;

	/** The volume a lying body fills, used to frame the sample: swimming or crawling, then gliding. */
	private static final float[] SWIMMING_BODY = {-0.3F, 0.15F, -0.8F, 0.3F, 0.45F, 1.0F};
	private static final float[] GLIDING_BODY = {-0.8F, -0.15F, -1.8F, 0.8F, 0.15F, 0.0F};

	/** The twelve edges of a box, as pairs of corners numbered x + 2y + 4z. */
	private static final int[] BOX_EDGE_A = {0, 2, 4, 6, 0, 1, 4, 5, 0, 1, 2, 3};
	private static final int[] BOX_EDGE_B = {1, 3, 5, 7, 2, 3, 6, 7, 4, 5, 6, 7};

	private final Screen parent;
	private final BetterPvpHitboxesConfig config = ConfigManager.get();

	/** One entry per trigger row, in the order the rows are laid out. */
	private final List<TriggerRow> triggerRows = new ArrayList<>();

	private CycleButton<Boolean> enabledButton;
	private Button keyButton;
	private CycleButton<Boolean> fillButton;
	private ValueSlider widthSlider;
	private ValueSlider distanceSlider;
	private ValueSlider fillSlider;

	/** The row on the overlay page that turns the target highlight on, beside its colour. */
	private TriggerRow targetRow;

	/** The two page buttons; only the one for the page that is not showing is ever on screen. */
	private Button triggersNav;
	private Button overlayNav;

	/** Which of the two pages is on screen. Kept across a resize, and starts on the triggers. */
	private int page = PAGE_TRIGGERS;

	private int hintY;
	private boolean hintVisible;
	private boolean dirty;

	/** The sample box drawn beside the rows, and the room it needs; hidden on a narrow window. */
	private boolean previewVisible;
	private int previewX;
	private int previewY;
	private int previewWidth;
	private int previewHeight;

	/** The strip of the panel the model and its box are drawn in, above the state buttons. */
	private int previewModelTop;
	private int previewModelBottom;

	private final Button[] previewButtons = new Button[PREVIEW_STATES];
	private int previewState = PREVIEW_COBWEB;

	/**
	 * The copy of the player the sample draws, rebuilt when the player or the world changes. It is a
	 * separate entity so the pose and the equipment shown here never touch the real player.
	 */
	private PreviewPlayer previewPlayer;
	private AbstractClientPlayer previewSource;
	private int previewAppliedState = -1;

	public BetterPvpHitboxesConfigScreen(Screen parent) {
		super(Component.translatable("betterpvphitboxes.config.title"));
		this.parent = parent;
	}

	/**
	 * One trigger's row: the switch that turns it on or off, and the button holding the colour its
	 * outline is drawn in.
	 *
	 * <p>The suppliers read straight out of the live configuration, so a reset is picked up without
	 * the row having to be told what changed.
	 */
	private record TriggerRow(CycleButton<Boolean> toggle, BooleanSupplier isOn,
			Button colorButton, IntSupplier color) {
	}

	@Override
	protected void init() {
		// init() runs again whenever the window is resized. The widget list is rebuilt for us, but
		// this one is ours, so it has to be emptied or the rows would pile up.
		this.triggerRows.clear();

		int left = (this.width - WIDGET_WIDTH) / 2;

		// Reset and Done share the bottom edge, which leaves the option rows everything between the
		// title and that bar to spread into. A taller window therefore gets roomier rows rather than
		// a taller empty patch under the last one, and whatever is left over is split above and
		// below them.
		int doneY = this.height - 30;
		int room = doneY - 6 - TOP;

		// One pixel of daylight is the floor, so two rows can never overlap even on the shortest window
		// the game allows: Minecraft picks a GUI scale that keeps it at least 240 tall, and at 240 this
		// works out to 24px rows, which is comfortably above that floor.
		int pitch = Math.max(WIDGET_HEIGHT + 1,
			Math.min(MAX_ROW_PITCH, (room - WIDGET_HEIGHT) / (ROWS - 1)));

		int stack = (ROWS - 1) * pitch + WIDGET_HEIGHT;
		int y = TOP + Math.max(0, (room - stack) / 2);

		// A live sample of the box goes in the margin beside the rows: the only way to see what the
		// width, the colour and the tint actually look like without meeting another player in one of
		// the states. It needs a margin that a narrow window does not have.
		this.previewWidth = Math.min(96, this.width - (left + WIDGET_WIDTH) - 28);
		this.previewVisible = this.previewWidth >= 64;
		this.previewX = left + WIDGET_WIDTH + 14;
		this.previewY = y;
		this.previewHeight = stack;
		this.previewModelTop = y + 4;
		this.previewModelBottom = y + stack - 4 - PREVIEW_BUTTONS_HEIGHT - 6;

		// One button per state under the sample. Clicking one re-poses the model and redraws the box
		// in that trigger's colour, so the screen shows what each state actually looks like.
		int buttonWidth = Math.max(40, this.previewWidth - 12);
		int buttonsY = this.previewModelBottom + 6;

		for (int i = 0; i < PREVIEW_STATES; i++) {
			int state = i;

			Button button = Button.builder(Component.translatable(PREVIEW_KEYS[i]),
					pressed -> this.selectPreviewState(state))
				.bounds(this.previewX + (this.previewWidth - buttonWidth) / 2,
					buttonsY + i * (PREVIEW_BUTTON_HEIGHT + PREVIEW_BUTTON_GAP),
					buttonWidth, PREVIEW_BUTTON_HEIGHT)
				.build();

			button.visible = this.previewVisible;
			button.active = this.previewState != i;
			this.previewButtons[i] = button;
			this.addRenderableWidget(button);
		}

		int rowY = y;

		this.enabledButton = this.addRenderableWidget(
			CycleButton.onOffBuilder(this.config.isEnabled())
				.create(left, rowY, TRIGGER_BUTTON_WIDTH, WIDGET_HEIGHT,
					Component.translatable("betterpvphitboxes.config.enabled"),
					(button, value) -> {
						this.config.setEnabled(value);
						HighlightTracker.invalidateCache();
						this.dirty = true;
					}));

		// The shortcut that flips the master switch sits beside it. Its label is read while the
		// screen is built, and the screen is built again when the key picker closes, so a new key
		// shows up without the button having to be told what it changed to.
		this.keyButton = this.addRenderableWidget(Button.builder(
				ToggleKeyBinding.label(),
				button -> Mc26Platform.openScreen(this.minecraft, new KeyCaptureScreen(this)))
			.bounds(left + TRIGGER_BUTTON_WIDTH + PAIR_GAP, rowY, TRIGGER_BUTTON_WIDTH, WIDGET_HEIGHT)
			.build());

		rowY += pitch;

		// The triggers, each with the colour its outline is drawn in. They are independent of
		// each other and of the master switch, so any one of them can be turned off, or recoloured,
		// without disturbing the others.
		this.triggerRows.add(this.addTriggerRow(left, rowY, KEY_COBWEB,
			this.config::isShowCobweb, this.config::setShowCobweb,
			KEY_COBWEB_COLOR, this.config::getCobwebColor, this.config::setCobwebColor));

		rowY += pitch;

		this.triggerRows.add(this.addTriggerRow(left, rowY, KEY_SWIMMING,
			this.config::isShowSwimming, this.config::setShowSwimming,
			KEY_SWIMMING_COLOR, this.config::getSwimmingColor, this.config::setSwimmingColor));

		rowY += pitch;

		this.triggerRows.add(this.addTriggerRow(left, rowY, KEY_CRAWLING,
			this.config::isShowCrawling, this.config::setShowCrawling,
			KEY_CRAWLING_COLOR, this.config::getCrawlingColor, this.config::setCrawlingColor));

		rowY += pitch;

		this.triggerRows.add(this.addTriggerRow(left, rowY, KEY_GLIDING,
			this.config::isShowGliding, this.config::setShowGliding,
			KEY_GLIDING_COLOR, this.config::getGlidingColor, this.config::setGlidingColor));

		rowY += pitch;

		// Everyone the four states did not match. It sits last because it is the fallback: what it
		// colours is whatever the rows above decided not to.
		this.triggerRows.add(this.addTriggerRow(left, rowY, KEY_WALKING,
			this.config::isShowWalking, this.config::setShowWalking,
			KEY_WALKING_COLOR, this.config::getWalkingColor, this.config::setWalkingColor));

		rowY += pitch;

		// The way across to the other page. It sits where the eighth row would be, which is exactly
		// the space the two pages were split to free up.
		this.triggersNav = this.addRenderableWidget(Button.builder(
				Component.translatable("betterpvphitboxes.config.overlayPage"),
				button -> this.setPage(PAGE_OVERLAY))
			.bounds(left, rowY, WIDGET_WIDTH, WIDGET_HEIGHT)
			.build());

		// Everything below belongs to the overlay page and starts at the top of the same stack, so
		// switching pages does not make the rows move.
		int overlayY = y;

		// Line width and draw distance share a row: they are both rendering settings, and keeping them
		// together leaves the rows that even the shortest window can hold.
		this.widthSlider = this.addRenderableWidget(new ValueSlider(
			left, overlayY, TRIGGER_BUTTON_WIDTH, WIDGET_HEIGHT,
			Component.translatable("betterpvphitboxes.config.width"),
			BetterPvpHitboxesConfig.MIN_LINE_WIDTH, BetterPvpHitboxesConfig.MAX_LINE_WIDTH,
			this.config.getLineWidth(), value -> String.format(Locale.ROOT, "%.1f", value),
			value -> {
				this.config.setLineWidth(value);
				this.dirty = true;
			}));

		this.distanceSlider = this.addRenderableWidget(new ValueSlider(
			left + TRIGGER_BUTTON_WIDTH + PAIR_GAP, overlayY, TRIGGER_BUTTON_WIDTH, WIDGET_HEIGHT,
			Component.translatable("betterpvphitboxes.config.distance"),
			BetterPvpHitboxesConfig.MIN_MAX_DISTANCE, BetterPvpHitboxesConfig.MAX_MAX_DISTANCE,
			this.config.getMaxDistance(), value -> String.format(Locale.ROOT, "%.1f", value),
			value -> {
				// Half blocks: the slider is continuous, but a box at 43.7 blocks is not a thing
				// anyone needs to express, and a whole-block step is too coarse for close work.
				this.config.setMaxDistance(Math.round(value * 2.0D) / 2.0D);
				this.dirty = true;
			}));

		overlayY += pitch;

		// Tinting the inside of the box: the switch that turns it on, and the slider deciding how
		// strong the tint is. The colour is the trigger's colour, so there is nothing more to choose.
		this.fillButton = this.addRenderableWidget(
			CycleButton.onOffBuilder(this.config.isFill())
				.create(left, overlayY, TRIGGER_BUTTON_WIDTH, WIDGET_HEIGHT,
					Component.translatable("betterpvphitboxes.config.fill"),
					(button, value) -> {
						this.config.setFill(value);
						this.syncFillSlider();
						this.dirty = true;
					}));

		this.fillSlider = this.addRenderableWidget(new ValueSlider(
			left + TRIGGER_BUTTON_WIDTH + PAIR_GAP, overlayY, TRIGGER_BUTTON_WIDTH, WIDGET_HEIGHT,
			Component.translatable("betterpvphitboxes.config.fillOpacity"),
			BetterPvpHitboxesConfig.MIN_FILL_OPACITY, BetterPvpHitboxesConfig.MAX_FILL_OPACITY,
			this.config.getFillOpacity(), value -> String.format(Locale.ROOT, "%.0f%%", value * 100.0D),
			value -> {
				this.config.setFillOpacity(value);
				this.dirty = true;
			}));

		// With the tint switched off the slider would do nothing, so it is greyed out until it does.
		this.syncFillSlider();

		overlayY += pitch;

		// The target highlight: a switch, and the colour the box under the crosshair is drawn in. The
		// colour belongs to all five triggers rather than to any one of them, so it is not a trigger
		// row even though it is laid out like one.
		this.targetRow = this.addTriggerRow(left, overlayY, KEY_TARGET,
			this.config::isHighlightTarget, this.config::setHighlightTarget,
			KEY_TARGET_COLOR, this.config::getTargetColor, this.config::setTargetColor);

		overlayY += pitch;

		this.overlayNav = this.addRenderableWidget(Button.builder(
				Component.translatable("betterpvphitboxes.config.triggersPage"),
				button -> this.setPage(PAGE_TRIGGERS))
			.bounds(left, overlayY, WIDGET_WIDTH, WIDGET_HEIGHT)
			.build());

		this.applyPage();

		// The hint is only worth drawing when the rows stop clear of it, and never when the preview
		// panel is standing in the same space; on a short window the space is better spent on the rows.
		this.hintY = doneY - 12;
		this.hintVisible = !this.previewVisible && rowY + WIDGET_HEIGHT + 4 <= this.hintY;

		int barWidth = (WIDGET_WIDTH - PAIR_GAP) / 2;

		this.addRenderableWidget(Button.builder(
				Component.translatable("betterpvphitboxes.config.reset"),
				button -> this.resetToDefaults())
			.bounds(left, doneY, barWidth, WIDGET_HEIGHT)
			.build());

		this.addRenderableWidget(Button.builder(
				Component.translatable("betterpvphitboxes.config.done"),
				button -> this.onClose())
			.bounds(left + barWidth + PAIR_GAP, doneY, barWidth, WIDGET_HEIGHT)
			.build());
	}

	/**
	 * Adds one row of the trigger kind: a switch on the left, the button for its colour on the right.
	 * The row it returns is the caller's to keep - the five triggers go into a list so a reset can
	 * walk them, and the target highlight row is held on its own because it lives on the other page.
	 *
	 * @param toggleKey language key naming the switch
	 * @param isOn      reads the switch out of the live configuration
	 * @param setOn     writes the switch into the live configuration
	 * @param colorKey  language key naming the colour, which becomes the picker's title
	 * @param color     reads the colour out of the live configuration
	 * @param setColor  writes the colour into the live configuration
	 * @return the row, so the caller can show, hide and refresh it
	 */
	private TriggerRow addTriggerRow(int left, int y, String toggleKey, BooleanSupplier isOn, Consumer<Boolean> setOn,
			String colorKey, IntSupplier color, IntConsumer setColor) {
		CycleButton<Boolean> toggle = this.addRenderableWidget(
			CycleButton.onOffBuilder(isOn.getAsBoolean())
				.create(left, y, TRIGGER_BUTTON_WIDTH, WIDGET_HEIGHT,
					Component.translatable(toggleKey),
					(button, value) -> {
						setOn.accept(value);
						HighlightTracker.invalidateCache();
						this.dirty = true;
					}));

		// The colour is written into the live config as it is picked; this screen is rebuilt when the
		// picker closes, so the button picks the new name up by itself.
		Button colorButton = this.addRenderableWidget(Button.builder(
				ColorPalette.nameFor(color.getAsInt()),
				button -> this.openColorPicker(colorKey, color.getAsInt(), setColor))
			.bounds(left + TRIGGER_BUTTON_WIDTH + PAIR_GAP, y, TRIGGER_BUTTON_WIDTH, WIDGET_HEIGHT)
			.build());

		return new TriggerRow(toggle, isOn, colorButton, color);
	}

	/**
	 * Shows the widgets of one page and hides the other's. Every widget of both pages is built, so a
	 * page change is a handful of booleans rather than a rebuild - and a resize keeps the page the
	 * user was on.
	 */
	private void setPage(int page) {
		this.page = page;
		this.applyPage();
	}

	private void applyPage() {
		boolean triggers = this.page == PAGE_TRIGGERS;

		this.enabledButton.visible = triggers;
		this.keyButton.visible = triggers;
		this.triggersNav.visible = triggers;

		for (TriggerRow row : this.triggerRows) {
			row.toggle().visible = triggers;
			row.colorButton().visible = triggers;
		}

		this.triggersNav.setMessage(Component.translatable("betterpvphitboxes.config.overlayPage"));
		this.overlayNav.setMessage(Component.translatable("betterpvphitboxes.config.triggersPage"));

		this.widthSlider.visible = !triggers;
		this.distanceSlider.visible = !triggers;
		this.fillButton.visible = !triggers;
		this.fillSlider.visible = !triggers;
		this.overlayNav.visible = !triggers;

		this.targetRow.toggle().visible = !triggers;
		this.targetRow.colorButton().visible = !triggers;
	}

	/**
	 * Opens the wheel for one of the colours.
	 *
	 * @param key     language key naming the colour being edited
	 * @param current the colour the picker opens on
	 * @param apply   writes the colour the user picks into the live config
	 */
	private void openColorPicker(String key, int current, IntConsumer apply) {
		Mc26Platform.openScreen(this.minecraft, new HitboxColorScreen(this, Component.translatable(key), current, apply));
	}

	/** Points the tint slider at the live value, and greys it out while the tint is switched off. */
	private void syncFillSlider() {
		this.fillSlider.syncFromConfig(this.config.getFillOpacity());
		this.fillSlider.active = this.config.isFill();
	}

	private void resetToDefaults() {
		this.config.resetToDefaults();
		HighlightTracker.invalidateCache();

		this.enabledButton.setValue(this.config.isEnabled());
		this.widthSlider.syncFromConfig(this.config.getLineWidth());
		this.distanceSlider.syncFromConfig(this.config.getMaxDistance());
		this.fillButton.setValue(this.config.isFill());
		this.syncFillSlider();

		for (TriggerRow row : this.triggerRows) {
			refresh(row);
		}

		refresh(this.targetRow);

		this.dirty = false;
		ConfigManager.save();
	}

	/** Points one row's switch and colour button at the live configuration. */
	private static void refresh(TriggerRow row) {
		row.toggle().setValue(row.isOn().getAsBoolean());
		row.colorButton().setMessage(ColorPalette.nameFor(row.color().getAsInt()));
	}

	@Override
	public void extractBackground(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
		super.extractBackground(context, mouseX, mouseY, delta);

		// The panel goes down with the background so the buttons sit on top of it rather than being
		// dimmed by it. Dark and translucent, like a tooltip, so a light colour still reads.
		if (this.previewVisible) {
			context.fill(this.previewX, this.previewY,
				this.previewX + this.previewWidth, this.previewY + this.previewHeight, 0x90000000);
		}
	}

	@Override
	public void extractRenderState(GuiGraphicsExtractor context, int mouseX, int mouseY, float delta) {
		super.extractRenderState(context, mouseX, mouseY, delta);

		// A new stratum, so everything drawn below lands on top of the widgets the superclass just
		// submitted rather than being sorted behind them.
		context.nextStratum();

		context.centeredText(this.font, this.title, this.width / 2, 16, 0xFFFFFFFF);

		this.drawPreview(context, mouseX, mouseY);

		if (this.hintVisible) {
			context.centeredText(this.font,
				Component.translatable("betterpvphitboxes.config.hint"), this.width / 2, this.hintY, 0xFFA0A0A0);
		}

		for (TriggerRow row : this.triggerRows) {
			drawSwatch(context, row.colorButton(), row.color().getAsInt());
		}

		drawSwatch(context, this.targetRow.colorButton(), this.targetRow.color().getAsInt());
	}

	/** Paints the colour a button currently stands for onto its right hand end. */
	private static void drawSwatch(GuiGraphicsExtractor context, Button button, int rgb) {
		// A row on the page that is not showing is still built, and a swatch has no visibility of its
		// own, so it would otherwise be painted where the button is not.
		if (!button.visible) {
			return;
		}

		int x = button.getX() + button.getWidth() - SWATCH_SIZE - 6;
		int y = button.getY() + (button.getHeight() - SWATCH_SIZE) / 2;

		// An opaque border, so a dark colour still stands out against a dark button face.
		context.fill(x - 1, y - 1, x + SWATCH_SIZE + 1, y + SWATCH_SIZE + 1, 0xFF000000);
		context.fill(x, y, x + SWATCH_SIZE, y + SWATCH_SIZE, 0xFF000000 | (rgb & 0xFFFFFF));
	}

	/**
	 * Draws the sample beside the rows: the player's own skin, without armour or held items, put into
	 * the pose of whichever state its button selects and framed by a box in that trigger's live
	 * colour and width.
	 *
	 * <p>The model is the game's own, in the game's own pose: a standing player for the cobweb, and
	 * for the other three the lean and the glide the renderer blends in from the pose the copy is
	 * given. Nothing is rolled or flattened; a lying player is seen from the side and a little from
	 * above, so the body reads as the body it is and the cursor turns it on the spot.
	 *
	 * <p>The box is the shape the outline draws in the world, at the model's own scale, and is
	 * projected with the same view as the model, so it sits around the feet where the game puts it:
	 * under the middle of a swimmer or crawler, whose model is shifted over it, and behind the feet
	 * of a glider, whose model the game only rotates about that point. Outside a world there is no
	 * player to copy - the sample is that player's own skin, and the game has not loaded one yet -
	 * so the box and its web are drawn on their own until there is someone to stand in them.
	 */
	private void drawPreview(GuiGraphicsExtractor context, int mouseX, int mouseY) {
		if (!this.previewVisible) {
			return;
		}

		int rgb = this.previewColour(this.previewState);
		int border = Math.max(1, Math.min(6, (int) Math.round(this.config.getLineWidth())));
		Player model = this.previewModel();

		if (this.previewState == PREVIEW_WALKING) {
			// The same standing figure as the cobweb, without the web: this is the box on a player
			// who is doing nothing in particular.
			this.drawStandingPreview(context, model, mouseX, mouseY, rgb, border, false);
		} else if (this.previewState == PREVIEW_COBWEB) {
			this.drawStandingPreview(context, model, mouseX, mouseY, rgb, border, true);
		} else {
			// The sample's own outline never gets heavier than three pixels, or a wide setting would
			// swallow a lying body that is all of twenty pixels long.
			this.drawLyingPreview(context, model, mouseX, rgb, Math.min(border, 3));
		}
	}

	/**
	 * The sample standing up, box at their feet - and, for the cobweb state, web around them.
	 *
	 * @param inWeb whether to draw the cobweb the state is about
	 */
	private void drawStandingPreview(GuiGraphicsExtractor context, Player model, int mouseX, int mouseY,
			int rgb, int border, boolean inWeb) {
		int x = this.previewX;
		int width = this.previewWidth;
		int top = this.previewModelTop;
		int bottom = this.previewModelBottom;

		// The sample is framed the way the game frames a cobweb: one block wide and two tall, which
		// is the space a player standing in a web fills. The web is drawn in blocks, so the panel is
		// fitted to the block rather than to the player's own 1.8 and the model is then drawn at
		// that same scale - as large as the panel allows, which is the point of the sample.
		float scale = Math.min((width - 2) / 1.0F, (bottom - top) / 2.0F);
		int size = Math.max(6, Math.round(scale));

		int originX = x + width / 2;
		int boxWidth = Math.max(6, Math.round(0.6F * scale));
		int boxHeight = Math.max(6, Math.round(1.8F * scale));
		int boxX = originX - boxWidth / 2;
		int boxY = bottom - 1 - boxHeight;
		int originY = boxY + boxHeight;

		// The web reaches a shade past the top of the panel, so the sample is clipped to its own
		// strip; without this the top strands would draw over the title and the rows.
		context.enableScissor(this.previewX, top, this.previewX + width, bottom);

		// A player in a cobweb has two blocks of it around them. It is the real thing - the game's
		// own cobweb texture - drawn in two halves: the whole of it behind the player, and the
		// blocks in front of them as well, so the strands run across their body the way they do
		// in the game. The strands in front are faint, and faintest over the head, so the player's
		// own skin - and their face - still read at this size.
		//
		// The web is drawn even when there is no player to stand in it: outside a world the sample
		// still shows the state's box, and a web around an empty box says what the box is for.
		if (inWeb) {
			PreviewWeb.drawBehind(context, originX, originY, size);
		}

		// The tint next, so the model stands in front of it and the outline is drawn over its edge,
		// the way the renderer layers them in the world.
		if (this.config.isFill()) {
			int alpha = ((int) Math.round(this.config.getFillOpacity() * 255.0D) & 0xFF) << 24;
			context.fill(boxX + border, boxY + border, boxX + boxWidth - border, boxY + boxHeight - border,
				alpha | rgb);
		}

		if (model != null) {
			float centreX = boxX + boxWidth / 2.0F;
			float centreY = boxY + boxHeight / 2.0F;

			// Vanilla's turn is tuned for the inventory's small preview; the cursor here is usually
			// much further away, so the offset is compressed and capped to keep the face in view.
			float followX = Math.max(-26.0F, Math.min(26.0F, (mouseX - centreX) * 0.2F));
			float followY = Math.max(-20.0F, Math.min(20.0F, (mouseY - centreY) * 0.2F));
			float yaw = (float) Math.atan(-followX / 40.0F);
			float pitch = (float) Math.atan(-followY / 40.0F);

			// The rectangle is the area the model is culled against - and, on the immediate path,
			// scissored to - so it has to be generous enough to hold a whole player.
			int halfWidth = (width - 12) / 2 + 6;
			PreviewView view = new PreviewView(180.0F + yaw * 20.0F, -pitch * 20.0F, pitch * 20.0F,
				0.0F, originY - (top + bottom) / 2.0F);

			PreviewRenderer.draw(context, model, originX - halfWidth, top, originX + halfWidth, bottom,
				size, view);

			// The near half of the web, across the player.
			if (inWeb) {
				PreviewWeb.drawInFront(context, originX, originY, size);
			}
		}

		int argb = 0xFF000000 | rgb;
		context.fill(boxX, boxY, boxX + boxWidth, boxY + border, argb);
		context.fill(boxX, boxY + boxHeight - border, boxX + boxWidth, boxY + boxHeight, argb);
		context.fill(boxX, boxY + border, boxX + border, boxY + boxHeight - border, argb);
		context.fill(boxX + boxWidth - border, boxY + border, boxX + boxWidth, boxY + boxHeight - border, argb);

		context.disableScissor();
	}

	/** The sample lying down, seen from the side, inside a box drawn as the cube it is. */
	private void drawLyingPreview(GuiGraphicsExtractor context, Player model, int mouseX, int rgb, int border) {
		int x = this.previewX;
		int width = this.previewWidth;
		int top = this.previewModelTop;
		int bottom = this.previewModelBottom;
		int centreX = x + width / 2;
		int centreY = (top + bottom) / 2;

		// The cursor turns the body on the spot rather than rolling the picture, which shows the
		// pose from another angle instead of squashing it.
		float swing = Math.max(-LYING_SWING, Math.min(LYING_SWING, (mouseX - centreX) * 0.6F));
		float yaw = LYING_YAW + swing;
		float[] body = this.previewState == PREVIEW_GLIDING ? GLIDING_BODY : SWIMMING_BODY;

		Quaternionf rotation = new PreviewView(LYING_YAW, 0.0F, LYING_PITCH, 0.0F, 0.0F).rotation();

		// The scale is fitted once, at the angle the sample rests at, so the body cannot breathe in
		// and out while the cursor turns it. The origin is re-centred every frame, so it cannot
		// leave the panel either.
		float[] atRest = extents(rotation, LYING_YAW, body);
		float scale = Math.min((width - 10) / (atRest[1] - atRest[0]),
			(bottom - top - 10) / (atRest[3] - atRest[2]));
		int size = Math.max(8, Math.round(scale));

		float[] shaped = extents(rotation, yaw, body);
		float originX = centreX - scale * (shaped[0] + shaped[1]) / 2.0F;
		float originY = centreY - scale * (shaped[2] + shaped[3]) / 2.0F;

		float[] box = projectBox(rotation, yaw, scale, originX, originY,
			-LYING_BOX, 0.0F, -LYING_BOX, LYING_BOX, LYING_BOX_HEIGHT, LYING_BOX);

		if (this.config.isFill()) {
			int alpha = ((int) Math.round(this.config.getFillOpacity() * 255.0D) & 0xFF) << 24;

			fillBox(context, box, alpha | rgb, top, bottom);
		}

		if (model != null) {
			PreviewView view = new PreviewView(yaw, 0.0F, LYING_PITCH,
				originX - (x + width / 2.0F), originY - (top + bottom) / 2.0F);

			PreviewRenderer.draw(context, model, x, top, x + width, bottom, size, view);
		}

		outlineBox(context, box, 0xFF000000 | rgb, border);
	}

	/**
	 * The pixels a lying sample covers: the body itself, plus the box, so the two can be framed
	 * together.
	 *
	 * @return {left, right, top, bottom} in pixels from the player's feet, y down
	 */
	private static float[] extents(Quaternionf rotation, float yaw, float[] body) {
		float[] bounds = {Float.MAX_VALUE, -Float.MAX_VALUE, Float.MAX_VALUE, -Float.MAX_VALUE};

		grow(bounds, rotation, yaw, body[0], body[1], body[2], body[3], body[4], body[5]);
		grow(bounds, rotation, yaw, -LYING_BOX, 0.0F, -LYING_BOX,
			LYING_BOX, LYING_BOX_HEIGHT, LYING_BOX);

		return bounds;
	}

	/** Folds the eight corners of one box into a growing set of bounds. */
	private static void grow(float[] bounds, Quaternionf rotation, float yaw,
			float x0, float y0, float z0, float x1, float y1, float z1) {
		Vector3f point = new Vector3f();

		for (int corner = 0; corner < 8; corner++) {
			PreviewView.project(rotation, yaw,
				(corner & 1) == 0 ? x0 : x1,
				(corner & 2) == 0 ? y0 : y1,
				(corner & 4) == 0 ? z0 : z1,
				point);

			bounds[0] = Math.min(bounds[0], point.x);
			bounds[1] = Math.max(bounds[1], point.x);
			bounds[2] = Math.min(bounds[2], point.y);
			bounds[3] = Math.max(bounds[3], point.y);
		}
	}

	/** Projects a box in the player's frame to the screen, corners numbered x + 2y + 4z. */
	private static float[] projectBox(Quaternionf rotation, float yaw, float scale, float originX,
			float originY, float x0, float y0, float z0, float x1, float y1, float z1) {
		float[] corners = new float[16];
		Vector3f point = new Vector3f();

		for (int corner = 0; corner < 8; corner++) {
			PreviewView.project(rotation, yaw,
				(corner & 1) == 0 ? x0 : x1,
				(corner & 2) == 0 ? y0 : y1,
				(corner & 4) == 0 ? z0 : z1,
				point);

			corners[corner * 2] = originX + scale * point.x;
			corners[corner * 2 + 1] = originY + scale * point.y;
		}

		return corners;
	}

	/**
	 * Paints the cube's shadow: the part of every row of pixels that lies between the leftmost and
	 * rightmost edge crossing. It is the same translucent tint the renderer paints in the world.
	 */
	private static void fillBox(GuiGraphicsExtractor context, float[] corners, int color, int top, int bottom) {
		float highest = Float.MAX_VALUE;
		float lowest = -Float.MAX_VALUE;

		for (int corner = 0; corner < 8; corner++) {
			highest = Math.min(highest, corners[corner * 2 + 1]);
			lowest = Math.max(lowest, corners[corner * 2 + 1]);
		}

		int from = Math.max(top, (int) Math.ceil(highest));
		int to = Math.min(bottom - 1, (int) Math.floor(lowest));

		for (int y = from; y <= to; y++) {
			float middle = y + 0.5F;
			float left = Float.MAX_VALUE;
			float right = -Float.MAX_VALUE;

			for (int edge = 0; edge < BOX_EDGE_A.length; edge++) {
				int a = BOX_EDGE_A[edge] * 2;
				int b = BOX_EDGE_B[edge] * 2;
				float ay = corners[a + 1];
				float by = corners[b + 1];

				if ((ay <= middle) == (by <= middle)) {
					continue;
				}

				float crossing = corners[a] + (middle - ay) / (by - ay) * (corners[b] - corners[a]);
				left = Math.min(left, crossing);
				right = Math.max(right, crossing);
			}

			if (left < right) {
				context.fill((int) Math.ceil(left), y, (int) Math.floor(right) + 1, y + 1, color);
			}
		}
	}

	/** Draws all twelve edges, so the box reads as a cube rather than a silhouette. */
	private static void outlineBox(GuiGraphicsExtractor context, float[] corners, int color, int border) {
		int radius = Math.max(0, (border - 1) / 2);

		for (int edge = 0; edge < BOX_EDGE_A.length; edge++) {
			int a = BOX_EDGE_A[edge] * 2;
			int b = BOX_EDGE_B[edge] * 2;

			line(context, corners[a], corners[a + 1], corners[b], corners[b + 1], color, radius);
		}
	}

	/** A straight line of one pixel squares; the GUI has no line primitive of its own. */
	private static void line(GuiGraphicsExtractor context, float x0, float y0, float x1, float y1, int color,
			int radius) {
		int steps = (int) Math.max(Math.abs(x1 - x0), Math.abs(y1 - y0));

		if (steps < 1) {
			context.fill(Math.round(x0) - radius, Math.round(y0) - radius,
				Math.round(x0) + radius + 1, Math.round(y0) + radius + 1, color);
			return;
		}

		for (int step = 0; step <= steps; step++) {
			float t = step / (float) steps;
			int px = Math.round(x0 + (x1 - x0) * t);
			int py = Math.round(y0 + (y1 - y0) * t);

			context.fill(px - radius, py - radius, px + radius + 1, py + radius + 1, color);
		}
	}

	/**
	 * @return the copy of the player the sample draws, or {@code null} outside a world; it is created
	 *         once and re-posed only when the selected state changes
	 */
	private Player previewModel() {
		Minecraft client = this.minecraft;

		if (client == null || client.level == null || client.player == null) {
			this.previewPlayer = null;
			this.previewSource = null;
			return null;
		}

		if (this.previewPlayer == null || this.previewSource != client.player) {
			this.previewPlayer = new PreviewPlayerGlide(client.level, client.player);
			this.previewSource = client.player;
			this.previewAppliedState = -1;
		}

		if (this.previewAppliedState != this.previewState) {
			applyPreviewState(this.previewPlayer, this.previewState);
			this.previewAppliedState = this.previewState;
		}

		return this.previewPlayer;
	}

	/**
	 * Puts the sample player into the pose and equipment of one state.
	 *
	 * <p>Nothing is ever equipped except the elytra: the sample wears no armour and holds nothing, so
	 * what shows is the skin alone. The elytra is the one exception because it is what makes the
	 * gliding pose read as gliding.
	 */
	private static void applyPreviewState(Player player, int state) {
		Pose pose = switch (state) {
			case PREVIEW_CRAWLING, PREVIEW_SWIMMING -> Pose.SWIMMING;
			case PREVIEW_GLIDING -> HighlightTracker.glidePose();
			default -> Pose.STANDING;
		};

		player.setPose(pose);
		player.setItemSlot(EquipmentSlot.CHEST,
			state == PREVIEW_GLIDING ? new ItemStack(Items.ELYTRA) : ItemStack.EMPTY);
	}

	/** Switches the sample to one state; the button for it is greyed out while it is showing. */
	private void selectPreviewState(int state) {
		this.previewState = state;

		for (int i = 0; i < PREVIEW_STATES; i++) {
			this.previewButtons[i].active = i != state;
		}
	}

	/** @return the colour of the trigger whose state the sample is showing. */
	private int previewColour(int state) {
		return switch (state) {
			case PREVIEW_CRAWLING -> this.config.getCrawlingColor();
			case PREVIEW_SWIMMING -> this.config.getSwimmingColor();
			case PREVIEW_GLIDING -> this.config.getGlidingColor();
			case PREVIEW_WALKING -> this.config.getWalkingColor();
			default -> this.config.getCobwebColor();
		};
	}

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

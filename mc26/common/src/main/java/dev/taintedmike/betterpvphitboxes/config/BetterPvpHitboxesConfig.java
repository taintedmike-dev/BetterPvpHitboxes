package dev.taintedmike.betterpvphitboxes.config;

import java.util.Locale;

/**
 * Plain data holder for the mod settings.
 *
 * <p>Every setter clamps its input, so it is impossible for this object to end up in an invalid
 * state even if a hand edited or corrupt configuration file is loaded.
 *
 * <p>Deliberately free of any Minecraft type, so the 26.x build and the 1.21.x builds can share the
 * same logic.
 */
public final class BetterPvpHitboxesConfig {
	public static final boolean DEFAULT_ENABLED = true;
	public static final boolean DEFAULT_SHOW_COBWEB = true;
	public static final boolean DEFAULT_SHOW_SWIMMING = true;
	public static final boolean DEFAULT_SHOW_CRAWLING = true;
	public static final boolean DEFAULT_SHOW_GLIDING = true;

	/**
	 * Outlining every other player who is not in one of the four states is off by default: the mod
	 * is about the boxes that are hard to guess, and an upgrade should look like it did before this
	 * switch existed.
	 */
	public static final boolean DEFAULT_SHOW_WALKING = false;

	public static final int DEFAULT_COBWEB_COLOR = 0xFFFFFF;
	public static final int DEFAULT_SWIMMING_COLOR = 0xFFFFFF;
	public static final int DEFAULT_CRAWLING_COLOR = 0xFFFFFF;
	public static final int DEFAULT_GLIDING_COLOR = 0xFFFFFF;
	public static final int DEFAULT_WALKING_COLOR = 0xFFFFFF;

	/**
	 * Recolouring the box under the crosshair is off by default, for the same reason: it tells you
	 * something the outline alone does not, so it is a choice rather than an upgrade.
	 */
	public static final boolean DEFAULT_HIGHLIGHT_TARGET = false;

	/** Red, the one colour a box that says "this is the player you are pointing at" is read as. */
	public static final int DEFAULT_TARGET_COLOR = 0xFF3B30;

	/**
	 * The width the outline is drawn at to start with. It is the thinnest the setting goes, which
	 * is what a box that is meant to be read rather than looked at wants.
	 */
	public static final double DEFAULT_LINE_WIDTH = 1.0D;

	/**
	 * Tinting the inside of the box is off by default, so an upgrade keeps exactly the look it had
	 * when only the outline was drawn.
	 */
	public static final boolean DEFAULT_FILL = false;

	/** How strong the tint starts out, as a fraction of full opacity. */
	public static final double DEFAULT_FILL_OPACITY = 0.35D;

	/**
	 * Boxes are drawn for players up to this many blocks away. It starts at the top of the range,
	 * which is far past the point where a box would be visible on screen, so the look after an
	 * upgrade is unchanged.
	 */
	public static final double DEFAULT_MAX_DISTANCE = 64.0D;

	/** Inclusive range one colour channel of a stored {@code 0xRRGGBB} colour stays inside. */
	public static final int MIN_CHANNEL = 0;
	public static final int MAX_CHANNEL = 255;

	public static final double MIN_LINE_WIDTH = 1.0D;
	public static final double MAX_LINE_WIDTH = 5.0D;

	/** Draw distance, in blocks. One block is melee range; there is no reason to forbid it. */
	public static final double MIN_MAX_DISTANCE = 1.0D;
	public static final double MAX_MAX_DISTANCE = 64.0D;

	/**
	 * The tint always stays see-through: below {@link #MIN_FILL_OPACITY} it would be invisible, and
	 * at full opacity it would hide the player, which is the opposite of the point of an overlay.
	 */
	public static final double MIN_FILL_OPACITY = 0.05D;
	public static final double MAX_FILL_OPACITY = 0.9D;

	/** Largest legal {@code 0xRRGGBB} colour. */
	public static final int MAX_COLOR = 0xFFFFFF;

	private boolean enabled = DEFAULT_ENABLED;
	private boolean showCobweb = DEFAULT_SHOW_COBWEB;
	private boolean showSwimming = DEFAULT_SHOW_SWIMMING;
	private boolean showCrawling = DEFAULT_SHOW_CRAWLING;
	private boolean showGliding = DEFAULT_SHOW_GLIDING;
	private boolean showWalking = DEFAULT_SHOW_WALKING;
	private int cobwebColor = DEFAULT_COBWEB_COLOR;
	private int swimmingColor = DEFAULT_SWIMMING_COLOR;
	private int crawlingColor = DEFAULT_CRAWLING_COLOR;
	private int glidingColor = DEFAULT_GLIDING_COLOR;
	private int walkingColor = DEFAULT_WALKING_COLOR;
	private boolean highlightTarget = DEFAULT_HIGHLIGHT_TARGET;
	private int targetColor = DEFAULT_TARGET_COLOR;
	private double lineWidth = DEFAULT_LINE_WIDTH;
	private double maxDistance = DEFAULT_MAX_DISTANCE;
	private boolean fill = DEFAULT_FILL;
	private double fillOpacity = DEFAULT_FILL_OPACITY;

	public boolean isEnabled() {
		return this.enabled;
	}

	public void setEnabled(boolean enabled) {
		this.enabled = enabled;
	}

	public boolean isShowCobweb() {
		return this.showCobweb;
	}

	public void setShowCobweb(boolean showCobweb) {
		this.showCobweb = showCobweb;
	}

	public boolean isShowSwimming() {
		return this.showSwimming;
	}

	public void setShowSwimming(boolean showSwimming) {
		this.showSwimming = showSwimming;
	}

	public boolean isShowCrawling() {
		return this.showCrawling;
	}

	public void setShowCrawling(boolean showCrawling) {
		this.showCrawling = showCrawling;
	}

	public boolean isShowGliding() {
		return this.showGliding;
	}

	public void setShowGliding(boolean showGliding) {
		this.showGliding = showGliding;
	}

	/**
	 * @return {@code true} while every other player gets a box, not only those in one of the four
	 *         states - the states still win, so their own switch and colour decide when they match
	 */
	public boolean isShowWalking() {
		return this.showWalking;
	}

	public void setShowWalking(boolean showWalking) {
		this.showWalking = showWalking;
	}

	/** @return {@code true} while the box of the player under the crosshair is drawn in the target colour. */
	public boolean isHighlightTarget() {
		return this.highlightTarget;
	}

	public void setHighlightTarget(boolean highlightTarget) {
		this.highlightTarget = highlightTarget;
	}

	public int getCobwebColor() {
		return this.cobwebColor;
	}

	public void setCobwebColor(int cobwebColor) {
		this.cobwebColor = clampColor(cobwebColor, DEFAULT_COBWEB_COLOR);
	}

	public int getSwimmingColor() {
		return this.swimmingColor;
	}

	public void setSwimmingColor(int swimmingColor) {
		this.swimmingColor = clampColor(swimmingColor, DEFAULT_SWIMMING_COLOR);
	}

	public int getCrawlingColor() {
		return this.crawlingColor;
	}

	public void setCrawlingColor(int crawlingColor) {
		this.crawlingColor = clampColor(crawlingColor, DEFAULT_CRAWLING_COLOR);
	}

	public int getGlidingColor() {
		return this.glidingColor;
	}

	public void setGlidingColor(int glidingColor) {
		this.glidingColor = clampColor(glidingColor, DEFAULT_GLIDING_COLOR);
	}

	public int getWalkingColor() {
		return this.walkingColor;
	}

	public void setWalkingColor(int walkingColor) {
		this.walkingColor = clampColor(walkingColor, DEFAULT_WALKING_COLOR);
	}

	public int getTargetColor() {
		return this.targetColor;
	}

	public void setTargetColor(int targetColor) {
		this.targetColor = clampColor(targetColor, DEFAULT_TARGET_COLOR);
	}

	public double getLineWidth() {
		return this.lineWidth;
	}

	public void setLineWidth(double lineWidth) {
		this.lineWidth = clamp(lineWidth, MIN_LINE_WIDTH, MAX_LINE_WIDTH, DEFAULT_LINE_WIDTH);
	}

	/** @return how far away, in blocks, a player can be and still get a box. */
	public double getMaxDistance() {
		return this.maxDistance;
	}

	public void setMaxDistance(double maxDistance) {
		this.maxDistance = clamp(maxDistance, MIN_MAX_DISTANCE, MAX_MAX_DISTANCE, DEFAULT_MAX_DISTANCE);
	}

	/** @return {@code true} while the inside of a highlighted box is tinted as well as outlined. */
	public boolean isFill() {
		return this.fill;
	}

	public void setFill(boolean fill) {
		this.fill = fill;
	}

	/** @return how strong that tint is, as a fraction of full opacity. */
	public double getFillOpacity() {
		return this.fillOpacity;
	}

	public void setFillOpacity(double fillOpacity) {
		this.fillOpacity = clamp(fillOpacity, MIN_FILL_OPACITY, MAX_FILL_OPACITY, DEFAULT_FILL_OPACITY);
	}

	public void resetToDefaults() {
		this.enabled = DEFAULT_ENABLED;
		this.showCobweb = DEFAULT_SHOW_COBWEB;
		this.showSwimming = DEFAULT_SHOW_SWIMMING;
		this.showCrawling = DEFAULT_SHOW_CRAWLING;
		this.showGliding = DEFAULT_SHOW_GLIDING;
		this.showWalking = DEFAULT_SHOW_WALKING;
		this.cobwebColor = DEFAULT_COBWEB_COLOR;
		this.swimmingColor = DEFAULT_SWIMMING_COLOR;
		this.crawlingColor = DEFAULT_CRAWLING_COLOR;
		this.glidingColor = DEFAULT_GLIDING_COLOR;
		this.walkingColor = DEFAULT_WALKING_COLOR;
		this.highlightTarget = DEFAULT_HIGHLIGHT_TARGET;
		this.targetColor = DEFAULT_TARGET_COLOR;
		this.lineWidth = DEFAULT_LINE_WIDTH;
		this.maxDistance = DEFAULT_MAX_DISTANCE;
		this.fill = DEFAULT_FILL;
		this.fillOpacity = DEFAULT_FILL_OPACITY;
	}

	/**
	 * Forces every field back into its legal range. Called after loading so that a malformed or hand
	 * edited file can never produce an illegal colour or line width.
	 */
	public void sanitize() {
		this.cobwebColor = clampColor(this.cobwebColor, DEFAULT_COBWEB_COLOR);
		this.swimmingColor = clampColor(this.swimmingColor, DEFAULT_SWIMMING_COLOR);
		this.crawlingColor = clampColor(this.crawlingColor, DEFAULT_CRAWLING_COLOR);
		this.glidingColor = clampColor(this.glidingColor, DEFAULT_GLIDING_COLOR);
		this.walkingColor = clampColor(this.walkingColor, DEFAULT_WALKING_COLOR);
		this.targetColor = clampColor(this.targetColor, DEFAULT_TARGET_COLOR);
		this.lineWidth = clamp(this.lineWidth, MIN_LINE_WIDTH, MAX_LINE_WIDTH, DEFAULT_LINE_WIDTH);
		this.maxDistance = clamp(this.maxDistance, MIN_MAX_DISTANCE, MAX_MAX_DISTANCE, DEFAULT_MAX_DISTANCE);
		this.fillOpacity = clamp(this.fillOpacity, MIN_FILL_OPACITY, MAX_FILL_OPACITY, DEFAULT_FILL_OPACITY);
	}

	/**
	 * @param value    a candidate {@code 0xRRGGBB} colour
	 * @param fallback value used when nothing legal was given
	 * @return {@code value} when it is a legal colour, otherwise {@code fallback}
	 */
	public static int clampColor(int value, int fallback) {
		if (value < 0 || value > MAX_COLOR) {
			return fallback;
		}

		return value;
	}

	/** @return {@code rgb} written the way the configuration file stores it, as {@code #RRGGBB}. */
	public static String toHex(int rgb) {
		return String.format(Locale.ROOT, "#%06X", rgb & MAX_COLOR);
	}

	/**
	 * @param value    the raw value, possibly {@code NaN} or infinite
	 * @param fallback value used when {@code value} is not a finite number
	 * @return {@code value} clamped into [{@code min}, {@code max}]
	 */
	public static double clamp(double value, double min, double max, double fallback) {
		if (Double.isNaN(value) || Double.isInfinite(value)) {
			return fallback;
		}

		if (value < min) {
			return min;
		}

		if (value > max) {
			return max;
		}

		return value;
	}
}

package dev.taintedmike.betterpvphitboxes.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.JsonParser;
import dev.taintedmike.betterpvphitboxes.BetterPvpHitboxesMod;
import net.fabricmc.loader.api.FabricLoader;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;

/**
 * Loads and stores {@link BetterPvpHitboxesConfig} as JSON inside the Fabric config directory
 * ({@code .minecraft/config/betterpvphitboxes.json}).
 *
 * <p>Reading is deliberately defensive: a missing file, invalid JSON, a non-object root or
 * individual fields of the wrong type all fall back to the default value instead of throwing.
 * A key that is simply absent - a file written by an older version of the mod, before colours
 * were split per trigger - falls back to the legacy colour handling below, so an upgrade keeps
 * whatever look it had.
 *
 * <p>Writing goes through a temporary file and a move, so a crash mid-write cannot leave a
 * half-written configuration behind.
 */
public final class ConfigManager {
	private static final Gson GSON = new GsonBuilder()
		.setPrettyPrinting()
		.disableHtmlEscaping()
		.create();

	private static final String FILE_NAME = "betterpvphitboxes.json";
	private static final String KEY_ENABLED = "enabled";
	private static final String KEY_SHOW_COBWEB = "showCobweb";
	private static final String KEY_SHOW_SWIMMING = "showSwimming";
	private static final String KEY_SHOW_CRAWLING = "showCrawling";
	private static final String KEY_SHOW_GLIDING = "showGliding";
	private static final String KEY_SHOW_WALKING = "showWalking";
	private static final String KEY_COBWEB_COLOR = "cobwebColor";
	private static final String KEY_SWIMMING_COLOR = "swimmingColor";
	private static final String KEY_CRAWLING_COLOR = "crawlingColor";
	private static final String KEY_GLIDING_COLOR = "glidingColor";
	private static final String KEY_WALKING_COLOR = "walkingColor";
	private static final String KEY_HIGHLIGHT_TARGET = "highlightTarget";
	private static final String KEY_TARGET_COLOR = "targetColor";
	private static final String KEY_LINE_WIDTH = "lineWidth";
	private static final String KEY_MAX_DISTANCE = "maxDistance";
	private static final String KEY_FILL = "fill";
	private static final String KEY_FILL_OPACITY = "fillOpacity";

	// Written before 1.2.0, when both triggers shared one colour held as three 0..1 channels. They
	// are still read, so that a file written by an older version keeps the colour it had, but they
	// are no longer written back.
	private static final String KEY_LEGACY_RED = "red";
	private static final String KEY_LEGACY_GREEN = "green";
	private static final String KEY_LEGACY_BLUE = "blue";

	private static volatile BetterPvpHitboxesConfig config = new BetterPvpHitboxesConfig();

	private ConfigManager() {
	}

	/** @return the live configuration instance; never {@code null}. */
	public static BetterPvpHitboxesConfig get() {
		return config;
	}

	public static Path getConfigPath() {
		return FabricLoader.getInstance().getConfigDir().resolve(FILE_NAME);
	}

	/** Reads the configuration from disk, falling back to defaults on any problem. */
	public static void load() {
		Path path = getConfigPath();
		BetterPvpHitboxesConfig loaded = new BetterPvpHitboxesConfig();

		if (Files.isRegularFile(path)) {
			try (Reader reader = Files.newBufferedReader(path, StandardCharsets.UTF_8)) {
				JsonElement root = JsonParser.parseReader(reader);

				if (root != null && root.isJsonObject()) {
					readInto(loaded, root.getAsJsonObject());
				} else {
					BetterPvpHitboxesMod.LOGGER.warn("Config file {} does not contain a JSON object, using defaults", path);
				}
			} catch (IOException | JsonParseException | IllegalStateException | UnsupportedOperationException e) {
				BetterPvpHitboxesMod.LOGGER.warn("Could not read config file {}, using defaults: {}", path, e.toString());
				loaded.resetToDefaults();
			}
		} else {
			BetterPvpHitboxesMod.LOGGER.info("No config file at {}, creating it with default values", path);
		}

		loaded.sanitize();
		config = loaded;
		save();
	}

	/** Writes the current configuration to disk. Failures are logged, never propagated. */
	public static void save() {
		Path path = getConfigPath();
		Path temp = path.resolveSibling(FILE_NAME + ".tmp");

		try {
			Files.createDirectories(path.getParent());

			try (Writer writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
				GSON.toJson(writeFrom(config), writer);
			}

			try {
				Files.move(temp, path, StandardCopyOption.REPLACE_EXISTING);
			} catch (IOException moveFailure) {
				Files.deleteIfExists(temp);
				throw moveFailure;
			}
		} catch (IOException e) {
			BetterPvpHitboxesMod.LOGGER.error("Could not save config to {}", path, e);
		}
	}

	/** Restores every setting to its default value and persists the result immediately. */
	public static void resetToDefaults() {
		config.resetToDefaults();
		save();
	}

	private static void readInto(BetterPvpHitboxesConfig target, JsonObject json) {
		target.setEnabled(readBoolean(json, KEY_ENABLED, BetterPvpHitboxesConfig.DEFAULT_ENABLED));
		target.setShowCobweb(readBoolean(json, KEY_SHOW_COBWEB, BetterPvpHitboxesConfig.DEFAULT_SHOW_COBWEB));
		target.setShowSwimming(readBoolean(json, KEY_SHOW_SWIMMING, BetterPvpHitboxesConfig.DEFAULT_SHOW_SWIMMING));
		target.setShowCrawling(readBoolean(json, KEY_SHOW_CRAWLING, BetterPvpHitboxesConfig.DEFAULT_SHOW_CRAWLING));
		target.setShowGliding(readBoolean(json, KEY_SHOW_GLIDING, BetterPvpHitboxesConfig.DEFAULT_SHOW_GLIDING));
		target.setShowWalking(readBoolean(json, KEY_SHOW_WALKING, BetterPvpHitboxesConfig.DEFAULT_SHOW_WALKING));

		// A file from before the colours existed describes one colour for every trigger; give all of
		// them that colour so an upgrade looks exactly as it did. A file without those keys either
		// predates colours entirely or is brand new, and both cases want white, which is what the
		// legacy reader defaults to.
		int legacy = readLegacyColor(json);
		target.setCobwebColor(readColor(json, KEY_COBWEB_COLOR, legacy));
		target.setSwimmingColor(readColor(json, KEY_SWIMMING_COLOR, legacy));
		target.setCrawlingColor(readColor(json, KEY_CRAWLING_COLOR, legacy));
		target.setGlidingColor(readColor(json, KEY_GLIDING_COLOR, legacy));
		target.setWalkingColor(readColor(json, KEY_WALKING_COLOR, legacy));
		target.setHighlightTarget(readBoolean(json, KEY_HIGHLIGHT_TARGET, BetterPvpHitboxesConfig.DEFAULT_HIGHLIGHT_TARGET));
		target.setTargetColor(readColor(json, KEY_TARGET_COLOR, BetterPvpHitboxesConfig.DEFAULT_TARGET_COLOR));

		target.setLineWidth(readNumber(json, KEY_LINE_WIDTH, BetterPvpHitboxesConfig.DEFAULT_LINE_WIDTH));
		target.setMaxDistance(readNumber(json, KEY_MAX_DISTANCE, BetterPvpHitboxesConfig.DEFAULT_MAX_DISTANCE));
		target.setFill(readBoolean(json, KEY_FILL, BetterPvpHitboxesConfig.DEFAULT_FILL));
		target.setFillOpacity(readNumber(json, KEY_FILL_OPACITY, BetterPvpHitboxesConfig.DEFAULT_FILL_OPACITY));
	}

	private static JsonObject writeFrom(BetterPvpHitboxesConfig source) {
		JsonObject json = new JsonObject();
		json.addProperty(KEY_ENABLED, source.isEnabled());
		json.addProperty(KEY_SHOW_COBWEB, source.isShowCobweb());
		json.addProperty(KEY_SHOW_SWIMMING, source.isShowSwimming());
		json.addProperty(KEY_SHOW_CRAWLING, source.isShowCrawling());
		json.addProperty(KEY_SHOW_GLIDING, source.isShowGliding());
		json.addProperty(KEY_SHOW_WALKING, source.isShowWalking());
		json.addProperty(KEY_COBWEB_COLOR, BetterPvpHitboxesConfig.toHex(source.getCobwebColor()));
		json.addProperty(KEY_SWIMMING_COLOR, BetterPvpHitboxesConfig.toHex(source.getSwimmingColor()));
		json.addProperty(KEY_CRAWLING_COLOR, BetterPvpHitboxesConfig.toHex(source.getCrawlingColor()));
		json.addProperty(KEY_GLIDING_COLOR, BetterPvpHitboxesConfig.toHex(source.getGlidingColor()));
		json.addProperty(KEY_WALKING_COLOR, BetterPvpHitboxesConfig.toHex(source.getWalkingColor()));
		json.addProperty(KEY_HIGHLIGHT_TARGET, source.isHighlightTarget());
		json.addProperty(KEY_TARGET_COLOR, BetterPvpHitboxesConfig.toHex(source.getTargetColor()));
		json.addProperty(KEY_LINE_WIDTH, source.getLineWidth());
		json.addProperty(KEY_MAX_DISTANCE, source.getMaxDistance());
		json.addProperty(KEY_FILL, source.isFill());
		json.addProperty(KEY_FILL_OPACITY, source.getFillOpacity());
		return json;
	}

	/**
	 * @return the colour described by the legacy {@code red}/{@code green}/{@code blue} keys, each a
	 *         0..1 channel. A missing channel counts as 1.0, so a file with none of the three reads
	 *         back as white - the default both colours start from.
	 */
	private static int readLegacyColor(JsonObject json) {
		int red = toChannel(readNumber(json, KEY_LEGACY_RED, 1.0D));
		int green = toChannel(readNumber(json, KEY_LEGACY_GREEN, 1.0D));
		int blue = toChannel(readNumber(json, KEY_LEGACY_BLUE, 1.0D));
		return (red << 16) | (green << 8) | blue;
	}

	private static int toChannel(double value) {
		double clamped = BetterPvpHitboxesConfig.clamp(value, 0.0D, 1.0D, 1.0D);
		return (int) Math.round(clamped * BetterPvpHitboxesConfig.MAX_CHANNEL);
	}

	/**
	 * Reads a colour written as {@code "#RRGGBB"} - the form this class writes - or as a plain
	 * {@code 0xRRGGBB} number, falling back to {@code fallback} for anything else.
	 */
	private static int readColor(JsonObject json, String key, int fallback) {
		JsonElement element = json.get(key);

		if (element == null || !element.isJsonPrimitive()) {
			return fallback;
		}

		if (element.getAsJsonPrimitive().isNumber()) {
			return BetterPvpHitboxesConfig.clampColor(element.getAsInt(), fallback);
		}

		if (!element.getAsJsonPrimitive().isString()) {
			return fallback;
		}

		String text = element.getAsString().trim();

		if (text.startsWith("#")) {
			text = text.substring(1);
		}

		if (text.length() != 6) {
			return fallback;
		}

		try {
			return Integer.parseInt(text, 16);
		} catch (NumberFormatException e) {
			return fallback;
		}
	}

	private static boolean readBoolean(JsonObject json, String key, boolean fallback) {
		JsonElement element = json.get(key);

		if (element == null || !element.isJsonPrimitive() || !element.getAsJsonPrimitive().isBoolean()) {
			return fallback;
		}

		return element.getAsBoolean();
	}

	private static double readNumber(JsonObject json, String key, double fallback) {
		JsonElement element = json.get(key);

		if (element == null || !element.isJsonPrimitive() || !element.getAsJsonPrimitive().isNumber()) {
			return fallback;
		}

		return element.getAsDouble();
	}
}

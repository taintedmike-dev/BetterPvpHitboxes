package dev.taintedmike.betterpvphitboxes.tracker;

import dev.taintedmike.betterpvphitboxes.config.BetterPvpHitboxesConfig;
import dev.taintedmike.betterpvphitboxes.config.ConfigManager;
import net.minecraft.block.Blocks;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPose;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.hit.EntityHitResult;

import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

/**
 * Decides which players get an outline drawn around their hitbox, and in which colour.
 *
 * <p>Four situations make another player's box hard to judge by eye, and each has its own switch and
 * its own colour in the settings:
 * <ul>
 *     <li>they are standing inside a cobweb;</li>
 *     <li>they are swimming through water;</li>
 *     <li>they are crawling through a gap on dry land. Vanilla puts a crawling player in the same
 *         swimming pose as one in water, so the two are told apart by whether the player is touching
 *         water - exactly the test vanilla's own {@code Entity#isCrawling()} makes;</li>
 *     <li>they are gliding on an elytra.</li>
 * </ul>
 *
 * <p>A fifth switch, off by default, outlines everyone the four states did not match - a player just
 * walking or standing there. The states always win, so a walker's own colour only ever decides the
 * boxes the four above left over.
 *
 * <p>One more setting sits on top of all of that rather than being a state of its own: while the
 * target highlight is on, the box of whichever player is under the crosshair is drawn in the target
 * colour instead of its state's. That recolours a box that is already being drawn; it never adds one.
 *
 * <p>Cost control:
 * <ul>
 *     <li>Only {@link PlayerEntity}s that are not the local player are ever considered, so the local
 *         player's own box is never involved.</li>
 *     <li>Players beyond the configured draw distance are dropped by one distance compare, before any
 *         pose, water or block test runs.</li>
 *     <li>The pose compare and the visibility flag are free. The block lookups behind the cobweb
 *         test are cached per player UUID and the cache is dropped once per client tick, so they
 *         happen at most a couple of times per tick rather than once per frame per entity.</li>
 *     <li>The block scan is skipped entirely while the cobweb trigger is switched off, and no player
 *         that matches none of the four triggers ever reaches it.</li>
 *     <li>The crosshair target is the one the game has already worked out for the frame; reading it
 *         costs one field access and no raycast of its own.</li>
 *     <li>No block in the world is scanned: only the (at most a handful of) blocks that overlap the
 *         candidate player's bounding box are inspected, using one reused mutable position.</li>
 * </ul>
 *
 * <p>The cache is only ever read and written on the client thread, which is the only thread that
 * runs rendering.
 */
public final class HighlightTracker {
	/** Returned by {@link #colorFor(Entity)} when nothing should be drawn. */
	public static final int NO_COLOR = -1;
	/** Cache of "is intersecting a cobweb" per player UUID, valid for a single client tick. */
	private static final Map<UUID, Boolean> COBWEB_CACHE = new HashMap<>();

	/** Reused block position, so the scan does not allocate one object per block examined. */
	private static final BlockPos.Mutable CURSOR = new BlockPos.Mutable();

	/** World tick the cache currently belongs to; {@link Long#MIN_VALUE} means "empty". */
	private static long cachedTick = Long.MIN_VALUE;

	/** World the cache was built for, so it is dropped when the player changes worlds. */
	private static ClientWorld cachedWorld;

	private HighlightTracker() {
	}

	/**
	 * @param entity the entity being considered
	 * @return the {@code 0xRRGGBB} colour this entity's hitbox should be outlined in right now, or
	 *         {@link #NO_COLOR} when it should not be outlined at all
	 */
	public static int colorFor(Entity entity) {
		if (!(entity instanceof PlayerEntity)) {
			return NO_COLOR;
		}

		MinecraftClient client = MinecraftClient.getInstance();
		ClientPlayerEntity localPlayer = client.player;

		// Never our own box, never a released or despawned entity, and never one we cannot see: an
		// invisible player has no visible model to compare the box against anyway.
		if (localPlayer == null || entity == localPlayer || entity.isRemoved() || entity.isInvisible()) {
			return NO_COLOR;
		}

		ClientWorld world = client.world;

		if (world == null) {
			return NO_COLOR;
		}

		BetterPvpHitboxesConfig config = ConfigManager.get();

		// Range first, because it is one multiply and a compare: on a busy server most candidates
		// are thrown out here, before any of the per-trigger tests or the cached block scan.
		double maxDistance = config.getMaxDistance();

		if (localPlayer.squaredDistanceTo(entity) > maxDistance * maxDistance) {
			return NO_COLOR;
		}

		// Cobweb first, so that the rarest of the states wins when a player is caught in a cobweb
		// while swimming or gliding through it. This is the expensive test, but its block lookups are
		// cached for the rest of the tick, so in practice it costs a couple of block gets per player
		// per tick rather than anything per frame.
		int color = stateColor(config, world, entity);

		if (color == NO_COLOR) {
			return NO_COLOR;
		}

		// The target highlight is applied last because it decides the colour, not whether a box is
		// drawn: a player under the crosshair who has no box for another reason still gets none.
		if (config.isHighlightTarget() && isTargeted(client, entity)) {
			return config.getTargetColor();
		}

		return color;
	}

	/**
	 * @return the colour of the first trigger {@code entity} matches, or {@link #NO_COLOR} when it
	 *         matches none of them. Cobweb is tested first so the rarest of the states wins when a
	 *         player is caught in a web while swimming or gliding through it; the rest are a pose
	 *         compare, and walking is only ever reached as the fallback.
	 */
	private static int stateColor(BetterPvpHitboxesConfig config, ClientWorld world, Entity entity) {
		if (config.isShowCobweb() && isIntersectingCobweb(world, entity)) {
			return config.getCobwebColor();
		}

		if (config.isShowSwimming() && isSwimming(entity)) {
			return config.getSwimmingColor();
		}

		if (config.isShowCrawling() && isCrawling(entity)) {
			return config.getCrawlingColor();
		}

		if (config.isShowGliding() && isGliding(entity)) {
			return config.getGlidingColor();
		}

		// Everyone else, if that switch is on. Spectators are left out: they take no space in the
		// world and are usually followed rather than fought, so a box on them would be noise.
		if (config.isShowWalking() && !entity.isSpectator()) {
			return config.getWalkingColor();
		}

		return NO_COLOR;
	}

	/**
	 * @return {@code true} while the game's own crosshair is resting on {@code entity}. The target is
	 *         worked out by vanilla every frame, with vanilla's reach, so nothing is raycast here.
	 */
	private static boolean isTargeted(MinecraftClient client, Entity entity) {
		return client.crosshairTarget instanceof EntityHitResult hit && hit.getEntity() == entity;
	}

	/**
	 * @return {@code true} while {@code entity} is swimming through water. A crawling player is in
	 *         the same pose, so the water check is what separates the two.
	 */
	private static boolean isSwimming(Entity entity) {
		return entity.getPose() == EntityPose.SWIMMING && entity.isTouchingWater();
	}

	/**
	 * @return {@code true} while {@code entity} is crawling through a gap on dry land, which is the
	 *         pose vanilla gives a player who no longer fits standing or crouching.
	 */
	private static boolean isCrawling(Entity entity) {
		return entity.getPose() == EntityPose.SWIMMING && !entity.isTouchingWater();
	}

	/**
	 * @return {@code true} while {@code entity} is gliding on an elytra. The constant is read from
	 *         {@link GlidePose} because Yarn renamed it after 1.21.1.
	 */
	private static boolean isGliding(Entity entity) {
		return entity.getPose() == GlidePose.VALUE;
	}

	/**
	 * The gliding pose, for code outside this package that has to put a model into it — the settings
	 * screen's preview does exactly that, and {@link GlidePose} is package-private on purpose.
	 */
	public static EntityPose glidePose() {
		return GlidePose.VALUE;
	}

	private static boolean isIntersectingCobweb(ClientWorld world, Entity entity) {
		long tick = world.getTime();

		if (tick != cachedTick || world != cachedWorld) {
			COBWEB_CACHE.clear();
			cachedTick = tick;
			cachedWorld = world;
		}

		UUID uuid = entity.getUuid();
		Boolean cached = COBWEB_CACHE.get(uuid);

		if (cached != null) {
			return cached;
		}

		boolean intersecting = scanBlockOverlap(world, entity);
		COBWEB_CACHE.put(uuid, intersecting);
		return intersecting;
	}

	/**
	 * Walks only the block positions that overlap {@code entity}'s bounding box and reports whether
	 * any of them is a cobweb. A normal player occupies at most 2x3x2 positions.
	 */
	private static boolean scanBlockOverlap(ClientWorld world, Entity entity) {
		Box box = entity.getBoundingBox();
		int minX = MathHelper.floor(box.minX);
		int maxX = MathHelper.floor(box.maxX);
		int minY = MathHelper.floor(box.minY);
		int maxY = MathHelper.floor(box.maxY);
		int minZ = MathHelper.floor(box.minZ);
		int maxZ = MathHelper.floor(box.maxZ);

		for (int x = minX; x <= maxX; x++) {
			for (int y = minY; y <= maxY; y++) {
				for (int z = minZ; z <= maxZ; z++) {
					if (world.getBlockState(CURSOR.set(x, y, z)).isOf(Blocks.COBWEB)) {
						return true;
					}
				}
			}
		}

		return false;
	}

	/** Drops all cached results; called when the settings change so they apply on the next frame. */
	public static void invalidateCache() {
		COBWEB_CACHE.clear();
		cachedTick = Long.MIN_VALUE;
		cachedWorld = null;
	}
}

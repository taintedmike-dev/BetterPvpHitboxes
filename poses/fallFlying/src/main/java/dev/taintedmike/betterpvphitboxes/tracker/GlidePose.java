package dev.taintedmike.betterpvphitboxes.tracker;

import net.minecraft.entity.EntityPose;

/**
 * The pose a player holds while gliding on an elytra.
 *
 * <p>Yarn named this constant {@code FALL_FLYING} up to 1.21.1 and {@code GLIDING} from 1.21.2 on, so
 * every target needs its own spelling of it and this file is that spelling. It is the only per-version
 * line in the tracker, which is why the whole class lives in {@code poses/} rather than in
 * {@code common/}.
 */
final class GlidePose {
	static final EntityPose VALUE = EntityPose.FALL_FLYING;

	private GlidePose() {
	}
}

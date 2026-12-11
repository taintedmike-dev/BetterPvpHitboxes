package dev.taintedmike.betterpvphitboxes.preview;

import dev.taintedmike.betterpvphitboxes.tracker.HighlightTracker;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;

/**
 * The sample player, as every version from 1.21.2 counts gliding.
 *
 * <p>Nothing ticks the copy, so the counter the renderer blends the glide in with would stay at
 * zero and the sample would stand bolt upright. A real glider is past the blend within ten ticks,
 * so that is what the sample claims; the pose itself still decides whether it counts.
 */
public final class PreviewPlayerGlide extends PreviewPlayer {
	public PreviewPlayerGlide(ClientWorld world, AbstractClientPlayerEntity skinSource) {
		super(world, skinSource);
	}

	/**
	 * A gliding player is flagged as one, and that flag is not set by the pose: the game sets it
	 * when a player starts a glide, and the copy never starts one. The question is answered from
	 * the pose instead, which is what the sample means by gliding.
	 *
	 * <p>The renderer reads this to decide whether the elytra is out, so without it the sample
	 * wears a folded pair of wings rather than a spread one.
	 */
	@Override
	public boolean isGliding() {
		return this.getPose() == HighlightTracker.glidePose();
	}

	@Override
	public int getGlidingTicks() {
		return this.isGliding() ? 10 : 0;
	}

	/**
	 * The angles of the wings are worked out from the entity's own movement, which the copy never
	 * has: it stands still, so the wings would stay at their resting angle and the sample would
	 * look like it is wearing a folded cape. Working them out again here, once the pose says the
	 * player is gliding, spreads them the way a real glide does.
	 */
	@Override
	protected void refreshPose() {
		if (this.isGliding()) {
			this.elytraFlightController.update();
		}
	}
}

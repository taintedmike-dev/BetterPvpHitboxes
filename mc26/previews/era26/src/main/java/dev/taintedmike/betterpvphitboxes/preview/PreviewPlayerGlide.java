package dev.taintedmike.betterpvphitboxes.preview;

import dev.taintedmike.betterpvphitboxes.tracker.HighlightTracker;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.multiplayer.ClientLevel;

/**
 * The sample player, as every version from 1.21.2 counts gliding.
 *
 * <p>In 26.x the glide is read from two places on the render state: the pose decides <em>whether</em>
 * the model lies flat, and {@code fallFlyingTimeInTicks} decides how far the wings have spread. A
 * real glider is past the blend within ten ticks, so the sample reports ten rather than the zero a
 * never-ticked copy would.
 */
public final class PreviewPlayerGlide extends PreviewPlayer {
	public PreviewPlayerGlide(ClientLevel world, AbstractClientPlayer skinSource) {
		super(world, skinSource);
	}

	/**
	 * A gliding player is flagged as one, and that flag is not set by the pose: the game sets it
	 * when a player starts a glide, and the copy never starts one. The question is answered from
	 * the pose instead, which is what the sample means by gliding.
	 */
	@Override
	public boolean isFallFlying() {
		return this.getPose() == HighlightTracker.glidePose();
	}

	@Override
	public int getFallFlyingTicks() {
		return this.isFallFlying() ? 10 : 0;
	}
}

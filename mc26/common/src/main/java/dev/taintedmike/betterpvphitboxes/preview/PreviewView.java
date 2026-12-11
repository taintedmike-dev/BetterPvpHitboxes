package dev.taintedmike.betterpvphitboxes.preview;

import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * How the sample is seen: which way the player is turned, how far the head and the view are
 * pitched, and where the player's feet sit inside the rectangle they are drawn in.
 *
 * <p>The screen works the view out and the renderer applies it, so the box can be projected with the
 * same numbers the model is drawn with. A player is turned by {@link #bodyYaw}; the renderer turns
 * the model itself by {@code 180 - bodyYaw}, which is how Minecraft angles every living entity.
 *
 * <p>Nothing here touches a Minecraft type, so the same file serves every target.
 */
public final class PreviewView {
	private static final float DEGREES_TO_RADIANS = (float) (Math.PI / 180.0);

	/** Degrees the player is turned, in the game's own convention: 0 faces the camera. */
	public final float bodyYaw;

	/** Degrees the head is pitched, positive looking down. */
	public final float headPitch;

	/** Degrees the whole view is pitched, so a lying player is seen a little from above. */
	public final float cameraPitch;

	/** Pixels between the player's feet and the centre of the rectangle they are drawn in. */
	public final float originX;
	public final float originY;

	public PreviewView(float bodyYaw, float headPitch, float cameraPitch, float originX, float originY) {
		this.bodyYaw = bodyYaw;
		this.headPitch = headPitch;
		this.cameraPitch = cameraPitch;
		this.originX = originX;
		this.originY = originY;
	}

	/** @return the view's pitch; the renderer hands this to the GUI as its camera angle */
	public Quaternionf camera() {
		return new Quaternionf().rotateX(this.cameraPitch * DEGREES_TO_RADIANS);
	}

	/** @return the turn from model space to the screen, including the half turn the GUI needs */
	public Quaternionf rotation() {
		return new Quaternionf().rotateZ((float) Math.PI).mul(this.camera());
	}

	/**
	 * Projects a point of the player's frame, in blocks from their feet, to pixels from the feet.
	 *
	 * <p>This is the same chain the renderer builds: the player's yaw first, then the view's pitch,
	 * then the half turn the GUI needs. It is what puts the box around the body rather than beside
	 * it.
	 *
	 * @param rotation the view's rotation, from {@link #rotation()}
	 * @param out      receives the result, in pixels: x to the right, y down
	 */
	public static void project(Quaternionf rotation, float bodyYaw, float x, float y, float z, Vector3f out) {
		out.set(x, y, z).rotateY((180.0F - bodyYaw) * DEGREES_TO_RADIANS);
		rotation.transform(out);
	}
}

package dev.taintedmike.betterpvphitboxes.preview;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.InventoryScreen;
import net.minecraft.entity.LivingEntity;
import org.joml.Quaternionf;
import org.joml.Vector3f;

/**
 * Draws the settings screen's sample player.
 *
 * <p>Calls the same {@code InventoryScreen.drawEntity} the inventory does, with the view the screen
 * worked out: the player turned to the angle its pose reads best from, the view pitched a little,
 * and the feet placed where the box expects them. Up to 1.21.5 the GUI draws entities immediately,
 * so this is the primitive the public call is built from. From 1.21.6 the GUI hands entities over as
 * render states instead; that path lives in {@code previewrender/deferredOld} and
 * {@code previewrender/deferredNew}.
 */
public final class PreviewRenderer {
	private PreviewRenderer() {
	}

	public static void draw(DrawContext context, LivingEntity entity, int x1, int y1, int x2, int y2,
			int size, PreviewView view) {
		float centreX = (x1 + x2) / 2.0F;
		float centreY = (y1 + y2) / 2.0F;

		Quaternionf rotation = view.rotation();
		Quaternionf camera = view.camera();

		// Vanilla turns the model to face the cursor, and puts everything back afterwards. The sample
		// player is ours alone, but it is put back all the same so a frame can never leak into the
		// next one if the pose is ever drawn twice.
		float bodyYaw = entity.bodyYaw;
		float oldYaw = entity.getYaw();
		float oldPitch = entity.getPitch();
		float headYaw = entity.getHeadYaw();

		entity.bodyYaw = view.bodyYaw;
		entity.setYaw(view.bodyYaw);
		entity.setPitch(view.headPitch);
		entity.setHeadYaw(view.bodyYaw);

		float baseScale = entity.getScale();
		Vector3f translation = new Vector3f(view.originX / size, view.originY / size, 0.0F);

		context.enableScissor(x1, y1, x2, y2);

		try {
			InventoryScreen.drawEntity(context, centreX, centreY, size / baseScale, translation,
				rotation, camera, entity);
		} finally {
			entity.bodyYaw = bodyYaw;
			entity.setYaw(oldYaw);
			entity.setPitch(oldPitch);
			entity.setHeadYaw(headYaw);
			context.disableScissor();
		}
	}
}

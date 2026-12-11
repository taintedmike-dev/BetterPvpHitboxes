package dev.taintedmike.betterpvphitboxes.preview;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.entity.EntityRenderDispatcher;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.entity.LivingEntity;
import org.joml.Vector3f;

/**
 * Draws the settings screen's sample player.
 *
 * <p>From 1.21.6 the GUI hands entities over as render states, so this is the same arithmetic
 * {@code InventoryScreen.drawEntity} does, with the view the screen worked out: the player turned to
 * the angle its pose reads best from, the view pitched a little, and the feet placed where the box
 * expects them.
 *
 * <p>Up to 1.21.5 the GUI still draws entities immediately; that path lives in
 * {@code previewrender/immediate}. From 1.21.9 a render state is fetched from the manager rather than
 * from the renderer; that path lives in {@code previewrender/deferredNew}.
 */
public final class PreviewRenderer {
	private PreviewRenderer() {
	}

	public static void draw(DrawContext context, LivingEntity entity, int x1, int y1, int x2, int y2,
			int size, PreviewView view) {
		EntityRenderDispatcher dispatcher = MinecraftClient.getInstance().getEntityRenderDispatcher();
		EntityRenderState state = dispatcher.getRenderer(entity).getAndUpdateRenderState(entity, 1.0F);
		state.hitbox = null;
		state.displayName = null;

		if (state instanceof LivingEntityRenderState living) {
			living.bodyYaw = view.bodyYaw;
			living.relativeHeadYaw = 0.0F;
			living.pitch = view.headPitch;
			living.width /= living.baseScale;
			living.height /= living.baseScale;
			living.baseScale = 1.0F;
		}

		Vector3f translation = new Vector3f(view.originX / size, view.originY / size, 0.0F);
		context.addEntity(state, size, translation, view.rotation(), view.camera(), x1, y1, x2, y2);
	}
}

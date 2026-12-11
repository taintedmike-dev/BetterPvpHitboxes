package dev.taintedmike.betterpvphitboxes.preview;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.entity.EntityRenderManager;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.entity.LivingEntity;
import org.joml.Vector3f;

/**
 * Draws the settings screen's sample player.
 *
 * <p>From 1.21.9 the GUI defers entity drawing: {@code InventoryScreen.drawEntity} builds a render
 * state and hands it to the draw context. This copy does the same arithmetic with the view the
 * screen worked out: the player turned to the angle its pose reads best from, the view pitched a
 * little, and the feet placed where the box expects them.
 *
 * <p>The older paths live in {@code previewrender/immediate} and {@code previewrender/deferredOld}.
 */
public final class PreviewRenderer {
	private PreviewRenderer() {
	}

	public static void draw(DrawContext context, LivingEntity entity, int x1, int y1, int x2, int y2,
			int size, PreviewView view) {
		EntityRenderManager dispatcher = MinecraftClient.getInstance().getEntityRenderDispatcher();
		EntityRenderState state = dispatcher.getAndUpdateRenderState(entity, 1.0F);
		state.light = 15728880;
		state.shadowPieces.clear();
		state.outlineColor = 0;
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

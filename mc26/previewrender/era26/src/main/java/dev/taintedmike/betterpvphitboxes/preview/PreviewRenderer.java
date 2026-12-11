package dev.taintedmike.betterpvphitboxes.preview;

import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.entity.EntityRenderDispatcher;
import net.minecraft.client.renderer.entity.state.EntityRenderState;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.world.entity.LivingEntity;
import org.joml.Vector3f;

/**
 * Draws the settings screen's sample player.
 *
 * <p>26.x keeps the deferred shape 1.21.9 introduced: the GUI takes a render state rather than an
 * entity, and {@code GuiGraphicsExtractor.entity} submits it to be drawn with the rest of the
 * screen. The arithmetic is the screen's: the player turned to the angle its pose reads best from,
 * the view pitched a little, and the feet placed where the box expects them.
 *
 * <p>26.x renamed the state fields: {@code light} became {@code lightCoords}, and the living state
 * carries {@code bodyRot}/{@code yRot}/{@code xRot} plus a bounding box that is divided by the
 * state's own scale instead of a separate base scale.
 */
public final class PreviewRenderer {
	private PreviewRenderer() {
	}

	public static void draw(GuiGraphicsExtractor context, LivingEntity entity, int x1, int y1, int x2, int y2,
			int size, PreviewView view) {
		EntityRenderDispatcher dispatcher = Minecraft.getInstance().getEntityRenderDispatcher();
		EntityRenderState state = dispatcher.extractEntity(entity, 1.0F);
		state.lightCoords = 15728880;
		state.shadowPieces.clear();
		state.outlineColor = 0;

		if (state instanceof LivingEntityRenderState living) {
			// The body and the head are turned together, which is the same thing the old
			// relativeHeadYaw = 0 said.
			living.bodyRot = view.bodyYaw;
			living.yRot = view.bodyYaw;
			living.xRot = view.headPitch;

			// The GUI draws the model itself at the size it is given, so the state's own scale has
			// to be folded into the box it culls against and then dropped to one.
			living.boundingBoxWidth /= living.scale;
			living.boundingBoxHeight /= living.scale;
			living.scale = 1.0F;
		}

		Vector3f translation = new Vector3f(view.originX / size, view.originY / size, 0.0F);
		context.entity(state, size, translation, view.rotation(), view.camera(), x1, y1, x2, y2);
	}
}

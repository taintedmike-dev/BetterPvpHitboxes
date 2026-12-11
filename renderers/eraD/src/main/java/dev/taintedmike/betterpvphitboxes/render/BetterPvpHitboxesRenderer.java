package dev.taintedmike.betterpvphitboxes.render;

import dev.taintedmike.betterpvphitboxes.BetterPvpHitboxesMod;
import dev.taintedmike.betterpvphitboxes.config.BetterPvpHitboxesConfig;
import dev.taintedmike.betterpvphitboxes.config.ConfigManager;
import dev.taintedmike.betterpvphitboxes.tracker.HighlightTracker;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ColorHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.debug.gizmo.GizmoDrawing;

/**
 * Draws the plain outline of another player's hitbox while that player is in a cobweb or in the
 * swimming pose. Purely visual: it draws the box the player really has, and nothing about targeting,
 * collision or hit registration is touched.
 *
 * <p>The inside of the box can be tinted as well, in the same colour and with the same occlusion as
 * the outline.
 *
 * <p>It reuses the drawing path vanilla itself uses for its F3+B hitbox overlay. Vanilla collects
 * debug shapes (gizmos) while it prepares a frame and draws them later, and
 * {@link WorldRenderEvents#BEFORE_DEBUG_RENDER} fires at exactly the point in that pipeline where a
 * collector is installed, so {@link GizmoDrawing#box} can be used here and the result is drawn by
 * the normal vanilla debug-shape renderer.
 *
 * <p>Shapes collected this way live for exactly one frame, which is what we want: the box follows
 * the player and disappears the moment they leave the cobweb, stop swimming, or the setting is
 * turned off.
 */
public final class BetterPvpHitboxesRenderer {
	/** Set once if the gizmo pipeline ever rejects us, so we never throw every frame. */
	private static boolean collectorUnavailable;

	private BetterPvpHitboxesRenderer() {
	}

	/** Registers the world render callback. Called once, from the client entrypoint. */
	public static void register() {
		WorldRenderEvents.BEFORE_DEBUG_RENDER.register(BetterPvpHitboxesRenderer::onBeforeDebugRender);
	}

	private static void onBeforeDebugRender(WorldRenderContext context) {
		if (collectorUnavailable) {
			return;
		}

		BetterPvpHitboxesConfig config = ConfigManager.get();

		if (!config.isEnabled()) {
			return;
		}

		MinecraftClient client = MinecraftClient.getInstance();
		ClientWorld world = client.world;
		ClientPlayerEntity localPlayer = client.player;

		if (world == null || localPlayer == null) {
			return;
		}

		float tickProgress = client.getRenderTickCounter().getTickProgress(false);

		try {
			for (PlayerEntity player : world.getPlayers()) {
				int rgb = HighlightTracker.colorFor(player);

				if (rgb == HighlightTracker.NO_COLOR) {
					continue;
				}

				Vec3d interpolationOffset = player.getLerpedPos(tickProgress).subtract(player.getEntityPos());
				Box box = player.getBoundingBox().offset(interpolationOffset);

				// From far away a fixed-pixel line would cover more and more of a shrinking player, so
				// the line is thinned with distance (never below one pixel) to keep the player visible.
				// The box itself stays the player's real size; only the stroke gets lighter.
				double distance = client.gameRenderer.getCamera().getCameraPos()
					.distanceTo(player.getBoundingBox().getCenter().add(interpolationOffset));
				float scaledWidth = (float) Math.max(1.0,
					config.getLineWidth() * Math.min(1.0, 8.0 / Math.max(1.0, distance)));
				int stroke = ColorHelper.fromFloats(1.0F,
					((rgb >> 16) & 0xFF) / 255.0F,
					((rgb >> 8) & 0xFF) / 255.0F,
					(rgb & 0xFF) / 255.0F);
				float lineWidth = scaledWidth;

				// A filled style carries the tint inside the box and the outline around it in one
				// shape, which is why no second gizmo is needed for it.
				DrawStyle style = config.isFill()
					? DrawStyle.filledAndStroked(stroke, lineWidth, ColorHelper.fromFloats(
						(float) config.getFillOpacity(),
						((rgb >> 16) & 0xFF) / 255.0F,
						((rgb >> 8) & 0xFF) / 255.0F,
						(rgb & 0xFF) / 255.0F))
					: DrawStyle.stroked(stroke, lineWidth);

				// Occlusion is deliberately left on: the outline is hidden by walls exactly like a
				// vanilla F3+B hitbox. Drawing it through blocks would turn this into a wallhack.
				GizmoDrawing.box(box, style);
			}
		} catch (IllegalStateException e) {
			// Vanilla only accepts gizmos while a collector is installed. That is always the case at
			// this point in the pipeline, but if a future version changes that we would rather switch
			// the overlay off, once, than throw on every frame.
			collectorUnavailable = true;
			BetterPvpHitboxesMod.LOGGER.warn("Cobweb hitbox overlay disabled: no gizmo collector was available at this point", e);
		}
	}
}

package dev.taintedmike.betterpvphitboxes.render;

import dev.taintedmike.betterpvphitboxes.BetterPvpHitboxesMod;
import dev.taintedmike.betterpvphitboxes.Mc26Platform;
import dev.taintedmike.betterpvphitboxes.config.BetterPvpHitboxesConfig;
import dev.taintedmike.betterpvphitboxes.config.ConfigManager;
import dev.taintedmike.betterpvphitboxes.tracker.HighlightTracker;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.level.LevelRenderEvents;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.ARGB;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.minecraft.gizmos.GizmoStyle;
import net.minecraft.gizmos.Gizmos;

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
 * {@link LevelRenderEvents#BEFORE_GIZMOS} fires at exactly the point in that pipeline where a
 * collector is installed, so {@link Gizmos#cuboid} can be used here and the result is drawn by
 * the normal vanilla gizmo renderer.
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

	/** Registers the level render callback. Called once, from the client entrypoint. */
	public static void register() {
		LevelRenderEvents.BEFORE_GIZMOS.register(BetterPvpHitboxesRenderer::beforeGizmos);
	}

	private static void beforeGizmos(LevelRenderContext context) {
		if (collectorUnavailable) {
			return;
		}

		BetterPvpHitboxesConfig config = ConfigManager.get();

		if (!config.isEnabled()) {
			return;
		}

		Minecraft client = Minecraft.getInstance();
		ClientLevel world = client.level;
		LocalPlayer localPlayer = client.player;

		if (world == null || localPlayer == null) {
			return;
		}

		float tickProgress = client.getDeltaTracker().getGameTimeDeltaPartialTick(false);
		Vec3 camera = Mc26Platform.cameraPosition(client.gameRenderer);

		try {
			for (Player player : world.players()) {
				int rgb = HighlightTracker.colorFor(player);

				if (rgb == HighlightTracker.NO_COLOR) {
					continue;
				}

				// The box the renderer draws this frame is the interpolated one, so the outline is
				// moved by the same offset the model is. Without it the box would lag a frame behind
				// a player who is moving.
				Vec3 interpolationOffset = player.getPosition(tickProgress).subtract(player.position());
				AABB box = player.getBoundingBox().move(interpolationOffset);

				// From far away a fixed-pixel line would cover more and more of a shrinking player, so
				// the line is thinned with distance (never below one pixel) to keep the player visible.
				// The box itself stays the player's real size; only the stroke gets lighter.
				double distance = camera.distanceTo(player.getBoundingBox().getCenter().add(interpolationOffset));
				float lineWidth = (float) Math.max(1.0,
					config.getLineWidth() * Math.min(1.0, 8.0 / Math.max(1.0, distance)));

				float red = ((rgb >> 16) & 0xFF) / 255.0F;
				float green = ((rgb >> 8) & 0xFF) / 255.0F;
				float blue = (rgb & 0xFF) / 255.0F;
				int stroke = ARGB.colorFromFloat(1.0F, red, green, blue);

				// A filled style carries the tint inside the box and the outline around it in one
				// shape, which is why no second gizmo is needed for it.
				GizmoStyle style = config.isFill()
					? GizmoStyle.strokeAndFill(stroke, lineWidth,
						ARGB.colorFromFloat((float) config.getFillOpacity(), red, green, blue))
					: GizmoStyle.stroke(stroke, lineWidth);

				// Occlusion is deliberately left on: the outline is hidden by walls exactly like a
				// vanilla F3+B hitbox. Drawing it through blocks would turn this into a wallhack.
				Gizmos.cuboid(box, style);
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

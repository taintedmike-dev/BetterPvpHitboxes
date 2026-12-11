package dev.taintedmike.betterpvphitboxes.render;

import com.mojang.blaze3d.systems.RenderSystem;
import dev.taintedmike.betterpvphitboxes.config.BetterPvpHitboxesConfig;
import dev.taintedmike.betterpvphitboxes.config.ConfigManager;
import dev.taintedmike.betterpvphitboxes.tracker.HighlightTracker;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.VertexRendering;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

/**
 * Draws the plain outline of another player's hitbox while that player is in a cobweb or in the
 * swimming pose. Purely visual: it draws the box the player really has, and nothing about targeting,
 * collision or hit registration is touched.
 *
 * <p>The inside of the box can be tinted as well, in the same colour and with the same occlusion as
 * the outline.
 *
 * <p>This is the shared variant for Minecraft 1.21.2 - 1.21.4. The only difference from the 1.21
 * variant is that the box-drawing helper moved from {@code WorldRenderer} to
 * {@code VertexRendering} in 1.21.2.
 *
 * <p>The overlay is drawn at {@link WorldRenderEvents#BEFORE_DEBUG_RENDER}, the same point in the
 * frame at which vanilla draws its own F3+B hitboxes. Occlusion is deliberately left on, so the
 * outline is hidden by walls exactly like a vanilla debug hitbox; drawing it through blocks would
 * turn this into a wallhack.
 */
public final class BetterPvpHitboxesRenderer {
	private BetterPvpHitboxesRenderer() {
	}

	/** Registers the world render callback. Called once, from the client entrypoint. */
	public static void register() {
		WorldRenderEvents.BEFORE_DEBUG_RENDER.register(BetterPvpHitboxesRenderer::onBeforeDebugRender);
	}

	private static void onBeforeDebugRender(WorldRenderContext context) {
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

		VertexConsumerProvider consumers = context.consumers();

		if (consumers == null) {
			return;
		}

		MatrixStack matrices = context.matrixStack();
		Vec3d cameraPos = context.camera().getPos();
		// 1.21 - 1.21.4 call this getTickDelta; it is renamed to getTickProgress in 1.21.5.
		float tickProgress = context.tickCounter().getTickDelta(false);

		float fillAlpha = (float) config.getFillOpacity();

		// The tint is written for every player first, and the layer is only switched to lines
		// afterwards. An immediate vertex provider keeps one layer open at a time: asking it for a
		// second layer's buffer flushes the one before, and a flushed buffer throws "Not building!"
		// the moment it is written to again. So the two shapes cannot be interleaved per player,
		// even though the tint has to end up underneath the outline.
		if (config.isFill()) {
			VertexConsumer fillBuffer = consumers.getBuffer(RenderLayer.getDebugFilledBox());

			for (PlayerEntity player : world.getPlayers()) {
				int rgb = HighlightTracker.colorFor(player);

				if (rgb == HighlightTracker.NO_COLOR) {
					continue;
				}

				Box box = viewSpaceBox(player, cameraPos, tickProgress);

				VertexRendering.drawFilledBox(matrices, fillBuffer,
					box.minX, box.minY, box.minZ, box.maxX, box.maxY, box.maxZ,
					((rgb >> 16) & 0xFF) / 255.0F,
					((rgb >> 8) & 0xFF) / 255.0F,
					(rgb & 0xFF) / 255.0F,
					fillAlpha);
			}
		}

		VertexConsumer buffer = consumers.getBuffer(RenderLayer.getLines());

		for (PlayerEntity player : world.getPlayers()) {
			int rgb = HighlightTracker.colorFor(player);

			if (rgb == HighlightTracker.NO_COLOR) {
				continue;
			}

			// Thin the line with distance so it does not swallow a shrinking player.
			double distance = cameraPos.distanceTo(player.getBoundingBox().getCenter());
			RenderSystem.lineWidth((float) Math.max(1.0,
				config.getLineWidth() * Math.min(1.0, 8.0 / Math.max(1.0, distance))));

			Box box = viewSpaceBox(player, cameraPos, tickProgress);

			VertexRendering.drawBox(matrices, buffer, box,
				((rgb >> 16) & 0xFF) / 255.0F,
				((rgb >> 8) & 0xFF) / 255.0F,
				(rgb & 0xFF) / 255.0F,
				1.0F);
		}

		RenderSystem.lineWidth(1.0F);
	}

	/**
	 * The player's box, shifted into the space debug shapes are drawn in: smoothed to the frame being
	 * rendered the way vanilla smooths its own F3+B hitboxes, and moved relative to the camera.
	 */
	private static Box viewSpaceBox(PlayerEntity player, Vec3d cameraPos, float tickProgress) {
		Vec3d interpolationOffset = player.getLerpedPos(tickProgress).subtract(player.getPos());

		return player.getBoundingBox().offset(interpolationOffset)
			.offset(-cameraPos.x, -cameraPos.y, -cameraPos.z);
	}
}

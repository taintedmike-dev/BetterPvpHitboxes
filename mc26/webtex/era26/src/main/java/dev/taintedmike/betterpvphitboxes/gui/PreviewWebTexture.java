package dev.taintedmike.betterpvphitboxes.gui;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.client.renderer.texture.TextureAtlasSprite;
import net.minecraft.data.AtlasIds;
import net.minecraft.resources.Identifier;

/**
 * The game's own cobweb, drawn into the settings screen's sample.
 *
 * <p>It is the real thing: the very sprite a cobweb block wears, taken from the game's own block
 * atlas and stretched across the face of the block. The strands are pale and the holes between them
 * are transparent, which is what lets the player be seen through the web.
 *
 * <p>26.x changed how a sprite is drawn. The atlas is named by the id it is registered under
 * ({@code minecraft:blocks}) rather than by the texture it is stitched into, and {@code blitSprite}
 * takes the sprite itself plus a tint rather than a stretched draw call.
 */
final class PreviewWebTexture {
	/** The cobweb's sprite in the block atlas. */
	private static final Identifier COBWEB = Identifier.withDefaultNamespace("block/cobweb");

	/** The sprite, once the atlas has been asked for it. */
	private static TextureAtlasSprite sprite;

	private PreviewWebTexture() {
	}

	/**
	 * Draws the whole web into a rectangle.
	 *
	 * @param x      left of the rectangle
	 * @param y      top of the rectangle
	 * @param width  width of the rectangle
	 * @param height height of the rectangle
	 * @param alpha  how solid the strands are, from 0 to 1
	 */
	static void draw(GuiGraphicsExtractor context, int x, int y, int width, int height, float alpha) {
		context.blitSprite(RenderPipelines.GUI_TEXTURED, cobweb(), x, y, width, height, tint(alpha));
	}

	/** @return a white tint carrying the given alpha, which is how the sprite is made fainter */
	private static int tint(float alpha) {
		int a = Math.max(0, Math.min(255, Math.round(alpha * 255.0F)));
		return a << 24 | 0xFFFFFF;
	}

	/**
	 * @return the cobweb's sprite from the block atlas. The atlas is built once when the game
	 *         starts, so it is asked for once and then kept.
	 */
	private static TextureAtlasSprite cobweb() {
		if (sprite == null) {
			sprite = Minecraft.getInstance()
				.getAtlasManager()
				.getAtlasOrThrow(AtlasIds.BLOCKS)
				.getSprite(COBWEB);
		}

		return sprite;
	}
}

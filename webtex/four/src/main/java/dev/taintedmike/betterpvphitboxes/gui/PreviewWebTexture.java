package dev.taintedmike.betterpvphitboxes.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.Sprite;
import net.minecraft.util.Identifier;

/**
 * The game's own cobweb, drawn into the settings screen's sample.
 *
 * <p>It is the real thing: the very sprite a cobweb block wears, taken from the game's own block
 * atlas and stretched across the face of the block. The strands are pale and the holes between them
 * are transparent, which is what lets the player be seen through the web.
 */
public final class PreviewWebTexture {
	/** The cobweb's sprite in the block atlas. */
	private static final Identifier COBWEB = Identifier.of("minecraft", "block/cobweb");

	/**
	 * The block atlas itself, named by its definition rather than by the file it is stitched into:
	 * from 1.21.9 the atlases are known by what they hold, and the block one is {@code blocks}.
	 */
	private static final Identifier BLOCK_ATLAS = Identifier.of("minecraft", "blocks");

	/** The sprite, once the atlas has been asked for it. */
	private static Sprite sprite;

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
	public static void draw(DrawContext context, int x, int y, int width, int height, float alpha) {
		context.drawSpriteStretched(RenderPipelines.GUI_TEXTURED, cobweb(), x, y, width, height, tint(alpha));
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
	private static Sprite cobweb() {
		if (sprite == null) {
			sprite = MinecraftClient.getInstance()
				.getAtlasManager()
				.getAtlasTexture(BLOCK_ATLAS)
				.getSprite(COBWEB);
		}

		return sprite;
	}
}

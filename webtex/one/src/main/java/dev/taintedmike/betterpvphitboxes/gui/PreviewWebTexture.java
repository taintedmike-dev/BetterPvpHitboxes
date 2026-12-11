package dev.taintedmike.betterpvphitboxes.gui;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.texture.SpriteAtlasTexture;
import net.minecraft.util.Identifier;

/**
 * The game's own cobweb, drawn into the settings screen's sample.
 *
 * <p>It is the real thing: the very sprite a cobweb block wears, taken from the game's own block
 * atlas and stretched across the face of the block. The strands are pale and the holes between them
 * are transparent, which is what lets the player be seen through the web.
 *
 * <p>This era's screen sprite call takes the tint as four floats rather than as one packed colour.
 */
public final class PreviewWebTexture {
	/** The cobweb's sprite in the block atlas. */
	private static final Identifier COBWEB = Identifier.of("minecraft", "block/cobweb");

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
		float a = Math.max(0.0F, Math.min(1.0F, alpha));
		context.drawSprite(x, y, 0, width, height, cobweb(), 1.0F, 1.0F, 1.0F, a);
	}

	/**
	 * @return the cobweb's sprite from the block atlas. The atlas is built once when the game
	 *         starts, so it is asked for once and then kept.
	 */
	private static Sprite cobweb() {
		if (sprite == null) {
			sprite = MinecraftClient.getInstance()
				.getSpriteAtlas(SpriteAtlasTexture.BLOCK_ATLAS_TEXTURE)
				.apply(COBWEB);
		}

		return sprite;
	}
}

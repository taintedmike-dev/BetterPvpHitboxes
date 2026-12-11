package dev.taintedmike.betterpvphitboxes.gui;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * The cobweb the sample player stands in on the settings screen.
 *
 * <p>It is the real thing: the game's own cobweb texture, on the faces of the two blocks a player
 * caught in one stands in — the one at their feet and the one at their head.
 *
 * <p>The blocks are square to the world, and the sample is seen square on, so their faces are square
 * on the screen too. Each block is drawn twice: the far face behind the player and the near face in
 * front of them, which is what puts the strands across their body instead of behind it.
 *
 * <p>The near face is the larger of the two, because it is half a block nearer the camera than the
 * player is, and a thing that is nearer is drawn bigger. {@link #NEAR_SCALE} is that difference,
 * measured against the same perspective the sample's own model is drawn with.
 *
 * <p>The near strands are drawn over the player in two strengths: full over the legs, so the web
 * reads as something the player is standing in, and fainter over the chest and head, so the skin -
 * the face in particular - still shows through at this size.
 */
final class PreviewWeb {
	/** How much bigger the near face of a block is than the far one. */
	private static final float NEAR_SCALE = 1.25F;

	/** The far face, as a fraction of the near one. */
	private static final float FAR_SCALE = 0.8F;

	/** How solid the near strands are over the legs, and over the head and chest. */
	private static final float LEG_ALPHA = 0.85F;
	private static final float HEAD_ALPHA = 0.45F;

	private PreviewWeb() {
	}

	/**
	 * Draws the two blocks of web behind the player.
	 *
	 * @param centreX the player's own position on the screen
	 * @param feetY   the screen position of the player's feet
	 * @param size    the size of one block in pixels
	 */
	static void drawBehind(GuiGraphicsExtractor context, int centreX, int feetY, int size) {
		drawBlock(context, centreX, feetY, size, FAR_SCALE, 1.0F);
	}

	/**
	 * Draws the two blocks of web in front of the player, as a veil over them.
	 *
	 * @param centreX the player's own position on the screen
	 * @param feetY   the screen position of the player's feet
	 * @param size    the size of one block in pixels
	 */
	static void drawInFront(GuiGraphicsExtractor context, int centreX, int feetY, int size) {
		int face = Math.max(1, Math.round(size * NEAR_SCALE));

		// The block at their feet, and the one at their head. A player is 1.8 blocks tall, so the
		// second block reaches just past the top of their head.
		face(context, centreX, feetY - size / 2, face, LEG_ALPHA);
		face(context, centreX, feetY - size * 3 / 2, face, HEAD_ALPHA);
	}

	/**
	 * Draws both blocks of web at one scale.
	 *
	 * @param scale how big the faces are, as a fraction of a block
	 * @param alpha how solid the strands are
	 */
	private static void drawBlock(GuiGraphicsExtractor context, int centreX, int feetY, int size, float scale,
			float alpha) {
		int face = Math.max(1, Math.round(size * scale));

		face(context, centreX, feetY - size / 2, face, alpha);
		face(context, centreX, feetY - size * 3 / 2, face, alpha);
	}

	/** Draws one square face of web, centred on a point. */
	private static void face(GuiGraphicsExtractor context, int centreX, int centreY, int size, float alpha) {
		PreviewWebTexture.draw(context, centreX - size / 2, centreY - size / 2, size, size, alpha);
	}
}

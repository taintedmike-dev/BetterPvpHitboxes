package dev.taintedmike.betterpvphitboxes.preview;

import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.network.OtherClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.text.Text;

/**
 * The stand-in player the settings screen draws in its sample.
 *
 * <p>It exists so the sample can be a player without being <em>the</em> player: the pose and the
 * equipment are set on this copy, so the preview never touches the local player's inventory, its
 * pose or its hitbox. Nothing ticks it and it is never added to the world; it is only ever handed to
 * the sample renderer.
 *
 * <p>The skin is borrowed from the real player directly. The inherited implementation looks the
 * profile up in the player list and falls back to a default skin when there is no entry, which is
 * exactly the wrong thing to show here.
 *
 * <p>Nothing ticks the copy, so the two counters the renderer blends its pose with would stay at
 * zero and the sample would stand upright whatever pose it was given. Both are supplied instead:
 * the lean here, and the glide in {@link PreviewPlayerGlide}. From 1.21.9 the rendering rewrite
 * moved the skin record into {@code net.minecraft.entity.player} and renamed the getter to
 * {@code getSkin()}; the older spelling lives in {@code previews/legacy}.
 */
public class PreviewPlayer extends OtherClientPlayerEntity {
	/** The name the sample goes by: nothing at all, so that no name tag is drawn. */
	private static final Text NO_NAME = Text.literal("");

	private final AbstractClientPlayerEntity skinSource;

	public PreviewPlayer(ClientWorld world, AbstractClientPlayerEntity skinSource) {
		super(world, skinSource.getGameProfile());
		this.skinSource = skinSource;
	}

	@Override
	public SkinTextures getSkin() {
		return this.skinSource.getSkin();
	}

	/**
	 * A real swimmer or crawler leans fully, and a gliding player lies flat as well; the copy never
	 * ticks, so it is told outright.
	 *
	 * <p>Vanilla drives that lean from the pose, and it counts a gliding player as lying down too,
	 * so this asks the same question vanilla asks rather than naming one pose: a model asked about
	 * the swimming pose alone would leave the gliding sample standing upright.
	 */
	@Override
	public float getLeaningPitch(float tickDelta) {
		this.refreshPose();
		return this.isInSwimmingPose() ? 1.0F : super.getLeaningPitch(tickDelta);
	}

	/**
	 * Brings the state the renderer reads back in line with the pose the copy was just given.
	 *
	 * <p>Nothing has to be done by default. The gliding copy does, because the wing angles the
	 * renderer reads are worked out from the entity's own movement, and the copy never moves.
	 */
	protected void refreshPose() {
	}

	/** The sample is a picture of a player, not a player in the world: a name tag would be noise. */
	@Override
	public boolean shouldRenderName() {
		return false;
	}

	/**
	 * The name itself is blanked out as well.
	 *
	 * <p>{@link #shouldRenderName()} is about a player's <em>custom</em> name, and the game draws a
	 * player's ordinary name whatever that says, so on the versions that draw the sample the old way
	 * the tag came up anyway. An empty name leaves nothing to draw.
	 */
	@Override
	public Text getName() {
		return NO_NAME;
	}
}

package dev.taintedmike.betterpvphitboxes.preview;

import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.player.RemotePlayer;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.Pose;
import net.minecraft.world.entity.player.PlayerSkin;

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
 * <p>From 1.21.9 the rendering rewrite moved the skin record into {@code net.minecraft.world.entity.player}
 * and renamed the getter to {@code getSkin()}; 26.x keeps that shape, so this is the modern copy
 * with Mojang's names on it.
 */
public class PreviewPlayer extends RemotePlayer {
	/** The name the sample goes by: nothing at all, so that no name tag is drawn. */
	private static final Component NO_NAME = Component.literal("");

	/**
	 * The sample's entity id. A copy made outside the world is never numbered, and 26.x reads the
	 * number while it works out how to draw a held item - only as a seed for the pose variation,
	 * so any fixed value does.
	 */
	private static final int PREVIEW_ID = -1;

	private final AbstractClientPlayer skinSource;

	public PreviewPlayer(ClientLevel world, AbstractClientPlayer skinSource) {
		super(world, skinSource.getGameProfile());
		this.skinSource = skinSource;
		this.setId(PREVIEW_ID);
	}

	@Override
	public PlayerSkin getSkin() {
		return this.skinSource.getSkin();
	}

	/**
	 * The sample is a picture of a player, not a player in the world: a name tag would be noise.
	 *
	 * <p>26.x draws no name tag here anyway, because the sample is drawn through the GUI's own
	 * entity call, but the overrides stay so the copy can never start showing one if that changes.
	 */
	@Override
	public boolean shouldShowName() {
		return false;
	}

	/**
	 * The name itself is blanked out as well.
	 *
	 * <p>{@link #shouldShowName()} is about a player's <em>custom</em> name, and the game draws a
	 * player's ordinary name whatever that says, so on the versions that draw the sample the old way
	 * the tag came up anyway. An empty name leaves nothing to draw.
	 */
	@Override
	public Component getName() {
		return NO_NAME;
	}

	/** The pose the sample was put into, for the glide variant to read back. */
	public Pose previewPose() {
		return this.getPose();
	}
}

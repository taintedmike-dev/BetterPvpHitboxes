package dev.taintedmike.betterpvphitboxes;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.renderer.GameRenderer;
import net.minecraft.world.phys.Vec3;

/**
 * The handful of calls that changed between 26.1, 26.2 and 26.3.
 *
 * <p>Everything else in the mod is written once. These are the three places where the releases
 * genuinely disagree, and they are all one-liners, so each release gets its own copy of this file
 * rather than the whole settings screen being forked three ways:
 *
 * <ul>
 *     <li>26.1 still calls the keyboard {@code InputConstants.Type.KEYSYM}; from 26.3 it is
 *         {@code KEYBOARD};</li>
 *     <li>26.1 names the camera getter {@code getMainCamera()}; 26.2 renamed it
 *         {@code mainCamera()};</li>
 *     <li>26.1 switches screens through {@code Minecraft.setScreen}; 26.2 moved that to
 *         {@code Minecraft.gui}.</li>
 * </ul>
 *
 * <p>This copy is the 26.2 and 26.3 one: the camera and the screen switch are already modern, and
 * only the keyboard constant is still spelled the old way.
 */
public final class Mc26Platform {
	private Mc26Platform() {
	}

	/** @return the constant naming the keyboard as a source of key presses on this release */
	public static InputConstants.Type keyboardType() {
		return InputConstants.Type.KEYSYM;
	}

	/** @return where the camera is, which is what the outline is thinned against */
	public static Vec3 cameraPosition(GameRenderer renderer) {
		return renderer.mainCamera().position();
	}

	/** Shows {@code screen}, closing whatever was open. */
	public static void openScreen(Minecraft client, Screen screen) {
		client.gui.setScreen(screen);
	}
}

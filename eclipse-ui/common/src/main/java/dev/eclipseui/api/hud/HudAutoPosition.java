package dev.eclipseui.api.hud;

import dev.eclipseui.util.Dim2i;

/**
 * Computes where an element goes while its placement uses {@link HudAnchor#AUTO}.
 */
@FunctionalInterface
public interface HudAutoPosition {
    
    /**
     * Get the top left corner of the element. Only the position of the result is used,
     * see {@link Dim2i#ofPosition(int, int)}.
     *
     * @param screenWidth  scaled width of the screen
     * @param screenHeight scaled height of the screen
     * @param width        width of the element, with its scale applied
     * @param height       height of the element, with its scale applied
     */
    Dim2i locate(int screenWidth, int screenHeight, int width, int height);
}

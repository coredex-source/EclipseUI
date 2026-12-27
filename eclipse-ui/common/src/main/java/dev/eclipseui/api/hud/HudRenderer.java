package dev.eclipseui.api.hud;

import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * Draws a HUD element with its top left corner at (0, 0) and without any scaling.
 * The position and scale are already applied to the graphics.
 */
@FunctionalInterface
public interface HudRenderer {
    
    void render(GuiGraphicsExtractor graphics);
}

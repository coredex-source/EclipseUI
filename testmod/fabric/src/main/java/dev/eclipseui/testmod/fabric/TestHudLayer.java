package dev.eclipseui.testmod.fabric;

import dev.eclipseui.testmod.TestHud;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.gui.GuiGraphicsExtractor;

/**
 * Draws the test HUD. There is no {@code @Override} because the method to implement
 * depends on the game version, only 26.4 and later pass the graphics alone.
 */
public class TestHudLayer implements HudElement {
    
    public void extractRenderState(GuiGraphicsExtractor graphics) {
        TestHud.render(graphics);
    }
    
    public void extractRenderState(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        TestHud.render(graphics);
    }
}

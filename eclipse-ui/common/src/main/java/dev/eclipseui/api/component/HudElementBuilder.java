package dev.eclipseui.api.component;

import dev.eclipseui.api.hud.HudAutoPosition;
import dev.eclipseui.api.hud.HudPlacement;
import dev.eclipseui.api.hud.HudRenderer;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

/**
 * Builder for the elements of a HUD editor. The size, preview and binding are required.
 */
public interface HudElementBuilder {
    
    /**
     * Set the name shown next to the element.
     */
    HudElementBuilder name(Component name);
    
    /**
     * Set the name using a translation key.
     */
    HudElementBuilder name(String translationKey);
    
    /**
     * Set the size of the preview without its scale.
     */
    HudElementBuilder size(int width, int height);
    
    /**
     * Set the size of the preview without its scale, for previews that change.
     */
    HudElementBuilder size(IntSupplier width, IntSupplier height);
    
    /**
     * Set what to draw in the editor. The editor can be opened without a world,
     * so use example data instead of the player.
     */
    HudElementBuilder preview(HudRenderer renderer);
    
    /**
     * Bind to a getter and setter. The setter is only called when the player saves.
     */
    HudElementBuilder binding(Supplier<HudPlacement> getter, Consumer<HudPlacement> setter);
    
    /**
     * Set the default placement. Without it, this is the automatic position if there is one,
     * otherwise the top left corner.
     */
    HudElementBuilder defaultValue(HudPlacement defaultValue);
    
    /**
     * Let the element use {@link dev.eclipseui.api.hud.HudAnchor#AUTO}. Dragging the element away
     * detaches it, dropping it near this position attaches it again.
     */
    HudElementBuilder autoPosition(HudAutoPosition autoPosition);
    
    /**
     * Let the player resize the element. Without this, the scale can not be changed.
     */
    HudElementBuilder scaleRange(float min, float max, float step);
}

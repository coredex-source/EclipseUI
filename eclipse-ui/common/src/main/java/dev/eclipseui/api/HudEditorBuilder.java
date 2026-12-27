package dev.eclipseui.api;

import dev.eclipseui.api.component.HudElementBuilder;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

/**
 * Builder for the screen where players drag HUD elements to where they want them.
 */
public interface HudEditorBuilder {
    
    /**
     * Set the title of the editor.
     */
    HudEditorBuilder title(Component title);
    
    /**
     * Set the title using a translation key.
     */
    HudEditorBuilder title(String translationKey);
    
    /**
     * Set the parent screen to return to when closing.
     */
    HudEditorBuilder parent(Screen parent);
    
    /**
     * Set the visual theme.
     */
    HudEditorBuilder theme(Theme theme);
    
    /**
     * Set a custom theme.
     */
    HudEditorBuilder theme(ThemeData themeData);
    
    /**
     * Add an element. Elements added later are drawn on top.
     */
    HudEditorBuilder element(Consumer<HudElementBuilder> elementBuilder);
    
    /**
     * Set callback for when the player saves. It runs after all bindings are updated.
     */
    HudEditorBuilder onSave(Runnable callback);
    
    /**
     * Build and return the editor.
     */
    Screen build();
}

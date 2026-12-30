package dev.eclipseui.api;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

/**
 * Builder for creating configuration screens.
 */
public interface ConfigScreenBuilder {
    
    /**
     * Set the title of the config screen.
     */
    ConfigScreenBuilder title(Component title);
    
    /**
     * Set the title using a translation key.
     */
    ConfigScreenBuilder title(String translationKey);
    
    /**
     * Set the parent screen to return to when closing.
     */
    ConfigScreenBuilder parent(Screen parent);
    
    /**
     * Set the visual theme.
     */
    ConfigScreenBuilder theme(Theme theme);
    
    /**
     * Set a custom theme.
     */
    ConfigScreenBuilder theme(ThemeData themeData);
    
    /**
     * Set the config data handler.
     */
    ConfigScreenBuilder config(ConfigData config);
    
    /**
     * Add a category to the config screen.
     */
    ConfigScreenBuilder category(Consumer<CategoryBuilder> categoryBuilder);
    
    /**
     * Set callback for writing the config, called when the save button is clicked. If a HUD editor opened
     * from this screen has saved, it is also called when the screen is closed.
     */
    ConfigScreenBuilder onSave(Runnable callback);
    
    /**
     * Set callback for when reset button is clicked. The options are already reset, and the player can still
     * discard that. Changes made by the callback itself are not undone.
     */
    ConfigScreenBuilder onReset(Runnable callback);
    
    /**
     * Set callback for when screen is closed.
     */
    ConfigScreenBuilder onClose(Runnable callback);
    
    /**
     * Enable/disable the save button. Without it, changes can't be discarded and the screen closes without asking.
     */
    ConfigScreenBuilder saveButton(boolean enabled);
    
    /**
     * Enable/disable the reset button.
     */
    ConfigScreenBuilder resetButton(boolean enabled);
    
    /**
     * Build and return the configured screen.
     */
    Screen build();
}

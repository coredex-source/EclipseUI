package dev.eclipseui.api.component;

import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;
import java.util.function.Function;

/**
 * Builder for buttons that run an action or open another screen.
 */
public interface ButtonBuilder {
    
    /**
     * Set the option name, shown on the left.
     */
    ButtonBuilder name(Component name);
    
    /**
     * Set the option name using a translation key.
     */
    ButtonBuilder name(String translationKey);
    
    /**
     * Set an optional description/tooltip.
     */
    ButtonBuilder description(Component description);
    
    /**
     * Set description using a translation key.
     */
    ButtonBuilder description(String translationKey);
    
    /**
     * Set the text on the button.
     */
    ButtonBuilder text(Component text);
    
    /**
     * Set the text on the button using a translation key.
     */
    ButtonBuilder text(String translationKey);
    
    /**
     * Set the action to run on click. It receives the config screen.
     */
    ButtonBuilder onClick(Consumer<Screen> action);
    
    /**
     * Open another screen on click. The function receives the config screen, use it as the parent
     * of the new screen to return to it.
     */
    ButtonBuilder opensScreen(Function<Screen, Screen> screen);
}

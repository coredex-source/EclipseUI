package dev.eclipseui.api.hud;

import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Items for the previews in a HUD editor.
 */
public final class PreviewItems {
    
    private PreviewItems() {}
    
    /**
     * Create an item to draw in a preview. On newer Minecraft versions this also works on the main menu,
     * where {@code new ItemStack(item)} fails. Only use the result for drawing, not in a world.
     */
    public static ItemStack of(Item item) {
        return new ItemStack(item);
    }
}

package dev.eclipseui.api.hud;

import net.minecraft.core.Holder;
import net.minecraft.core.component.DataComponentMap;
import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;

/**
 * Items for the previews in a HUD editor.
 */
public final class PreviewItems {
    
    private PreviewItems() {}
    
    /**
     * Create an item to draw in a preview. This also works on the main menu, where {@code new ItemStack(item)}
     * fails because the game has not loaded the properties of the items yet.
     *
     * <p>Until a world is joined the item only has its model and name. Set everything else the preview needs,
     * like {@link DataComponents#MAX_DAMAGE}. Only use the result for drawing, not in a world.</p>
     */
    public static ItemStack of(Item item) {
        Holder<Item> holder = BuiltInRegistries.ITEM.wrapAsHolder(item);
        if (!holder.areComponentsBound()) {
            holder = Holder.direct(item, DataComponentMap.builder()
                .set(DataComponents.ITEM_MODEL, BuiltInRegistries.ITEM.getKey(item))
                .set(DataComponents.ITEM_NAME, Component.translatable(item.getDescriptionId()))
                .build());
        }
        return new ItemStack(holder);
    }
}

package dev.eclipseui.testmod;

import dev.eclipseui.EclipseUI;
import dev.eclipseui.api.hud.HudAnchor;
import dev.eclipseui.api.hud.HudAutoPosition;
import dev.eclipseui.api.hud.HudPlacement;
import dev.eclipseui.api.hud.PreviewItems;
import dev.eclipseui.util.Dim2i;
import dev.eclipseui.util.GuiGraphicsCompat;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.core.component.DataComponents;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.Identifier;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import java.util.List;

/**
 * HUD elements that are drawn in game and can be moved in the HUD editor.
 */
public final class TestHud {
    
    public static final HudPlacement DEFAULT_COORDINATES = HudPlacement.of(HudAnchor.TOP_LEFT, 4, 4);
    public static final HudPlacement DEFAULT_DURABILITY = HudPlacement.of(HudAnchor.BOTTOM_RIGHT, -5, -5);
    
    // Above the hearts, where the vanilla armor bar is
    private static final HudAutoPosition ARMOR_POSITION = (screenWidth, screenHeight, width, height) ->
        Dim2i.ofPosition(screenWidth / 2 - 91, screenHeight - 40 - height);
    private static final int ARMOR_WIDTH = 81;
    private static final int ARMOR_HEIGHT = 9;
    private static final Identifier ARMOR_SPRITE = Identifier.withDefaultNamespace("hud/armor_full");
    
    private static final List<Item> DURABILITY = List.of(
        Items.DIAMOND_HELMET, Items.DIAMOND_CHESTPLATE, Items.DIAMOND_LEGGINGS, Items.DIAMOND_BOOTS
    );
    private static final int DURABILITY_WIDTH = 44;
    private static final int DURABILITY_ROW = 18;
    
    private TestHud() {}
    
    /**
     * Draw the elements in game.
     */
    public static void render(GuiGraphicsExtractor graphics) {
        // The editor draws the elements itself
        if (EclipseUI.isHudEditorOpen()) {
            return;
        }
        
        TestModConfig config = TestModConfig.get();
        String coordinates = coordinates();
        config.coordinatesHud.render(graphics, font().width(coordinates), 8, g -> renderCoordinates(g, coordinates));
        config.armorHud.render(graphics, ARMOR_WIDTH, ARMOR_HEIGHT, ARMOR_POSITION, TestHud::renderArmor);
        config.durabilityHud.render(graphics, DURABILITY_WIDTH, DURABILITY.size() * DURABILITY_ROW, TestHud::renderDurability);
    }
    
    /**
     * Create the screen to move the elements.
     */
    public static Screen createEditor(Screen parent) {
        TestModConfig config = TestModConfig.get();
        
        return EclipseUI.hudEditor()
            .title(Component.literal("TestMod HUD"))
            .parent(parent)
            .theme(config.theme)
            .onSave(config::save)
            
            // Can be placed anywhere and resized
            .element(e -> e
                .name(Component.literal("Coordinates"))
                .size(() -> font().width(coordinates()), () -> 8)
                .preview(graphics -> renderCoordinates(graphics, coordinates()))
                .binding(() -> config.coordinatesHud, v -> config.coordinatesHud = v)
                .defaultValue(DEFAULT_COORDINATES)
                .scaleRange(0.5f, 3f, 0.25f)
            )
            
            // Follows the vanilla HUD until it is dragged away
            .element(e -> e
                .name(Component.literal("Armor Bar"))
                .size(ARMOR_WIDTH, ARMOR_HEIGHT)
                .preview(TestHud::renderArmor)
                .binding(() -> config.armorHud, v -> config.armorHud = v)
                .autoPosition(ARMOR_POSITION)
                .scaleRange(0.5f, 2f, 0.1f)
            )
            
            // Fixed size
            .element(e -> e
                .name(Component.literal("Durability"))
                .size(DURABILITY_WIDTH, DURABILITY.size() * DURABILITY_ROW)
                .preview(TestHud::renderDurability)
                .binding(() -> config.durabilityHud, v -> config.durabilityHud = v)
                .defaultValue(DEFAULT_DURABILITY)
            )
            
            .build();
    }
    
    private static Font font() {
        return Minecraft.getInstance().font;
    }
    
    private static String coordinates() {
        var player = Minecraft.getInstance().player;
        // There is no player when the editor is opened from the main menu
        return player == null ? "XYZ: 128 / 64 / -512"
            : "XYZ: " + player.getBlockX() + " / " + player.getBlockY() + " / " + player.getBlockZ();
    }
    
    private static void renderCoordinates(GuiGraphicsExtractor graphics, String text) {
        graphics.text(font(), text, 0, 0, 0xFFFFFFFF);
    }
    
    private static void renderArmor(GuiGraphicsExtractor graphics) {
        for (int i = 0; i < 10; i++) {
            GuiGraphicsCompat.blitSprite(graphics, ARMOR_SPRITE, i * 8, 0, 9, 9);
        }
    }
    
    private static void renderDurability(GuiGraphicsExtractor graphics) {
        for (int i = 0; i < DURABILITY.size(); i++) {
            ItemStack stack = PreviewItems.of(DURABILITY.get(i));
            stack.set(DataComponents.MAX_DAMAGE, 100);
            stack.set(DataComponents.DAMAGE, i * 25);
            graphics.fakeItem(stack, 0, i * DURABILITY_ROW + 1);
            graphics.itemDecorations(font(), stack, 0, i * DURABILITY_ROW + 1);
            graphics.text(font(), (100 - i * 25) + "%", 20, i * DURABILITY_ROW + 5, 0xFFFFFFFF);
        }
    }
}

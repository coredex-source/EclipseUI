package dev.eclipseui.impl;

import dev.eclipseui.api.HudEditorBuilder;
import dev.eclipseui.api.Theme;
import dev.eclipseui.api.ThemeData;
import dev.eclipseui.api.component.HudElementBuilder;
import dev.eclipseui.api.hud.HudAnchor;
import dev.eclipseui.api.hud.HudAutoPosition;
import dev.eclipseui.api.hud.HudPlacement;
import dev.eclipseui.api.hud.HudRenderer;
import dev.eclipseui.gui.screen.HudEditorScreen;
import dev.eclipseui.gui.theme.ThemeRegistry;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;

/**
 * Implementation of HudEditorBuilder.
 */
public class HudEditorBuilderImpl implements HudEditorBuilder {
    
    private Component title = Component.translatable("eclipseui.hud.title");
    private @Nullable Screen parent;
    private ThemeData theme = ThemeRegistry.get(Theme.MODERN);
    private final List<HudEditorScreen.ElementData> elements = new ArrayList<>();
    private @Nullable Runnable onSave;
    
    @Override
    public HudEditorBuilder title(Component title) { this.title = title; return this; }
    @Override
    public HudEditorBuilder title(String translationKey) { this.title = Component.translatable(translationKey); return this; }
    @Override
    public HudEditorBuilder parent(Screen parent) { this.parent = parent; return this; }
    @Override
    public HudEditorBuilder theme(Theme theme) { this.theme = ThemeRegistry.get(theme); return this; }
    @Override
    public HudEditorBuilder theme(ThemeData themeData) { this.theme = themeData; return this; }
    @Override
    public HudEditorBuilder onSave(Runnable callback) { this.onSave = callback; return this; }
    
    @Override
    public HudEditorBuilder element(Consumer<HudElementBuilder> elementBuilder) {
        HudElementBuilderImpl builder = new HudElementBuilderImpl();
        elementBuilder.accept(builder);
        elements.add(builder.build());
        return this;
    }
    
    @Override
    public Screen build() {
        return new HudEditorScreen(title, parent, theme, elements, onSave);
    }
    
    // HUD element builder implementation
    static class HudElementBuilderImpl implements HudElementBuilder {
        private Component name = Component.empty();
        private @Nullable IntSupplier width;
        private @Nullable IntSupplier height;
        private @Nullable HudRenderer preview;
        private @Nullable Supplier<HudPlacement> getter;
        private @Nullable Consumer<HudPlacement> setter;
        private @Nullable HudPlacement defaultValue;
        private @Nullable HudAutoPosition autoPosition;
        private float minScale = 1f;
        private float maxScale = 1f;
        private float scaleStep = 0f;
        
        @Override
        public HudElementBuilder name(Component name) { this.name = name; return this; }
        @Override
        public HudElementBuilder name(String key) { this.name = Component.translatable(key); return this; }
        @Override
        public HudElementBuilder size(int width, int height) { return size(() -> width, () -> height); }
        @Override
        public HudElementBuilder size(IntSupplier width, IntSupplier height) {
            this.width = width; this.height = height; return this;
        }
        @Override
        public HudElementBuilder preview(HudRenderer renderer) { this.preview = renderer; return this; }
        @Override
        public HudElementBuilder binding(Supplier<HudPlacement> getter, Consumer<HudPlacement> setter) {
            this.getter = getter; this.setter = setter; return this;
        }
        @Override
        public HudElementBuilder defaultValue(HudPlacement val) { this.defaultValue = val; return this; }
        @Override
        public HudElementBuilder autoPosition(HudAutoPosition autoPosition) { this.autoPosition = autoPosition; return this; }
        @Override
        public HudElementBuilder scaleRange(float min, float max, float step) {
            if (!(min > 0f && max >= min && step > 0f)) {
                throw new IllegalArgumentException("Invalid scale range: " + min + " to " + max + ", step " + step);
            }
            this.minScale = min; this.maxScale = max; this.scaleStep = step; return this;
        }
        
        private HudEditorScreen.ElementData build() {
            if (width == null || height == null || preview == null || getter == null || setter == null) {
                throw new IllegalStateException("HUD element '" + name.getString() + "' needs a size, a preview and a binding");
            }
            HudPlacement fallback = autoPosition != null ? HudPlacement.auto() : HudPlacement.of(HudAnchor.TOP_LEFT, 0, 0);
            return new HudEditorScreen.ElementData(
                name, width, height, preview, getter, setter,
                defaultValue != null ? defaultValue : fallback,
                autoPosition, minScale, maxScale, scaleStep
            );
        }
    }
}

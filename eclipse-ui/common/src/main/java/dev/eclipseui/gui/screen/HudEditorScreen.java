package dev.eclipseui.gui.screen;

import com.mojang.blaze3d.platform.InputConstants;
import dev.eclipseui.api.ThemeData;
import dev.eclipseui.api.hud.HudAnchor;
import dev.eclipseui.api.hud.HudAutoPosition;
import dev.eclipseui.api.hud.HudPlacement;
import dev.eclipseui.api.hud.HudRenderer;
import dev.eclipseui.gui.widget.FlatButtonWidget;
import dev.eclipseui.util.Dim2i;
import dev.eclipseui.util.GuiGraphicsCompat;
import dev.eclipseui.util.MinecraftScreenCompat;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.util.FormattedCharSequence;
import org.jetbrains.annotations.Nullable;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.function.Consumer;
import java.util.function.IntSupplier;
import java.util.function.Supplier;
import java.util.function.ToIntFunction;

/**
 * Screen where HUD elements are placed by dragging them.
 * Changes are only written to the bindings when the player saves.
 */
public class HudEditorScreen extends Screen {
    
    private static final ResourceLocation HOTBAR_SPRITE = ResourceLocation.withDefaultNamespace("hud/hotbar");
    private static final int HOTBAR_WIDTH = 182;
    private static final int HOTBAR_HEIGHT = 22;
    
    private static final int SNAP_DISTANCE = 4;
    private static final int DRAG_THRESHOLD = 2;
    private static final int LARGE_STEP = 10;
    
    // Items are drawn up to a depth of about 230
    private static final int LAYER_DEPTH = 400;
    
    private static final int BUTTON_WIDTH = 64;
    private static final int BUTTON_HEIGHT = 20;
    private static final int SPACING = 4;
    private static final int PADDING = 8;
    
    private static @Nullable HudEditorScreen active;
    
    private final @Nullable Screen parent;
    private final ThemeData theme;
    private final List<Element> elements;
    private final @Nullable Runnable onSave;
    
    private final List<FlatButtonWidget> buttons = new ArrayList<>();
    private FlatButtonWidget resetButton;
    private List<FormattedCharSequence> hint = List.of();
    private Dim2i panel = Dim2i.ofSize(0, 0);
    
    private @Nullable Element selected;
    private boolean dragging = false;
    private boolean dragMoved = false;
    private double dragStartX;
    private double dragStartY;
    private double grabX;
    private double grabY;
    private int guideX = -1;
    private int guideY = -1;
    
    public HudEditorScreen(
        Component title,
        @Nullable Screen parent,
        ThemeData theme,
        List<ElementData> elements,
        @Nullable Runnable onSave
    ) {
        super(title);
        this.parent = parent;
        this.theme = theme;
        this.elements = elements.stream().map(Element::new).toList();
        this.onSave = onSave;
    }
    
    /**
     * Check if an editor is currently shown.
     */
    public static boolean isOpen() {
        return active != null;
    }
    
    @Override
    public void added() {
        super.added();
        active = this;
    }
    
    @Override
    public void removed() {
        super.removed();
        stopDragging();
        if (active == this) {
            active = null;
        }
    }
    
    @Override
    protected void init() {
        super.init();
        
        this.buttons.clear();
        this.resetButton = addButton("eclipseui.button.reset", this::resetSelected);
        addButton("eclipseui.button.reset_all", this::resetAll);
        addButton("eclipseui.button.cancel", this::close);
        addButton("eclipseui.button.save", this::save);
        
        layoutPanel();
    }
    
    private FlatButtonWidget addButton(String translationKey, Runnable action) {
        FlatButtonWidget button = new FlatButtonWidget(
            Dim2i.ofSize(BUTTON_WIDTH, BUTTON_HEIGHT), this.theme, Component.translatable(translationKey)
        );
        button.onClick(btn -> action.run());
        this.buttons.add(button);
        return button;
    }
    
    /**
     * Place the panel in the center, or above or below it if there is an element in the way.
     */
    private void layoutPanel() {
        int buttonsWidth = this.buttons.size() * (BUTTON_WIDTH + SPACING) - SPACING;
        this.hint = this.font.split(Component.translatable("eclipseui.hud.hint"), buttonsWidth);
        
        int width = buttonsWidth + PADDING * 2;
        int height = PADDING * 2 + (this.hint.size() + 1) * (this.font.lineHeight + 2) + SPACING + BUTTON_HEIGHT;
        int x = (this.width - width) / 2;
        int free = this.height - height;
        
        this.panel = new Dim2i(x, free / 2, width, height);
        for (int y : new int[] { free / 2, free / 4, free * 3 / 4, 0, free }) {
            Dim2i candidate = new Dim2i(x, y, width, height);
            if (this.elements.stream().noneMatch(element -> areaOf(element).overlaps(candidate))) {
                this.panel = candidate;
                break;
            }
        }
        
        int buttonX = this.panel.x() + PADDING;
        for (FlatButtonWidget button : this.buttons) {
            button.setDim(new Dim2i(buttonX, this.panel.getLimitY() - PADDING - BUTTON_HEIGHT, BUTTON_WIDTH, BUTTON_HEIGHT));
            buttonX += BUTTON_WIDTH + SPACING;
        }
    }
    
    // Actions
    
    private void resetSelected() {
        if (this.selected != null) {
            this.selected.placement = this.selected.data.defaultValue();
            layoutPanel();
        }
    }
    
    private void resetAll() {
        for (Element element : this.elements) {
            element.placement = element.data.defaultValue();
        }
        layoutPanel();
    }
    
    private void save() {
        for (Element element : this.elements) {
            element.data.setter().accept(element.placement);
            element.saved = element.placement;
        }
        if (this.onSave != null) {
            this.onSave.run();
        }
        if (this.parent instanceof EclipseConfigScreen configScreen) {
            configScreen.onHudEditorSaved();
        }
        close();
    }
    
    private void close() {
        MinecraftScreenCompat.setScreen(this.minecraft, this.parent);
    }
    
    @Override
    public void onClose() {
        if (this.elements.stream().allMatch(element -> element.placement.equals(element.saved))) {
            close();
            return;
        }
        
        MinecraftScreenCompat.setScreen(this.minecraft, new ConfirmationScreen(
            this,
            Component.translatable("eclipseui.confirm.unsaved_changes.title"),
            Component.translatable("eclipseui.confirm.unsaved_changes.message"),
            confirmed -> {
                if (confirmed) {
                    close();
                } else {
                    MinecraftScreenCompat.setScreen(this.minecraft, this);
                }
            }
        ));
    }
    
    // Elements
    
    private Dim2i areaOf(Element element) {
        return areaOf(element, element.placement);
    }
    
    private Dim2i areaOf(Element element, HudPlacement placement) {
        ElementData data = element.data;
        return placement.resolve(this.width, this.height, data.width().getAsInt(), data.height().getAsInt(), data.autoPosition());
    }
    
    private @Nullable Element elementAt(double x, double y) {
        // The selected element is drawn on top of the others
        if (this.selected != null && areaOf(this.selected).containsCursor(x, y)) {
            return this.selected;
        }
        for (Element element : this.elements.reversed()) {
            if (areaOf(element).containsCursor(x, y)) {
                return element;
            }
        }
        return null;
    }
    
    private void stopDragging() {
        this.dragging = false;
        this.guideX = -1;
        this.guideY = -1;
    }
    
    /**
     * Move an element to a position on the screen, snapping it to its surroundings.
     */
    private void moveTo(Element element, int targetX, int targetY, boolean snap) {
        ElementData data = element.data;
        Dim2i area = areaOf(element);
        int x = Math.clamp(targetX, 0, Math.max(0, this.width - area.width()));
        int y = Math.clamp(targetY, 0, Math.max(0, this.height - area.height()));
        this.guideX = -1;
        this.guideY = -1;
        
        if (snap) {
            if (data.autoPosition() != null) {
                HudPlacement attached = HudPlacement.auto().withScale(element.placement.scale());
                Dim2i attachedArea = areaOf(element, attached);
                if (Math.abs(attachedArea.x() - x) <= SNAP_DISTANCE && Math.abs(attachedArea.y() - y) <= SNAP_DISTANCE) {
                    element.placement = attached;
                    return;
                }
            }
            
            List<Dim2i> others = this.elements.stream().filter(other -> other != element).map(this::areaOf).toList();
            Snap snapX = Snap.find(x, area.width(), this.width, others, Dim2i::x, Dim2i::width);
            Snap snapY = Snap.find(y, area.height(), this.height, others, Dim2i::y, Dim2i::height);
            x = Math.clamp(snapX.position(), 0, Math.max(0, this.width - area.width()));
            y = Math.clamp(snapY.position(), 0, Math.max(0, this.height - area.height()));
            this.guideX = snapX.line();
            this.guideY = snapY.line();
        }
        
        element.placement = HudPlacement.at(
            x, y, this.width, this.height, data.width().getAsInt(), data.height().getAsInt(), element.placement.scale()
        );
    }
    
    // Input
    
    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int mouseButton) {
        for (FlatButtonWidget button : this.buttons) {
            if (button.mouseClicked(mouseX, mouseY, mouseButton)) {
                return true;
            }
        }
        
        if (mouseButton != InputConstants.MOUSE_BUTTON_LEFT) {
            return super.mouseClicked(mouseX, mouseY, mouseButton);
        }
        
        Element element = elementAt(mouseX, mouseY);
        if (element != null) {
            Dim2i area = areaOf(element);
            this.selected = element;
            this.dragging = true;
            this.dragMoved = false;
            this.dragStartX = mouseX;
            this.dragStartY = mouseY;
            this.grabX = mouseX - area.x();
            this.grabY = mouseY - area.y();
        } else if (!this.panel.containsCursor(mouseX, mouseY)) {
            this.selected = null;
        }
        return true;
    }
    
    @Override
    public boolean mouseDragged(double mouseX, double mouseY, int button, double deltaX, double deltaY) {
        if (!this.dragging || this.selected == null) {
            return super.mouseDragged(mouseX, mouseY, button, deltaX, deltaY);
        }
        
        // Don't move the element when the mouse slips during a click
        if (Math.abs(mouseX - this.dragStartX) >= DRAG_THRESHOLD || Math.abs(mouseY - this.dragStartY) >= DRAG_THRESHOLD) {
            this.dragMoved = true;
        }
        if (this.dragMoved) {
            moveTo(
                this.selected,
                (int) Math.round(mouseX - this.grabX),
                (int) Math.round(mouseY - this.grabY),
                !hasShiftDown()
            );
        }
        return true;
    }
    
    @Override
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        if (this.dragging && button == InputConstants.MOUSE_BUTTON_LEFT) {
            stopDragging();
            layoutPanel();
            return true;
        }
        return super.mouseReleased(mouseX, mouseY, button);
    }
    
    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        Element element = this.dragging ? null : elementAt(mouseX, mouseY);
        if (element == null || verticalAmount == 0) {
            return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
        }
        
        this.selected = element;
        ElementData data = element.data;
        if (data.scaleStep() > 0) {
            // Count in steps, so that rounding errors don't add up
            float steps = Math.round(element.placement.scale() / data.scaleStep()) + Math.signum((float) verticalAmount);
            float scale = Math.round(steps * data.scaleStep() * 1000f) / 1000f;
            element.placement = element.placement.withScale(Math.clamp(scale, data.minScale(), data.maxScale()));
            layoutPanel();
        }
        return true;
    }
    
    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        int step = hasShiftDown() ? LARGE_STEP : 1;
        switch (keyCode) {
            case InputConstants.KEY_LEFT:
                return nudgeSelected(-step, 0);
            case InputConstants.KEY_RIGHT:
                return nudgeSelected(step, 0);
            case InputConstants.KEY_UP:
                return nudgeSelected(0, -step);
            case InputConstants.KEY_DOWN:
                return nudgeSelected(0, step);
            case InputConstants.KEY_TAB:
                selectNext(hasShiftDown() ? -1 : 1);
                return true;
            default:
                return super.keyPressed(keyCode, scanCode, modifiers);
        }
    }
    
    private boolean nudgeSelected(int x, int y) {
        if (this.selected == null || this.dragging) {
            return false;
        }
        
        HudPlacement placement = this.selected.placement;
        Dim2i area = areaOf(this.selected);
        if (placement.anchor() != HudAnchor.AUTO) {
            moveTo(this.selected, area.x() + x, area.y() + y, false);
        } else {
            // Stay attached, but don't let the offset grow past the edge of the screen
            HudPlacement moved = placement.withOffset(placement.offsetX() + x, placement.offsetY() + y);
            if (!areaOf(this.selected, moved).equals(area)) {
                this.selected.placement = moved;
            }
        }
        layoutPanel();
        return true;
    }
    
    private void selectNext(int direction) {
        if (this.dragging || this.elements.isEmpty()) {
            return;
        }
        int index = this.selected == null ? (direction > 0 ? -1 : 0) : this.elements.indexOf(this.selected);
        this.selected = this.elements.get(Math.floorMod(index + direction, this.elements.size()));
    }
    
    // Rendering
    
    @Override
    public void renderBackground(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        if (this.minecraft.level == null) {
            super.renderBackground(graphics, mouseX, mouseY, delta);
        } else {
            // Keeps the world and the vanilla HUD visible instead of blurring them
            graphics.fill(0, 0, this.width, this.height, 0x40000000);
        }
    }
    
    @Override
    public void render(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        this.renderBackground(graphics, mouseX, mouseY, delta);
        
        if (this.minecraft.level == null) {
            // There is no HUD without a world, show the hotbar for orientation
            GuiGraphicsCompat.blitSprite(
                graphics, HOTBAR_SPRITE,
                (this.width - HOTBAR_WIDTH) / 2, this.height - HOTBAR_HEIGHT, HOTBAR_WIDTH, HOTBAR_HEIGHT
            );
        }
        
        graphics.pose().pushPose();
        Element hovered = this.dragging ? this.selected : elementAt(mouseX, mouseY);
        for (Element element : this.elements) {
            if (element != this.selected) {
                renderElement(graphics, element, element == hovered ? 0xFFFFFFFF : 0x80FFFFFF);
            }
        }
        if (this.selected != null) {
            graphics.pose().translate(0, 0, LAYER_DEPTH);
            renderElement(graphics, this.selected, this.theme.accentPrimary());
        }
        
        graphics.pose().translate(0, 0, LAYER_DEPTH);
        if (this.guideX >= 0) {
            int x = Math.min(this.guideX, this.width - 1);
            graphics.fill(x, 0, x + 1, this.height, this.theme.accentPrimary());
        }
        if (this.guideY >= 0) {
            int y = Math.min(this.guideY, this.height - 1);
            graphics.fill(0, y, this.width, y + 1, this.theme.accentPrimary());
        }
        
        if (!this.dragging) {
            renderPanel(graphics, mouseX, mouseY, delta);
        }
        
        graphics.pose().translate(0, 0, LAYER_DEPTH);
        if (this.selected != null) {
            renderLabel(graphics, this.selected, describe(this.selected));
        }
        if (hovered != null && hovered != this.selected) {
            renderLabel(graphics, hovered, hovered.data.name());
        }
        graphics.pose().popPose();
    }
    
    private void renderElement(GuiGraphics graphics, Element element, int outlineColor) {
        ElementData data = element.data;
        Dim2i area = areaOf(element);
        graphics.fill(area.x(), area.y(), area.getLimitX(), area.getLimitY(), 0x30FFFFFF);
        element.placement.render(graphics, data.width().getAsInt(), data.height().getAsInt(), data.autoPosition(), data.preview());
        graphics.renderOutline(area.x() - 1, area.y() - 1, area.width() + 2, area.height() + 2, outlineColor);
    }
    
    private void renderPanel(GuiGraphics graphics, int mouseX, int mouseY, float delta) {
        boolean vanilla = this.theme.useVanillaWidgets();
        graphics.fill(
            this.panel.x(), this.panel.y(), this.panel.getLimitX(), this.panel.getLimitY(),
            vanilla ? 0xC0101010 : this.theme.backgroundSecondary()
        );
        graphics.renderOutline(this.panel.x(), this.panel.y(), this.panel.width(), this.panel.height(), this.theme.divider());
        
        int y = this.panel.y() + PADDING;
        graphics.drawCenteredString(this.font, this.title, this.panel.getCenterX(), y, this.theme.textPrimary());
        for (FormattedCharSequence line : this.hint) {
            y += this.font.lineHeight + 2;
            graphics.drawCenteredString(this.font, line, this.panel.getCenterX(), y, this.theme.textSecondary());
        }
        
        this.resetButton.setEnabled(this.selected != null);
        for (FlatButtonWidget button : this.buttons) {
            button.render(graphics, mouseX, mouseY, delta);
        }
    }
    
    /**
     * Draw a label above the element, or below it if there is not enough space.
     */
    private void renderLabel(GuiGraphics graphics, Element element, Component text) {
        Dim2i area = areaOf(element);
        int width = this.font.width(text) + 6;
        int height = this.font.lineHeight + 4;
        int x = Math.clamp(area.getCenterX() - width / 2, 0, Math.max(0, this.width - width));
        int y = area.y() - height - 3;
        if (y < 0) {
            y = Math.min(area.getLimitY() + 3, this.height - height);
        }
        
        graphics.fill(x, y, x + width, y + height, 0xE0101010);
        graphics.drawString(this.font, text, x + 3, y + 3, 0xFFFFFFFF, false);
    }
    
    private Component describe(Element element) {
        HudPlacement placement = element.placement;
        Component anchor = Component.translatable("eclipseui.hud.anchor." + placement.anchor().name().toLowerCase(Locale.ROOT));
        String details = "";
        if (placement.offsetX() != 0 || placement.offsetY() != 0) {
            details += String.format(Locale.ROOT, " %+d, %+d", placement.offsetX(), placement.offsetY());
        }
        if (element.data.scaleStep() > 0) {
            details += " (" + Math.round(placement.scale() * 100) + "%)";
        }
        return Component.empty().append(element.data.name()).append(": ").append(anchor).append(details);
    }
    
    /**
     * Data class for an element as defined by the mod.
     */
    public record ElementData(
        Component name,
        IntSupplier width,
        IntSupplier height,
        HudRenderer preview,
        Supplier<HudPlacement> getter,
        Consumer<HudPlacement> setter,
        HudPlacement defaultValue,
        @Nullable HudAutoPosition autoPosition,
        float minScale,
        float maxScale,
        float scaleStep
    ) {}
    
    private static class Element {
        private final ElementData data;
        private HudPlacement saved;
        private HudPlacement placement;
        
        private Element(ElementData data) {
            this.data = data;
            HudPlacement current = data.getter().get();
            this.saved = current != null ? current : data.defaultValue();
            this.placement = this.saved;
        }
    }
    
    /**
     * The position that lines an element up, and the line it then touches (-1 for none).
     */
    private record Snap(int position, int line) {
        
        private static Snap find(
            int position, int size, int screenSize,
            List<Dim2i> others, ToIntFunction<Dim2i> start, ToIntFunction<Dim2i> length
        ) {
            List<Snap> targets = new ArrayList<>();
            addTargets(targets, size, 0, screenSize);
            for (Dim2i other : others) {
                int otherStart = start.applyAsInt(other);
                int otherSize = length.applyAsInt(other);
                addTargets(targets, size, otherStart, otherSize);
                // Next to each other
                targets.add(new Snap(otherStart - size, otherStart));
                targets.add(new Snap(otherStart + otherSize, otherStart + otherSize));
            }
            
            return targets.stream()
                .filter(target -> Math.abs(target.position - position) <= SNAP_DISTANCE)
                .min(Comparator.comparingInt(target -> Math.abs(target.position - position)))
                .orElse(new Snap(position, -1));
        }
        
        private static void addTargets(List<Snap> targets, int size, int areaStart, int areaSize) {
            targets.add(new Snap(areaStart, areaStart));
            targets.add(new Snap(areaStart + Math.round((areaSize - size) / 2f), areaStart + areaSize / 2));
            targets.add(new Snap(areaStart + areaSize - size, areaStart + areaSize));
        }
    }
}

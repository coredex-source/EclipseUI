package dev.eclipseui.api.hud;

import dev.eclipseui.util.Dim2i;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import org.jetbrains.annotations.Nullable;

/**
 * Where a HUD element is and how large it is. This is the value to store in your config,
 * it can be read and written by Gson as is.
 *
 * <p>Use {@link #render} or {@link #resolve} to draw the element in game. The HUD editor uses the
 * same methods, so an element always ends up exactly where the player placed it.</p>
 *
 * @param anchor  the point of the screen the element is attached to
 * @param offsetX distance from the anchor in pixels, positive values go right
 * @param offsetY distance from the anchor in pixels, positive values go down
 * @param scale   size multiplier
 */
public record HudPlacement(HudAnchor anchor, int offsetX, int offsetY, float scale) {
    
    /**
     * Replaces values that a hand-edited or outdated config file may contain.
     */
    public HudPlacement {
        if (anchor == null) {
            anchor = HudAnchor.TOP_LEFT;
        }
        if (!(scale > 0f) || Float.isInfinite(scale)) {
            scale = 1f;
        }
    }
    
    /**
     * Create a placement with a scale of 1.
     */
    public static HudPlacement of(HudAnchor anchor, int offsetX, int offsetY) {
        return new HudPlacement(anchor, offsetX, offsetY, 1f);
    }
    
    /**
     * Create a placement that uses the position chosen by the mod, see {@link HudAutoPosition}.
     */
    public static HudPlacement auto() {
        return of(HudAnchor.AUTO, 0, 0);
    }
    
    /**
     * Create the placement that puts the top left corner of an element at the given position,
     * attached to the nearest anchor.
     *
     * @param width  width of the element without its scale
     * @param height height of the element without its scale
     */
    public static HudPlacement at(int x, int y, int screenWidth, int screenHeight, int width, int height, float scale) {
        int scaledWidth = scaled(width, scale);
        int scaledHeight = scaled(height, scale);
        HudAnchor anchor = HudAnchor.nearest(x + scaledWidth / 2, y + scaledHeight / 2, screenWidth, screenHeight);
        return new HudPlacement(
            anchor,
            x - anchored(screenWidth, scaledWidth, anchor.factorX()),
            y - anchored(screenHeight, scaledHeight, anchor.factorY()),
            scale
        );
    }
    
    public HudPlacement withOffset(int offsetX, int offsetY) {
        return new HudPlacement(this.anchor, offsetX, offsetY, this.scale);
    }
    
    public HudPlacement withScale(float scale) {
        return new HudPlacement(this.anchor, this.offsetX, this.offsetY, scale);
    }
    
    /**
     * Get the area the element covers on the screen, with its scale applied.
     *
     * @param width  width of the element without its scale
     * @param height height of the element without its scale
     */
    public Dim2i resolve(int screenWidth, int screenHeight, int width, int height) {
        return resolve(screenWidth, screenHeight, width, height, null);
    }
    
    /**
     * Get the area the element covers on the screen, with its scale applied. The element is kept
     * inside the screen, so it stays reachable when the window or the GUI scale changes.
     *
     * @param width        width of the element without its scale
     * @param height       height of the element without its scale
     * @param autoPosition position to use for {@link HudAnchor#AUTO}
     */
    public Dim2i resolve(int screenWidth, int screenHeight, int width, int height, @Nullable HudAutoPosition autoPosition) {
        int scaledWidth = scaled(width, this.scale);
        int scaledHeight = scaled(height, this.scale);
        
        int x = anchored(screenWidth, scaledWidth, this.anchor.factorX());
        int y = anchored(screenHeight, scaledHeight, this.anchor.factorY());
        if (this.anchor == HudAnchor.AUTO && autoPosition != null) {
            Dim2i position = autoPosition.locate(screenWidth, screenHeight, scaledWidth, scaledHeight);
            x = position.x();
            y = position.y();
        }
        
        return new Dim2i(
            Math.clamp(x + this.offsetX, 0, Math.max(0, screenWidth - scaledWidth)),
            Math.clamp(y + this.offsetY, 0, Math.max(0, screenHeight - scaledHeight)),
            scaledWidth,
            scaledHeight
        );
    }
    
    /**
     * Draw an element at this placement.
     *
     * @param width  width of the element without its scale
     * @param height height of the element without its scale
     */
    public void render(GuiGraphicsExtractor graphics, int width, int height, HudRenderer renderer) {
        render(graphics, width, height, null, renderer);
    }
    
    /**
     * Draw an element at this placement.
     *
     * @param width        width of the element without its scale
     * @param height       height of the element without its scale
     * @param autoPosition position to use for {@link HudAnchor#AUTO}
     */
    public void render(GuiGraphicsExtractor graphics, int width, int height, @Nullable HudAutoPosition autoPosition, HudRenderer renderer) {
        Dim2i area = resolve(graphics.guiWidth(), graphics.guiHeight(), width, height, autoPosition);
        graphics.pose().pushMatrix();
        graphics.pose().translate(area.x(), area.y());
        graphics.pose().scale(this.scale, this.scale);
        renderer.render(graphics);
        graphics.pose().popMatrix();
    }
    
    private static int scaled(int size, float scale) {
        return Math.max(1, Math.round(size * scale));
    }
    
    private static int anchored(int screenSize, int size, float factor) {
        return Math.round((screenSize - size) * factor);
    }
}

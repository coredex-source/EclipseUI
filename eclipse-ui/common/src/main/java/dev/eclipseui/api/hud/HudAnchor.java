package dev.eclipseui.api.hud;

/**
 * The point of the screen a HUD element is attached to.
 *
 * <p>The same point of the element is used, so an element anchored to {@link #BOTTOM_RIGHT}
 * keeps its bottom right corner in place when its size changes.</p>
 */
public enum HudAnchor {
    /**
     * The mod decides the position, see {@link HudAutoPosition}. Use it for elements that follow
     * something else on the screen, such as a bar that sits on top of the vanilla hearts.
     */
    AUTO(0f, 0f),
    TOP_LEFT(0f, 0f),
    TOP_CENTER(0.5f, 0f),
    TOP_RIGHT(1f, 0f),
    MIDDLE_LEFT(0f, 0.5f),
    CENTER(0.5f, 0.5f),
    MIDDLE_RIGHT(1f, 0.5f),
    BOTTOM_LEFT(0f, 1f),
    BOTTOM_CENTER(0.5f, 1f),
    BOTTOM_RIGHT(1f, 1f);
    
    private final float factorX;
    private final float factorY;
    
    HudAnchor(float factorX, float factorY) {
        this.factorX = factorX;
        this.factorY = factorY;
    }
    
    /**
     * Position on the X axis, from 0 (left) to 1 (right).
     */
    public float factorX() {
        return this.factorX;
    }
    
    /**
     * Position on the Y axis, from 0 (top) to 1 (bottom).
     */
    public float factorY() {
        return this.factorY;
    }
    
    /**
     * Get the anchor of the screen region (a 3x3 grid) that contains the given point.
     */
    public static HudAnchor nearest(int x, int y, int screenWidth, int screenHeight) {
        int column = region(x, screenWidth);
        int row = region(y, screenHeight);
        // Skip AUTO, the rest is ordered row by row
        return values()[1 + row * 3 + column];
    }
    
    private static int region(int position, int size) {
        if (position * 3 < size) return 0;
        return position * 3 > size * 2 ? 2 : 1;
    }
}

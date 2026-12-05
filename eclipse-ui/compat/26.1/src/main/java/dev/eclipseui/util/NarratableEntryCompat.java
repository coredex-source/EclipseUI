package dev.eclipseui.util;

import net.minecraft.client.gui.narration.NarratableEntry;

public interface NarratableEntryCompat extends NarratableEntry {

    boolean isFocused();

    boolean isHovered();

    @Override
    default NarrationPriority narrationPriority() {
        if (this.isFocused()) {
            return NarrationPriority.FOCUSED;
        }
        return this.isHovered() ? NarrationPriority.HOVERED : NarrationPriority.NONE;
    }
}

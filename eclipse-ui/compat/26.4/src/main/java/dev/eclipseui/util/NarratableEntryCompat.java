package dev.eclipseui.util;

import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.narration.NarrationTrigger;

public interface NarratableEntryCompat extends NarratableEntry {

    boolean isFocused();

    boolean isHovered();

    @Override
    default NarrationPriority narrationPriority(NarrationTrigger trigger) {
        return NarrationPriority.of(this.isFocused(), this.isHovered(), trigger);
    }
}

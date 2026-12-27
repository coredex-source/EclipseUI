package dev.eclipseui.gui.widget;

import dev.eclipseui.api.ThemeData;
import dev.eclipseui.util.Dim2i;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.gui.narration.NarratedElementType;
import net.minecraft.client.gui.narration.NarrationElementOutput;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

import java.util.function.Consumer;

/**
 * A config entry with a button that runs an action. It has no value.
 */
public class ButtonOptionWidget extends OptionWidget {
    
    private static final int MIN_BUTTON_WIDTH = 80;
    
    private final FlatButtonWidget button;
    
    public ButtonOptionWidget(Dim2i dim, ThemeData theme, Component name, Component text, Consumer<Screen> onClick) {
        super(dim, theme, name);
        this.button = new FlatButtonWidget(dim, theme, text).onClick(btn -> onClick.accept(this.hostScreen));
    }
    
    @Override
    public void setDim(Dim2i dim) {
        super.setDim(dim);
        
        Dim2i controlDim = getControlDim();
        int textWidth = Minecraft.getInstance().font.width(this.button.getText());
        int width = Math.min(controlDim.width(), Math.max(MIN_BUTTON_WIDTH, textWidth + 16));
        this.button.setDim(new Dim2i(controlDim.x(), controlDim.getCenterY() - ROW_HEIGHT / 2, width, ROW_HEIGHT));
    }
    
    @Override
    protected void renderControl(GuiGraphicsExtractor graphics, int mouseX, int mouseY, float delta) {
        this.button.setEnabled(this.enabled);
        this.button.extractRenderState(graphics, mouseX, mouseY, delta);
    }
    
    @Override
    protected boolean onMouseClicked(double mouseX, double mouseY, int button) {
        return this.button.handleMouseClicked(mouseX, mouseY, button);
    }
    
    @Override
    public void resetToDefault() {
        // Nothing to reset
    }
    
    @Override
    public void updateNarration(NarrationElementOutput output) {
        output.add(NarratedElementType.TITLE, this.name);
        output.add(NarratedElementType.USAGE, this.button.getText());
    }
}

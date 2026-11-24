package mc.mod.meknt.client.gui.abc;

import org.jetbrains.annotations.NotNull;

import mc.mod.meknt.MekNT;
import mekanism.client.gui.IGuiWrapper;
import mekanism.client.gui.element.GuiElement;
import net.minecraft.client.gui.GuiGraphics;

public class GUISlotProgress extends GuiElement {

    private int p;
    private int max = 0;

    public GUISlotProgress(IGuiWrapper gui, int x, int y, int max) {
        super(gui, x, y, 16, 16);
        this.p = 0;
        this.max = max;
    }

    public void setProgress(int i) {
        this.p = i;
    }

    @Override 
    public void renderForeground(@NotNull GuiGraphics graph, int mouseX, int mouseY) {
        super.renderForeground(graph, mouseX, mouseY);
        MekNT.LOGGER.debug("{}", (int)(((double) p / (double) max) * height));
        graph.fill(relativeX, relativeY, relativeX + width, relativeY + (int)(((double) p / (double) max) * height), 0x88ffffff);
    }

    @Override
    public boolean isMouseOver(double mouseX, double mouseY) {
        return false; // 永远不被判定鼠标悬浮
    }

    @Override
    public boolean mouseClicked(double mouseX, double mouseY, int button) {
        return false;
    }

    @Override 
    public boolean mouseReleased(double mouseX, double mouseY, int button) {
        return false;
    }

    @Override 
    public boolean mouseDragged(double mouseX, double mouseY, int button, double p1, double p2) {
        return false;
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double xDelta, double yDelta) {
        return false;
    }

    @Override
    public boolean keyPressed(int keyCode, int scanCode, int modifiers) {
        return false;
    }

    @Override
    public boolean charTyped(char c, int keyCode) {
        return false;
    }
    
}

package mc.mod.meknt.client.gui.icf;

import mekanism.client.gui.GuiMekanismTile;
import mekanism.client.gui.element.GuiElement;
import mekanism.client.gui.element.bar.GuiBar;
import mekanism.client.gui.element.bar.GuiHorizontalPowerBar;
import mekanism.client.gui.element.gauge.GaugeType;
import mekanism.client.gui.element.gauge.GuiChemicalGauge;
import mekanism.client.gui.element.slot.GuiSlot;
import mekanism.client.gui.element.slot.SlotType;
import mekanism.common.MekanismLang;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import mekanism.common.util.MekanismUtils;
import mekanism.common.util.UnitDisplayUtils.TemperatureUnit;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.item.ItemStack;

import java.util.Collections;
import java.util.List;
import java.util.function.Supplier;

import org.jetbrains.annotations.NotNull;

import mc.mod.meknt.item.ICFPellet;
import mc.mod.meknt.tile.icf.ICFCasing;

public class GUIICF extends GuiMekanismTile<ICFCasing, MekanismTileContainer<ICFCasing>> {

    private GuiElement ignitionBar;
    private Supplier<ItemStack> pellet;

    public GUIICF(MekanismTileContainer<ICFCasing> container, Inventory inv, Component title) {
        super(container, inv, title);
        dynamicSlots = true;
        titleLabelY = 5;
        pellet = () -> tile.getSyncedPellet();
    }

    @Override
    protected void addGuiElements() {
        super.addGuiElements();
        ignitionBar = addRenderableWidget(new GuiHorizontalPowerBar(this, new GuiBar.IBarInfoHandler() {

            @Override
            public double getLevel() {
                if (tile.syncedIgnitionTemp() == 0)
                    return 0;
                else
                    return (double) tile.syncedCurrentTemp() / (double) tile.syncedIgnitionTemp();
            }

            @SuppressWarnings("null")
            @Override
            public Component getTooltip() {
                if (tile.syncedIgnitionTemp() == 0)
                    return Component.literal("invalid recipe");
                else
                    return Component
                        .translatable(MekanismLang.TEMPERATURE.getTranslationKey(), Component.empty()
                            .append(MekanismUtils.getTemperatureDisplay(tile.syncedCurrentTemp(), TemperatureUnit.KELVIN, true))
                            .append(" → ")
                            .append(MekanismUtils.getTemperatureDisplay(tile.syncedIgnitionTemp(), TemperatureUnit.KELVIN, true))
                        );
            }
            
        }, 115, 75));

        addRenderableWidget(new GuiChemicalGauge(() -> tile.getMultiblock().outTank, () -> Collections.emptyList(), GaugeType.STANDARD, this, 131, 13));

        addRenderableWidget(new GuiSlot(SlotType.INPUT, this, 26, 36).stored(pellet).hover(slot -> {
            return List.of(
                 pelletComponent()
            );
        }));
    }

    @SuppressWarnings("null")
    private Component pelletComponent() {
        var chem = ICFPellet.getChem(pellet.get());
        if (chem == null)
            return Component.literal("Null");
        else
            return Component.empty().append(String.valueOf(ICFPellet.getMultiplyer(pellet.get()))).append("x ").append(chem.getTextComponent());
    }

    @Override
    protected void drawForegroundText(@NotNull GuiGraphics guiGraphics, int mouseX, int mouseY) {
        renderTitleText(guiGraphics);
        renderInventoryText(guiGraphics, ignitionBar.getRelativeX());
        super.drawForegroundText(guiGraphics, mouseX, mouseY);
    }
}
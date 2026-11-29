package mc.mod.meknt.client.rv.emi;

import java.util.List;

import dev.emi.emi.api.widget.WidgetHolder;
import mc.mod.meknt.recipe.type.Melting;
import mekanism.client.gui.element.gauge.GaugeType;
import mekanism.client.gui.element.gauge.GuiFluidGauge;
import mekanism.client.gui.element.progress.ProgressType;
import mekanism.client.gui.element.slot.SlotType;
import mekanism.client.recipe_viewer.emi.recipe.MekanismEmiRecipe;
import mekanism.common.tile.component.config.DataType;
import net.minecraft.resources.ResourceLocation;

public class MeltingEMIRecipe extends MekanismEmiRecipe<Melting> {

    public MeltingEMIRecipe(Melting recipe, MeltingCategory category, ResourceLocation id) {
        super(category, id, recipe, -3, -12, 170, 80);
        addInputDefinition(recipe.in());
        addFluidOutputDefinition(List.of(recipe.out()));
    }

    @Override
    public void addWidgets(WidgetHolder widgetHolder) {
        initTank(widgetHolder, GuiFluidGauge.getDummy(GaugeType.STANDARD.with(DataType.OUTPUT), this, 131, 13), output(0)).recipeContext(this);
        addSlot(widgetHolder, SlotType.INPUT, 26, 36, input(0));
        addSimpleProgress(widgetHolder, ProgressType.LARGE_RIGHT, 64, 40, 256);
    }
}
package mc.mod.meknt.client.rv.emi;

import java.util.List;

import dev.emi.emi.api.widget.WidgetHolder;
import mc.mod.meknt.recipe.type.Mixing;
import mekanism.client.gui.element.gauge.GaugeType;
import mekanism.client.gui.element.gauge.GuiFluidGauge;
import mekanism.client.gui.element.progress.ProgressType;
import mekanism.client.recipe_viewer.emi.recipe.MekanismEmiRecipe;
import mekanism.common.tile.component.config.DataType;
import net.minecraft.resources.ResourceLocation;

public class MixingEMIRecipe extends MekanismEmiRecipe<Mixing> {

    public MixingEMIRecipe(Mixing recipe, MixingCategory category, ResourceLocation id) {
        super(category, id, recipe, -3, -12, 170, 72);
        addInputDefinition(recipe.in1());
        addInputDefinition(recipe.in2());
        addFluidOutputDefinition(List.of(recipe.out()));
    }

    @Override
    public void addWidgets(WidgetHolder widgetHolder) {
        GaugeType left = GaugeType.STANDARD.with(DataType.INPUT_1);
        initTank(widgetHolder, GuiFluidGauge.getDummy(left, this, 25, 13), input(0)).recipeContext(this);
        GaugeType right = GaugeType.STANDARD.with(DataType.INPUT_2);
        initTank(widgetHolder, GuiFluidGauge.getDummy(right, this, 133, 13), input(1)).recipeContext(this);
        GaugeType type = GaugeType.STANDARD.with(DataType.OUTPUT);
        initTank(widgetHolder, GuiFluidGauge.getDummy(type, this, 79, 13), output(0));
        addConstantProgress(widgetHolder, ProgressType.SMALL_LEFT, 101, 39);
        addConstantProgress(widgetHolder, ProgressType.SMALL_RIGHT, 47, 39);
    }
}
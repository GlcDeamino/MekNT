package mc.mod.meknt.client.rv.emi;

import java.util.List;

import dev.emi.emi.api.widget.WidgetHolder;
import mc.mod.meknt.MekNT;
import mc.mod.meknt.recipe.Compress;
import mekanism.client.gui.element.gauge.GaugeType;
import mekanism.client.gui.element.gauge.GuiChemicalGauge;
import mekanism.client.gui.element.progress.ProgressType;
import mekanism.client.recipe_viewer.emi.recipe.MekanismEmiRecipe;
import mekanism.common.tile.component.config.DataType;
import net.minecraft.resources.ResourceLocation;

public class CompressEMIRecipe extends MekanismEmiRecipe<Compress> {

    public CompressEMIRecipe(Compress recipe, CompressCategory category, ResourceLocation id) {
        super(category, id, recipe, -3, -12, 170, 64);
        addInputDefinition(recipe.in());
        addChemicalOutputDefinition(List.of(recipe.out()));
    }

    @Override
    public void addWidgets(WidgetHolder widgetHolder) {
        GaugeType type1 = GaugeType.STANDARD.with(DataType.INPUT);
        initTank(widgetHolder, GuiChemicalGauge.getDummy(type1, this, 25, 13), input(0));
        GaugeType type = GaugeType.STANDARD.with(DataType.OUTPUT);
        initTank(widgetHolder, GuiChemicalGauge.getDummy(type, this, 133, 13), output(0)).recipeContext(this);
        addConstantProgress(widgetHolder, ProgressType.LARGE_RIGHT, 64, 39);
    }
}
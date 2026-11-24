package mc.mod.meknt.client.rv.emi;

import java.util.List;

import dev.emi.emi.api.widget.WidgetHolder;
import mc.mod.meknt.MekNT;
import mc.mod.meknt.MekNTLang;
import mc.mod.meknt.recipe.Centrifugal;
import mekanism.client.gui.element.gauge.GaugeType;
import mekanism.client.gui.element.gauge.GuiChemicalGauge;
import mekanism.client.gui.element.progress.ProgressType;
import mekanism.client.recipe_viewer.emi.recipe.MekanismEmiRecipe;
import mekanism.common.tile.component.config.DataType;
import net.minecraft.resources.ResourceLocation;

public class CentrifugalEMIRecipe extends MekanismEmiRecipe<Centrifugal> {

    public CentrifugalEMIRecipe(Centrifugal recipe, CentrifugalCategory category, ResourceLocation id) {
        super(category, id, recipe, -3, -12, 170, 72);
        addInputDefinition(recipe.in());
        addChemicalOutputDefinition(List.of(recipe.left()));
        addChemicalOutputDefinition(List.of(recipe.right()));
    }

    @Override
    public void addWidgets(WidgetHolder widgetHolder) {
        GaugeType left = GaugeType.STANDARD.with(DataType.OUTPUT);
        initTank(widgetHolder, GuiChemicalGauge.getDummy(left, this, 25, 13), output(0)).recipeContext(this);
        GaugeType right = GaugeType.STANDARD.with(DataType.OUTPUT);
        initTank(widgetHolder, GuiChemicalGauge.getDummy(right, this, 133, 13), output(1)).recipeContext(this);
        GaugeType type = GaugeType.STANDARD.with(DataType.OUTPUT);
        initTank(widgetHolder, GuiChemicalGauge.getDummy(type, this, 79, 13), input(0));
        addConstantProgress(widgetHolder, ProgressType.SMALL_RIGHT, 101, 39);
        addConstantProgress(widgetHolder, ProgressType.SMALL_LEFT, 47, 39);
        widgetHolder.addText(MekNTLang.OVERLOAD.translate(recipe.overload), 0, 64, 0x404040, false);
    }
}
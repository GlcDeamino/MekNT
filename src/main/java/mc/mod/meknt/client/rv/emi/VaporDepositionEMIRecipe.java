package mc.mod.meknt.client.rv.emi;

import java.util.List;

import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import mc.mod.meknt.recipe.type.VaporDeposition;
import mekanism.client.gui.element.gauge.GaugeType;
import mekanism.client.gui.element.gauge.GuiChemicalGauge;
import mekanism.client.gui.element.slot.SlotType;
import mekanism.client.recipe_viewer.emi.recipe.MekanismEmiRecipe;
import mekanism.common.tile.component.config.DataType;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;

public class VaporDepositionEMIRecipe extends MekanismEmiRecipe<VaporDeposition> {

    public VaporDepositionEMIRecipe(VaporDeposition recipe, VaporDepositionCategory category, ResourceLocation id) {
        super(category, id, recipe, -3, -12, 170, 64);
        // 两个化学输入
        addInputDefinition(recipe.in1());
        if (recipe.in2() != null) {
            addInputDefinition(recipe.in2());
        }
        if (recipe.in3() != null) {
            addInputDefinition(recipe.in3());
        }
        // 固体物品输出
        addOutputDefinition(List.of(EmiStack.of(recipe.out_solid())));
        // 尾气化学输出，非空才添加
        if (recipe.out_chem() != null) {
            addChemicalOutputDefinition(List.of(recipe.out_chem()));
        }
    }

    @Override
    public void addWidgets(WidgetHolder widgetHolder) {
        VaporDeposition r = recipe;

        // 输入1：8,15 STANDARD INPUT
        GaugeType in1Type = GaugeType.STANDARD.with(DataType.INPUT_1);
        initTank(widgetHolder, GuiChemicalGauge.getDummy(in1Type, this, 8, 15), input(0)).recipeContext(this);

        // 输入2：30,15 STANDARD INPUT
        GaugeType in2Type = GaugeType.STANDARD.with(DataType.INPUT_2);
        if (r.in2() != null) {
            initTank(widgetHolder, GuiChemicalGauge.getDummy(in2Type, this, 30, 15), input(1)).recipeContext(this);
            if (r.in3() != null) {
                addSlot(widgetHolder, SlotType.INPUT, 52, 35, input(2)).recipeContext(this);
            } else {
                addSlot(widgetHolder, SlotType.INPUT, 52, 35, EmiIngredient.of(Ingredient.EMPTY));
            }
        } else {
            initTank(widgetHolder, GuiChemicalGauge.getDummy(in2Type, this, 30, 15), EmiIngredient.of(Ingredient.EMPTY));
            if (r.in3() != null) {
                addSlot(widgetHolder, SlotType.INPUT, 52, 35, input(1)).recipeContext(this);
            } else {
                addSlot(widgetHolder, SlotType.INPUT, 52, 35, EmiIngredient.of(Ingredient.EMPTY));
            }
        }

        // 尾气输出：120,15 STANDARD OUTPUT，有尾气才填充，否则空
        GaugeType exhaustType = GaugeType.STANDARD.with(DataType.OUTPUT);
        if (r.out_chem() != null) {
            initTank(widgetHolder, GuiChemicalGauge.getDummy(exhaustType, this, 120, 15), output(1))
                    .recipeContext(this);
        } else {
            initTank(widgetHolder, GuiChemicalGauge.getDummy(exhaustType, this, 120, 15),
                    EmiIngredient.of(Ingredient.EMPTY));
        }

        // 固体物品输出槽：100,35
        addSlot(widgetHolder, SlotType.OUTPUT, 100, 35, output(0)).recipeContext(this);
    }
}

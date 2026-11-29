package mc.mod.meknt.client.rv.emi;

import java.util.List;

import javax.annotation.Nullable;

import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiIngredient;
import dev.emi.emi.api.stack.EmiStack;
import dev.emi.emi.api.widget.WidgetHolder;
import mc.mod.meknt.recipe.type.NucXform;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;

public final class NucXformEMIRecipe implements EmiRecipe {

    private static final int WIDTH  = 120;
    private static final int HEIGHT = 50;

    private final NucXform recipe;
    private final EmiRecipeCategory category;
    private final List<EmiIngredient> inputs;
    private final EmiStack outputs;
    private final ResourceLocation id;

    public NucXformEMIRecipe(NucXform recipe, EmiRecipeCategory category, ResourceLocation id) {
        this.recipe   = recipe;
        this.category = category;

        this.inputs = List.of(EmiIngredient.of(recipe.in()));
        this.outputs = EmiStack.of(recipe.out());
        
        this.id = id;
    }

    @Override
    public EmiRecipeCategory getCategory() {
        return category;
    }

    @Override
    public @Nullable ResourceLocation getId() {
        return this.id;
    }

    @Override
    public List<EmiIngredient> getInputs() {
        return inputs;
    }

    @Override
    public List<EmiStack> getOutputs() {
        return List.of(outputs);
    }

    @Override
    public int getDisplayWidth() {
        return WIDTH;
    }

    @Override
    public int getDisplayHeight() {
        return HEIGHT;
    }

    @SuppressWarnings("null")
    @Override
    public void addWidgets(WidgetHolder widgets) {
        EmiIngredient input = EmiIngredient.of(inputs);
        EmiStack output = outputs;

        widgets.addSlot(input, 0, 0);
        widgets.addSlot(output, 54, 0).recipeContext(this);

        widgets.addText(
            Component.literal(
                String.format("辐射 %.1f~%.1f", recipe.radMin, recipe.radMax)
            ),
            0, 22, 0x404040, false
        );

        widgets.addText(
            Component.literal(
                String.format("概率 %.0f%%~%.0f%%", recipe.pMin * 100, recipe.pMax * 100)
            ),
            0, 32, 0x404040, false
        );
    }
}
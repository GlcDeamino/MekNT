package mc.mod.meknt.base;

import java.util.function.BiPredicate;
import java.util.function.Function;

import javax.annotation.Nonnull;

import org.jetbrains.annotations.NotNull;

import mekanism.api.AutomationType;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.recipes.MekanismRecipe;
import mekanism.api.recipes.ingredients.ChemicalStackIngredient;
import mekanism.api.recipes.vanilla_input.ChemicalRecipeInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

public class ChemRecipeBiPred<I extends ChemicalRecipeInput, R extends MekanismRecipe<I>>
        implements BiPredicate<ChemicalStack, @NotNull AutomationType> {
    private @Nonnull RecipeType<R> r;
    private Function<R, ChemicalStackIngredient> f;

    public ChemRecipeBiPred(@Nonnull RecipeType<R> r, @Nonnull Function<R, ChemicalStackIngredient> f) {
        this.f = f;
        this.r = r;
    }

    @Override
    public boolean test(ChemicalStack arg0, @NotNull AutomationType arg1) {
        var rmgr = ServerLifecycleHooks.getCurrentServer().getRecipeManager();
        if (rmgr == null)
            return false;
        var recipes = rmgr.getAllRecipesFor(r);
        if (recipes == null)
            return false;
        boolean a = false;
        for (var i : recipes) {
            var result = this.f.apply(i.value());
            if (result != null) {
                a |= result.testType(arg0);
            }
        }
        return a;
    }

}
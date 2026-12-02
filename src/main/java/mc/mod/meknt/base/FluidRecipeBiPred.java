package mc.mod.meknt.base;

import java.util.function.BiPredicate;
import java.util.function.Function;

import javax.annotation.Nonnull;

import org.jetbrains.annotations.NotNull;

import mekanism.api.AutomationType;
import mekanism.api.recipes.MekanismRecipe;
import mekanism.api.recipes.ingredients.FluidStackIngredient;
import mekanism.api.recipes.vanilla_input.FluidRecipeInput;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

public class FluidRecipeBiPred<I extends FluidRecipeInput, R extends MekanismRecipe<I>>
        implements BiPredicate<FluidStack, @NotNull AutomationType> {
    private @Nonnull RecipeType<R> r;
    private Function<R, FluidStackIngredient> f;

    public FluidRecipeBiPred(@Nonnull RecipeType<R> r, @NotNull Function<R, FluidStackIngredient> f) {
        this.f = f;
        this.r = r;
    }

    @Override
    public boolean test(FluidStack arg0, @NotNull AutomationType arg1) {
        var rmgr = ServerLifecycleHooks.getCurrentServer().getRecipeManager();
        if (rmgr == null)
            return false;
        var recipes = rmgr.getAllRecipesFor(r);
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
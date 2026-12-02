package mc.mod.meknt.base;

import java.util.function.BiPredicate;
import java.util.function.Function;

import javax.annotation.Nonnull;

import mekanism.api.AutomationType;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.recipes.MekanismRecipe;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

public class MergedRecipeBiPred<I extends MergedRecipeInput, R extends MekanismRecipe<I>> {
    private @Nonnull RecipeType<R> r;
    private Function<R, MergedStackIngredient> f;

    public MergedRecipeBiPred(@Nonnull RecipeType<R> r, @Nonnull Function<R, MergedStackIngredient> f) {
        this.f = f;
        this.r = r;
    }

    public final Fluid FLUID = new Fluid();
    public final Chemical CHEMICAL = new Chemical();

    public class Fluid implements BiPredicate<FluidStack, AutomationType> {
        @Override
        public boolean test(FluidStack arg0, AutomationType arg1) {
            var rmgr = ServerLifecycleHooks.getCurrentServer().getRecipeManager();
            if (rmgr == null)
                return false;
            var recipes = rmgr.getAllRecipesFor(r);
            if (recipes == null)
                return false;
            boolean a = false;
            for (var i : recipes) {
                var result = f.apply(i.value());
                if (result != null) {
                    a |= result.testType(MergedStack.of(arg0));
                }
            }
            return a;
        }
    }

    public class Chemical implements BiPredicate<ChemicalStack, AutomationType> {
        @Override
        public boolean test(ChemicalStack arg0, AutomationType arg1) {
            var rmgr = ServerLifecycleHooks.getCurrentServer().getRecipeManager();
            if (rmgr == null)
                return false;
            var recipes = rmgr.getAllRecipesFor(r);
            if (recipes == null)
                return false;
            boolean a = false;
            for (var i : recipes) {
                var result = f.apply(i.value());
                if (result != null) {
                    a |= result.testType(MergedStack.of(arg0));
                }
            }
            return a;
        }
    }

}
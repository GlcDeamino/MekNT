package mc.mod.meknt.base;

import java.util.function.BiPredicate;
import java.util.function.Function;

import javax.annotation.Nonnull;

import org.jetbrains.annotations.NotNull;

import mekanism.api.AutomationType;
import mekanism.api.recipes.MekanismRecipe;
import mekanism.api.recipes.ingredients.FluidStackIngredient;
import mekanism.api.recipes.vanilla_input.FluidRecipeInput;
import net.minecraft.client.Minecraft;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.fluids.FluidStack;

public class FluidRecipeBiPred<I extends FluidRecipeInput, R extends MekanismRecipe<I>> implements BiPredicate<FluidStack, @NotNull AutomationType> {
        private @Nonnull RecipeType<R> r;
        private Function<R, FluidStackIngredient> f;

        public FluidRecipeBiPred(@Nonnull RecipeType<R> r, @NotNull Function<R, FluidStackIngredient> f) {
            this.f = f;
            this.r = r;
        }

        @Override
        public boolean test(FluidStack arg0, @NotNull AutomationType arg1) {
            var level = Minecraft.getInstance().level;
            if (level == null) return false;
            var recipes = level.getRecipeManager().getAllRecipesFor(r);
            boolean a = false;
            for (var i : recipes) {
                var result = this.f.apply(i.value());
                if (result != null) {
                    var ingredient = result.ingredient();
                    if (ingredient != null) {
                        var stacks = ingredient.getFluids();
                        for (var s : stacks)
                            if (s.getFluid().equals(arg0.getFluid())) a = true;
                    }
                }
            }
            return a;
        }

    }
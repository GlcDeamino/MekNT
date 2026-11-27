package mc.mod.meknt.base;

import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.IntSupplier;

import javax.annotation.Nonnull;

import org.jetbrains.annotations.NotNull;

import mekanism.api.AutomationType;
import mekanism.api.IContentsListener;
import mekanism.api.functions.ConstantPredicates;
import mekanism.api.recipes.MekanismRecipe;
import mekanism.api.recipes.ingredients.FluidStackIngredient;
import mekanism.api.recipes.vanilla_input.FluidRecipeInput;
import mekanism.common.capabilities.fluid.VariableCapacityFluidTank;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.fluids.FluidStack;

// template <FluidRecipeInput I, MekRecipe R>
public class InFluidTank<I extends FluidRecipeInput, R extends MekanismRecipe<I>> extends VariableCapacityFluidTank {

    public InFluidTank(IntSupplier capacity, IContentsListener l, @Nonnull RecipeType<R> r, Function<R, FluidStackIngredient> f) {
        super(
            capacity,
            new BiPredicate<FluidStack, @NotNull AutomationType>(){

                @Override
                public boolean test(FluidStack arg0, @NotNull AutomationType arg1) {
                    return arg1 == AutomationType.INTERNAL;
                }

            },
            new FluidRecipeBiPred<I, R>(r, f),
            ConstantPredicates.alwaysTrue(),
            l
        );
    }

    
}

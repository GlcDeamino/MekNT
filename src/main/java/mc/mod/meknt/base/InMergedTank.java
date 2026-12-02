package mc.mod.meknt.base;

import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.IntSupplier;
import java.util.function.LongSupplier;
import java.util.function.Predicate;

import javax.annotation.Nonnull;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.api.IContentsListener;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.attribute.ChemicalAttributeValidator;
import mekanism.api.functions.ConstantPredicates;
import mekanism.api.recipes.MekanismRecipe;
import mekanism.common.capabilities.chemical.VariableCapacityChemicalTank;
import mekanism.common.capabilities.fluid.VariableCapacityFluidTank;
import net.minecraft.world.item.crafting.RecipeType;
import net.neoforged.neoforge.fluids.FluidStack;

public class InMergedTank<I extends MergedRecipeInput, R extends MekanismRecipe<I>> {

    private static class __FluidTank_t extends VariableCapacityFluidTank {

        public __FluidTank_t(IntSupplier capacity,
                BiPredicate<@NotNull FluidStack, @NotNull AutomationType> canExtract,
                BiPredicate<@NotNull FluidStack, @NotNull AutomationType> canInsert,
                Predicate<@NotNull FluidStack> validator, @Nullable IContentsListener listener) {
            super(capacity, canExtract, canInsert, validator, listener);
        }

    }

    private final VariableCapacityFluidTank fluidTank;
    private final VariableCapacityChemicalTank chemTank;

    public InMergedTank(
            IntSupplier cap,
            IContentsListener listener,
            @Nonnull RecipeType<R> r,
            @Nonnull Function<R, MergedStackIngredient> f) {

        this.fluidTank = new __FluidTank_t(
                cap,
                (FluidStack s, @NotNull AutomationType at) -> at == AutomationType.INTERNAL,
                new MergedRecipeBiPred<I, R>(r, f).FLUID,
                ConstantPredicates.alwaysTrue(),
                listener);

        this.chemTank = new VariableCapacityChemicalTank(
                (LongSupplier) cap,
                (ChemicalStack s, @NotNull AutomationType at) -> at == AutomationType.INTERNAL,
                new MergedRecipeBiPred<I, R>(r, f).CHEMICAL,
                ConstantPredicates.alwaysTrue(),
                ChemicalAttributeValidator.ALWAYS_ALLOW,
                listener);
    }

    public MergedStack insert(@NotNull MergedStack stack, @NotNull Action act, @NotNull AutomationType autoType) {
        if (stack.isFluid()) {
            return MergedStack.of(fluidTank.insert(stack.fluid(), act, autoType));
        } else {
            return MergedStack.of(chemTank.insert(stack.chemical(), act, autoType));
        }
    }

    public MergedStack getStack() {
        FluidStack f = fluidTank.getFluid();
        ChemicalStack c = chemTank.getStack();

        if (!f.isEmpty() && !c.isEmpty()) {
            throw new IllegalStateException("InMergedTank 非法状态：同时存在流体和化学品！");
        }
        if (!f.isEmpty()) {
            return MergedStack.of(f);
        }
        if (!c.isEmpty()) {
            return MergedStack.of(c);
        }
        return MergedStack.EMPTY;
    }

    public boolean isEmpty() {
        return fluidTank.isEmpty() && chemTank.isEmpty();
    }

    public VariableCapacityFluidTank getFluidTank() {
        return fluidTank;
    }

    public VariableCapacityChemicalTank getChemTank() {
        return chemTank;
    }

}

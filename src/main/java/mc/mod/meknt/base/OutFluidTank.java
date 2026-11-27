package mc.mod.meknt.base;

import java.util.function.BiPredicate;
import java.util.function.IntSupplier;

import org.jetbrains.annotations.NotNull;

import mekanism.api.AutomationType;
import mekanism.api.IContentsListener;
import mekanism.api.functions.ConstantPredicates;
import mekanism.common.capabilities.fluid.VariableCapacityFluidTank;
import net.neoforged.neoforge.fluids.FluidStack;

public class OutFluidTank extends VariableCapacityFluidTank {

    public OutFluidTank(IntSupplier capacity, IContentsListener l) {
        super(
            capacity,
            ConstantPredicates.alwaysTrueBi(),
            new BiPredicate<FluidStack, @NotNull AutomationType>(){

                @Override
                public boolean test(FluidStack arg0, @NotNull AutomationType arg1) {
                    return arg1 == AutomationType.INTERNAL;
                }

            },
            ConstantPredicates.alwaysTrue(),
            l
        );
    }

}

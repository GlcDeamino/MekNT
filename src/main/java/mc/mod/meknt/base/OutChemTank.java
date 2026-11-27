package mc.mod.meknt.base;

import java.util.function.BiPredicate;
import java.util.function.LongSupplier;

import org.jetbrains.annotations.NotNull;

import mekanism.api.AutomationType;
import mekanism.api.IContentsListener;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.attribute.ChemicalAttributeValidator;
import mekanism.api.functions.ConstantPredicates;
import mekanism.common.capabilities.chemical.VariableCapacityChemicalTank;

public class OutChemTank extends VariableCapacityChemicalTank {

    public OutChemTank(LongSupplier capacity, IContentsListener l) {
        super(
            capacity,
            ConstantPredicates.alwaysTrueBi(),
            new BiPredicate<ChemicalStack, @NotNull AutomationType>(){

                @Override
                public boolean test(ChemicalStack arg0, @NotNull AutomationType arg1) {
                    return arg1 == AutomationType.INTERNAL;
                }

            },
            ConstantPredicates.alwaysTrue(),
            ChemicalAttributeValidator.ALWAYS_ALLOW, 
            l
        );
    }

}

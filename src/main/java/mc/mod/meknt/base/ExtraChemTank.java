package mc.mod.meknt.base;

import java.util.function.BiPredicate;
import java.util.function.LongSupplier;

import org.jetbrains.annotations.NotNull;

import mekanism.api.AutomationType;
import mekanism.api.IContentsListener;
import mekanism.api.chemical.Chemical;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.attribute.ChemicalAttributeValidator;
import mekanism.api.functions.ConstantPredicates;
import mekanism.common.capabilities.chemical.VariableCapacityChemicalTank;

public class ExtraChemTank extends VariableCapacityChemicalTank {

    public ExtraChemTank(LongSupplier capacity, IContentsListener l, Chemical... allows) {
        super(
            capacity,
            new BiPredicate<ChemicalStack, @NotNull AutomationType>(){

                @Override
                public boolean test(ChemicalStack arg0, @NotNull AutomationType arg1) {
                    
                    return arg1 == AutomationType.INTERNAL;
                }

            },
            new BiPredicate<ChemicalStack, @NotNull AutomationType>() {

                @Override
                public boolean test(ChemicalStack arg0, @NotNull AutomationType arg1) {
                    boolean flag = false;
                    for (Chemical i : allows) {
                        flag |= arg0.getChemical().equals(i);
                    }
                    return (arg1 == AutomationType.INTERNAL) || flag;
                }
                
            },
            ConstantPredicates.alwaysTrue(),
            ChemicalAttributeValidator.ALWAYS_ALLOW, 
            l
        );
    }

}

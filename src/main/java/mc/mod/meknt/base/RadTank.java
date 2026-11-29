package mc.mod.meknt.base;

import java.util.function.LongSupplier;
import java.util.function.Predicate;

import mekanism.api.IContentsListener;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.attribute.ChemicalAttributeValidator;
import mekanism.api.functions.ConstantPredicates;
import mekanism.common.capabilities.chemical.VariableCapacityChemicalTank;

public class RadTank extends VariableCapacityChemicalTank {
    public RadTank(LongSupplier size, IContentsListener listener) {
        super(size, ConstantPredicates.alwaysTrueBi(), ConstantPredicates.alwaysTrueBi(),
                new Predicate<ChemicalStack>() {

                    @Override
                    public boolean test(ChemicalStack stack) {
                        return stack.getRadioactivity() > 0;
                    }
                    
                },
                ChemicalAttributeValidator.ALWAYS_ALLOW, listener);
    }
}
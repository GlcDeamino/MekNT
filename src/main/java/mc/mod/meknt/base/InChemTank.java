package mc.mod.meknt.base;

import java.util.function.BiPredicate;
import java.util.function.Function;
import java.util.function.LongSupplier;

import javax.annotation.Nonnull;

import org.jetbrains.annotations.NotNull;

import mekanism.api.AutomationType;
import mekanism.api.IContentsListener;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.attribute.ChemicalAttributeValidator;
import mekanism.api.functions.ConstantPredicates;
import mekanism.api.recipes.MekanismRecipe;
import mekanism.api.recipes.ingredients.ChemicalStackIngredient;
import mekanism.api.recipes.vanilla_input.ChemicalRecipeInput;
import mekanism.common.capabilities.chemical.VariableCapacityChemicalTank;
import net.minecraft.world.item.crafting.RecipeType;

// template <ChemRecipeInput I, MekRecipe R>
public class InChemTank<I extends ChemicalRecipeInput, R extends MekanismRecipe<I>> extends VariableCapacityChemicalTank {

    public InChemTank(LongSupplier capacity, IContentsListener l, @Nonnull RecipeType<R> r, @Nonnull Function<R, ChemicalStackIngredient> f) {
        super(
            capacity,
            new BiPredicate<ChemicalStack, @NotNull AutomationType>(){

                @Override
                public boolean test(ChemicalStack arg0, @NotNull AutomationType arg1) {
                    return arg1 == AutomationType.INTERNAL;
                }

            },
            new ChemRecipeBiPred<I, R>(r, f),
            ConstantPredicates.alwaysTrue(),
            ChemicalAttributeValidator.ALWAYS_ALLOW, 
            l
        );
    }

    
}

package mc.mod.meknt.recipe;

import java.util.function.Predicate;

import javax.annotation.Nonnull;

import mc.mod.meknt.MekNT;
import mekanism.api.chemical.Chemical;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.recipes.MekanismRecipe;
import mekanism.api.recipes.ingredients.ChemicalStackIngredient;
import mekanism.api.recipes.vanilla_input.BiChemicalRecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

public class Combustion extends MekanismRecipe<BiChemicalRecipeInput> implements Predicate<ChemicalStack> {
    public static final RecipeType<Combustion> TYPE = RecipeType.simple(MekNT.res("combustion"));

    public final ChemicalStackIngredient fuel;
    public final ChemicalStackIngredient oxidizer;
    public final ChemicalStack out;

    public Combustion(ChemicalStackIngredient fuel, ChemicalStackIngredient oxidizer, ChemicalStack out) {
        this.fuel = fuel;
        this.oxidizer = oxidizer;
        this.out = out;
    }

    public Chemical fuel_chem() {
        return this.fuel.ingredient().getChemicalHolders().get(0).value();
    }

    public Chemical oxidizer_chem() {
        return this.oxidizer.ingredient().getChemicalHolders().get(0).value();
    }

    public Chemical out_chem() {
        return this.out.getChemical();
    }

    public long fuel_amount() {
        return this.fuel.amount();
    }

    public long oxidizer_amount() {
        return this.oxidizer.amount();
    }
    
    public long out_amount() {
        return this.out.getAmount();
    }

    @Override
    public RecipeType<Combustion> getType() {
        return TYPE;
    }

    @Override
    public boolean isIncomplete() {
        return true;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return CombustionSer.SER;
    }

    @Override
    public boolean matches(@Nonnull BiChemicalRecipeInput input, @Nonnull Level l) {
        return test(input.getChemical(0)) && test(input.getChemical(1));
    }

    public boolean test(ChemicalStack s) {
        return fuel.test(s) || oxidizer.test(s);
    }
}

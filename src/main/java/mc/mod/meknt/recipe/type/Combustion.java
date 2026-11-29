package mc.mod.meknt.recipe.type;

import java.util.function.Predicate;

import javax.annotation.Nonnull;

import mc.mod.meknt.MekNT;
import mc.mod.meknt.recipe.ser.CombustionSer;
import mc.mod.meknt.util.util;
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

    private final ChemicalStackIngredient m_fuel;
    private final ChemicalStackIngredient m_oxidizer;
    private final ChemicalStack m_out;

    public ChemicalStackIngredient fuel() {
        return util.copy(m_fuel);
    }

    public ChemicalStackIngredient oxidizer() {
        return util.copy(m_oxidizer);
    }

    public ChemicalStack out() {
        return util.copy(m_out);
    }

    public Combustion(ChemicalStackIngredient fuel, ChemicalStackIngredient oxidizer, ChemicalStack out) {
        this.m_fuel = fuel;
        this.m_oxidizer = oxidizer;
        this.m_out = out;
    }

    public Chemical fuel_chem() {
        return this.fuel().ingredient().getChemicalHolders().get(0).value();
    }

    public Chemical oxidizer_chem() {
        return this.oxidizer().ingredient().getChemicalHolders().get(0).value();
    }

    public Chemical out_chem() {
        return this.out().getChemical();
    }

    public long fuel_amount() {
        return this.fuel().amount();
    }

    public long oxidizer_amount() {
        return this.oxidizer().amount();
    }
    
    public long out_amount() {
        return this.out().getAmount();
    }

    @Override
    public RecipeType<Combustion> getType() {
        return TYPE;
    }

    @Override
    public boolean isIncomplete() {
        return false;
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
        return m_fuel.test(s) || m_oxidizer.test(s);
    }
}

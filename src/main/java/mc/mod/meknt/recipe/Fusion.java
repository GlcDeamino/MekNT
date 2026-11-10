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

public class Fusion extends MekanismRecipe<BiChemicalRecipeInput> implements Predicate<ChemicalStack> {
    public static final RecipeType<Fusion> TYPE = RecipeType.simple(MekNT.res("fusion"));

    public final ChemicalStackIngredient lhs;
    public final ChemicalStackIngredient rhs;
    public final ChemicalStack out;
    public final long energy_per_op;
    public final long ignition_temp;

    public Fusion(ChemicalStackIngredient lhs, ChemicalStackIngredient rhs, ChemicalStack out, long energy_per_op, long ignition_temp) {
        this.lhs = lhs;
        this.rhs = rhs;
        this.out = out;
        this.energy_per_op = energy_per_op;
        this.ignition_temp = ignition_temp;
    }

    public Chemical lhs_chem() {
        return this.lhs.ingredient().getChemicalHolders().get(0).value();
    }

    public Chemical rhs_chem() {
        return this.rhs.ingredient().getChemicalHolders().get(0).value();
    }

    public Chemical out_chem() {
        return this.out.getChemical();
    }

    public long lhs_amount() {
        return this.lhs.amount();
    }

    public long rhs_amount() {
        return this.rhs.amount();
    }
    
    public long out_amount() {
        return this.out.getAmount();
    }

    @Override
    public RecipeType<Fusion> getType() {
        return TYPE;
    }

    @Override
    public boolean isIncomplete() {
        return true;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return FusionSer.SER;
    }

    @Override
    public boolean matches(@Nonnull BiChemicalRecipeInput input, @Nonnull Level l) {
        return test(input.getChemical(0)) && test(input.getChemical(1));
    }

    public boolean test(ChemicalStack s) {
        return lhs.test(s) || rhs.test(s);
    }
}

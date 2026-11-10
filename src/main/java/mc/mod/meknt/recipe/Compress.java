package mc.mod.meknt.recipe;

import java.util.function.Predicate;

import javax.annotation.Nonnull;

import mc.mod.meknt.MekNT;
import mekanism.api.chemical.Chemical;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.recipes.MekanismRecipe;
import mekanism.api.recipes.ingredients.ChemicalStackIngredient;
import mekanism.api.recipes.vanilla_input.SingleChemicalRecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

public class Compress extends MekanismRecipe<SingleChemicalRecipeInput> implements Predicate<ChemicalStack> {
    public static final RecipeType<Compress> TYPE = RecipeType.simple(MekNT.res("compress"));

    public final ChemicalStackIngredient in;
    public final ChemicalStack out;
    public final boolean overload;

    public Compress(ChemicalStackIngredient in, ChemicalStack out, boolean overload) {
        this.in = in;
        this.out = out;
        this.overload = overload;
    }

    public ChemicalStack in_stack() {
        return new ChemicalStack(this.in.ingredient().getChemicalHolders().get(0), this.in.amount());
    }

    public ChemicalStack out_stack() {
        return this.out;
    }

    public Chemical in_chem() {
        return this.in.ingredient().getChemicalHolders().get(0).value();
    }

    public Chemical out_chem() {
        return this.out.getChemical();
    }

    public long in_amount() {
        return this.in.amount();
    }
    
    public long out_amount() {
        return this.out.getAmount();
    }

    @Override
    public RecipeType<Compress> getType() {
        return TYPE;
    }

    @Override
    public boolean isIncomplete() {
        return true;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return CompressSer.SER;
    }

    @Override
    public boolean matches(@Nonnull SingleChemicalRecipeInput input, @Nonnull Level l) {
        return test(input.getChemical(0));
    }

    @Override
    public boolean test(ChemicalStack s) {
        return in.test(s);
    }
}

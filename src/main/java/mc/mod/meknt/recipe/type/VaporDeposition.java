package mc.mod.meknt.recipe.type;

import java.util.Optional;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import mc.mod.meknt.MekNT;
import mc.mod.meknt.recipe.input.VaporDepositionInput;
import mc.mod.meknt.recipe.ser.VaporDepositionSer;
import mc.mod.meknt.util.util;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.recipes.MekanismRecipe;
import mekanism.api.recipes.ingredients.ChemicalStackIngredient;
import mekanism.api.recipes.ingredients.ItemStackIngredient;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

public class VaporDeposition extends MekanismRecipe<VaporDepositionInput> {
    public static final RecipeType<VaporDeposition> TYPE = RecipeType.simple(MekNT.res("vapor_deposition"));

    private final ChemicalStackIngredient m_in1;
    @Nullable 
    private final ChemicalStackIngredient m_in2;

    @Nullable 
    private final ItemStackIngredient m_in3;

    private final ItemStack m_out_solid;
    @Nullable 
    private final ChemicalStack m_out_chem;

    public VaporDeposition(ChemicalStackIngredient in1, @Nullable ChemicalStackIngredient in2, @Nullable ItemStackIngredient in3, ItemStack out_solid, @Nullable ChemicalStack out_chem) {
        this.m_in1 = in1;
        this.m_in2 = in2;
        this.m_in3 = in3;
        this.m_out_solid = out_solid;
        this.m_out_chem = out_chem;
    }

    public VaporDeposition(ChemicalStackIngredient in1, Optional<ChemicalStackIngredient> in2, Optional<ItemStackIngredient> in3, ItemStack out_solid, Optional<ChemicalStack> out_chem) {
        this.m_in1 = in1;
        this.m_in2 = in2.orElse(null);
        this.m_in3 = in3.orElse(null);
        this.m_out_solid = out_solid;
        this.m_out_chem = out_chem.orElse(null);
    }

    public ChemicalStackIngredient in1() {
        return util.copy(m_in1);
    }

    public ChemicalStackIngredient in2() {
        return m_in2 == null ? null : util.copy(m_in2);
    }

    public ItemStackIngredient in3() {
        return m_in3 == null ? null : util.copy(m_in3);
    }

    public long in1_amount() {
        return m_in1.amount();
    } 

    public long in2_amount() {
        return m_in2 == null ? 0 : m_in2.amount();
    }

    public int in3_amount() {
        return m_in3 == null ? 0 : m_in3.ingredient().count();
    }

    public ItemStack out_solid() {
        return util.copy(m_out_solid);
    }

    public int out_solid_amount() {
        return out_solid().getCount();
    }

    public ChemicalStack out_chem() {
        return m_out_chem == null ? null : util.copy(m_out_chem);
    }

    public long out_chem_amount() {
        return out_chem().getAmount();
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return VaporDepositionSer.SER;
    }

    @Override
    public RecipeType<?> getType() {
        return TYPE;
    }

    @SuppressWarnings("null")
    public boolean test(VaporDepositionInput input) {
        if (m_in2 == null && m_in3 == null) {
            return m_in1.testType(input.getChemical(0));
        } else if (m_in3 == null) {
            return m_in1.testType(input.getChemical(0)) && m_in2.testType(input.getChemical(1));
        } else if (m_in2 == null) {
            return m_in1.testType(input.getChemical(0)) && m_in3.testType(input.getItem(2));
        } else {
            return m_in1.testType(input.getChemical(0)) && m_in2.testType(input.getChemical(1)) && m_in3.test(input.getItem(2));
        }
    }

    @Override
    public boolean matches(@Nonnull VaporDepositionInput input, @Nonnull Level arg1) {
        return test(input);
    }

    @Override
    public boolean isIncomplete() {
        return false;
    }
    
}

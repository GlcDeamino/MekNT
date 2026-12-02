package mc.mod.meknt.recipe.type;

import java.util.Optional;
import java.util.function.Predicate;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import mc.mod.meknt.MekNT;
import mc.mod.meknt.base.MergedStackIngredient;
import mc.mod.meknt.base.SingleMergedRecipeInput;
import mc.mod.meknt.recipe.ser.ElectrolysisSer;
import mc.mod.meknt.util.util;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.recipes.MekanismRecipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

public class Electrolysis extends MekanismRecipe<SingleMergedRecipeInput> implements Predicate<SingleMergedRecipeInput> {
    public static final RecipeType<Electrolysis> TYPE = RecipeType.simple(MekNT.res("electrolysis"));

    private final MergedStackIngredient m_in;

    private final ChemicalStack m_left;
    private final ChemicalStack m_right;
    @Nullable
    private final ChemicalStack m_extra;

    public final long energy;

    public Electrolysis(MergedStackIngredient in,
                        ChemicalStack left,
                        ChemicalStack right,
                        @Nullable ChemicalStack extra,
                        long energy) {
        this.m_in = in;
        this.m_left = left;
        this.m_right = right;
        this.m_extra = extra;
        this.energy = energy;
    }

    public Electrolysis(MergedStackIngredient in,
                        ChemicalStack left,
                        ChemicalStack right,
                        Optional<ChemicalStack> extra,
                        long energy) {
        this.m_in = in;
        this.m_left = left;
        this.m_right = right;
        this.m_extra = extra.orElse(null);
        this.energy = energy;
    }

    public MergedStackIngredient in() {
        return m_in;
    }

    @Nullable
    public ChemicalStack left() {
        return util.copy(m_left);
    }

    @Nullable
    public ChemicalStack right() {
        return util.copy(m_right);
    }

    @Nullable
    public ChemicalStack extra() {
        return m_extra == null ? null : util.copy(m_extra);
    }

    public long in_amount() {
        return m_in.amount();
    }

    public long left_amount() {
        return m_left.getAmount();
    }

    public long right_amount() {
        return m_right.getAmount();
    }

    public long extra_amount() {
        return m_extra == null ? 0 : m_extra.getAmount();
    }

    @Override
    public RecipeType<Electrolysis> getType() {
        return TYPE;
    }

    @Override
    public boolean isIncomplete() {
        return false;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ElectrolysisSer.SER;
    }

    @Override
    public boolean matches(@Nonnull SingleMergedRecipeInput input, @Nonnull Level l) {
        return test(input);
    }

    @SuppressWarnings("null")
    @Override
    public boolean test(@Nonnull SingleMergedRecipeInput input) {
        return m_in.testType(input.merged());
    }
}

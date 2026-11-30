package mc.mod.meknt.recipe.type;

import java.util.Optional;
import java.util.function.Predicate;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import mc.mod.meknt.MekNT;
import mc.mod.meknt.recipe.input.ElectrolysisInput;
import mc.mod.meknt.recipe.ser.ElectrolysisSer;
import mc.mod.meknt.util.util;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.recipes.MekanismRecipe;
import mekanism.api.recipes.ingredients.ChemicalStackIngredient;
import mekanism.api.recipes.ingredients.FluidStackIngredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

public class Electrolysis extends MekanismRecipe<ElectrolysisInput> implements Predicate<ElectrolysisInput> {
    public static final RecipeType<Electrolysis> TYPE = RecipeType.simple(MekNT.res("electrolysis"));

    @Nullable
    private final ChemicalStackIngredient m_inChem;
    @Nullable
    private final FluidStackIngredient m_inFluid;

    @Nullable
    private final ChemicalStack m_left;
    @Nullable
    private final ChemicalStack m_right;
    @Nullable
    private final ChemicalStack m_extra;

    public final long energy;

    // 构造器：互斥输入
    public Electrolysis(@Nullable ChemicalStackIngredient inChem,
                        @Nullable FluidStackIngredient inFluid,
                        @Nullable ChemicalStack left,
                        @Nullable ChemicalStack right,
                        @Nullable ChemicalStack extra,
                        long energy) {
        this.m_inChem = inChem;
        this.m_inFluid = inFluid;
        this.m_left = left;
        this.m_right = right;
        this.m_extra = extra;
        this.energy = energy;
    }

    public Electrolysis(Optional<ChemicalStackIngredient> inChem,
                        Optional<FluidStackIngredient> inFluid,
                        Optional<ChemicalStack> left,
                        Optional<ChemicalStack> right,
                        Optional<ChemicalStack> extra,
                        long energy) {
        this.m_inChem = inChem.orElse(null);
        this.m_inFluid = inFluid.orElse(null);
        this.m_left = left.orElse(null);
        this.m_right = right.orElse(null);
        this.m_extra = extra.orElse(null);
        this.energy = energy;
    }

    // ========== 给Tile调用的访问方法（和前面Electrolyzer代码对齐） ==========
    @Nullable
    public ChemicalStackIngredient in_chem() {
        return m_inChem;
    }

    @Nullable
    public FluidStackIngredient in_fluid() {
        return m_inFluid;
    }

    @Nullable
    public ChemicalStack left() {
        return m_left == null ? null : util.copy(m_left);
    }

    @Nullable
    public ChemicalStack right() {
        return m_right == null ? null : util.copy(m_right);
    }

    @Nullable
    public ChemicalStack extra() {
        return m_extra == null ? null : util.copy(m_extra);
    }

    // 互斥合法性校验：只能有一种输入
    public boolean validInput() {
        return (m_inChem != null) != (m_inFluid != null);
    }

    // 辅助：获取输入数量（Tile匹配用）
    public long in_chem_amount() {
        if (m_inChem == null) return 0;
        return m_inChem.amount();
    }

    public int in_fluid_amount() {
        if (m_inFluid == null) return 0;
        return m_inFluid.ingredient().amount();
    }

    public long left_amount() {
        return m_left == null ? 0 : m_left.getAmount();
    }

    public long right_amount() {
        return m_right == null ? 0 : m_right.getAmount();
    }

    public long extra_amount() {
        return m_extra == null ? 0 : m_extra.getAmount();
    }

    // ========== Recipe 原生接口 ==========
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
    public boolean matches(@Nonnull ElectrolysisInput input, @Nonnull Level l) {
        return test(input);
    }

    @SuppressWarnings("null")
    @Override
    public boolean test(@Nonnull ElectrolysisInput input) {
        if (!validInput()) return false;
        if (m_inChem != null) {
            return !input.chemical().isEmpty() && m_inChem.test(input.chemical());
        } else {
            return !input.fluid().isEmpty() && m_inFluid.test(input.fluid());
        }
    }
}

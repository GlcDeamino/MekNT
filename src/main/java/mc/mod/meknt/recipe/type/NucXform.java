package mc.mod.meknt.recipe.type;

import javax.annotation.Nonnull;

import mc.mod.meknt.MekNT;
import mc.mod.meknt.recipe.input.RadInput;
import mc.mod.meknt.recipe.ser.NucXformSer;
import mc.mod.meknt.util.util;
import net.minecraft.core.HolderLookup;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

public class NucXform implements Recipe<RadInput> {

    public static final RecipeType<NucXform> TYPE =
        RecipeType.simple(MekNT.res("nuc_xform"));

    public final Ingredient m_in;
    public final ItemStack m_out;
    public final float radMin;
    public final float radMax;
    public final float pMin;
    public final float pMax;

    public Ingredient in() {
        return util.copy(m_in);
    }

    public ItemStack out() {
        return util.copy(m_out);
    }

    public NucXform(Ingredient in, ItemStack out,
                    float radMin, float radMax, float pMin, float pMax) {
        this.m_in = in;
        this.m_out = out;
        this.radMin = radMin;
        this.radMax = radMax;
        this.pMin = pMin;
        this.pMax = pMax;
    }

    public float chance(float rad) {
        if (rad < radMin) return 0;
        if (rad >= radMax) return pMax;
        float t = (rad - radMin) / (radMax - radMin);
        return pMin + t * (pMax - pMin);
    }

    @Override
    public boolean matches(@Nonnull RadInput input, @Nonnull Level level) {
        return m_in.test(input.stack());
    }

    @Override
    public ItemStack assemble(@Nonnull RadInput input, @Nonnull HolderLookup.Provider rp) {
        return out();
    }

    @Override
    public boolean canCraftInDimensions(int w, int h) {
        return true;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return NucXformSer.SER;
    }

    @Override
    public RecipeType<?> getType() {
        return TYPE;
    }

    @Override
    public ItemStack getResultItem(@Nonnull Provider p_336125_) {
        return out();
    }
}
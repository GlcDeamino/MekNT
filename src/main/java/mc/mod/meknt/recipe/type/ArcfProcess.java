package mc.mod.meknt.recipe.type;

import javax.annotation.Nonnull;

import mc.mod.meknt.MekNT;
import mc.mod.meknt.recipe.ser.ArcfProcessSer;
import mc.mod.meknt.util.util;
import mekanism.api.recipes.MekanismRecipe;
import mekanism.api.recipes.ingredients.ItemStackIngredient;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeInput;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Level;

public class ArcfProcess extends MekanismRecipe<RecipeInput> {
    public static final RecipeType<ArcfProcess> TYPE = RecipeType.simple(MekNT.res("arcf_process"));

    private final ItemStackIngredient m_in;
    private final ItemStack m_out;

    public ItemStackIngredient in() {
        return util.copy(m_in);
    }

    public ItemStack out() {
        return util.copy(m_out);
    }

    public ItemStack in_stack() {
        return in().ingredient().getItems()[0];
    }

    public int in_amount() {
        return in().ingredient().count();
    }

    public Item in_item() {
        return in_stack().getItem();
    }

    public int out_amount() {
        return out().getCount();
    }

    public Item out_item() {
        return out().getItem();
    }

    public ArcfProcess(ItemStackIngredient in, ItemStack out) {
        this.m_in = in;
        this.m_out = out;
    }

    @Override
    public RecipeSerializer<?> getSerializer() {
        return ArcfProcessSer.SER;
    }

    @Override
    public RecipeType<?> getType() {
        return TYPE;
    }

    @Override
    public boolean matches(@Nonnull RecipeInput arg0, @Nonnull Level arg1) {
        return m_in.test(arg0.getItem(0));
    }

    public boolean test(ItemStack st) {
        return m_in.test(st);
    }

    @Override
    public boolean isIncomplete() {
        return false;
    }
    
}

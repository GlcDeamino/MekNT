package mc.mod.meknt.item;

import java.util.List;
import java.util.function.Consumer;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import mc.mod.meknt.recipe.type.Fusion;
import mc.mod.meknt.reg.MekNTRecipe;
import mekanism.api.chemical.Chemical;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalHandler;
import mekanism.api.text.EnumColor;
import mekanism.common.capabilities.Capabilities;
import mekanism.common.registration.impl.CreativeTabDeferredRegister.ICustomCreativeTabContents;
import mekanism.generators.common.GeneratorsLang;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

// TODO: 移除 ICF 明显无法达到温度的配方的对应靶丸
public class ICFPellet extends Item implements ICustomCreativeTabContents {

    public ICFPellet(Properties prop) {
        super(prop.stacksTo(1));
    }

    @Nullable
    public static Chemical getChem(@Nonnull ItemStack stack) {
        IChemicalHandler gas = Capabilities.CHEMICAL.getCapability(stack);
        if (gas != null && gas.getChemicalTanks() > 0) {
            ChemicalStack stored = gas.getChemicalInTank(0);
            if (!stored.isEmpty()) {
                return stored.getChemical();
            }
            return null;
        }
        return null;
    }

    public static boolean isValid(@Nonnull ItemStack stack) {
        IChemicalHandler gas = Capabilities.CHEMICAL.getCapability(stack);
        if (gas != null && gas.getChemicalTanks() > 0) {
            ChemicalStack stored = gas.getChemicalInTank(0);
            if (!stored.isEmpty()) {
                if (stored.getAmount() != 0) {
                    return true;
                } else {
                    return false;
                }
            }
            return false;
        }
        return false;
    }

    public static long getAmount(ItemStack stack) {
        IChemicalHandler gas = Capabilities.CHEMICAL.getCapability(stack);
        if (gas != null && gas.getChemicalTanks() > 0) {
            ChemicalStack stored = gas.getChemicalInTank(0);
            if (!stored.isEmpty()) {
                return stored.getAmount();
            }
            return 0;
        }
        return 0;
    }

    @SuppressWarnings("null")
    public static long getMultiplyer(ItemStack stack) {
        long mul = 0;
        IChemicalHandler gas = Capabilities.CHEMICAL.getCapability(stack);
        if (gas != null && gas.getChemicalTanks() > 0) {
            ChemicalStack stored = gas.getChemicalInTank(0);
            var rmgr = ServerLifecycleHooks.getCurrentServer().getRecipeManager();
            Fusion recipe = null;

            for (var r : rmgr.getAllRecipesFor(MekNTRecipe.FUSION.type())) {
                if (r.value().in_chem().equals(stored.getChemical())) recipe = r.value();
            }

            if (recipe != null)
                mul = stored.getAmount() / recipe.in_amount();
        }
        return mul;
    }

    @SuppressWarnings("null")
    @Override
    public void appendHoverText(@Nonnull ItemStack stack, @Nonnull Item.TooltipContext context, @Nonnull List<Component> tooltip, @Nonnull TooltipFlag flag) {
        IChemicalHandler gas = Capabilities.CHEMICAL.getCapability(stack);
        if (gas != null && gas.getChemicalTanks() > 0) {
            ChemicalStack stored = gas.getChemicalInTank(0);

            tooltip.add(Component.empty().append(String.valueOf(getMultiplyer(stack))).append("x ").append(stored.getChemical().getTextComponent()));
            if (!stored.isEmpty()) {
                if (stored.getAmount() != 0) {
                    tooltip.add(GeneratorsLang.READY_FOR_REACTION.translateColored(EnumColor.DARK_GREEN));
                } else {
                    tooltip.add(GeneratorsLang.INSUFFICIENT_FUEL.translateColored(EnumColor.DARK_RED));
                }
                return;
            }
        }
        tooltip.add(GeneratorsLang.INSUFFICIENT_FUEL.translateColored(EnumColor.DARK_RED));
    }

    @SuppressWarnings("null")
    @Override
    public void addItems(Holder<Item> item, Consumer<ItemStack> tab) {
        var rmgr = ServerLifecycleHooks.getCurrentServer().getRecipeManager();
        for (var r : rmgr.getAllRecipesFor(MekNTRecipe.FUSION.type())) {
            var recipe = r.value();
            for (int i : List.of(1, 2, 4, 8, 16, 32, 64)) {
                ItemStack stack = getDefaultInstance();
                IChemicalHandler gas = Capabilities.CHEMICAL.getCapability(stack);
                gas.setChemicalInTank(0, recipe.in_chem().getStack(recipe.in_amount() * i));
                tab.accept(stack);
            }
        }
    }
    
}
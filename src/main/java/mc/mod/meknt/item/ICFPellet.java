package mc.mod.meknt.item;

import java.util.List;
import java.util.function.Consumer;

import javax.annotation.Nonnull;
import javax.annotation.Nullable;

import mekanism.api.chemical.Chemical;
import mekanism.api.chemical.ChemicalStack;
import mekanism.api.chemical.IChemicalHandler;
import mekanism.api.text.EnumColor;
import mekanism.common.MekanismLang;
import mekanism.common.capabilities.Capabilities;
import mekanism.common.registration.impl.CreativeTabDeferredRegister.ICustomCreativeTabContents;
import mekanism.common.util.ChemicalUtil;
import mekanism.common.util.StorageUtils;
import mekanism.generators.common.GeneratorsLang;
import net.minecraft.core.Holder;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;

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

    public static boolean isFull(@Nonnull ItemStack stack) {
        IChemicalHandler gas = Capabilities.CHEMICAL.getCapability(stack);
        if (gas != null && gas.getChemicalTanks() > 0) {
            ChemicalStack stored = gas.getChemicalInTank(0);
            if (!stored.isEmpty()) {
                if (stored.getAmount() == gas.getChemicalTankCapacity(0)) {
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

    @Override
    public void appendHoverText(@Nonnull ItemStack stack, @Nonnull Item.TooltipContext context, @Nonnull List<Component> tooltip, @Nonnull TooltipFlag flag) {
        IChemicalHandler gas = Capabilities.CHEMICAL.getCapability(stack);
        if (gas != null && gas.getChemicalTanks() > 0) {
            ChemicalStack stored = gas.getChemicalInTank(0);
            if (!stored.isEmpty()) {
                tooltip.add(MekanismLang.STORED.translate(stored, stored.getAmount()));
                if (stored.getAmount() == gas.getChemicalTankCapacity(0)) {
                    tooltip.add(GeneratorsLang.READY_FOR_REACTION.translateColored(EnumColor.DARK_GREEN));
                } else {
                    tooltip.add(GeneratorsLang.INSUFFICIENT_FUEL.translateColored(EnumColor.DARK_RED));
                }
                return;
            }
        }
        tooltip.add(MekanismLang.NO_CHEMICAL.translate());
        tooltip.add(GeneratorsLang.INSUFFICIENT_FUEL.translateColored(EnumColor.DARK_RED));
    }

    @Override
    public boolean isBarVisible(@Nonnull ItemStack stack) {
        return true;
    }

    @Override
    public int getBarWidth(@Nonnull ItemStack stack) {
        return StorageUtils.getBarWidth(stack);
    }

    @Override
    public int getBarColor(@Nonnull ItemStack stack) {
        return ChemicalUtil.getRGBDurabilityForDisplay(stack);
    }

    @Override
    public void addItems(Holder<Item> item, Consumer<ItemStack> tab) {
        tab.accept(getDefaultInstance());
    }
    
}
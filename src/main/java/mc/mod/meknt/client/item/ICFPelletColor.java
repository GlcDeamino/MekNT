package mc.mod.meknt.client.item;

import net.minecraft.client.color.item.ItemColor;
import net.minecraft.world.item.ItemStack;
import mekanism.api.chemical.ChemicalStack;
import mekanism.common.attachments.containers.chemical.AttachedChemicals;
import mekanism.common.registries.MekanismDataComponents;

import javax.annotation.Nonnull;

public class ICFPelletColor implements ItemColor {
    @Override
    public int getColor(@Nonnull ItemStack stack, int tintIndex) {
        if (tintIndex == 1)
        try {
            AttachedChemicals attached = stack.get(MekanismDataComponents.ATTACHED_CHEMICALS);
            ChemicalStack chem = attached.get(0);
            int tint = chem.getChemical().getColorRepresentation();
            long stored = chem.getAmount();
            long max = 10;
            float progress = (float) stored / max;

            int rgb = tint & 0x00ffffff;
            int alpha = (int) (0xaa * progress); // 0xaa 算是调出来的一个比较合适的透明度
            return (alpha << 24) | rgb;
        } catch (NullPointerException e) {
            int alpha = ((int) (((Math.sin(System.currentTimeMillis() / 100.0) / 2 + 0.5) * 0xff)) & 0xff) << 24;
            return 0x00ff0000 | alpha;
        }
        return 0xffffffff;
    }
}

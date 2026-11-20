package mc.mod.meknt.reg;

import mc.mod.meknt.MekNT;
import mc.mod.meknt.MekNTLang;
import mekanism.common.registration.MekanismDeferredHolder;
import mekanism.common.registration.impl.CreativeTabDeferredRegister;
import net.minecraft.world.item.CreativeModeTab;

public class MekNTTab {
    public static final CreativeTabDeferredRegister REG = new CreativeTabDeferredRegister(MekNT.MODID);

    public static final MekanismDeferredHolder<CreativeModeTab, CreativeModeTab> MEKNT = REG.registerMain(MekNTLang.MEKNT,
        MekNTBlock.RTG.getItemHolder(), builder ->
            builder.displayItems((displayParameters, output) -> {
                CreativeTabDeferredRegister.addToDisplay(MekNTItem.REG, output);
                CreativeTabDeferredRegister.addToDisplay(MekNTBlock.REG.MEK, output);
            }
        )
    );
}

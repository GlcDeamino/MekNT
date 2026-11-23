package mc.mod.meknt.reg;

import mc.mod.meknt.MekNT;
import mc.mod.meknt.base.NullItem;
import mekanism.common.registration.impl.ItemDeferredRegister;
import mekanism.common.registration.impl.ItemRegistryObject;

public class MekNTIcon {
    public static final ItemDeferredRegister REG = new ItemDeferredRegister(MekNT.MODID);

    public static final ItemRegistryObject<NullItem> FUSION = REG.registerItem("fusion", NullItem::new);
    
}

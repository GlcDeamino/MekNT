package mc.mod.meknt.reg;

import mc.mod.meknt.MekNT;
import mc.mod.meknt.tile.abc.FissionLogicAdapter.FissionLogic;
import mekanism.common.registration.MekanismDeferredHolder;
import mekanism.common.registration.impl.DataComponentDeferredRegister;
import net.minecraft.core.component.DataComponentType;

public class MekNTDataComp {
    public static final DataComponentDeferredRegister REG = new DataComponentDeferredRegister(MekNT.MODID);
    @SuppressWarnings("null")
    public static final MekanismDeferredHolder<DataComponentType<?>, DataComponentType<FissionLogic>> FISSION_LOGIC_TYPE = REG
            .simple("fission_logic",
                    builder -> builder.persistent(FissionLogic.CODEC)
                            .networkSynchronized(FissionLogic.STREAM_CODEC));
}

package mc.mod.meknt.reg;

import mc.mod.meknt.MekNT;
import mc.mod.meknt.entity.PrimedNuke;
import mekanism.common.registration.MekanismDeferredHolder;
import mekanism.common.registration.impl.EntityTypeDeferredRegister;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.MobCategory;

public class MekNTEntity {
    public static final EntityTypeDeferredRegister REG = new EntityTypeDeferredRegister(MekNT.MODID);

    public static final MekanismDeferredHolder<EntityType<?>,EntityType<PrimedNuke>> NUKE = REG
        .registerBuilder("nuke", () -> EntityType.Builder.of(PrimedNuke::new, MobCategory.MISC));
}

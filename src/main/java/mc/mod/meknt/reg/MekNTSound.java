package mc.mod.meknt.reg;

import mc.mod.meknt.MekNT;
import mekanism.common.registration.impl.SoundEventDeferredRegister;
import mekanism.common.registration.impl.SoundEventRegistryObject;
import net.minecraft.sounds.SoundEvent;

public class MekNTSound {
    private MekNTSound() {}

    public static final SoundEventDeferredRegister REG = new SoundEventDeferredRegister(MekNT.MODID);

    public static final SoundEventRegistryObject<SoundEvent> RTG = REG.register("tile.generator.rtg");
    public static final SoundEventRegistryObject<SoundEvent> NUCLEAR_EXPLOSION = REG.register("event.nuclear_explosion");

    // 意义不明
    public static final SoundEventRegistryObject<SoundEvent> DIEPI_LEAD = REG.register("note.diepi_lead");
}

package mc.mod.meknt.misc;

import net.minecraft.sounds.SoundEvent;
import net.minecraft.core.Holder;

public record NTInstr(String name, Holder<SoundEvent> sound, boolean tunable) {
}
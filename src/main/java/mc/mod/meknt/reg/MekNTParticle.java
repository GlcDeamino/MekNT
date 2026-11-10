package mc.mod.meknt.reg;

import net.minecraft.core.particles.ParticleType;
import net.minecraft.core.particles.SimpleParticleType;
import net.minecraft.core.registries.Registries;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class MekNTParticle {

        @SuppressWarnings("null")
        public
        static final DeferredRegister<ParticleType<?>> REG = DeferredRegister.create(Registries.PARTICLE_TYPE,
                        "meknt");

        public static final DeferredHolder<ParticleType<?>, SimpleParticleType> NUKE_SMOKE = REG.register("nuke_smoke",
                        () -> new SimpleParticleType(false));

        public static final DeferredHolder<ParticleType<?>, SimpleParticleType> NUKE_FLAME = REG.register("nuke_flame",
                        () -> new SimpleParticleType(false));

        public static final DeferredHolder<ParticleType<?>, SimpleParticleType> NUKE_CAP = REG.register("nuke_cap",
                        () -> new SimpleParticleType(false));
}
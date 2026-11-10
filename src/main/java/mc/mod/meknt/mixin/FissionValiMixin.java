package mc.mod.meknt.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import mekanism.common.lib.multiblock.FormationProtocol.FormationResult;
import mekanism.generators.common.content.fission.FissionReactorMultiblockData;
import mekanism.generators.common.content.fission.FissionReactorValidator;
import net.minecraft.world.level.chunk.ChunkAccess;

@Mixin(FissionReactorValidator.class)
public abstract class FissionValiMixin {

    @Inject(method = "postcheck", at = @At("HEAD"), cancellable = true)
    private void cancelFissionPostcheck(
            FissionReactorMultiblockData structure,
            Long2ObjectMap<ChunkAccess> chunkMap,
            CallbackInfoReturnable<FormationResult> cir
    ) {
        cir.setReturnValue(FormationResult.FAIL);
    }
}
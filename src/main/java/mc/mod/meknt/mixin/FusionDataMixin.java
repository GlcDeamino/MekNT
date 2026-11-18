package mc.mod.meknt.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import mekanism.generators.common.content.fusion.FusionReactorMultiblockData;
import net.minecraft.world.level.Level;

@Mixin(FusionReactorMultiblockData.class)
public abstract class FusionDataMixin {

    @Inject(
        method = "tick(Lnet/minecraft/world/level/Level;)Z",
        at = @At("HEAD"),
        cancellable = true
    )
    private void cancelFusionTick(Level world, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(false);
    }
}
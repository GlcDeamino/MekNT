package mc.mod.meknt.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import mekanism.generators.common.content.fission.FissionReactorMultiblockData;
import net.minecraft.world.level.Level;

@Mixin(FissionReactorMultiblockData.class)
public abstract class FissionDataMixin {

    @Inject(
        method = "tick(Lnet/minecraft/world/level/Level;)Z",
        at = @At("HEAD"),
        cancellable = true
    )
    private void cancelFissionTick(Level world, CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(false);
    }
}
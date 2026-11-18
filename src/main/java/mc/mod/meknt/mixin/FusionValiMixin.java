package mc.mod.meknt.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import mekanism.generators.common.content.fusion.FusionReactorValidator;

@Mixin(FusionReactorValidator.class)
public abstract class FusionValiMixin {

    @Inject(method = "precheck", at = @At("HEAD"), cancellable = true)
    private void cancelFusionPrecheck(CallbackInfoReturnable<Boolean> cir) {
        cir.setReturnValue(false);
    }
}
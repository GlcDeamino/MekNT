package mc.mod.meknt.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import mekanism.api.Upgrade;
import mekanism.common.util.UpgradeUtils;
import mc.mod.meknt.reg.MekNTItem;
import mc.mod.meknt.consts.MekNTUpgrade;
import net.minecraft.core.Holder;
import net.minecraft.world.item.Item;

@Mixin(value = UpgradeUtils.class, remap = false)
public abstract class MixinUpgradeUtils {

    @Inject(method = "getItem", at = @At(value = "HEAD"), cancellable = true)
    private static void mekNT$getItem(Upgrade upgrade, CallbackInfoReturnable<Holder<Item>> cir) {
        if (upgrade == MekNTUpgrade.OVERLOAD) {
            cir.setReturnValue(MekNTItem.OVERLOAD_UPGRADE);
        }
    }
}
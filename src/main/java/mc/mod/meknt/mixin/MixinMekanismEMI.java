package mc.mod.meknt.mixin;

import dev.emi.emi.api.EmiRegistry;
import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.stack.EmiStack;
import mc.mod.meknt.reg.MekNTBlock;
import mekanism.client.recipe_viewer.emi.MekanismEmi;
import mekanism.client.recipe_viewer.type.RecipeViewerRecipeType;
import net.minecraft.world.level.ItemLike;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.List;

@Mixin(value = MekanismEmi.class, remap = false)
public abstract class MixinMekanismEMI {

    @Inject(
            method = "addWorkstations",
            at = @At("TAIL"),
            remap = false
    )
    private static void meknt$appendIrradiationAssembly(EmiRegistry registry, EmiRecipeCategory category, List<ItemLike> workstations, CallbackInfo ci) {
        if (category.getId().equals(RecipeViewerRecipeType.ACTIVATING.id())) {
            registry.addWorkstation(category, EmiStack.of(MekNTBlock.IRRADIATION_ASSEMBLY.get()));
        }
    }
    
}

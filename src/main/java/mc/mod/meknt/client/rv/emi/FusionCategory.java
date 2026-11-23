package mc.mod.meknt.client.rv.emi;

import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.render.EmiRenderable;
import dev.emi.emi.api.stack.EmiStack;
import mc.mod.meknt.MekNT;
import mc.mod.meknt.reg.MekNTIcon;
import net.minecraft.resources.ResourceLocation;

public class FusionCategory extends EmiRecipeCategory {
    public static final ResourceLocation ID = MekNT.res("fusion");
    public static final EmiRenderable ICON =
        EmiStack.of(MekNTIcon.FUSION.get());

    public FusionCategory() {
        super(ID, ICON);
    }
}

package mc.mod.meknt.client.rv.emi;

import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.render.EmiRenderable;
import dev.emi.emi.api.stack.EmiStack;
import mc.mod.meknt.MekNT;
import mc.mod.meknt.reg.MekNTBlock;
import net.minecraft.resources.ResourceLocation;

public final class NucXformCategory extends EmiRecipeCategory {

    public static final ResourceLocation ID = MekNT.res("nuc_xform");
    public static final EmiRenderable ICON =
        EmiStack.of(MekNTBlock.NUKE.get());

    public NucXformCategory() {
        super(ID, ICON);
    }
}
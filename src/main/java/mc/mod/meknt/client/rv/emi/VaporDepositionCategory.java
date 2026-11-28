// 简单参考Category骨架
package mc.mod.meknt.client.rv.emi;

import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.render.EmiRenderable;
import dev.emi.emi.api.stack.EmiStack;
import mc.mod.meknt.MekNT;
import mc.mod.meknt.reg.MekNTBlock;
import net.minecraft.resources.ResourceLocation;

public class VaporDepositionCategory extends EmiRecipeCategory {
    public static final ResourceLocation ID = MekNT.res("vapor_deposition");
    public static final EmiRenderable ICON =
        EmiStack.of(MekNTBlock.CVD_CHAMBER.get());

    public VaporDepositionCategory() {
        super(ID, ICON);
    }
}

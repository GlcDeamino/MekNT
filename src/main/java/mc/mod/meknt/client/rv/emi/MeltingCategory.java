// 简单参考Category骨架
package mc.mod.meknt.client.rv.emi;

import dev.emi.emi.api.recipe.EmiRecipeCategory;
import dev.emi.emi.api.render.EmiRenderable;
import dev.emi.emi.api.stack.EmiStack;
import mc.mod.meknt.MekNT;
import mc.mod.meknt.reg.MekNTBlock;
import net.minecraft.resources.ResourceLocation;

public class MeltingCategory extends EmiRecipeCategory {
    public static final ResourceLocation ID = MekNT.res("melting");
    public static final EmiRenderable ICON =
        EmiStack.of(MekNTBlock.MELTER.get());

    public MeltingCategory() {
        super(ID, ICON);
    }
}

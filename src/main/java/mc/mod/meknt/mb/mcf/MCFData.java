package mc.mod.meknt.mb.mcf;

import javax.annotation.Nullable;

import mc.mod.meknt.base.IChemTank;
import mc.mod.meknt.base.Supply;
import mc.mod.meknt.mb.abc.FusionData;
import mc.mod.meknt.recipe.Fusion;
import mc.mod.meknt.reg.MekNTRecipe;
import mc.mod.meknt.tile.abc.FusionCasing;
import mc.mod.meknt.tile.mcf.MCFCasing;
import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.api.chemical.Chemical;
import mekanism.api.chemical.IChemicalTank;
import mekanism.common.inventory.container.sync.dynamic.ContainerSync;
import net.minecraft.world.level.Level;

public class MCFData extends FusionData<MCFCasing> {

    @ContainerSync 
    private int burnRate = 1;

    @ContainerSync 
    private IChemicalTank inTank;

    public MCFData(FusionCasing<?> tile) {
        super(tile);
        inTank = new IChemTank<>(Supply.const_long(32000), this, MekNTRecipe.FUSION.type(), fusion -> fusion.in);
    }

    @Override
    @Nullable
    public Fusion recipe() {
        Chemical currentOut = outTank.getStack().getChemical();
        boolean outEmpty = outTank.getStack().isEmpty();

        for (var r : RECIPES) {
            var recipe = r.value();
            if (!recipe.in_chem().equals(inTank.getStack().getChemical())) {
                continue;
            }
            if (!outEmpty && !recipe.out_chem().equals(currentOut)) {
                continue;
            }
            activeRecipe = r;
            return recipe;
        }

        activeRecipe = null;
        return null;
    }

    @Override
    protected void updateEjectors(Level world) {
    }

    @Override
    protected void kill(Level world) {
    }

    @Override
    protected long burnFuel() {
        var recipe = recipe();
        if (recipe == null) return 0;
        int op = 0;
        while (op < burnRate) {
            if (inTank.getStored() > recipe.in_amount())
            if (outTank.getNeeded() < recipe.out_amount())
            {
                inTank.extract(recipe.in_amount(), Action.EXECUTE, AutomationType.INTERNAL);
                outTank.insert(recipe.out.copy(), Action.EXECUTE, AutomationType.INTERNAL);
                ++op;
            } else break;
        }
        return op;
    }
    
}

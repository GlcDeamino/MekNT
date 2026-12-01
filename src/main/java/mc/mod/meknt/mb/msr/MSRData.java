package mc.mod.meknt.mb.msr;

import java.util.function.IntSupplier;

import mc.mod.meknt.base.InFluidTank;
import mc.mod.meknt.recipe.type.MSRFuel;
import mc.mod.meknt.reg.MekNTRecipe;
import mekanism.api.recipes.vanilla_input.SingleFluidRecipeInput;
import mekanism.common.lib.multiblock.MultiblockData;
import net.minecraft.world.level.block.entity.BlockEntity;

public class MSRData extends MultiblockData {

    public final InFluidTank<SingleFluidRecipeInput, MSRFuel> fuel_in;

    public int fuel_capacity = 0;

    public class FuelInCapacity implements IntSupplier {
        @Override
        public int getAsInt() {
            return fuel_capacity;
        }
    }

    public MSRData(BlockEntity tile) {
        super(tile);
        fuel_in = new InFluidTank<>(new FuelInCapacity(), this, MekNTRecipe.MSR_FUEL.type(), r -> r.in());
    }
    
}

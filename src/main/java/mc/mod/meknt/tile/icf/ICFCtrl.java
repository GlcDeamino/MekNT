package mc.mod.meknt.tile.icf;

import mc.mod.meknt.reg.MekNTBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class ICFCtrl extends ICFCasing {
    
    public ICFCtrl(BlockPos pos, BlockState state) {
        super(MekNTBlock.ICF_CTRL, pos, state);
        delaySupplier = NO_DELAY;
    }
    
}

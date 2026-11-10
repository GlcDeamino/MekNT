package mc.mod.meknt.tile.icf;

import mc.mod.meknt.reg.MekNTBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class ICFPort extends ICFCasing {

    public ICFPort(BlockPos pos, BlockState state) {
        super(MekNTBlock.ICF_PORT, pos, state);
    }
    
}

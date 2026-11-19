package mc.mod.meknt.tile.mcf;

import mc.mod.meknt.reg.MekNTBlock;
import mekanism.common.tile.interfaces.IBoundingBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class MCFCore extends MCFCasing implements IBoundingBlock {

    public MCFCore(BlockPos pos, BlockState state) {
        super(MekNTBlock.MCF_CORE, pos, state);
    }
    
}

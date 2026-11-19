package mc.mod.meknt.tile.mcf;

import mc.mod.meknt.reg.MekNTBlock;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class MCFConnector extends MCFCasing {

    public MCFConnector(BlockPos pos, BlockState state) {
        super(MekNTBlock.MCF_CONNECTOR, pos, state);
    }
    
}

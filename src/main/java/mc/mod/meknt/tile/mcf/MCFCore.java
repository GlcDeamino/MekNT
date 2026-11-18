package mc.mod.meknt.tile.mcf;

import mc.mod.meknt.MekNT;
import mc.mod.meknt.mb.mcf.MCFData;
import mc.mod.meknt.reg.MekNTBlock;
import mc.mod.meknt.tile.abc.FusionCtrl;
import mekanism.common.lib.multiblock.MultiblockManager;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class MCFCore extends FusionCtrl<MCFData> {

    public MCFCore(BlockPos pos, BlockState state) {
        super(MekNTBlock.MCF_CORE, pos, state);
    }

    @Override
    public MCFData createMultiblock() {
        return new MCFData(this);
    }

    @Override
    public MultiblockManager<MCFData> getManager() {
        return MekNT.MCF_MGR;
    }
    
}

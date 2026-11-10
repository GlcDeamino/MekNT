package mc.mod.meknt.tile.msr;

import mc.mod.meknt.MekNT;
import mc.mod.meknt.mb.msr.MSRData;
import mc.mod.meknt.reg.MekNTBlock;
import mc.mod.meknt.tile.abc.FissionLogicAdapter;
import mekanism.common.lib.multiblock.MultiblockManager;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class MSRLogicAdapter extends FissionLogicAdapter<MSRData> {

    public MSRLogicAdapter(BlockPos pos, BlockState bs) {
        super(MekNTBlock.MSR_LOGIC_ADAPTER, pos, bs);
    }

    @Override
    public MSRData createMultiblock() {
        return new MSRData(this);
    }

    @Override
    public MultiblockManager<MSRData> getManager() {
        return MekNT.MSR_MGR;
    }
    
}
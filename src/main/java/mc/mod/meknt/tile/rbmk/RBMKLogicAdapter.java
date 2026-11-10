package mc.mod.meknt.tile.rbmk;

import mc.mod.meknt.MekNT;
import mc.mod.meknt.mb.rbmk.RBMKData;
import mc.mod.meknt.reg.MekNTBlock;
import mc.mod.meknt.tile.abc.FissionLogicAdapter;
import mekanism.common.lib.multiblock.MultiblockManager;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class RBMKLogicAdapter extends FissionLogicAdapter<RBMKData> {

    public RBMKLogicAdapter(BlockPos pos, BlockState bs) {
        super(MekNTBlock.RBMK_LOGIC_ADAPTER, pos, bs);
    }

    @Override
    public RBMKData createMultiblock() {
        return new RBMKData(this);
    }

    @Override
    public MultiblockManager<RBMKData> getManager() {
        return MekNT.RBMK_MGR;
    }
    
}
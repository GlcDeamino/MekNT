package mc.mod.meknt.tile.pwr;

import mc.mod.meknt.MekNT;
import mc.mod.meknt.mb.pwr.PWRData;
import mc.mod.meknt.reg.MekNTBlock;
import mc.mod.meknt.tile.abc.FissionLogicAdapter;
import mekanism.common.lib.multiblock.MultiblockManager;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class PWRLogicAdapter extends FissionLogicAdapter<PWRData> {

    public PWRLogicAdapter(BlockPos pos, BlockState bs) {
        super(MekNTBlock.PWR_LOGIC_ADAPTER, pos, bs);
    }

    @Override
    public PWRData createMultiblock() {
        return new PWRData(this);
    }

    @Override
    public MultiblockManager<PWRData> getManager() {
        return MekNT.PWR_MGR;
    }
    
}
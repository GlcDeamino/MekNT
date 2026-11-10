package mc.mod.meknt.tile.rbmk;

import mc.mod.meknt.MekNT;
import mc.mod.meknt.mb.rbmk.RBMKData;
import mc.mod.meknt.reg.MekNTBlock;
import mc.mod.meknt.tile.abc.FissionPort;
import mekanism.common.lib.multiblock.MultiblockManager;
import mekanism.common.registration.impl.BlockRegistryObject;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class RBMKPort extends FissionPort<RBMKData> {

    public RBMKPort(BlockPos pos, BlockState bs) {
        super(MekNTBlock.RBMK_PORT, pos, bs);
        delaySupplier = NO_DELAY;
    }

    @Override
    public MultiblockManager<RBMKData> getManager() {
        return MekNT.RBMK_MGR;
    }

    @Override
    protected BlockRegistryObject<?, ?> getReg() {
        return MekNTBlock.RBMK_PORT;
    }

    @Override
    public RBMKData createMultiblock() {
        return new RBMKData(this);
    }
    
}

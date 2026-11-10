package mc.mod.meknt.tile.msr;

import mc.mod.meknt.MekNT;
import mc.mod.meknt.mb.msr.MSRData;
import mc.mod.meknt.reg.MekNTBlock;
import mc.mod.meknt.tile.abc.FissionPort;
import mekanism.common.lib.multiblock.MultiblockManager;
import mekanism.common.registration.impl.BlockRegistryObject;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class MSRPort extends FissionPort<MSRData> {

    public MSRPort(BlockPos pos, BlockState bs) {
        super(MekNTBlock.MSR_PORT, pos, bs);
        delaySupplier = NO_DELAY;
    }

    @Override
    public MultiblockManager<MSRData> getManager() {
        return MekNT.MSR_MGR;
    }

    @Override
    protected BlockRegistryObject<?, ?> getReg() {
        return MekNTBlock.MSR_PORT;
    }

    @Override
    public MSRData createMultiblock() {
        return new MSRData(this);
    }
    
}

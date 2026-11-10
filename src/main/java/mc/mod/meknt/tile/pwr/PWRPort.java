package mc.mod.meknt.tile.pwr;

import mc.mod.meknt.MekNT;
import mc.mod.meknt.mb.pwr.PWRData;
import mc.mod.meknt.reg.MekNTBlock;
import mc.mod.meknt.tile.abc.FissionPort;
import mekanism.common.lib.multiblock.MultiblockManager;
import mekanism.common.registration.impl.BlockRegistryObject;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class PWRPort extends FissionPort<PWRData> {

    public PWRPort(BlockPos pos, BlockState bs) {
        super(MekNTBlock.PWR_PORT, pos, bs);
        delaySupplier = NO_DELAY;
    }

    @Override
    public MultiblockManager<PWRData> getManager() {
        return MekNT.PWR_MGR;
    }

    @Override
    protected BlockRegistryObject<?, ?> getReg() {
        return MekNTBlock.PWR_PORT;
    }

    @Override
    public PWRData createMultiblock() {
        return new PWRData(this);
    }
    
}

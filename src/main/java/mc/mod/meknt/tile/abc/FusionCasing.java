package mc.mod.meknt.tile.abc;

import mc.mod.meknt.mb.abc.FusionData;
import mekanism.common.lib.multiblock.MultiblockManager;
import mekanism.common.tile.prefab.TileEntityMultiblock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.util.Mth;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public abstract class FusionCasing<Data extends FusionData<?>> extends TileEntityMultiblock<Data> {

    public FusionCasing(Holder<Block> blockProvider, BlockPos pos, BlockState state) {
        super(blockProvider, pos, state);
    }

    @Override
    public abstract Data createMultiblock();

    @Override
    public abstract MultiblockManager<Data> getManager();

    @Override
    public boolean canBeMaster() {
        return false;
    }

    public void setBurnRateFromPacket(int rate) {
        Data multiblock = getMultiblock();
        if (multiblock.isFormed()) {
            multiblock.setBurnRate(Mth.clamp(rate - (rate % 2), 0, FusionData.MAX_BURN));
            markForSave();
        }
    }
}
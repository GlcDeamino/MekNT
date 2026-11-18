package mc.mod.meknt.tile.mcf;

import mc.mod.meknt.MekNT;
import mc.mod.meknt.mb.mcf.MCFData;
import mc.mod.meknt.reg.MekNTBlock;
import mc.mod.meknt.tile.abc.FusionCasing;
import mekanism.common.lib.multiblock.MultiblockManager;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class MCFTransformerCoil extends FusionCasing<MCFData> {

    public MCFTransformerCoil(BlockPos pos, BlockState state) {
        super(MekNTBlock.MCF_TRANSFORMER_COIL, pos, state);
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

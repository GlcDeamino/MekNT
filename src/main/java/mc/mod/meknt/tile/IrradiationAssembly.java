package mc.mod.meknt.tile;

import mc.mod.meknt.reg.MekNTBlock;
import mekanism.generators.common.tile.fission.TileEntityFissionAssembly;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.state.BlockState;

public class IrradiationAssembly extends TileEntityFissionAssembly {

    public IrradiationAssembly(BlockPos pos, BlockState state) {
        super(MekNTBlock.IRRADIATION_ASSEMBLY, pos, state);
    }
}
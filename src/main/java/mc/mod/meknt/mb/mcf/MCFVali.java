package mc.mod.meknt.mb.mcf;

import mc.mod.meknt.consts.NTBlockDef;
import mekanism.common.content.blocktype.BlockType;
import mekanism.common.lib.multiblock.CuboidStructureValidator;
import mekanism.common.lib.multiblock.FormationProtocol.CasingType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class MCFVali extends CuboidStructureValidator<MCFData> {

    @Override
    protected CasingType getCasingType(BlockState state) {
        Block block = state.getBlock();
        if (BlockType.is(block, NTBlockDef.MCF_CASING)) {
            return CasingType.FRAME;
        } else {
            return CasingType.INVALID;
        }
    }
    
}

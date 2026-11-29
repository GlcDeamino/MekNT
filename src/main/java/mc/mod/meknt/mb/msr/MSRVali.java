package mc.mod.meknt.mb.msr;

import mc.mod.meknt.mb.abc.FissionVali;
import mc.mod.meknt.reg.MekNTBlockType;
import mekanism.common.content.blocktype.BlockType;
import mekanism.common.lib.multiblock.FormationProtocol.CasingType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class MSRVali extends FissionVali<MSRData> {
    @Override 
    protected CasingType getCasingType(BlockState bs)  {
        Block b = bs.getBlock();
        if (BlockType.is(b, new BlockType[] { MekNTBlockType.MSR_CASING })) {
            return CasingType.FRAME;
        } else if (BlockType.is(b, new BlockType[] { MekNTBlockType.MSR_PORT })) {
            return CasingType.VALVE;
        } else if (BlockType.is(b, new BlockType[] { MekNTBlockType.MSR_LOGIC_ADAPTER })) {
            return CasingType.OTHER;
        } else {
            return CasingType.INVALID;
        }
    }
}
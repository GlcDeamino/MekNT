package mc.mod.meknt.mb.pwr;

import mc.mod.meknt.mb.abc.FissionVali;
import mc.mod.meknt.reg.MekNTBlockType;
import mekanism.common.content.blocktype.BlockType;
import mekanism.common.lib.multiblock.FormationProtocol.CasingType;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public class PWRVali extends FissionVali<PWRData> {
    @Override 
    protected CasingType getCasingType(BlockState bs)  {
        Block b = bs.getBlock();
        if (BlockType.is(b, new BlockType[] { MekNTBlockType.PWR_CASING })) {
            return CasingType.FRAME;
        } else if (BlockType.is(b, new BlockType[] { MekNTBlockType.PWR_PORT })) {
            return CasingType.VALVE;
        } else if (BlockType.is(b, new BlockType[] { MekNTBlockType.PWR_LOGIC_ADAPTER })) {
            return CasingType.OTHER;
        } else {
            return CasingType.INVALID;
        }
    }
}
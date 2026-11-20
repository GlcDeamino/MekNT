package mc.mod.meknt.base;

import net.minecraft.world.item.BlockItem;
import net.minecraft.world.level.block.Block;

public class NullItem extends BlockItem {

    public NullItem(Block block, Properties prop) {
        super(block, prop);
    }

    protected boolean canPlace() {
        return false;
    }
    
}

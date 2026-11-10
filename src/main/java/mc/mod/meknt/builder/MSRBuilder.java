package mc.mod.meknt.builder;

import mc.mod.meknt.reg.MekNTBlock;
import net.minecraft.world.level.block.state.BlockState;

public class MSRBuilder extends FissionBuilder {

    @Override
    protected BlockState getCasing() {
        return MekNTBlock.MSR_CASING.defaultState();
    }
    
}

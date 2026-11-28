package mc.mod.meknt.block;

import org.jetbrains.annotations.NotNull;

import mekanism.api.text.ILangEntry;
import mekanism.common.block.interfaces.IHasDescription;
import net.minecraft.world.level.block.Block;

public class DescBlock extends Block implements IHasDescription {

    ILangEntry m_desc;

    public DescBlock(Properties prop, ILangEntry desc) {
        super(prop);
        m_desc = desc;
    }

    @Override
    public @NotNull ILangEntry getDescription() {
        return m_desc;
    }
    
}

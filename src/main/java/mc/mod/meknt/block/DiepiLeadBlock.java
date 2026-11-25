package mc.mod.meknt.block;

import org.jetbrains.annotations.NotNull;

import mc.mod.meknt.misc.InstrProv;
import mc.mod.meknt.reg.MekNTSound;
import mekanism.api.text.ILangEntry;
import mekanism.common.block.interfaces.IHasDescription;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.level.block.Block;


/**
 * 很明显，这个方块可以提供很带派的音色
 * DiepiLeadBlock
 */
public class DiepiLeadBlock extends Block implements InstrProv, IHasDescription {

    private ILangEntry desc;

    public DiepiLeadBlock(Properties prop, ILangEntry desc) {
        super(prop);
        this.desc = desc;
    }

    @Override
    public Holder<SoundEvent> instr() {
        return MekNTSound.DIEPI_LEAD;
    }

    @Override
    public @NotNull ILangEntry getDescription() {
        return desc;
    }
    
}

package mc.mod.meknt.client.gui.msr;

import mekanism.common.inventory.container.tile.EmptyTileContainer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import mc.mod.meknt.client.gui.abc.GUIFissionStats;
import mc.mod.meknt.net.PkgMekNTGuiInter.MekNTGuiInter;
import mc.mod.meknt.tile.msr.MSRCasing;

public class GUIMSRStats extends GUIFissionStats<MSRCasing> {

    public GUIMSRStats(EmptyTileContainer<MSRCasing> container, Inventory inv, Component title) {
        super(container, inv, title);
    }

    @Override
    protected MekNTGuiInter setRate() {
        return MekNTGuiInter.MSR_SET_RATE;
    }

}
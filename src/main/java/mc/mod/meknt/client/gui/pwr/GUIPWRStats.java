package mc.mod.meknt.client.gui.pwr;

import mekanism.common.inventory.container.tile.EmptyTileContainer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import mc.mod.meknt.client.gui.abc.GUIFissionStats;
import mc.mod.meknt.net.PkgMekNTGuiInter.MekNTGuiInter;
import mc.mod.meknt.tile.pwr.PWRCasing;

public class GUIPWRStats extends GUIFissionStats<PWRCasing> {

    public GUIPWRStats(EmptyTileContainer<PWRCasing> container, Inventory inv, Component title) {
        super(container, inv, title);
    }

    @Override
    protected MekNTGuiInter setRate() {
        return MekNTGuiInter.PWR_SET_RATE;
    }

}
package mc.mod.meknt.client.gui.rbmk;

import mekanism.common.inventory.container.tile.EmptyTileContainer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import mc.mod.meknt.client.gui.abc.GUIFissionStats;
import mc.mod.meknt.net.PkgMekNTGuiInter.MekNTGuiInter;
import mc.mod.meknt.tile.rbmk.RBMKCasing;

public class GUIRBMKStats extends GUIFissionStats<RBMKCasing> {

    public GUIRBMKStats(EmptyTileContainer<RBMKCasing> container, Inventory inv, Component title) {
        super(container, inv, title);
    }

    @Override
    protected MekNTGuiInter setRate() {
        return MekNTGuiInter.RBMK_SET_RATE;
    }

}
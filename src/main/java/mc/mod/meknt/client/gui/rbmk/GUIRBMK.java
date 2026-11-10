package mc.mod.meknt.client.gui.rbmk;

import mc.mod.meknt.client.gui.abc.GUIFission;
import mc.mod.meknt.net.PkgMekNTGuiInter;
import mc.mod.meknt.net.PkgMekNTGuiInter.MekNTGuiInter;
import mc.mod.meknt.tile.rbmk.RBMKCasing;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class GUIRBMK extends GUIFission<RBMKCasing> {

    public GUIRBMK(MekanismTileContainer<RBMKCasing> casing, Inventory inv, Component title) {
        super(casing, inv, title);
    }

    @Override
    protected MekNTGuiInter activate() {
        return PkgMekNTGuiInter.MekNTGuiInter.RBMK_ACTIVE;
    }

}
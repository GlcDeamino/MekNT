package mc.mod.meknt.client.gui.pwr;

import mc.mod.meknt.client.gui.abc.GUIFission;
import mc.mod.meknt.net.PkgMekNTGuiInter;
import mc.mod.meknt.net.PkgMekNTGuiInter.MekNTGuiInter;
import mc.mod.meknt.tile.pwr.PWRCasing;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class GUIPWR extends GUIFission<PWRCasing> {

    public GUIPWR(MekanismTileContainer<PWRCasing> casing, Inventory inv, Component title) {
        super(casing, inv, title);
    }

    @Override
    protected MekNTGuiInter activate() {
        return PkgMekNTGuiInter.MekNTGuiInter.PWR_ACTIVE;
    }

}
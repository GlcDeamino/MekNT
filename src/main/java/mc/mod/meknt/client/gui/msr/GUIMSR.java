package mc.mod.meknt.client.gui.msr;

import mc.mod.meknt.client.gui.abc.GUIFission;
import mc.mod.meknt.net.PkgMekNTGuiInter;
import mc.mod.meknt.net.PkgMekNTGuiInter.MekNTGuiInter;
import mc.mod.meknt.tile.msr.MSRCasing;
import mekanism.common.inventory.container.tile.MekanismTileContainer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class GUIMSR extends GUIFission<MSRCasing> {

    public GUIMSR(MekanismTileContainer<MSRCasing> casing, Inventory inv, Component title) {
        super(casing, inv, title);
    }

    @Override
    protected MekNTGuiInter activate() {
        return PkgMekNTGuiInter.MekNTGuiInter.MSR_ACTIVE;
    }

}
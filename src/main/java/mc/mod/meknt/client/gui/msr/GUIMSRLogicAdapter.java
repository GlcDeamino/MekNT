package mc.mod.meknt.client.gui.msr;

import mc.mod.meknt.client.gui.abc.GUIFissionLogicAdapter;
import mc.mod.meknt.tile.msr.MSRLogicAdapter;
import mekanism.common.inventory.container.tile.EmptyTileContainer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;

public class GUIMSRLogicAdapter extends GUIFissionLogicAdapter<MSRLogicAdapter> {

    public GUIMSRLogicAdapter(EmptyTileContainer<MSRLogicAdapter> container, Inventory inv,
            Component title) {
        super(container, inv, title);
    }

}
package mc.mod.meknt.client.gui.pwr;

import mekanism.common.inventory.container.tile.EmptyTileContainer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import mc.mod.meknt.client.gui.abc.GUIFissionLogicAdapter;
import mc.mod.meknt.tile.pwr.PWRLogicAdapter;

public class GUIPWRLogicAdapter extends GUIFissionLogicAdapter<PWRLogicAdapter> {

    public GUIPWRLogicAdapter(EmptyTileContainer<PWRLogicAdapter> container, Inventory inv,
            Component title) {
        super(container, inv, title);
    }

}
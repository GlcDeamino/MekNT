package mc.mod.meknt.client.gui.rbmk;

import mekanism.common.inventory.container.tile.EmptyTileContainer;
import net.minecraft.network.chat.Component;
import net.minecraft.world.entity.player.Inventory;
import mc.mod.meknt.client.gui.abc.GUIFissionLogicAdapter;
import mc.mod.meknt.tile.rbmk.RBMKLogicAdapter;

public class GUIRBMKLogicAdapter extends GUIFissionLogicAdapter<RBMKLogicAdapter> {

    public GUIRBMKLogicAdapter(EmptyTileContainer<RBMKLogicAdapter> container, Inventory inv,
            Component title) {
        super(container, inv, title);
    }

}
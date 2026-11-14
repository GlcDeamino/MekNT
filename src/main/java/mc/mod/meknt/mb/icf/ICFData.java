package mc.mod.meknt.mb.icf;

import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;

import mc.mod.meknt.item.ICFPellet;
import mc.mod.meknt.mb.abc.FusionData;
import mc.mod.meknt.tile.abc.FusionCasing;
import mc.mod.meknt.tile.attr.AttrFusionPortMode.FusionPortMode;
import mc.mod.meknt.tile.icf.ICFCasing;
import mekanism.api.chemical.IChemicalTank;
import mekanism.common.inventory.slot.InputInventorySlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ICFData extends FusionData<ICFCasing> {

    public InputInventorySlot pellet;

    public ICFData(FusionCasing<?> tile) {
        super(tile);
        inventorySlots.add(pellet = InputInventorySlot.at(new Predicate<ItemStack>() {

            @Override
            public boolean test(ItemStack stack) {
                var item = stack.getItem();
                if (item instanceof ICFPellet pellet) {
                    if (pellet.isFull(stack)) return true;
                }
                return false;
            }
            
        }, this, 0, 0));
    }

    public List<IChemicalTank> getChemicalTanks(FusionPortMode mode) {
        return switch (mode) {
            case INPUT -> Collections.emptyList(); // ICF 不依赖化学品燃料输入，由于其它冷却方式未实现，临时留空
            case OUTPUT_PRODUCT -> List.of(outTank);
            case OUTPUT_COOLANT -> List.of(steamTank);
        };
    }

    @Override
    protected void kill(Level world) {
    }
    
}

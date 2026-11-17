package mc.mod.meknt.mb.icf;

import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;

import javax.annotation.Nullable;
import mc.mod.meknt.item.ICFPellet;
import mc.mod.meknt.mb.abc.FusionData;
import mc.mod.meknt.recipe.Fusion;
import mc.mod.meknt.tile.abc.FusionCasing;
import mc.mod.meknt.tile.attr.AttrFusionPortMode.FusionPortMode;
import mc.mod.meknt.tile.icf.ICFCasing;
import mc.mod.meknt.tile.icf.ICFPort;
import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.api.chemical.Chemical;
import mekanism.api.chemical.IChemicalTank;
import mekanism.common.inventory.container.sync.dynamic.ContainerSync;
import mekanism.common.inventory.slot.InputInventorySlot;
import mekanism.common.util.WorldUtils;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ICFData extends FusionData<ICFCasing> {

    @ContainerSync
    public InputInventorySlot pellet;

    public ICFData(FusionCasing<?> tile) {
        super(tile);
        inventorySlots.add(pellet = InputInventorySlot.at(new Predicate<ItemStack>() {

            @Override
            public boolean test(ItemStack stack) {
                var item = stack.getItem();
                if (item instanceof ICFPellet) {
                    if (ICFPellet.isFull(stack)) return true;
                }
                return false;
            }
            
        }, this, 26, 36));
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

    @Override 
    @Nullable
    public final Fusion recipe() {
        var stack = pellet.getStack();
        Chemical in = ICFPellet.getChem(stack);
        Chemical currentOut = outTank.getStack().getChemical();
        boolean outEmpty = outTank.getStack().isEmpty();
        for (var r : RECIPES) {
            var recipe = r.value();
            if (!recipe.in_chem().equals(in)) {
                continue;
            }
            if (!outEmpty && !recipe.out_chem().equals(currentOut)) {
                continue;
            }
            activeRecipe = r;
            return recipe;
        }
        activeRecipe = null;
        return null;
    }

    @Override
    protected long burnFuel() {
        var r = recipe();
        if (r == null) return 0;
        long in_p = r.in_amount();
        long out_p = r.out_amount();
        var stack = pellet.getStack();
        long in_remain = 0;
        if (stack.getItem() instanceof ICFPellet)
            in_remain = ICFPellet.getAmount(stack);
        long out_needed = outTank.getNeeded();

        long op = in_remain / in_p;

        long out_execute = op * out_p;

        if (out_execute > out_needed) return 0;

        if (op == 0) return 0;

        pellet.shrinkStack(1, Action.EXECUTE);
        plasmaTemperature = biomeAmbientTemp;
        outTank.insert(r.out.copyWithAmount(out_p * op), Action.EXECUTE, AutomationType.INTERNAL);

        return op;
    }

    @Override
    protected void updateEjectors(Level world) {
        chemicalOutputTargets.clear();
        for (ValveData valve : valves) {
            ICFPort tile = WorldUtils.getTileEntity(ICFPort.class, world, valve.location);
            if (tile != null) {
                tile.addChemicalTargetCapability(chemicalOutputTargets, valve.side);
            }
        }
    }
}

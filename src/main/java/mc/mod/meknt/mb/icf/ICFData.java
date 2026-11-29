package mc.mod.meknt.mb.icf;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.function.Predicate;

import javax.annotation.Nullable;
import mc.mod.meknt.item.ICFPellet;
import mc.mod.meknt.mb.abc.FusionData;
import mc.mod.meknt.recipe.type.Fusion;
import mc.mod.meknt.tile.abc.FusionCasing;
import mc.mod.meknt.tile.attr.AttrICFPortMode.ICFPortMode;
import mc.mod.meknt.tile.icf.ICFCasing;
import mc.mod.meknt.tile.icf.ICFPort;
import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.api.chemical.Chemical;
import mekanism.api.chemical.IChemicalTank;
import mekanism.common.inventory.container.sync.dynamic.ContainerSync;
import mekanism.common.inventory.slot.InputInventorySlot;
import mekanism.common.util.ChemicalUtil;
import mekanism.common.util.WorldUtils;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;

public class ICFData extends FusionData<ICFCasing, ICFPortMode> {

    @ContainerSync
    public InputInventorySlot pelletInputSlot;

    @ContainerSync
    private final List<ItemStack> pelletQueue = new ArrayList<>();
    private static final int QUEUE_MAX_SIZE = 16;

    public ICFData(FusionCasing<?> tile) {
        super(tile);
        pelletInputSlot = InputInventorySlot.at(
                new Predicate<ItemStack>() {
                    @Override
                    public boolean test(ItemStack stack) {
                        var item = stack.getItem();
                        return item instanceof ICFPellet && ICFPellet.isValid(stack);
                    }
                },
                this,
                26,
                36
        );
        inventorySlots.add(pelletInputSlot);
    }

    /**
     * 尝试把输入槽里的pellet送入队列，队列满则拒收
     */
    private void tryEnqueuePellet() {
        if (pelletQueue.size() >= QUEUE_MAX_SIZE) {
            return;
        }
        ItemStack stack = pelletInputSlot.getStack();
        if (stack.isEmpty()) {
            return;
        }
        if (!(stack.getItem() instanceof ICFPellet) || !ICFPellet.isValid(stack)) {
            return;
        }
        // copy 防止引用共享问题
        pelletQueue.add(stack.copy());
        pelletInputSlot.shrinkStack(1, Action.EXECUTE);
    }

    public List<IChemicalTank> getChemicalTanks(ICFPortMode mode) {
        return switch (mode) {
            case INPUT -> Collections.emptyList();
            case OUTPUT_PRODUCT -> List.of(outTank);
            case OUTPUT_ACTIVATION -> Collections.emptyList();
            case OUTPUT_ENERGY -> List.of(outActivation);
        };
    }

    @Override
    protected void kill(Level world) {
    }

    @SuppressWarnings("null")
    @Override
    @Nullable
    public final Fusion recipe() {
        tryEnqueuePellet();
        if (pelletQueue.isEmpty()) {
            activeRecipe = null;
            return null;
        }
        ItemStack front = pelletQueue.get(0);
        Chemical in = ICFPellet.getChem(front);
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
        tryEnqueuePellet();
        Fusion r = recipe();
        if (r == null || pelletQueue.isEmpty()) {
            return 0;
        }

        ItemStack front = pelletQueue.get(0);
        long in_p = r.in_amount();
        long out_p = r.out_amount();
        long in_remain = ICFPellet.getAmount(front);
        long out_needed = outTank.getNeeded();

        long op = in_remain / in_p;
        long out_execute = op * out_p;
        if (out_execute > out_needed || op == 0) {
            return 0;
        }

        // 消耗队首，FIFO：移除下标0
        pelletQueue.remove(0);
        plasmaTemperature = biomeAmbientTemp;
        outTank.insert(r.out().copyWithAmount(out_p * op), Action.EXECUTE, AutomationType.INTERNAL);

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

    // GUI读取队列用，不要修改返回的list
    public List<ItemStack> getPelletQueue() {
        return pelletQueue;
    }

    // 机器重置/清空燃料队列
    public void clearPelletQueue() {
        pelletQueue.clear();
    }

    public int getQueueMaxSize() {
        return QUEUE_MAX_SIZE;
    }

    @Override
    protected void emitSubproducts(Level world)  {
        if (chemicalOutputTargets.isEmpty()) {
            return;
        }
        if (!outTank.isEmpty()) {
            ChemicalUtil.emit(getActiveOutputs(chemicalOutputTargets, ICFPortMode.OUTPUT_PRODUCT), outTank);
        }
    }
}

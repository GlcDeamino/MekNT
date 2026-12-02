package mc.mod.meknt.mb.msr;

import java.util.function.IntSupplier;
import java.util.function.LongSupplier;

import mc.mod.meknt.base.InChemTank;
import mc.mod.meknt.base.InFluidTank;
import mc.mod.meknt.base.InMergedTank;
import mc.mod.meknt.base.OutChemTank;
import mc.mod.meknt.base.OutFluidTank;
import mc.mod.meknt.base.SingleMergedRecipeInput;
import mc.mod.meknt.recipe.type.MSRFuel;
import mc.mod.meknt.recipe.type.MSRHeatExchange;
import mc.mod.meknt.reg.MekNTRecipe;
import mekanism.api.recipes.ChemicalToChemicalRecipe;
import mekanism.api.recipes.MekanismRecipeTypes;
import mekanism.api.recipes.vanilla_input.SingleChemicalRecipeInput;
import mekanism.api.recipes.vanilla_input.SingleFluidRecipeInput;
import mekanism.common.lib.multiblock.MultiblockData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;

public class MSRData extends MultiblockData {

    /* struct */
    public static record init_info(
        int fuel_capacity,
        int coolant_capacity,
        int activation_capacity
    ) {}

    public enum MSRStatus {
        IDLE,
        ACTIVATING,
        FISSIONING,
        SHUTTING
    }

    public final InFluidTank<SingleFluidRecipeInput, MSRFuel> fuel_in;
    public final OutFluidTank fuel_out;
    public final InMergedTank<SingleMergedRecipeInput, MSRHeatExchange> heat_in;
    public final OutChemTank heat_out;
    public final InChemTank<SingleChemicalRecipeInput, ChemicalToChemicalRecipe> irrad_in;
    public final OutChemTank irrad_out;

    private int m_fuel_cap = 0;
    private int m_coolant_cap = 0;
    private int m_activation_cap = 0;
    private MSRStatus m_status;

    public void init(init_info info) {
        m_fuel_cap = info.fuel_capacity;
        m_coolant_cap = info.coolant_capacity;
        m_activation_cap = info.activation_capacity;
    }

    public MSRData(BlockEntity tile) {
        super(tile);
        fuel_in = new InFluidTank<>(new IntSupplier() { public int getAsInt() { return m_fuel_cap; } }, this, MekNTRecipe.MSR_FUEL.type(), r -> r.in());
        fuel_out = new OutFluidTank(new IntSupplier() { public int getAsInt() { return m_fuel_cap; } }, this);
        heat_in = new InMergedTank<>(new IntSupplier() { public int getAsInt() { return m_coolant_cap; } }, this, MekNTRecipe.MSR_HEAT_EXCHANGE.type(), r -> r.in());
        heat_out = new OutChemTank(new LongSupplier() { public long getAsLong() { return m_coolant_cap; } }, this);
        irrad_in = new InChemTank<>(new LongSupplier() { public long getAsLong() { return m_activation_cap; } }, this, MekanismRecipeTypes.TYPE_ACTIVATING.get(), r -> r.getInput());
        irrad_out = new OutChemTank(new LongSupplier() { public long getAsLong() { return m_activation_cap; } }, this);
    }

    public MSRStatus status() {
        return m_status;
    }

    @Override 
    public boolean tick(Level level) {
        boolean needsPacket = super.tick(level);

        

        return needsPacket;
    }
    
}

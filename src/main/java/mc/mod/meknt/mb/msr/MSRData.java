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
import mc.mod.meknt.recipe.type.HeatExchange;
import mc.mod.meknt.reg.MekNTRecipe;
import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.api.recipes.ChemicalToChemicalRecipe;
import mekanism.api.recipes.MekanismRecipeTypes;
import mekanism.api.recipes.vanilla_input.SingleChemicalRecipeInput;
import mekanism.api.recipes.vanilla_input.SingleFluidRecipeInput;
import mekanism.common.inventory.container.sync.dynamic.ContainerSync;
import mekanism.common.lib.multiblock.MultiblockData;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.server.ServerLifecycleHooks;

public class MSRData extends MultiblockData {

    /* struct */
    public static record init_info(
        int fuel_capacity,
        int coolant_capacity,
        int activation_capacity
    ) {}

    public enum MSRStatus {
        IDLE,
        FISSIONING,
        SHUTTING
    }

    @ContainerSync 
    public final InFluidTank<SingleFluidRecipeInput, MSRFuel> fuel_in;
    @ContainerSync 
    public final OutFluidTank fuel_out;
    @ContainerSync 
    public final InMergedTank<SingleMergedRecipeInput, HeatExchange> heat_in;
    @ContainerSync 
    public final OutChemTank heat_out;
    @ContainerSync 
    public final InChemTank<SingleChemicalRecipeInput, ChemicalToChemicalRecipe> irrad_in;
    @ContainerSync 
    public final OutChemTank irrad_out;

    private int m_fuel_cap = 0;
    private int m_coolant_cap = 0;
    private int m_activation_cap = 0;
    private MSRStatus m_status;
    private double fuel_progress = 0;
    private double m_reactivy = 0;

    public void init(init_info info) {
        m_fuel_cap = info.fuel_capacity;
        m_coolant_cap = info.coolant_capacity;
        m_activation_cap = info.activation_capacity;
    }

    public MSRData(BlockEntity tile) {
        super(tile);
        fuel_in = new InFluidTank<>(new IntSupplier() { public int getAsInt() { return m_fuel_cap; } }, this, MekNTRecipe.MSR_FUEL.type(), r -> r.in());
        fuel_out = new OutFluidTank(new IntSupplier() { public int getAsInt() { return m_fuel_cap; } }, this);
        heat_in = new InMergedTank<>(new IntSupplier() { public int getAsInt() { return m_coolant_cap; } }, this, MekNTRecipe.HEAT_EXCHANGE.type(), r -> r.in());
        heat_out = new OutChemTank(new LongSupplier() { public long getAsLong() { return m_coolant_cap; } }, this);
        irrad_in = new InChemTank<>(new LongSupplier() { public long getAsLong() { return m_activation_cap; } }, this, MekanismRecipeTypes.TYPE_ACTIVATING.get(), r -> r.getInput());
        irrad_out = new OutChemTank(new LongSupplier() { public long getAsLong() { return m_activation_cap; } }, this);
    }

    public MSRStatus status() {
        return m_status;
    }

    public MSRFuel fuel() {
        var rmgr = ServerLifecycleHooks.getCurrentServer().getRecipeManager();
        for (var holder : rmgr.getAllRecipesFor(MekNTRecipe.MSR_FUEL.type())) {
            var recipe = holder.value();
            if (recipe.in().testType(fuel_in.getFluid())) return recipe;
        }
        return null;
    }

    @Override 
    public boolean tick(Level level) {
        boolean needsPacket = super.tick(level);

        if (m_status != MSRStatus.IDLE) {
            var fuel_recipe = fuel();

            if (fuel_recipe != null) {
                fuel_progress += m_reactivy;
                if (fuel_progress == 100) {
                    fuel_progress = 0;
                }
                fuel_in.extract(fuel_recipe.in_amount(), Action.EXECUTE, AutomationType.INTERNAL);
                fuel_out.insert(fuel_recipe.out(), Action.EXECUTE, AutomationType.INTERNAL);
            }
        }

        return needsPacket;
    }
    
}

package mc.mod.meknt.tile;

import java.util.Collections;
import java.util.List;
import java.util.function.LongSupplier;

import javax.annotation.Nullable;

import org.jetbrains.annotations.NotNull;

import mc.mod.meknt.base.InChemTank;
import mc.mod.meknt.base.OutChemTank;
import mc.mod.meknt.base.Supply;
import mc.mod.meknt.recipe.type.Combustion;
import mc.mod.meknt.reg.MekNTBlock;
import mc.mod.meknt.reg.MekNTRecipe;
import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.api.IContentsListener;
import mekanism.api.RelativeSide;
import mekanism.api.Upgrade;
import mekanism.api.chemical.BasicChemicalTank;
import mekanism.api.chemical.IChemicalHandler;
import mekanism.common.capabilities.Capabilities;
import mekanism.common.capabilities.energy.BasicEnergyContainer;
import mekanism.common.capabilities.energy.MachineEnergyContainer;
import mekanism.common.capabilities.holder.chemical.ChemicalTankHelper;
import mekanism.common.capabilities.holder.chemical.IChemicalTankHolder;
import mekanism.common.capabilities.holder.energy.EnergyContainerHelper;
import mekanism.common.capabilities.holder.energy.IEnergyContainerHolder;
import mekanism.common.integration.energy.BlockEnergyCapabilityCache;
import mekanism.common.tile.base.TileEntityMekanism;
import mekanism.common.util.CableUtils;
import mekanism.common.util.ChemicalUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;

public class CombustionChamber extends TileEntityMekanism {

    public BasicChemicalTank fuel;
    public BasicChemicalTank oxidizer;
    public BasicChemicalTank out;
    public BasicEnergyContainer energy;
    public static final LongSupplier energyUsage = Supply.const_long(32000l);
    private List<BlockCapabilityCache<IChemicalHandler, Direction>> push = Collections.emptyList();
    private List<BlockEnergyCapabilityCache> outputCaches;

    public CombustionChamber(BlockPos pos, BlockState state) {
        super(MekNTBlock.COMBUSTION_CHAMBER, pos, state);
    }

    @NotNull
    @Override
    protected IEnergyContainerHolder getInitialEnergyContainers(IContentsListener listener) {
        EnergyContainerHelper builder = EnergyContainerHelper.forSide(facingSupplier);
        builder.addContainer(energy = BasicEnergyContainer.output(MachineEnergyContainer.validateBlock(this).getStorage(), listener), RelativeSide.BACK);
        return builder.build();
    }

    @SuppressWarnings("null")
    @Override
    public IChemicalTankHolder getInitialChemicalTanks(IContentsListener l) {
        ChemicalTankHelper b = ChemicalTankHelper.forSide(facingSupplier);
        b.addTank(fuel = new InChemTank<>(Supply.const_long(32000l), l, MekNTRecipe.COMBUSTION.type(), r -> r.fuel()), RelativeSide.LEFT);
        b.addTank(oxidizer = new InChemTank<>(Supply.const_long(32000l), l, MekNTRecipe.COMBUSTION.type(), r -> r.oxidizer()), RelativeSide.RIGHT);
        b.addTank(out = new OutChemTank(Supply.const_long(3200l), l), RelativeSide.FRONT);
        return b.build();
    }

    @SuppressWarnings("null")
    @Nullable 
    public Combustion getRecipe() {
        for (var r : level.getRecipeManager().getAllRecipesFor(MekNTRecipe.COMBUSTION.type())) {
            var recipe = r.value();

            if (recipe.fuel_chem().equals(fuel.getStack().getChemical()))
            if (recipe.oxidizer_chem().equals(oxidizer.getStack().getChemical())) return recipe;
        }
        return null;
    }

    @Override
    public boolean canFunction() {
        if (!super.canFunction()) return false;
        var r = getRecipe();
        if (r == null) return false;
        if (r.fuel_amount() > fuel.getStored()) return false;
        if (r.oxidizer_amount() > oxidizer.getStored()) return false;
        if (r.out_amount() > out.getNeeded()) return false;
        return (out.isEmpty() || r.out_chem() == out.getStack().getChemical());
    }

    private boolean function() {
        if (!canFunction()) return false;
        Combustion recipe = getRecipe();
        if (recipe == null) throw new IllegalStateException("Unreachable");
        fuel.extract(recipe.fuel_amount(), Action.EXECUTE, AutomationType.INTERNAL);
        oxidizer.extract(recipe.oxidizer_amount(), Action.EXECUTE, AutomationType.INTERNAL);
        out.insert(recipe.out(), Action.EXECUTE, AutomationType.INTERNAL);
        energy.insert(energyUsage.getAsLong(), Action.EXECUTE, AutomationType.INTERNAL);
        return true;
    }

    @SuppressWarnings("null")
    @Override 
    protected boolean onUpdateServer() {
        boolean func = false;
        for (int i = 0; i < Math.pow(2, upgradeComponent.getUpgrades(Upgrade.SPEED)); ++i)
            func |= function();
        setActive(func);
        if (!out.isEmpty()) {
            push = List.of(Capabilities.CHEMICAL.createCache((ServerLevel) level, worldPosition.relative(getDirection()), getOppositeDirection()));
            outputCaches = List.of(BlockEnergyCapabilityCache.create((ServerLevel) level, worldPosition.relative(getOppositeDirection()), getDirection()));
        }
        ChemicalUtil.emit(push, out);
        CableUtils.emit(outputCaches, energy, energyUsage.getAsLong());
        return super.onUpdateServer();
    }
}

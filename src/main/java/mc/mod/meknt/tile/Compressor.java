package mc.mod.meknt.tile;

import java.util.Collections;
import java.util.List;
import java.util.function.LongSupplier;

import javax.annotation.Nullable;

import mc.mod.meknt.base.InChemTank;
import mc.mod.meknt.base.OutChemTank;
import mc.mod.meknt.base.Supply;
import mc.mod.meknt.consts.MekNTUpgrade;
import mc.mod.meknt.recipe.type.Compress;
import mc.mod.meknt.reg.MekNTBlock;
import mc.mod.meknt.reg.MekNTRecipe;
import mekanism.api.Action;
import mekanism.api.AutomationType;
import mekanism.api.IContentsListener;
import mekanism.api.RelativeSide;
import mekanism.api.Upgrade;
import mekanism.api.chemical.BasicChemicalTank;
import mekanism.api.chemical.IChemicalHandler;
import mekanism.api.recipes.cache.CachedRecipe;
import mekanism.api.recipes.cache.CachedRecipe.OperationTracker.RecipeError;
import mekanism.api.recipes.vanilla_input.SingleChemicalRecipeInput;
import mekanism.common.capabilities.Capabilities;
import mekanism.common.capabilities.holder.chemical.ChemicalTankHelper;
import mekanism.common.capabilities.holder.chemical.IChemicalTankHolder;
import mekanism.common.config.MekanismConfig;
import mekanism.common.util.ChemicalUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;

public class Compressor extends Processor<Compressor> {

    public BasicChemicalTank in;
    public BasicChemicalTank out;
    public static final LongSupplier energyUsage = MekanismConfig.usage.chemicalInfuser;
    private List<BlockCapabilityCache<IChemicalHandler, Direction>> push = Collections.emptyList();

    private static final List<CachedRecipe.OperationTracker.RecipeError> TRACKED_ERROR_TYPES = List.of(RecipeError.NOT_ENOUGH_ENERGY, RecipeError.NOT_ENOUGH_ENERGY_REDUCED_RATE, RecipeError.NOT_ENOUGH_INPUT, RecipeError.INPUT_DOESNT_PRODUCE_OUTPUT);

    public Compressor(BlockPos pos, BlockState state) {
        super(MekNTBlock.COMPRESSOR, pos, state, TRACKED_ERROR_TYPES);
    }

    @SuppressWarnings("null")
    @Override
    public IChemicalTankHolder getInitialChemicalTanks(IContentsListener l) {
        ChemicalTankHelper b = ChemicalTankHelper.forSide(facingSupplier);
        b.addTank(in = new InChemTank<SingleChemicalRecipeInput, Compress>(Supply.const_long(32000l), l, MekNTRecipe.COMPRESS.type(), r -> r.in()), RelativeSide.LEFT);
        b.addTank(out = new OutChemTank(Supply.const_long(3200l), l), RelativeSide.RIGHT);
        return b.build();
    }

    @Override
    protected RelativeSide[] getEnergySides() {
        return new RelativeSide[]{RelativeSide.BACK};
    }

    @SuppressWarnings("null")
    @Nullable 
    public Compress getRecipe() {
        for (var r : level.getRecipeManager().getAllRecipesFor(MekNTRecipe.COMPRESS.type())) {
            var recipe = r.value();

            if (recipe.in_chem().equals(in.getStack().getChemical())) return recipe;
        }
        return null;
    }

    @Override
    public boolean canFunction() {
        if (!super.canFunction()) return false;
        if (getEnergyContainer().getEnergy() < energyUsage.getAsLong()) return false;
        var r = getRecipe();
        if (r == null) return false;
        if (r.overload && upgradeComponent.getUpgrades(MekNTUpgrade.OVERLOAD) < MekNTUpgrade.OVERLOAD_MAX) return false;
        if (r.in_amount() > in.getStored()) return false;
        if (r.out_amount() > out.getNeeded()) return false;
        return (out.isEmpty() || r.out_chem() == out.getStack().getChemical());
    }

    private boolean function() {
        if (!canFunction()) return false;
        Compress recipe = getRecipe();
        if (recipe == null) throw new IllegalStateException("Unreachable");
        in.extract(recipe.in_amount(), Action.EXECUTE, AutomationType.INTERNAL);
        out.insert(recipe.out(), Action.EXECUTE, AutomationType.INTERNAL);
        getEnergyContainer().extract(energyUsage.getAsLong(), Action.EXECUTE, AutomationType.INTERNAL);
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
            push = List.of(Capabilities.CHEMICAL.createCache((ServerLevel) level, worldPosition.relative(getRightSide()), getLeftSide()));
        }
        ChemicalUtil.emit(push, out);
        return super.onUpdateServer();
    }
}


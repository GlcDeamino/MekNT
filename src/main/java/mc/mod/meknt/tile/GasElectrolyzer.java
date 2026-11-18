package mc.mod.meknt.tile;

import java.util.Collections;
import java.util.List;
import java.util.function.LongSupplier;

import javax.annotation.Nullable;

import mc.mod.meknt.base.IChemTank;
import mc.mod.meknt.base.OChemTank;
import mc.mod.meknt.base.Supply;
import mc.mod.meknt.recipe.Electrolysis;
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
import mekanism.common.capabilities.holder.chemical.ChemicalTankHelper;
import mekanism.common.capabilities.holder.chemical.IChemicalTankHolder;
import mekanism.common.util.ChemicalUtil;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;


public class GasElectrolyzer extends Processor<GasElectrolyzer> {
    public BasicChemicalTank in;
    public BasicChemicalTank left;
    public BasicChemicalTank right;
    public static final LongSupplier energyUsage = Supply.const_long(32000l);
    private List<BlockCapabilityCache<IChemicalHandler, Direction>> push_l = Collections.emptyList();
    private List<BlockCapabilityCache<IChemicalHandler, Direction>> push_r = Collections.emptyList();

    public GasElectrolyzer(BlockPos pos, BlockState state) {
        super(MekNTBlock.GAS_ELECTROLYZER, pos, state);
    }

    @Override
    public IChemicalTankHolder getInitialChemicalTanks(IContentsListener l) {
        ChemicalTankHelper b = ChemicalTankHelper.forSide(facingSupplier);
        b.addTank(in = new IChemTank<>(Supply.const_long(2400l), l, MekNTRecipe.ELECTROLYSIS.type(), r -> r.in), RelativeSide.FRONT);
        b.addTank(left = new OChemTank(Supply.const_long(2400l), l), RelativeSide.LEFT);
        b.addTank(right = new OChemTank(Supply.const_long(2400l), l), RelativeSide.RIGHT);
        return b.build();
    }

    @Override
    protected RelativeSide[] getEnergySides() {
        return new RelativeSide[]{RelativeSide.BACK};
    }

    @SuppressWarnings("null")
    @Nullable 
    public Electrolysis getRecipe() {
        for (var r : level.getRecipeManager().getAllRecipesFor(MekNTRecipe.ELECTROLYSIS.type())) {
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
        if (r.in_amount() > in.getStored()) return false;
        if (r.left_amount() > left.getNeeded()) return false;
        if (left.isEmpty() || r.left_chem() == left.getStack().getChemical());
        if (r.right_amount() > right.getNeeded()) return false;
        return (right.isEmpty() || r.right_chem() == right.getStack().getChemical())
        && (left.isEmpty() || r.left_chem() == left.getStack().getChemical());
    }

    private boolean function() {
        if (!canFunction()) return false;
        Electrolysis recipe = getRecipe();
        if (recipe == null) throw new IllegalStateException("Unreachable");
        in.extract(recipe.in.amount(), Action.EXECUTE, AutomationType.INTERNAL);
        left.insert(recipe.left, Action.EXECUTE, AutomationType.INTERNAL);
        right.insert(recipe.right, Action.EXECUTE, AutomationType.INTERNAL);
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
        if (!left.isEmpty()) {
            push_l = List.of(Capabilities.CHEMICAL.createCache((ServerLevel) level, worldPosition.relative(getRightSide()), getLeftSide()));
        }
        ChemicalUtil.emit(push_l, left);
        if (!right.isEmpty()) {
            push_r = List.of(Capabilities.CHEMICAL.createCache((ServerLevel) level, worldPosition.relative(getLeftSide()), getRightSide()));
        }
        ChemicalUtil.emit(push_r, right);
        return super.onUpdateServer();
    }
}
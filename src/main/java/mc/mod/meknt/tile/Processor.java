package mc.mod.meknt.tile;

import java.util.List;
import java.util.function.BooleanSupplier;

import org.jetbrains.annotations.NotNull;

import mekanism.api.IContentsListener;
import mekanism.api.RelativeSide;
import mekanism.api.recipes.cache.CachedRecipe;
import mekanism.common.block.attribute.Attribute;
import mekanism.common.block.attribute.AttributeSideConfig;
import mekanism.common.capabilities.energy.MachineEnergyContainer;
import mekanism.common.capabilities.holder.energy.EnergyContainerHelper;
import mekanism.common.capabilities.holder.energy.IEnergyContainerHolder;
import mekanism.common.tile.base.TileEntityMekanism;
import mekanism.common.tile.component.TileComponentConfig;
import mekanism.common.tile.component.TileComponentEjector;
import mekanism.common.tile.interfaces.ISideConfiguration;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public abstract class Processor<T extends TileEntityMekanism> extends TileEntityMekanism implements ISideConfiguration {

    private final List<CachedRecipe.OperationTracker.RecipeError> errorTypes;
    private final boolean[] trackedErrors;
    public final TileComponentConfig configComponent;
    public TileComponentEjector ejectorComponent;

    protected MachineEnergyContainer<T> energyContainer;

    public Processor(Holder<Block> blockProvider, BlockPos pos, BlockState state, List<CachedRecipe.OperationTracker.RecipeError> errorTypes) {
        super(blockProvider, pos, state);
        this.errorTypes = errorTypes;
        this.trackedErrors = new boolean[this.errorTypes.size()];
        this.configComponent = new TileComponentConfig(this, ((AttributeSideConfig)Attribute.getOrThrow(blockProvider, AttributeSideConfig.class)).supportedTypes());
    }

    protected abstract RelativeSide[] getEnergySides();

    @SuppressWarnings("unchecked")
    @NotNull
    @Override
    protected IEnergyContainerHolder getInitialEnergyContainers(IContentsListener listener) {
        EnergyContainerHelper builder = EnergyContainerHelper.forSide(facingSupplier);
        builder.addContainer(energyContainer = (MachineEnergyContainer<T>) MachineEnergyContainer.input(this, listener),
                getEnergySides());
        return builder.build();
    }

    public BooleanSupplier getWarningCheck(CachedRecipe.OperationTracker.RecipeError error) {
        int errorIndex = this.errorTypes.indexOf(error);
        return errorIndex == -1 ? () -> false : () -> this.trackedErrors[errorIndex];
    }

    public MachineEnergyContainer<T> getEnergyContainer() {
        return energyContainer;
    }

    @Override
    public TileComponentConfig getConfig() {
        return configComponent;
    }

    @Override 
    public TileComponentEjector getEjector() {
        return ejectorComponent;
    }
}

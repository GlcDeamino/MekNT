package mc.mod.meknt.tile;

import org.jetbrains.annotations.NotNull;

import mekanism.api.IContentsListener;
import mekanism.api.RelativeSide;
import mekanism.common.capabilities.energy.MachineEnergyContainer;
import mekanism.common.capabilities.holder.energy.EnergyContainerHelper;
import mekanism.common.capabilities.holder.energy.IEnergyContainerHolder;
import mekanism.common.tile.base.TileEntityMekanism;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;

public abstract class Processor<T extends TileEntityMekanism> extends TileEntityMekanism {

    private MachineEnergyContainer<T> energyContainer;

    public Processor(Holder<Block> blockProvider, BlockPos pos, BlockState state) {
        super(blockProvider, pos, state);
    }

    protected abstract RelativeSide[] getEnergySides();

    @SuppressWarnings("unchecked")
    @NotNull
    @Override
    protected IEnergyContainerHolder getInitialEnergyContainers(IContentsListener listener) {
        EnergyContainerHelper builder = EnergyContainerHelper.forSide(facingSupplier);
        builder.addContainer(energyContainer = (MachineEnergyContainer<T>) MachineEnergyContainer.input(this, listener), getEnergySides());
        return builder.build();
    }

    public MachineEnergyContainer<T> getEnergyContainer() {
        return energyContainer;
    }
}

package mc.mod.meknt.tile;

import mc.mod.meknt.reg.MekNTBlock;
import mc.mod.meknt.tile.attr.AttrPressurePipePortType;
import mc.mod.meknt.tile.attr.AttrPressurePipePortType.PressurePipePortType;
import mekanism.generators.common.tile.fission.TileEntityFissionAssembly;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.EnumProperty;

public class PressurePipePort extends TileEntityFissionAssembly {

    public static final EnumProperty<PressurePipePortType> TYPE_PROP = AttrPressurePipePortType.prop;

    private PressurePipePortType lastType = null;

    public PressurePipePort(BlockPos pos, BlockState state) {
        super(MekNTBlock.PRESSURE_PIPE_PORT, pos, state);
    }

    @Override
    public void onAdded() {
        super.onAdded();
        Level level = getLevel();
        if (level == null || level.isClientSide()) return;
        refreshTypeState();
    }

    @Override
    public void onNeighborChange(Block block, BlockPos neighborPos) {
        super.onNeighborChange(block, neighborPos);
        Level level = getLevel();
        if (level == null || level.isClientSide()) return;

        BlockPos downPos = this.getBlockPos().relative(Direction.DOWN);
        if (!neighborPos.equals(downPos)) {
            return;
        }
        refreshTypeState();
    }

    private void refreshTypeState() {
        Level level = getLevel();
        if (level == null || level.isClientSide()) return;

        BlockPos downPos = this.getBlockPos().relative(Direction.DOWN);
        BlockState belowState = level.getBlockState(downPos);
        Block belowBlock = belowState.getBlock();

        PressurePipePortType targetType;
        if (belowBlock == MekNTBlock.IRRADIATION_ASSEMBLY.get()) {
            targetType = PressurePipePortType.IRRADIATION;
        } else if (belowBlock == MekNTBlock.COOLANT_ASSEMBLY.get()) {
            targetType = PressurePipePortType.COOLANT;
        } else {
            targetType = PressurePipePortType.FUEL;
        }

        if (targetType == lastType) return;

        BlockState currentState = getBlockState();
        if (!currentState.hasProperty(TYPE_PROP)) {
            return;
        }
        BlockState newState = currentState.setValue(TYPE_PROP, targetType);

        boolean ok = level.setBlock(getBlockPos(), newState, 3);
        if (ok) {
            lastType = targetType;
            updateModelData();
        }
    }
}

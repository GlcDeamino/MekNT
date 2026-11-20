package mc.mod.meknt.tile.attr;

import mekanism.common.Mekanism;
import mekanism.common.block.attribute.Attribute;
import mekanism.common.block.states.BlockStateHelper;
import mc.mod.meknt.MekNT;
import mc.mod.meknt.reg.MekNTBlock;
import mc.mod.meknt.tile.mcf.MCFBounding;
import mekanism.common.util.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class AttrHasMCFBounding implements Attribute {

    public AttrHasMCFBounding() {}

    @SuppressWarnings("null")
    public void removeBoundingBlocks(Level world, BlockPos pos, BlockState state) {
        handle(world, pos, state, null, (level, p, ignored) -> {
            BlockState boundingState = level.getBlockState(p);
            if (!boundingState.isAir()) {
                if (boundingState.is(MekNTBlock.MCF_BOUNDING.get())) {
                    level.removeBlockEntity(p);
                    level.removeBlock(p, false);
                } else {
                    Mekanism.logger.warn("Skipping removing MCF bounding block, expected MCFBounding at {} in {} was {}",
                            p, level.dimension().location(), boundingState.getBlockHolder().getRegisteredName());
                }
            }
            return true;
        });
    }

    @SuppressWarnings("null")
    public void placeBoundingBlocks(Level world, BlockPos orig, BlockState state) {
        handle(world, orig, state, orig, (level, boundingLocation, data) -> {
            BlockState newState = BlockStateHelper.getStateForPlacement(
                    MekNTBlock.MCF_BOUNDING.get().defaultBlockState(),
                    level, boundingLocation, (Player) null, Direction.NORTH
            );
            if (level.setBlockAndUpdate(boundingLocation, newState)) {
                MCFBounding tile = WorldUtils.getTileEntity(MCFBounding.class, level, boundingLocation, true);
                if (tile != null) {
                    tile.setMainLocation(data, false);
                } else {
                    MekNT.LOGGER.warn("Unable to find MCFBounding Tile at: {} in {}", boundingLocation, level.dimension().location());
                }
            } else {
                MekNT.LOGGER.warn("Unable to set MCFBounding Block at: {} in {}", boundingLocation, level.dimension().location());
            }
            return true;
        });
    }

    public void syncMasterPosition(Level world, BlockPos orig, BlockState state) {
        if (!world.isClientSide()) {
            handle(world, orig, state, orig, (level, boundingLocation, data) -> {
                MCFBounding tile = WorldUtils.getTileEntity(MCFBounding.class, level, boundingLocation, true);
                if (tile != null) {
                    tile.setMainLocation(data, true);
                } else {
                    Mekanism.logger.warn("Unable to sync MCFBounding master pos at: {} in {}", boundingLocation, level.dimension().location());
                }
                return true;
            });
        }
    }

    @SuppressWarnings("null")
    public <DATA> boolean handle(Level level, BlockPos pos, BlockState state, DATA data, TriBooleanFunction<Level, BlockPos, DATA> predicate) {
        BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
        for (int x = -1; x <= 1; x++) {
            for (int y = 0; y <= 2; y++) {
                for (int z = -1; z <= 1; z++) {
                    if (x != 0 || y != 0 || z != 0) {
                        mutable.setWithOffset(pos, x, y, z);
                        if (!predicate.accept(level, mutable, data)) {
                            return false;
                        }
                    }
                }
            }
        }
        return true;
    }

    @FunctionalInterface
    public interface TriBooleanFunction<PARAM1, PARAM2, PARAM3> {
        boolean accept(PARAM1 param1, PARAM2 param2, PARAM3 param3);
    }
}

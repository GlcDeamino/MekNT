package mc.mod.meknt.builder;

import mekanism.common.command.builders.StructureBuilder;
import mekanism.generators.common.registries.GeneratorsBlocks;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;

public abstract class FissionBuilder extends StructureBuilder {

    public FissionBuilder() {
        super(18, 18, 18);
    }

    @SuppressWarnings("null")
    @Override
    protected void build(Level world, BlockPos start, boolean empty) {
        buildFrame(world, start);
        buildWalls(world, start);
        if (empty) {
            buildInteriorLayers(world, start, 1, 16, Blocks.AIR.defaultBlockState());
        } else {
            BlockPos.MutableBlockPos mutablePos = new BlockPos.MutableBlockPos();
            for (int x = 1; x < sizeX - 1; x++) {
                for (int z = 1; z < sizeZ - 1; z++) {
                    mutablePos.set(x, 1, z);
                    if (x % 2 == z % 2) {
                        buildColumn(world, start, mutablePos, 15,
                                GeneratorsBlocks.FISSION_FUEL_ASSEMBLY.defaultState());
                        mutablePos.setWithOffset(start, x, sizeY - 2, z);
                        world.setBlockAndUpdate(mutablePos, GeneratorsBlocks.CONTROL_ROD_ASSEMBLY.defaultState());
                    } else {
                        buildColumn(world, start, mutablePos, 16, Blocks.AIR.defaultBlockState());
                    }
                }
            }
        }
    }

    @Override
    protected BlockState getWallBlock(BlockPos pos) {
        return GeneratorsBlocks.REACTOR_GLASS.defaultState();
    }
}
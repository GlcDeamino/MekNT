package mc.mod.meknt.consts;

import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.VoxelShape;

public class NTShapeDef {
    private static VoxelShape box(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        return Block.box(minX, minY, minZ, maxX, maxY, maxZ);
    }

    public static final VoxelShape[] RTG = new VoxelShape[] {box(2, 0, 2, 14, 16, 14)};
    public static final VoxelShape[] BLOCK = new VoxelShape[] {box(0, 0, 0, 16, 16, 16)};
    public static final VoxelShape[] ARC_FURNACE = new VoxelShape[] {box(0, 0, 0, 16, 16, 16)};
}

package mc.mod.meknt.consts;

import mekanism.common.util.VoxelShapeUtils;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.VoxelShape;

public class NTShapeDef {
    private static VoxelShape box(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        return Block.box(minX, minY, minZ, maxX, maxY, maxZ);
    }

    public static final VoxelShape[] RTG = new VoxelShape[] {box(2, 0, 2, 14, 16, 14)};
    public static final VoxelShape[] PULSE_LASER = new VoxelShape[6];
    public static final VoxelShape[] MCF_CONNECTOR = new VoxelShape[4];
    public static final VoxelShape[] BLOCK = new VoxelShape[] {box(0, 0, 0, 16, 16, 16)};
    public static final VoxelShape[] ARC_FURNACE = new VoxelShape[] {box(0, 0, 0, 16, 16, 16)};
    public static final VoxelShape[] MCF_CORE = new VoxelShape[] {box(-16, 0, -16, 32, 48, 32)};

    static {
        VoxelShapeUtils.setShape(VoxelShapeUtils.combine(
            box(4, 0, 4, 12, 16, 12)
        ), PULSE_LASER, true, true);

        VoxelShapeUtils.setShape(VoxelShapeUtils.combine(
            box(1, 1, 0, 15, 15, 16)
        ), MCF_CONNECTOR, false, true);
    }
}

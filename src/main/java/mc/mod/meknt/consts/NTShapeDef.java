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
    public static final VoxelShape[] MCF_CORE = new VoxelShape[4];

    static {
        VoxelShapeUtils.setShape(VoxelShapeUtils.combine(
            box(4, 0, 4, 12, 16, 12)
        ), PULSE_LASER, true, true);

        VoxelShapeUtils.setShape(VoxelShapeUtils.combine(
            box(1, 1, 0, 15, 15, 16)
        ), MCF_CONNECTOR, false, true);

        VoxelShapeUtils.setShape(VoxelShapeUtils.combine(
            box(-16, 0, -16, 32, 10, 32),
            box(-16, 38, -16, 32, 48, 32),
            box(-10, 10, -10, -2, 12, -2),
            box(-10, 12, -10, -2, 13, -2),
            box(-10, 13, -10, -9, 35, -9),
            box(-10, 13, -3, -9, 35, -2),
            box(-3, 13, -10, -2, 35, -9),
            box(-3, 13, -3, -2, 35, -2),
            box(-10, 35, -10, -2, 36, -2),
            box(-10, 36, -10, -2, 38, -2),
            box(-10, 10, 18, -2, 12, 26),
            box(-10, 12, 18, -2, 13, 26),
            box(-10, 13, 18, -9, 35, 19),
            box(-10, 13, 25, -9, 35, 26),
            box(-3, 13, 18, -2, 35, 19),
            box(-3, 13, 25, -2, 35, 26),
            box(-10, 35, 18, -2, 36, 26),
            box(-10, 36, 18, -2, 38, 26),
            box(18, 10, -10, 26, 12, -2),
            box(18, 12, -10, 26, 13, -2),
            box(18, 13, -10, 19, 35, -9),
            box(18, 13, -3, 19, 35, -2),
            box(25, 13, -10, 26, 35, -9),
            box(25, 13, -3, 26, 35, -2),
            box(18, 35, -10, 26, 36, -2),
            box(18, 36, -10, 26, 38, -2),
            box(18, 10, 18, 26, 12, 26),
            box(18, 12, 18, 26, 13, 26),
            box(18, 13, 18, 19, 35, 19),
            box(18, 13, 25, 19, 35, 26),
            box(25, 13, 18, 26, 35, 19),
            box(25, 13, 25, 26, 35, 26),
            box(18, 35, 18, 26, 36, 26),
            box(18, 36, 18, 26, 38, 26),
            box(0, 10, 0, 16, 38, 16),
            box(1, 17, 30, 15, 31, 32),
            box(3, 19, 16, 13, 29, 30),
            box(-14, 19, 3, 0, 29, 13),
            box(3, 19, -14, 13, 29, 0),
            box(16, 19, 3, 30, 29, 13),
            box(-16, 17, 1, -14, 31, 15),
            box(30, 17, 1, 32, 31, 15),
            box(1, 17, -16, 15, 31, -14),
            box(-2, 10, -2, 18, 12, 18),
            box(-2, 36, -2, 18, 38, 18),
            box(17, 10, -15, 31, 20, -13),
            box(18, 11, -15.06, 30, 19, -15.06)
        ), MCF_CORE, false, true);
    }
}

package mc.mod.meknt.consts;

import mekanism.common.util.VoxelShapeUtils;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.phys.shapes.VoxelShape;

public class MekNTShape {
    private static VoxelShape box(double minX, double minY, double minZ, double maxX, double maxY, double maxZ) {
        return Block.box(minX, minY, minZ, maxX, maxY, maxZ);
    }

    public static final VoxelShape[] RTG = new VoxelShape[] { box(2, 0, 2, 14, 16, 14) };
    public static final VoxelShape[] PULSE_LASER = new VoxelShape[6];
    public static final VoxelShape[] MCF_CONNECTOR = new VoxelShape[4];
    public static final VoxelShape[] BLOCK = new VoxelShape[] { box(0, 0, 0, 16, 16, 16) };
    public static final VoxelShape[] ARC_FURNACE = new VoxelShape[4];
    public static final VoxelShape[] MCF_CORE = new VoxelShape[4];
    public static final VoxelShape[] CENTRIFUGE = new VoxelShape[4];

    static {
        VoxelShapeUtils.setShape(VoxelShapeUtils.combine(
                box(4, 0, 4, 12, 16, 12)), PULSE_LASER, true, true);

        VoxelShapeUtils.setShape(VoxelShapeUtils.combine(
                box(1, 1, 0, 15, 15, 16)), MCF_CONNECTOR, false, true);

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
                box(18, 11, -15.06, 30, 19, -15.06)), MCF_CORE, false, true);

        VoxelShapeUtils.setShape(VoxelShapeUtils.combine(
                box(0, 0, 0, 16, 2, 4),
                box(12, 0, 4, 16, 2, 12),
                box(0, 0, 12, 16, 2, 16),
                box(0, 0, 4, 4, 2, 12),
                box(4, 0, 4, 12, 0, 12),
                box(4, 0, 4, 12, 0, 12),
                box(1, 2, 14, 2, 3, 15),
                box(1, 2, 1, 2, 3, 2),
                box(14, 2, 1, 15, 3, 2),
                box(14, 2, 14, 15, 3, 15),
                box(3, 2, 3, 13, 16, 13),
                box(3, 27, 3, 13, 30, 13),
                box(3, 16, 3, 6, 27, 6),
                box(10, 16, 3, 13, 27, 6),
                box(3, 16, 10, 6, 27, 13),
                box(10, 16, 10, 13, 27, 13),
                box(2, 9, 2, 14, 10, 14),
                box(2, 7, 2, 14, 8, 14),
                box(2, 5, 2, 14, 6, 14),
                box(2, 3, 2, 14, 4, 14),
                box(2, 10, 10, 3, 14, 11),
                box(4, 30, 4, 6, 32, 6),
                box(5, 30, 10, 6, 32, 11),
                box(6, 30, 6, 10, 31, 10),
                box(15, 4, 4, 16, 12, 12),
                box(13, 5, 5, 15, 11, 11),
                box(16, 4, 4, 16, 12, 12),
                box(0, 4, 4, 1, 12, 12),
                box(1, 5, 5, 3, 11, 11),
                box(0, 4, 4, 0, 12, 12),
                box(4, 4, 0, 12, 12, 1),
                box(5, 5, 1, 11, 11, 3),
                box(4, 4, 0, 12, 12, 0),
                box(4, 4, 15, 12, 12, 16),
                box(4, 4, 16, 12, 12, 16),
                box(5, 5, 13, 11, 11, 15),
                box(6, 18, 7, 7, 25, 8),
                box(6, 17, 7, 9, 18, 8),
                box(8, 15, 7, 9, 17, 8),
                box(4, 16, 4, 12, 27, 12)), CENTRIFUGE, false, true);

        VoxelShapeUtils.setShape(VoxelShapeUtils.combine(box(16, 17, -9, 30, 27, -7),
                box(1, 17, -9, 15, 27, -7),
                box(-14, 17, -9, 0, 27, -7),
                box(17, 19, -7, 29, 25, -6),
                box(2, 19, -7, 14, 25, -6),
                box(-13, 19, -7, -1, 25, -6),
                box(4, 21, -7, 12, 23, -5),
                box(15, 21, -7, 18, 23, -5),
                box(-2, 21, -7, 1, 23, -5),
                box(3, 11.34985, -16, 13, 12.34985, -11),
                box(4, 10.34985, -15, 12, 11.34985, -11),
                box(5, 10, -13.25, 11, 12, -9),
                box(-8, 3, -9, 24, 14, 3),
                box(0, 14, -5.01, 16, 24, -0.01),
                box(0, 16, 7, 16, 22, 19),
                box(0, 27, 8, 16, 32, 20),
                box(-8, 9, 4, 24, 14, 19),
                box(-8, 14, 4, 24, 19, 19),
                box(-8, 3, 3, 24, 8, 18),
                box(-8, 3, 18, 24, 8, 20),
                box(-8, 3, 18, 24, 8, 18),
                box(-16, 3, 19.9, -6, 32, 31.9),
                box(2, 3, 19.9, 14, 32, 31.9),
                box(-6, 3, 19.9, 2, 32, 31.9),
                box(14, 3, 19.9, 22, 32, 31.9),
                box(22, 3, 19.9, 32, 32, 31.9),
                box(-9, 5, -6, -8, 10, 0),
                box(-13, 5, -8, -8, 10, -6),
                box(-13, 5, 0, -8, 10, 2),
                box(24, 5, -6, 25, 10, 0),
                box(24, 5, 0, 29, 10, 2),
                box(24, 5, -8, 29, 10, -6),
                box(23, 5, 5, 31, 11, 11),
                box(-15, 5, 5, -7, 11, 11),
                box(-14, 2, -7, -10, 11, 1),
                box(-14, 2, 22, -10, 30, 30),
                box(26, 2, 22, 30, 30, 30),
                box(26, 2, -7, 30, 11, 1),
                box(-15, 0, -8, -8, 2, 2),
                box(-15, 0, 21, -8, 2, 31),
                box(24, 0, 21, 31, 2, 31),
                box(24, 0, -8, 31, 2, 2),
                box(-9, 4, 4, -8, 12, 12),
                box(-16, 4, 4, -15, 12, 12),
                box(24, 4, 4, 25, 12, 12),
                box(31, 4, 4, 32, 12, 12),
                box(4, 20, 32, 12, 28, 32),
                box(20, 20, 32, 28, 28, 32),
                box(-12, 20, 32, -4, 28, 32),
                box(17, 16.5, -9.005, 18, 17.5, -8.005),
                box(2, 16.5, -9.005, 3, 17.5, -8.005),
                box(-13, 16.5, -9.005, -12, 17.5, -8.005),
                box(-16, 4, 4, -16, 12, 12),
                box(32, 4, 4, 32, 12, 12),
                box(4, 20, 32, 12, 28, 32),
                box(20, 20, 32, 28, 28, 32),
                box(-12, 20, 32, -4, 28, 32),
                box(4, 19, 15, 6, 27, 17),
                box(7, 19, 9, 9, 27, 11),
                box(10, 19, 15, 12, 27, 17)), ARC_FURNACE, false, true);
    }
}

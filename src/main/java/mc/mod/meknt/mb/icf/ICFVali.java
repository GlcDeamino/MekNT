package mc.mod.meknt.mb.icf;

import java.util.EnumSet;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import mc.mod.meknt.MekNT;
import mc.mod.meknt.consts.NTBlockDef;
import mc.mod.meknt.mb.abc.FusionFormSpec;
import mc.mod.meknt.tile.icf.ICFCtrl;
import mekanism.common.MekanismLang;
import mekanism.common.content.blocktype.BlockType;
import mekanism.common.lib.math.voxel.VoxelCuboid;
import mekanism.common.lib.math.voxel.VoxelCuboid.CuboidSide;
import mekanism.common.lib.math.voxel.VoxelCuboid.WallRelative;
import mekanism.common.lib.multiblock.CuboidStructureValidator;
import mekanism.common.lib.multiblock.FormationProtocol;
import mekanism.common.lib.multiblock.FormationProtocol.CasingType;
import mekanism.common.lib.multiblock.FormationProtocol.FormationResult;
import mekanism.common.lib.multiblock.FormationProtocol.StructureRequirement;
import mekanism.common.lib.multiblock.Structure.Axis;
import mekanism.common.lib.multiblock.StructureHelper;
import mekanism.generators.common.registries.GeneratorsBlockTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;

public class ICFVali extends CuboidStructureValidator<ICFData> {
    private static final VoxelCuboid BOUNDS555 = new VoxelCuboid(5, 5, 5);
    private static final byte[][] ALLOWED_GRID555 = {
            {0, 0, 1, 0, 0},
            {0, 1, 2, 1, 0},
            {1, 2, 2, 2, 1},
            {0, 1, 2, 1, 0},
            {0, 0, 1, 0, 0}
    };

    private static final VoxelCuboid BOUNDS777 = new VoxelCuboid(7, 7, 7);
    private static final byte[][] ALLOWED_GRID777 = {
            {0, 0, 1, 1, 1, 0, 0},
            {0, 1, 2, 2, 2, 1, 0},
            {1, 2, 2, 2, 2, 2, 1},
            {1, 2, 2, 2, 2, 2, 1},
            {1, 2, 2, 2, 2, 2, 1},
            {0, 1, 2, 2, 2, 1, 0},
            {0, 0, 1, 1, 1, 0, 0}
    };

    // 工具方法：通过 cuboid 判断是不是777
    private boolean is777Cuboid(VoxelCuboid c) {
        return c != null && c.length() == 7 && c.height() == 7 && c.width() == 7;
    }

    // 工具方法：通过 cuboid 判断是不是555
    private boolean is555Cuboid(VoxelCuboid c) {
        return c != null && c.length() == 5 && c.height() == 5 && c.width() == 5;
    }

    @Override
    protected StructureRequirement getStructureRequirement(BlockPos pos) {
        WallRelative relative = cuboid.getWallRelative(pos);
        if (relative.isWall()) {
            Axis axis = Axis.get(cuboid.getSide(pos));
            Axis h = axis.horizontal(), v = axis.vertical();
            pos = pos.subtract(cuboid.getMinPos());
            if (is777Cuboid(cuboid)) {
                return StructureRequirement.REQUIREMENTS[ALLOWED_GRID777[h.getCoord(pos)][v.getCoord(pos)]];
            } else if (is555Cuboid(cuboid)) {
                return StructureRequirement.REQUIREMENTS[ALLOWED_GRID555[h.getCoord(pos)][v.getCoord(pos)]];
            }
        }
        return super.getStructureRequirement(pos);
    }

    @Override
    protected FormationResult validateFrame(FormationProtocol<ICFData> ctx, BlockPos pos, BlockState state, CasingType type, boolean needsFrame) {
        boolean isControllerPos = false;
        if (is777Cuboid(cuboid)) {
            isControllerPos = pos.getY() == cuboid.getMaxPos().getY()
                    && pos.getX() == cuboid.getMinPos().getX() + 3
                    && pos.getZ() == cuboid.getMinPos().getZ() + 3;
        } else if (is555Cuboid(cuboid)) {
            isControllerPos = pos.getY() == cuboid.getMaxPos().getY()
                    && pos.getX() == cuboid.getMinPos().getX() + 2
                    && pos.getZ() == cuboid.getMinPos().getZ() + 2;
        }
        boolean controller = structure.getTile(pos) instanceof ICFCtrl;
        if (isControllerPos && !controller) {
            return FormationResult.fail(MekanismLang.MULTIBLOCK_INVALID_NO_CONTROLLER);
        } else if (!isControllerPos && controller) {
            return FormationResult.fail(MekanismLang.MULTIBLOCK_INVALID_CONTROLLER_CONFLICT, pos, true);
        }
        return super.validateFrame(ctx, pos, state, type, needsFrame);
    }

    @Override
    protected CasingType getCasingType(BlockState state) {
        Block block = state.getBlock();
        if (BlockType.is(block, NTBlockDef.ICF_CASING)) {
            return CasingType.FRAME;
        } else if (BlockType.is(block, NTBlockDef.ICF_PORT)) {
            return CasingType.VALVE;
        } else if (BlockType.is(block, NTBlockDef.ICF_CTRL,
                GeneratorsBlockTypes.FUSION_REACTOR_LOGIC_ADAPTER, NTBlockDef.ICF_FOCUS_MATRIX)) {
            return CasingType.OTHER;
        }
        return CasingType.INVALID;
    }

    @Override 
    public FormationResult postcheck(ICFData structure, Long2ObjectMap<ChunkAccess> chunkMap) {
        
        if (is777Cuboid(cuboid)) {
            structure.applyForm(FusionFormSpec.scaled(0, 1.5e9, 1.5));
        } else if (is555Cuboid(cuboid)) {
            structure.applyForm(FusionFormSpec.scaled(0, 1e9, 1));
        }

        return FormationResult.SUCCESS;
    }

    @Override
    public boolean precheck() {
        MekNT.LOGGER.info("structure: {}, vali: {}", structure, this);
        // 优先777，失败才试555
        VoxelCuboid cuboid777 = StructureHelper.fetchCuboid(structure, BOUNDS777, BOUNDS777, EnumSet.allOf(CuboidSide.class), 72);
        if (cuboid777 != null) {
            cuboid = cuboid777;
            return true;
        }

        VoxelCuboid cuboid555 = StructureHelper.fetchCuboid(structure, BOUNDS555, BOUNDS555, EnumSet.allOf(CuboidSide.class), 72);
        if (cuboid555 != null) {
            cuboid = cuboid555;
            return true;
        }

        cuboid = null;
        return false;
    }
}

package mc.mod.meknt.mb.mcf;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import mc.mod.meknt.MekNT;
import mc.mod.meknt.consts.NTBlockDef;
import mc.mod.meknt.mb.abc.FusionFormSpec;
import mekanism.common.content.blocktype.BlockType;
import mekanism.common.lib.math.voxel.IShape;
import mekanism.common.lib.math.voxel.VoxelCuboid;
import mekanism.common.lib.multiblock.IStructureValidator;
import mekanism.common.lib.multiblock.MultiblockManager;
import mekanism.common.lib.multiblock.Structure;
import mekanism.common.lib.multiblock.FormationProtocol;
import mekanism.common.lib.multiblock.FormationProtocol.FormationResult;
import mekanism.common.lib.multiblock.IMultiblock;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;

import java.util.*;

public class MCFVali implements IStructureValidator<MCFData> {
    private final VoxelCuboid minBounds = new VoxelCuboid(15, 5, 15);
    private final VoxelCuboid maxBounds = new VoxelCuboid(41, 15, 41);

    protected VoxelCuboid cuboid;
    protected Structure structure;
    protected Level world;
    protected MultiblockManager<MCFData> manager;

    protected final BlockType CORE = NTBlockDef.MCF_CORE;
    protected final BlockType BOUNDING = NTBlockDef.MCF_BOUNDING;
    protected final BlockType TRANSFORMER_COIL = NTBlockDef.MCF_TRANSFORMER_COIL;
    protected final BlockType CONNECTOR = NTBlockDef.MCF_CONNECTOR;
    protected final BlockType CASING = NTBlockDef.MCF_CASING;
    protected final BlockType STELLARTOR_COIL = NTBlockDef.MCF_STELLARTOR_COIL;
    protected final BlockType PORT = NTBlockDef.MCF_PORT;

    private static final Direction[] ALL_DIRS = Direction.values();

    private BlockPos coreCenter(VoxelCuboid coboid) {
        return cuboid.getCenter();
    }

    @Override
    public IShape getShape() {
        return this.cuboid;
    }

    @Override
    public void init(Level world, MultiblockManager<MCFData> manager, Structure structure) {
        this.world = world;
        this.manager = manager;
        this.structure = structure;
        this.cuboid = null;
    }

    private Set<BlockPos> collectAllStructureTiles() {
        Set<BlockPos> result = new HashSet<>();
        Queue<BlockPos> queue = new LinkedList<>();
        IMultiblock<?> controller = structure.getController();
        if (controller == null) {
            return result;
        }
        BlockPos masterPos = controller.getBlockPos();
        queue.add(masterPos);
        result.add(masterPos);

        while (!queue.isEmpty()) {
            BlockPos curr = queue.poll();
            for (Direction dir : ALL_DIRS) {
                @SuppressWarnings("null")
                BlockPos next = curr.relative(dir);
                if (!structure.contains(next)) continue;
                if (result.contains(next)) continue;
                result.add(next);
                queue.add(next);
            }
        }
        return result;
    }

    @Override
    public boolean precheck() {
        BlockPos coreCenter;
        Set<BlockPos> allPositions = collectAllStructureTiles();
        if (allPositions.isEmpty()) {
            MekNT.LOGGER.warn("precheck fail: empty structure / no controller");
            return false;
        }
        MekNT.LOGGER.info("MCF precheck start, tile count: {}", allPositions.size());

        BlockPos foundCorePos = null;
        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        int minZ = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int maxY = Integer.MIN_VALUE;
        int maxZ = Integer.MIN_VALUE;
        boolean foundAnyCasing = false;

        for (BlockPos pos : allPositions) {
            @SuppressWarnings("null")
            BlockState state = world.getBlockState(pos);
            if (BlockType.is(state.getBlock(), CORE)) {
                if (foundCorePos != null) {
                    MekNT.LOGGER.warn("precheck fail: multiple CORE found");
                    return false;
                }
                foundCorePos = pos;
            }
            if (BlockType.is(state.getBlock(), CASING)) {
                foundAnyCasing = true;
                minX = Math.min(minX, pos.getX());
                minY = Math.min(minY, pos.getY());
                minZ = Math.min(minZ, pos.getZ());
                maxX = Math.max(maxX, pos.getX());
                maxY = Math.max(maxY, pos.getY());
                maxZ = Math.max(maxZ, pos.getZ());
            }
        }

        if (foundCorePos == null) {
            MekNT.LOGGER.warn("precheck fail: no CORE");
            return false;
        }
        if (!foundAnyCasing) {
            MekNT.LOGGER.warn("precheck fail: no CASING");
            return false;
        }

        // 唯一core就是3×3×3立方体的底部中心
        coreCenter = foundCorePos.above();
        MekNT.LOGGER.info("Core center = {}", coreCenter);

        this.cuboid = new VoxelCuboid(new BlockPos(minX - 1, minY - 1, minZ - 1), new BlockPos(maxX + 1, maxY + 1, maxZ + 1));
        MekNT.LOGGER.info("Casing cuboid: {}", cuboid);

        if (!cuboid.greaterOrEqual(minBounds) || !maxBounds.greaterOrEqual(cuboid)) {
            MekNT.LOGGER.warn("precheck fail: cuboid size out of limit");
            return false;
        }

        if (cuboid.getRelativeLocation(coreCenter) == VoxelCuboid.CuboidRelative.OUTSIDE) {
            MekNT.LOGGER.warn("precheck fail: core center outside casing cuboid");
            return false;
        }

        MekNT.LOGGER.info("MCF precheck successed");
        return true;
    }

    @Override
    public FormationResult postcheck(MCFData data, Long2ObjectMap<ChunkAccess> chunkMap) {
        MekNT.LOGGER.info("MCF postcheck started");
        data.setCoreCenter(coreCenter(cuboid));

        if (!validateCore3x3x3BoundingBox()) {
            MekNT.LOGGER.warn("postcheck fail: core invalid");
            return FormationResult.FAIL;
        }
        if (!validateTransformerCoilSymmetry()) {
            MekNT.LOGGER.warn("postcheck fail: transformer invalid");
            return FormationResult.FAIL;
        }
        if (!validateConnectorReachCasing()) {
            MekNT.LOGGER.warn("postcheck fail: connector cannot reach casing from core");
            return FormationResult.FAIL;
        }

        MekNT.LOGGER.info("MCF postcheck successed");

        data.applyForm(FusionFormSpec.scaled(3, 1e10, 3));
        return FormationResult.SUCCESS;
    }

    @Override
    public FormationResult validate(FormationProtocol<MCFData> ctx, Long2ObjectMap<ChunkAccess> chunkMap) {
        return FormationResult.SUCCESS;
    }

    /**
     * 校验3×3×3包围盒：
     * 中心 = CORE；其余26格只要求属于本结构（bounding_block）
     */
    private boolean validateCore3x3x3BoundingBox() {
        for (int dx = -1; dx <= 1; dx++) {
            for (int dy = -1; dy <= 1; dy++) { // 向上：core在底部(y=0)，y=0,1,2 三层
                for (int dz = -1; dz <= 1; dz++) {
                    BlockPos p = coreCenter(cuboid).offset(dx, dy, dz);
                    if (!structure.contains(p)) {
                        MekNT.LOGGER.warn("core bounding box missing tile at {}", p);
                        return false;
                    }
                    // 只有底部中心位置要求是 CORE
                    if (dx == 0 && dy == -1 && dz == 0) {
                        @SuppressWarnings("null")
                        BlockState s = world.getBlockState(p);
                        if (!BlockType.is(s.getBlock(), CORE)) {
                            MekNT.LOGGER.warn("core center invalid at {}", p);
                            return false;
                        }
                    } else {
                        @SuppressWarnings("null")
                        BlockState s = world.getBlockState(p);
                        if (!BlockType.is(s.getBlock(), BOUNDING)) {
                            MekNT.LOGGER.warn("core bounding invalid at {}", p);
                            return false;
                        }
                    }
                }
            }
        }
        return true;
    }

    private boolean validateTransformerCoilSymmetry() {
        int upCount = 0;
        int downCount = 0;
        int cy = coreCenter(cuboid).getY();

        while (true) {
            BlockPos check = new BlockPos(coreCenter(cuboid).getX(), cy + 2 + upCount, coreCenter(cuboid).getZ());
            if (!structure.contains(check)) break;
            BlockState st = world.getBlockState(check);
            if (BlockType.is(st.getBlock(), TRANSFORMER_COIL)) {
                upCount++;
            } else break;
        }
        while (true) {
            BlockPos check = new BlockPos(coreCenter(cuboid).getX(), cy - 2 - downCount, coreCenter(cuboid).getZ());
            if (!structure.contains(check)) break;
            BlockState st = world.getBlockState(check);
            if (BlockType.is(st.getBlock(), TRANSFORMER_COIL)) {
                downCount++;
            } else break;
        }
        MekNT.LOGGER.info("transformer coil up: {}, down: {}", upCount, downCount);
        return upCount == downCount && upCount > 0;
    }

    /**
     * BFS起点改为唯一的CORE方块，允许走 core / connector
     */
    private boolean validateConnectorReachCasing() {
        Queue<BlockPos> queue = new LinkedList<>();
        Set<BlockPos> visited = new HashSet<>();

        queue.add(coreCenter(cuboid));
        visited.add(coreCenter(cuboid));

        while (!queue.isEmpty()) {
            BlockPos curr = queue.poll();
            @SuppressWarnings("null")
            BlockState currState = world.getBlockState(curr);
            Block currBlock = currState.getBlock();

            if (BlockType.is(currBlock, CASING)) {
                return true;
            }
            if (!BlockType.is(currBlock, CORE) && !BlockType.is(currBlock, BOUNDING) && !BlockType.is(currBlock, CONNECTOR)) {
                continue;
            }

            for (Direction dir : ALL_DIRS) {
                @SuppressWarnings("null")
                BlockPos next = curr.relative(dir);
                if (!structure.contains(next)) continue;
                if (visited.contains(next)) continue;
                visited.add(next);
                queue.add(next);
            }
        }
        return false;
    }
}

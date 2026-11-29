package mc.mod.meknt.mb.mcf;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.UUID;

import javax.annotation.Nonnull;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import mc.mod.meknt.MekNT;
import mc.mod.meknt.mb.abc.FusionFormSpec;
import mc.mod.meknt.reg.MekNTBlockType;
import mekanism.common.content.blocktype.BlockType;
import mekanism.common.lib.math.voxel.IShape;
import mekanism.common.lib.math.voxel.VoxelCuboid;
import mekanism.common.lib.multiblock.FormationProtocol;
import mekanism.common.lib.multiblock.FormationProtocol.FormationResult;
import mekanism.common.lib.multiblock.IValveHandler.ValveData;
import mekanism.common.lib.multiblock.MultiblockCache;
import mekanism.common.lib.multiblock.IMultiblock;
import mekanism.common.lib.multiblock.IMultiblockBase;
import mekanism.common.lib.multiblock.IStructuralMultiblock;
import mekanism.common.lib.multiblock.IStructureValidator;
import mekanism.common.lib.multiblock.MultiblockManager;
import mekanism.common.lib.multiblock.Structure;
import mekanism.generators.common.registries.GeneratorsBlockTypes;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;


// TODO: 支持侧面端口并校验方块朝向
public class MCFVali implements IStructureValidator<MCFData> {
    private final VoxelCuboid minBounds = new VoxelCuboid(15, 5, 15);
    private final VoxelCuboid maxBounds = new VoxelCuboid(65, 21, 65);

    protected VoxelCuboid cuboid;
    protected Structure structure;
    protected Level world;
    protected MultiblockManager<MCFData> manager;

    protected final BlockType CORE = MekNTBlockType.MCF_CORE;
    protected final BlockType BOUNDING = MekNTBlockType.MCF_BOUNDING;
    protected final BlockType TRANSFORMER_COIL = MekNTBlockType.MCF_TRANSFORMER_COIL;
    protected final BlockType CONNECTOR = MekNTBlockType.MCF_CONNECTOR;
    protected final BlockType CASING = MekNTBlockType.MCF_CASING;
    protected final BlockType STELLARTOR_COIL = MekNTBlockType.MCF_STELLARTOR_COIL;
    protected final BlockType PORT = MekNTBlockType.MCF_PORT;
    protected final BlockType REACTOR_GLASS = GeneratorsBlockTypes.REACTOR_GLASS;

    private static final Direction[] ALL_DIRS = Direction.values();

    private BlockPos coreCenter(VoxelCuboid cuboid) {
        return this.cuboid.getCenter();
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
    }

    @SuppressWarnings("null")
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
                BlockPos next = curr.relative(dir);
                if (!structure.contains(next))
                    continue;
                if (result.contains(next))
                    continue;
                result.add(next);
                queue.add(next);
            }
        }
        return result;
    }

    @SuppressWarnings("null")
    private int calcRingVolume(int t, BlockPos center) {
        int cx = center.getX();
        int cy = center.getY();
        int cz = center.getZ();
        int r = (int) Math.floor((cuboid.getMaxPos().getX() - cuboid.getMinPos().getX()) / 2.0);
        int casing_inner = 0;
        int casing_outer = 0;
        int casing_inners[] = { 0, 0, 0, 0 };
        int casing_outers[] = { 0, 0, 0, 0 };
        boolean[] founded_inner = { false, false, false, false };
        for (int i = 0; i < r; i++) {
            BlockPos[] poses = new BlockPos[4];
            poses[0] = BlockPos.containing(cx - i, cy, cz);
            poses[1] = BlockPos.containing(cx, cy, cz - i);
            poses[2] = BlockPos.containing(cx + i, cy, cz);
            poses[3] = BlockPos.containing(cx, cy, cz + i);
            for (int j = 0; j < 4; j++) {
                if (is_block(poses[j], CASING, REACTOR_GLASS, PORT)) {
                    if (!founded_inner[j]) {
                        casing_inners[j] = i;
                        founded_inner[j] = true;
                    } else {
                        casing_outers[j] = i;
                    }
                }
            }
        }
        casing_inner = casing_inners[0];
        casing_outer = casing_outers[0];

        int volume = 0;
        // 只遍历空腔区域：inner < ax/az < outer，ay < t
        for (int dx = -r; dx <= r; ++dx) {
            for (int dy = 0; dy < t; ++dy) {
                for (int dz = -r; dz <= r; ++dz) {
                    int ax = Math.abs(dx);
                    int az = Math.abs(dz);
                    // 空腔判定条件：在内环外环之间、y在环高度以内
                    if ((casing_inner < ax || casing_inner < az) && ax < casing_outer && az < casing_outer) {
                        BlockPos absolute = BlockPos.containing(cx + dx, cy + dy, cz + dz);
                        if (is_air(absolute)) {
                            volume++;
                        }
                    }
                }
            }
        }
        return volume;
    }

    @SuppressWarnings("null")
    @Override
    public boolean precheck() {
        BlockPos coreCenter;
        Set<BlockPos> allPositions = collectAllStructureTiles();
        if (allPositions.isEmpty()) {
            MekNT.LOGGER.debug("precheck fail: empty structure / no controller");
            return false;
        }
        MekNT.LOGGER.debug("MCF precheck start, tile count: {}", allPositions.size());

        BlockPos foundCorePos = null;
        int minX = Integer.MAX_VALUE;
        int minY = Integer.MAX_VALUE;
        int minZ = Integer.MAX_VALUE;
        int maxX = Integer.MIN_VALUE;
        int maxY = Integer.MIN_VALUE;
        int maxZ = Integer.MIN_VALUE;
        boolean foundAnyCasing = false;

        for (BlockPos pos : allPositions) {
            BlockState state = world.getBlockState(pos);
            if (BlockType.is(state.getBlock(), CORE)) {
                if (foundCorePos != null) {
                    MekNT.LOGGER.debug("precheck fail: multiple CORE found");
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
            MekNT.LOGGER.debug("precheck fail: no CORE");
            return false;
        }
        if (!foundAnyCasing) {
            MekNT.LOGGER.debug("precheck fail: no CASING");
            return false;
        }

        coreCenter = foundCorePos.above();
        MekNT.LOGGER.debug("Core center = {}", coreCenter);

        this.cuboid = new VoxelCuboid(new BlockPos(minX - 1, minY - 1, minZ - 1),
                new BlockPos(maxX + 1, maxY + 1, maxZ + 1));
        MekNT.LOGGER.debug("Casing cuboid: {}", cuboid);

        if (!cuboid.greaterOrEqual(minBounds) || !maxBounds.greaterOrEqual(cuboid)) {
            MekNT.LOGGER.debug("precheck fail: cuboid size out of limit");
            return false;
        }

        if (cuboid.getRelativeLocation(coreCenter) == VoxelCuboid.CuboidRelative.OUTSIDE) {
            MekNT.LOGGER.debug("precheck fail: core center outside casing cuboid");
            return false;
        }

        int cx = coreCenter.getX();
        int cz = coreCenter.getZ();
        int halfX = maxX - cx;
        int halfZ = maxZ - cz;
        int halfXNeg = cx - minX;
        int halfZNeg = cz - minZ;

        // 强制外框正方形、四边对称
        if (halfX != halfXNeg || halfZ != halfZNeg || halfX != halfZ) {
            MekNT.LOGGER.debug("precheck fail: outer casing must be square and symmetric, halfX={}, halfZ={}", halfX,
                    halfZ);
            return false;
        }
        MekNT.LOGGER.debug("Calculated real outerHalf = {}", halfX);

        MekNT.LOGGER.debug("MCF precheck successed");
        return true;
    }

    // IDE 报部分 BlockPos 可能为 null，但此处若它为 null 意味着 JVM 故障，状态不再可信。
    @SuppressWarnings("null")
    private boolean validateRings(FormationProtocol<MCFData> ctx,
            int t, int cy,
            int cx, int cz) {

        int r = (int) Math.floor((cuboid.getMaxPos().getX() - cuboid.getMinPos().getX()) / 2.0);

        MekNT.LOGGER.debug("r: {}", r);

        BlockPos center = BlockPos.containing(cx, cy, cz);

        int casing_inners[] = { 0, 0, 0, 0 };
        int casing_outers[] = { 0, 0, 0, 0 };
        boolean[] founded_inner = { false, false, false, false };

        for (int i = 0; i < r; ++i) {
            BlockPos[] poses = new BlockPos[4];

            poses[0] = BlockPos.containing(cx - i, cy, cz);
            poses[1] = BlockPos.containing(cx, cy, cz - i);
            poses[2] = BlockPos.containing(cx + i, cy, cz);
            poses[3] = BlockPos.containing(cx, cy, cz + i);

            for (int j = 0; j < 4; ++j)
                if (is_block(poses[j], CASING, REACTOR_GLASS, PORT)) {
                    if (!founded_inner[j]) {
                        casing_inners[j] = i;
                        founded_inner[j] = true;
                    } else {
                        casing_outers[j] = i;
                    }
                }
        }

        if (casing_inners[0] != casing_inners[1] || casing_inners[1] != casing_inners[2]
                || casing_inners[2] != casing_inners[3]) {
            MekNT.LOGGER.debug("Inner ring casing eccentric : {}", casing_inners);
            return false;
        }

        if (casing_outers[0] != casing_outers[1] || casing_outers[1] != casing_outers[2]
                || casing_outers[2] != casing_outers[3]) {
            MekNT.LOGGER.debug("Outer ring casing eccentric : {}", casing_outers);
            return false;
        }

        int casing_inner = casing_inners[0];
        int casing_outer = casing_outers[0];

        MekNT.LOGGER.debug("casing_inner: {}, casing_outer: {}", casing_inner, casing_outer);

        @SuppressWarnings("unchecked")
        ArrayList<Integer>[] stell = new ArrayList[4];
        stell[0] = new ArrayList<Integer>(); // +x
        stell[1] = new ArrayList<Integer>(); // +z
        stell[2] = new ArrayList<Integer>(); // -x
        stell[3] = new ArrayList<Integer>(); // -z

        {
            int min = -casing_inner + 1;
            int max = casing_inner - 1;

            // 拐角集合
            Set<BlockPos> corners = Set.of(
                    new BlockPos(max, 0, max),
                    new BlockPos(min, 0, max),
                    new BlockPos(min, 0, min),
                    new BlockPos(max, 0, min));

            // 0. +x 边 dx=max
            for (int dz = min; dz <= max; dz++) {
                int dx = max;
                BlockPos rel = new BlockPos(dx, 0, dz);
                BlockPos pos = center.offset(dx, 0, dz);
                if (is_block(pos, STELLARTOR_COIL)) {
                    // 拐角直接非法
                    if (corners.contains(rel)) {
                        MekNT.LOGGER.debug("Coil cannot be placed at corner! rel={}", rel);
                        return false;
                    }
                    stell[0].add(dz);
                }
            }
            // 1. +z 边 dz=max
            for (int dx = min; dx <= max; dx++) {
                int dz = max;
                BlockPos rel = new BlockPos(dx, 0, dz);
                BlockPos pos = center.offset(dx, 0, dz);
                if (is_block(pos, STELLARTOR_COIL)) {
                    if (corners.contains(rel)) {
                        MekNT.LOGGER.debug("Coil cannot be placed at corner! rel={}", rel);
                        return false;
                    }
                    stell[1].add(dx);
                }
            }
            // 2. -x 边 dx=min
            for (int dz = max; dz >= min; dz--) {
                int dx = min;
                BlockPos rel = new BlockPos(dx, 0, dz);
                BlockPos pos = center.offset(dx, 0, dz);
                if (is_block(pos, STELLARTOR_COIL)) {
                    if (corners.contains(rel)) {
                        MekNT.LOGGER.debug("Coil cannot be placed at corner! rel={}", rel);
                        return false;
                    }
                    stell[2].add(dz);
                }
            }
            // 3. -z 边 dz=min
            for (int dx = max; dx >= min; dx--) {
                int dz = min;
                BlockPos rel = new BlockPos(dx, 0, dz);
                BlockPos pos = center.offset(dx, 0, dz);
                if (is_block(pos, STELLARTOR_COIL)) {
                    if (corners.contains(rel)) {
                        MekNT.LOGGER.debug("Coil cannot be placed at corner! rel={}", rel);
                        return false;
                    }
                    stell[3].add(dx);
                }
            }
        }

        if (stell[0].size() != 2 * t ||
                stell[1].size() != 2 * t ||
                stell[2].size() != 2 * t ||
                stell[3].size() != 2 * t) {
            MekNT.LOGGER.debug("Stellarator coil count mismatch! required={}, +x={}, +z={}, -x={}, -z={}",
                    2 * t,
                    stell[0].size(),
                    stell[1].size(),
                    stell[2].size(),
                    stell[3].size());
            return false;
        }

        // ========== 新增：构造基准点列表（带边类型） ==========
        enum EdgeType {
            PLUS_X, PLUS_Z, MINUS_X, MINUS_Z
        }
        record RefPoint(BlockPos rel, EdgeType type) {
        }
        List<RefPoint> refList = new ArrayList<>();
        int xi = casing_inner - 1;
        int zi = casing_inner - 1;

        for (int rz : stell[0])
            refList.add(new RefPoint(new BlockPos(xi, 0, rz), EdgeType.PLUS_X));
        for (int rx : stell[1])
            refList.add(new RefPoint(new BlockPos(rx, 0, zi), EdgeType.PLUS_Z));
        for (int rz : stell[2])
            refList.add(new RefPoint(new BlockPos(-xi, 0, rz), EdgeType.MINUS_X));
        for (int rx : stell[3])
            refList.add(new RefPoint(new BlockPos(rx, 0, -zi), EdgeType.MINUS_Z));

        int xo = casing_outer + 1;
        int zo = casing_outer + 1;
        // =====================================================

        for (int dx = -r; dx <= r; ++dx) {
            for (int dy = -t - 1; dy <= t + 1; ++dy) {
                for (int dz = -r; dz <= r; ++dz) {
                    int ax = Math.abs(dx);
                    int ay = Math.abs(dy);
                    int az = Math.abs(dz);
                    BlockPos relative = BlockPos.containing(dx, dy, dz);
                    BlockPos absolute = BlockPos.containing(cx + dx, cy + dy, cz + dz);
                    // core
                    if (ax <= 1) {
                        if (ay <= 1) {
                            if (az <= 1) {
                                if (!is_block(absolute, CORE, BOUNDING)) {
                                    MekNT.LOGGER.debug("Invalid core at (abs {}, rel {}): {}", absolute, relative,
                                            world.getBlockState(absolute));
                                    return false;
                                } else {
                                    ctx.locations.add(absolute);
                                }
                            }
                        }
                    }
                    // transformet_coil
                    if (ax <= 1) {
                        if (ay > 1) {
                            if (az <= 1) {
                                if (!is_block(absolute, TRANSFORMER_COIL)) {
                                    MekNT.LOGGER.debug("Invalid transformet_coil at (abs {}, rel {}): {}", absolute,
                                            relative,
                                            world.getBlockState(absolute));
                                    return false;
                                } else {
                                    ctx.locations.add(absolute);
                                }
                            }
                        }
                    }
                    // connector
                    if (dy == 0) {
                        if (dz == 0) {
                            if (ax < casing_inner) {
                                if (!is_block(absolute, CONNECTOR, BOUNDING)) {
                                    MekNT.LOGGER.debug("Invalid connector at (abs {}, rel {}): {}", absolute, relative,
                                            world.getBlockState(absolute));
                                    return false;
                                } else {
                                    ctx.locations.add(absolute);
                                }
                            }
                        } else if (dx == 0) {
                            if (az < casing_inner) {
                                if (!is_block(absolute, CONNECTOR, BOUNDING)) {
                                    MekNT.LOGGER.debug("Invalid connector at (abs {}, rel {}): {}", absolute, relative,
                                            world.getBlockState(absolute));
                                    return false;
                                } else {
                                    ctx.locations.add(absolute);
                                }
                            }
                        }
                    }
                    // frame
                    if ((ax == casing_inner || az == casing_inner) && ax <= casing_inner && az <= casing_inner) {
                        if (ay == t) {
                            if (!is_block(absolute, CASING)) {
                                MekNT.LOGGER.debug("Invalid ring frame at (abs {}, rel {}): {}", absolute, relative,
                                        world.getBlockState(absolute));
                                return false;
                            } else {
                                ctx.locations.add(absolute);
                            }
                        }
                    } else if ((ax == casing_outer || az == casing_outer) && ax <= casing_outer && az <= casing_outer) {
                        if (ay == t) {
                            if (!is_block(absolute, CASING)) {
                                MekNT.LOGGER.debug("Invalid ring frame at (abs {}, rel {}): {}", absolute, relative,
                                        world.getBlockState(absolute));
                                return false;
                            } else {
                                ctx.locations.add(absolute);
                            }
                        }
                    }
                    // face
                    if ((ax == casing_inner || az == casing_inner) && ax <= casing_inner && az <= casing_inner) {
                        if (ay < t) {
                            if (is_block(absolute, CASING, REACTOR_GLASS)) {
                                ctx.locations.add(absolute);
                            } else if (is_block(absolute, PORT)) {
                                MekNT.LOGGER.warn("Unsupport to get valve side for vert facing yet.");
                                return false;
                            } else {
                                MekNT.LOGGER.debug("Invalid ring face at (abs {}, rel {}): {}", absolute, relative,
                                        world.getBlockState(absolute));
                                return false;
                            }
                        }
                    } else if ((ax == casing_outer || az == casing_outer) && ax <= casing_outer && az <= casing_outer) {
                        if (ay < t) {
                            if (is_block(absolute, CASING, REACTOR_GLASS)) {
                                ctx.locations.add(absolute);
                            } else if (is_block(absolute, PORT)) {
                                MekNT.LOGGER.warn("Unsupport to get valve side for vert facing yet.");
                                return false;
                            } else {
                                MekNT.LOGGER.debug("Invalid ring face at (abs {}, rel {}): {}", absolute, relative,
                                        world.getBlockState(absolute));
                                return false;
                            }
                        }
                    } else if ((casing_inner < ax || casing_inner < az) && ax < casing_outer && az < casing_outer) {
                        if (ay == t) {
                            if (is_block(absolute, CASING, REACTOR_GLASS)) {
                                ctx.locations.add(absolute);
                            } else if (is_block(absolute, PORT)) {
                                ctx.locations.add(absolute);
                                ValveData valve = new ValveData(absolute, dy == t ? Direction.UP : Direction.DOWN);
                                ctx.valves.add(valve);
                            } else {
                                MekNT.LOGGER.debug("Invalid ring face at (abs {}, rel {}): {}", absolute, relative,
                                        world.getBlockState(absolute));
                                return false;
                            }
                        }
                    }
                    // volume
                    if ((casing_inner < ax || casing_inner < az) && ax < casing_outer && az < casing_outer) {
                        if (ay < t) {
                            if (is_air(absolute)) {
                                ctx.internalLocations.add(absolute);
                            } else {
                                MekNT.LOGGER.debug("Invalid ring volume at (abs {}, rel {}): {}", absolute, relative,
                                        world.getBlockState(absolute));
                                return false;
                            }
                        }
                    }
                    // stellartor_coil
                    for (RefPoint rp : refList) {
                        boolean match = false;
                        switch (rp.type()) {
                            case PLUS_X -> {
                                int rz = rp.rel().getZ();
                                if (dz == rz && (dx == xi || dx == xo)) {
                                    match = true;
                                }
                            }
                            case MINUS_X -> {
                                int rz = rp.rel().getZ();
                                if (dz == rz && (dx == -xi || dx == -xo)) {
                                    match = true;
                                }
                            }
                            case PLUS_Z -> {
                                int rx = rp.rel().getX();
                                if (dx == rx && (dz == zi || dz == zo)) {
                                    match = true;
                                }
                            }
                            case MINUS_Z -> {
                                int rx = rp.rel().getX();
                                if (dx == rx && (dz == -zi || dz == -zo)) {
                                    match = true;
                                }
                            }
                        }
                        if (match) {
                            boolean coilOk = is_block(absolute, STELLARTOR_COIL);
                            if (!coilOk) {
                                MekNT.LOGGER.debug("Stellarator coil missing at (abs {}, rel {}), type={}", absolute,
                                        relative,
                                        rp.type());
                                return false;
                            } else {
                                ctx.locations.add(absolute);
                            }
                        }
                    }

                    if (is_block(absolute, CORE, BOUNDING, TRANSFORMER_COIL, CONNECTOR, CASING, STELLARTOR_COIL, PORT,
                            REACTOR_GLASS)) {
                        IMultiblockBase tile = structure.getTile(absolute);
                        if (tile != null && is_frame((BlockEntity) tile)) {
                            if (tile instanceof IMultiblock mt) {
                                UUID uuid = mt.getCacheID();
                                if (uuid != null && mt.getManager() == this.manager) {
                                    MultiblockCache<MCFData> cache = this.manager.getCache(uuid);
                                    if (cache == null) {
                                        mt.resetCache();
                                    } else {
                                        ctx.idsFound.put(uuid, cache);
                                    }
                                }
                            }
                        } else {
                            MekNT.LOGGER.debug("error tile at (abs {}, rel {})", absolute, relative);
                            return false;
                        }
                    }
                }
            }
        }
        return true;
    }

    private boolean is_block(@Nonnull BlockPos pos, BlockType... type) {
        return BlockType.is(world.getBlockState(pos).getBlock(), type);
    }

    private boolean is_air(@Nonnull BlockPos pos) {
        return world.getBlockState(pos).isAir();
    }

    private int countUpTransformerCoils(int cy) {
        int upCount = 0;
        while (true) {
            BlockPos check = new BlockPos(coreCenter(cuboid).getX(), cy + 2 + upCount, coreCenter(cuboid).getZ());
            if (!structure.contains(check))
                break;
            BlockState st = world.getBlockState(check);
            if (BlockType.is(st.getBlock(), TRANSFORMER_COIL)) {
                upCount++;
            } else
                break;
        }
        return upCount;
    }

    private int countDownTransformerCoils(int cy) {
        int downCount = 0;
        while (true) {
            BlockPos check = new BlockPos(coreCenter(cuboid).getX(), cy - 2 - downCount, coreCenter(cuboid).getZ());
            if (!structure.contains(check))
                break;
            BlockState st = world.getBlockState(check);
            if (BlockType.is(st.getBlock(), TRANSFORMER_COIL)) {
                downCount++;
            } else
                break;
        }
        return downCount;
    }

    private boolean validateTransformerCoilSymmetry() {
        int cy = coreCenter(cuboid).getY();
        int upCount = countUpTransformerCoils(cy);
        int downCount = countDownTransformerCoils(cy);
        MekNT.LOGGER.debug("transformer coil up: {}, down: {}", upCount, downCount);
        return upCount == downCount && upCount > 0;
    }

    @Override
    public FormationResult validate(FormationProtocol<MCFData> ctx, Long2ObjectMap<ChunkAccess> chunkMap) {
        MekNT.LOGGER.debug("MCF validate start");
        BlockPos coreCenterPos = coreCenter(cuboid);
        int cy = coreCenterPos.getY();
        int t = countUpTransformerCoils(cy);
        if (t <= 0) {
            MekNT.LOGGER.debug("t <= 0, no transformer coil");
            return FormationResult.FAIL;
        }

        if (!validateRings(ctx, t, cy, coreCenterPos.getX(), coreCenterPos.getZ())) {
            return FormationResult.FAIL;
        }
        MekNT.LOGGER.debug("int={}, loc={}, val={}", ctx.internalLocations.size(), ctx.locations.size(), ctx.valves.size());
        MekNT.LOGGER.debug("MCF validate passed.");

        return FormationResult.SUCCESS;
    }

    @Override
    public FormationResult postcheck(MCFData data, Long2ObjectMap<ChunkAccess> chunkMap) {
        MekNT.LOGGER.debug("MCF postcheck started");
        if (!validateTransformerCoilSymmetry()) {
            MekNT.LOGGER.debug("postcheck fail: transformer invalid");
            return FormationResult.FAIL;
        }
        int t = countUpTransformerCoils(coreCenter(cuboid).getY());
        if (t < 0 || coreCenter(cuboid) == null) {
            MekNT.LOGGER.error("postcheck error: validate cached data missing!");
            return FormationResult.FAIL;
        }
        int v = calcRingVolume(t, coreCenter(cuboid));
        MekNT.LOGGER.debug("MCF postcheck successed, t={}, v={}", t, v);
        data.applyForm(FusionFormSpec.forVolume(v));
        return FormationResult.SUCCESS;
    }

    protected boolean is_frame(BlockEntity tile) {
        if (tile instanceof IStructuralMultiblock multiblock) {
            if (multiblock.canInterface(this.manager)) {
                return true;
            }
        }

        return this.manager.isCompatible(tile);
    }
}

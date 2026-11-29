package mc.mod.meknt.event;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

import mc.mod.meknt.recipe.input.RadInput;
import mc.mod.meknt.recipe.type.NucXform;
import mc.mod.meknt.reg.MekNTSound;
import mekanism.api.chemical.ChemicalStack;
import mekanism.common.lib.radiation.RadiationManager;
import mekanism.common.registries.MekanismChemicals;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.FluidState;
import net.minecraft.world.phys.AABB;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.tick.LevelTickEvent;

// TODO: 视觉效果待添加
public class NuclearExplosion {

    private static final Set<NuclearExplosion> ACTIVE =
            Collections.newSetFromMap(new ConcurrentHashMap<>());

    private static final int BLOCKS_PER_TICK = 8192;

    private final ServerLevel level;
    private final double x;
    private final double y;
    private final double z;
    private final float power;

    private final BlockPos center;
    private final int radius;
    private final double destroyRSqr;
    private final double powerSqr;
    private final List<net.minecraft.world.item.crafting.RecipeHolder<NucXform>> recipes;

    private boolean started;
    private boolean finished;
    private boolean discarded;

    private int tickCount;
    private int currentIndex;

    /** 已预计算的方块列表（按距离排序） */
    private final List<BlockPosWithDist> allBlocks;

    /** 构造时预计算的进度：当前正在处理的半径层 */
    private int precomputeR;


    private static class BlockPosWithDist {
        final BlockPos pos;
        final double distSqr;

        BlockPosWithDist(BlockPos pos, double distSqr) {
            this.pos = pos;
            this.distSqr = distSqr;
        }
    }

    @SuppressWarnings("null")
    public NuclearExplosion(Level level, double x, double y, double z, float power) {
        if (level == null) throw new NullPointerException("level cannot be null");
        if (!(level instanceof ServerLevel sl)) throw new IllegalArgumentException("level must be ServerLevel");

        this.level = sl;
        this.x = x;
        this.y = y;
        this.z = z;
        this.power = power;

        this.center = BlockPos.containing(x, y, z);
        this.radius = (int) Math.ceil(power);

        float destroyR = power * 0.6f;
        this.destroyRSqr = destroyR * destroyR;
        this.powerSqr = power * power;

        this.recipes = level.getRecipeManager().getAllRecipesFor(NucXform.TYPE);

        this.allBlocks = new ArrayList<>();
        this.precomputeR = 0;
        this.currentIndex = 0;
        this.tickCount = 0;

        // 构造时开始逐步预计算
        precomputeShell();
    }

    /** 构造时每 tick 预计算一层球壳，避免一次性卡住 */
    private void precomputeShell() {
        int r = precomputeR;
        if (r > radius) return;

        double rMin = r;
        double rMax = r + 1.0;
        double rMinSqr = rMin * rMin;
        double rMaxSqr = rMax * rMax;

        int boxR = (int) Math.ceil(rMax);
        for (int dx = -boxR; dx <= boxR; dx++) {
            for (int dy = -boxR; dy <= boxR; dy++) {
                for (int dz = -boxR; dz <= boxR; dz++) {
                    BlockPos pos = center.offset(dx, dy, dz);

                    double cx = pos.getX() + 0.5;
                    double cy = pos.getY() + 0.5;
                    double cz = pos.getZ() + 0.5;

                    double ddx = cx - x;
                    double ddy = cy - y;
                    double ddz = cz - z;
                    double d2 = ddx * ddx + ddy * ddy + ddz * ddz;

                    if (d2 < rMinSqr || d2 >= rMaxSqr) continue;
                    if (d2 > powerSqr) continue;

                    allBlocks.add(new BlockPosWithDist(pos, d2));
                }
            }
        }

        precomputeR++;
    }

    @SuppressWarnings("null")
    public void detonate() {
        if (started || discarded) return;
        started = true;

        // 一次性完成剩余预计算
        while (precomputeR <= radius) {
            precomputeShell();
        }

        // 按距离排序，确保从中心向外扩散
        allBlocks.sort((a, b) -> Double.compare(a.distSqr, b.distSqr));

        level.playSound(null, x, y, z, MekNTSound.NUCLEAR_EXPLOSION, SoundSource.VOICE, 1000, 1);
        RadiationManager.get().dumpRadiation(level, center,
                new ChemicalStack(MekanismChemicals.POLONIUM, (int) (65535 * power)));

        ACTIVE.add(this);
        tick();
    }

    /** 取消爆炸，释放缓存 */
    public void discard() {
        discarded = true;
        allBlocks.clear();
        ACTIVE.remove(this);
    }

    @SubscribeEvent
    public static void onLevelTick(LevelTickEvent.Post event) {
        if (!(event.getLevel() instanceof ServerLevel)) return;

        for (NuclearExplosion exp : ACTIVE) {
            if (!exp.finished && !exp.discarded) {
                exp.tick();
            }
        }

        ACTIVE.removeIf(e -> e.finished || e.discarded);
    }

    private void tick() {
        if (!started || finished || discarded) return;

        tickCount++;
        if (tickCount % 5 == 0) {
            damageEntities();
        }

        int budget = BLOCKS_PER_TICK;
        int count = 0;

        while (count < budget && currentIndex < allBlocks.size()) {
            BlockPosWithDist bd = allBlocks.get(currentIndex);
            currentIndex++;
            count++;

            double d2 = bd.distSqr;
            BlockPos pos = bd.pos;

            if (d2 <= destroyRSqr) {
                destroyBlock(pos);
            } else {
                processXform(pos, d2);
            }
        }

        if (currentIndex >= allBlocks.size()) {
            finished = true;
        }
    }

    public boolean isFinished() {
        return finished;
    }

    @SuppressWarnings("null")
    private void destroyBlock(BlockPos pos) {
        BlockState bs = level.getBlockState(pos);
        if (bs.isAir() || bs.getDestroySpeed(level, pos) < 0) return;
        level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
    }

    @SuppressWarnings("null")
    private void processXform(BlockPos pos, double distSqr) {
        BlockState bs = level.getBlockState(pos);
        FluidState fs = level.getFluidState(pos);
        if (bs.isAir() || bs.getDestroySpeed(level, pos) < 0) return;

        double dist = Math.sqrt(distSqr);
        float rad = (float) (power * (1 - dist / power)) * 10;

        float resistance = bs.getBlock().getExplosionResistance(bs, level, pos, null);
        float threshold = (float) (1 - dist / power) * 15f;

        if (resistance < threshold) {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        } else if (!fs.isEmpty()) {
            level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
        } else {
            applyXform(pos, bs, rad);
        }
    }

    @SuppressWarnings("null")
    private void applyXform(BlockPos pos, BlockState state, float rad) {
        Block block = state.getBlock();
        ItemStack asItem = new ItemStack(block.asItem());
        if (asItem.isEmpty()) return;

        var input = new RadInput(asItem, rad);

        for (var holder : recipes) {
            NucXform recipe = holder.value();
            if (!recipe.matches(input, level)) continue;
            if (level.random.nextFloat() >= recipe.chance(rad)) continue;

            ItemStack result = recipe.assemble(input, level.registryAccess());
            if (result.isEmpty()) continue;

            if (result.getItem() instanceof BlockItem blockItem) {
                level.setBlock(pos, blockItem.getBlock().defaultBlockState(), 3);
            } else {
                Block.popResource(level, pos, result);
                level.setBlock(pos, Blocks.AIR.defaultBlockState(), 3);
            }
            break;
        }
    }

    private void damageEntities() {
        double r = power;
        AABB area = new AABB(x - r, y - r, z - r, x + r, y + r, z + r);

        for (Entity e : level.getEntities(null, area)) {
            double dx = e.getX() - x;
            double dy = e.getY() - y;
            double dz = e.getZ() - z;
            double dist = Math.sqrt(dx * dx + dy * dy + dz * dz);
            if (dist >= power || dist <= 0) continue;

            float dmg = (float) (power * 10 * (1 - dist / power));
            if (dmg <= 0) continue;

            DamageSource src = level.damageSources().generic();
            if (src == null) continue;

            e.hurt(src, dmg);
        }
    }
}
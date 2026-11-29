package mc.mod.meknt.mb.abc;

import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Set;
import java.util.SortedSet;
import java.util.TreeSet;
import java.util.Map;
import java.util.Map.Entry;

import javax.annotation.Nullable;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import mc.mod.meknt.reg.MekNTBlockType;
import mekanism.api.text.EnumColor;
import mekanism.common.MekanismLang;
import mekanism.common.content.blocktype.BlockType;
import mekanism.common.lib.multiblock.CuboidStructureValidator;
import mekanism.common.lib.multiblock.FormationProtocol.CasingType;
import mekanism.common.lib.multiblock.FormationProtocol.FormationResult;
import mekanism.common.util.WorldUtils;
import mekanism.generators.common.GeneratorsLang;
import mekanism.generators.common.registries.GeneratorsBlockTypes;
import mekanism.generators.common.tile.fission.TileEntityControlRodAssembly;
import mekanism.generators.common.tile.fission.TileEntityFissionFuelAssembly;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.Vec3i;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.chunk.ChunkAccess;

public abstract class FissionVali<Data extends FissionData<?>> extends CuboidStructureValidator<Data> {
    public FissionVali() {
    }

    @Override
    protected abstract CasingType getCasingType(BlockState bs);

    @Override
    protected boolean validateInner(BlockState state, Long2ObjectMap<ChunkAccess> chunkMap, BlockPos pos) {
        if (super.validateInner(state, chunkMap, pos)) {
            return true;
        }
        return BlockType.is(state.getBlock(), GeneratorsBlockTypes.FISSION_FUEL_ASSEMBLY, GeneratorsBlockTypes.CONTROL_ROD_ASSEMBLY, MekNTBlockType.IRRADIATION_ASSEMBLY);
    }

    @SuppressWarnings("null")
    @Override
    public FormationResult postcheck(Data structure, Long2ObjectMap<ChunkAccess> chunkMap) {
        Map<AssemblyPos, FuelAssembly> map = new HashMap<>();
        Set<BlockPos> fuelAssemblyCoords = new HashSet<>();
        Set<BlockPos> irradiationCoords = new HashSet<>();
        int assemblyCount = 0, surfaceArea = 0;

        BlockPos.MutableBlockPos mutable = new BlockPos.MutableBlockPos();
        for (BlockPos coord : structure.internalLocations) {
            BlockEntity tile = WorldUtils.getTileEntity(world, chunkMap, coord);
            AssemblyPos pos = new AssemblyPos(coord.getX(), coord.getZ());
            FuelAssembly assembly = map.get(pos);

            if (tile instanceof TileEntityFissionFuelAssembly) {
                if (assembly == null) {
                    map.put(pos, new FuelAssembly(coord, false));
                } else {
                    assembly.fuelAssemblies.add(coord);
                }
                assemblyCount++;
                // compute surface area
                surfaceArea += 6;
                for (Direction side : Direction.values()) {
                    mutable.setWithOffset(coord, side);
                    if (fuelAssemblyCoords.contains(mutable)) {
                        surfaceArea -= 2;
                    }
                }
                fuelAssemblyCoords.add(coord);
            } else if (tile instanceof TileEntityControlRodAssembly) {
                if (assembly == null) {
                    map.put(pos, new FuelAssembly(coord, true));
                } else if (assembly.controlRodAssembly != null) {
                    return FormationResult.fail(GeneratorsLang.FISSION_INVALID_EXTRA_CONTROL_ROD, coord);
                } else {
                    assembly.controlRodAssembly = coord;
                }
            } else {
                BlockState state = world.getBlockState(coord);
                if (state != null && BlockType.is(state.getBlock(), MekNTBlockType.IRRADIATION_ASSEMBLY)) {
                    irradiationCoords.add(coord);
                }
            }
        }

        // require at least one fuel assembly
        if (map.isEmpty()) {
            return FormationResult.fail(GeneratorsLang.FISSION_INVALID_MISSING_FUEL_ASSEMBLY);
        }

        for (Entry<AssemblyPos, FuelAssembly> entry : map.entrySet()) {
            FuelAssembly assembly = entry.getValue();
            FormationResult result = assembly.validate(entry.getKey());
            if (!result.isFormed()) {
                return result;
            }
            structure.assemblies.add(assembly.build());
        }

        int neutronFlux = 0;
        for (BlockPos irradiation : irradiationCoords) {
            boolean valid = false;
            for (Direction side : Direction.Plane.HORIZONTAL) {
                mutable.setWithOffset(irradiation, side);
                if (fuelAssemblyCoords.contains(mutable)) {
                    neutronFlux++;
                    valid = true;
                }
            }
            if (valid) structure.irradiator.add(new FormedAssembly(irradiation, 1));
            
        }
        structure.neutronFlux = neutronFlux;

        structure.setAssemblies(assemblyCount);
        structure.surfaceArea = surfaceArea;

        return FormationResult.SUCCESS;
    }

    public static class FuelAssembly {

        @SuppressWarnings("null")
        public final SortedSet<BlockPos> fuelAssemblies = new TreeSet<>(Comparator.comparingInt(Vec3i::getY));
        public BlockPos controlRodAssembly;

        public FuelAssembly(BlockPos start, boolean isControlRod) {
            if (isControlRod) {
                controlRodAssembly = start;
            } else {
                fuelAssemblies.add(start);
            }
        }

        public FormationResult validate(AssemblyPos assemblyPos) {
            if (controlRodAssembly == null) {
                return FormationResult.fail(GeneratorsLang.FISSION_INVALID_MISSING_CONTROL_ROD.translateColored(EnumColor.GRAY, EnumColor.INDIGO,
                      MekanismLang.GENERIC_PARENTHESIS.translate(MekanismLang.GENERIC_WITH_COMMA.translate(assemblyPos.x, assemblyPos.z))));
            } else if (fuelAssemblies.isEmpty()) {
                return FormationResult.fail(GeneratorsLang.FISSION_INVALID_BAD_FUEL_ASSEMBLY, controlRodAssembly);
            }
            int prevY = -1;
            for (BlockPos coord : fuelAssemblies) {
                if (prevY != -1 && coord.getY() != prevY + 1) {
                    return FormationResult.fail(GeneratorsLang.FISSION_INVALID_MALFORMED_FUEL_ASSEMBLY, coord);
                }
                prevY = coord.getY();
            }

            if (controlRodAssembly.getY() != prevY + 1) {
                return FormationResult.fail(GeneratorsLang.FISSION_INVALID_BAD_CONTROL_ROD, controlRodAssembly);
            }
            return FormationResult.SUCCESS;
        }

        public FormedAssembly build() {
            BlockPos base = fuelAssemblies.first();
            return new FormedAssembly(base, fuelAssemblies.size());
        }
    }

    public static record FormedAssembly(BlockPos pos, int height) {
        @SuppressWarnings("null")
        public CompoundTag write() {
            CompoundTag ret = new CompoundTag();
            ret.put("position", NbtUtils.writeBlockPos(this.pos));
            ret.putInt("height", this.height);
            return ret;
        }

        public static @Nullable FormedAssembly read(CompoundTag nbt) {
            @SuppressWarnings("null")
            BlockPos blockPos = (BlockPos) NbtUtils.readBlockPos(nbt, "position").orElse((BlockPos) null);
            return blockPos == null ? null : new FormedAssembly(blockPos, nbt.getInt("height"));
        }
    }

    private record AssemblyPos(int x, int z) {}
}
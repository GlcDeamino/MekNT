package mc.mod.meknt.mb.rbmk;

import it.unimi.dsi.fastutil.longs.Long2ObjectMap;
import mekanism.common.lib.math.voxel.IShape;
import mekanism.common.lib.math.voxel.VoxelCuboid;
import mekanism.common.lib.multiblock.FormationProtocol;
import mekanism.common.lib.multiblock.FormationProtocol.FormationResult;
import mekanism.common.lib.multiblock.IStructureValidator;
import mekanism.common.lib.multiblock.MultiblockManager;
import mekanism.common.lib.multiblock.Structure;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.chunk.ChunkAccess;

public class RBMKVali implements IStructureValidator<RBMKData> {

    public VoxelCuboid cuboid;

    @Override
    public IShape getShape() {
        return this.cuboid;
    }

    @Override
    public void init(Level world, MultiblockManager<RBMKData> manager, Structure structure) {
        
    }

    @Override
    public FormationResult postcheck(RBMKData structure, Long2ObjectMap<ChunkAccess> chunkMap) {
        return FormationResult.FAIL;
    }

    @Override
    public boolean precheck() {
        return false;
    }

    @Override
    public FormationResult validate(FormationProtocol<RBMKData> ctx, Long2ObjectMap<ChunkAccess> chunkMap) {
        return FormationResult.FAIL;
    }
    
}

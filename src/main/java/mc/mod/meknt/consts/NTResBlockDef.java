package mc.mod.meknt.consts;

import mekanism.common.block.BlockMekanism;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nonnull;

import org.jetbrains.annotations.NotNull;

public class NTResBlockDef extends BlockMekanism {

    @NotNull
    private final NTResInfoDef res;

    public NTResBlockDef(@NotNull NTResInfoDef res) {
        super(res.modifyProperties(BlockBehaviour.Properties.of().requiresCorrectToolForDrops()));
        this.res = res;
    }

    @NotNull
    public NTResInfoDef getResourceInfo() {
        return res;
    }

    @Override
    public boolean isPortalFrame(@Nonnull BlockState state, @Nonnull  BlockGetter world, @Nonnull BlockPos pos) {
        return false;
    }
}

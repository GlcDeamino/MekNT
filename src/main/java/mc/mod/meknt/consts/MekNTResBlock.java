package mc.mod.meknt.consts;

import mekanism.common.block.BlockMekanism;

import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

import javax.annotation.Nonnull;

import org.jetbrains.annotations.NotNull;

public class MekNTResBlock extends BlockMekanism {

    @NotNull
    private final MekNTResInfo res;

    public MekNTResBlock(@NotNull MekNTResInfo res) {
        super(res.modifyProperties(BlockBehaviour.Properties.of().requiresCorrectToolForDrops()));
        this.res = res;
    }

    @NotNull
    public MekNTResInfo getResourceInfo() {
        return res;
    }

    @Override
    public boolean isPortalFrame(@Nonnull BlockState state, @Nonnull  BlockGetter world, @Nonnull BlockPos pos) {
        return false;
    }
}

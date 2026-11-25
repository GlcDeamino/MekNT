package mc.mod.meknt.block;

import java.util.function.UnaryOperator;

import javax.annotation.Nullable;

import org.jetbrains.annotations.NotNull;

import mc.mod.meknt.tile.attr.AttrHasMCFBounding;
import mc.mod.meknt.tile.mcf.MCFCore;
import mekanism.common.block.attribute.Attribute;
import mekanism.common.block.prefab.BlockBasicMultiblock;
import mekanism.common.content.blocktype.BlockTypeTile;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;

// TODO: 阻止周围 3*3*3 范围有方块时直接替换这些方块
@SuppressWarnings("null")
public class MCFCoreBlock extends BlockBasicMultiblock<MCFCore> {

    public MCFCoreBlock(BlockTypeTile<MCFCore> type, UnaryOperator<BlockBehaviour.Properties> properties) {
        super(type, properties);
    }

    @Override
    protected void onRemove(@NotNull BlockState state, @NotNull Level world, @NotNull BlockPos pos, @NotNull BlockState newState, boolean isMoving) {
        if (!state.is(newState.getBlock())) {
            AttrHasMCFBounding hasBounding = Attribute.get(state, AttrHasMCFBounding.class);
            if (hasBounding != null) {
                hasBounding.removeBoundingBlocks(world, pos, state);
            }
        }
        super.onRemove(state, world, pos, newState, isMoving);
    }

    @Override
    public void setPlacedBy(@NotNull Level world, @NotNull BlockPos pos, @NotNull BlockState state, @Nullable LivingEntity placer, @NotNull ItemStack stack) {
        super.setPlacedBy(world, pos, state, placer, stack);
        AttrHasMCFBounding hasBounding = Attribute.get(state, AttrHasMCFBounding.class);
        if (hasBounding != null) {
            hasBounding.placeBoundingBlocks(world, pos, state);
        }
    }
    
}

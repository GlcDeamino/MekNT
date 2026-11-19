package mc.mod.meknt.block;

import java.util.function.UnaryOperator;

import javax.annotation.Nullable;

import org.jetbrains.annotations.NotNull;

import mc.mod.meknt.tile.attr.AttrHasMCFBounding;
import mc.mod.meknt.tile.mcf.MCFCore;
import mekanism.common.block.attribute.Attribute;
import mekanism.common.block.prefab.BlockBasicMultiblock;
import mekanism.common.content.blocktype.BlockTypeTile;
import mekanism.common.lib.security.ISecurityTile;
import mekanism.common.network.to_client.security.PacketSyncSecurity;
import mekanism.common.tile.base.TileEntityUpdateable;
import mekanism.common.util.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockBehaviour;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.network.PacketDistributor;

@SuppressWarnings("null")
public class MCFCoreBlock extends BlockBasicMultiblock<MCFCore> {

    public MCFCoreBlock(BlockTypeTile<MCFCore> type, UnaryOperator<BlockBehaviour.Properties> properties) {
        super(type, properties);
    }

    @Override
    public void setPlacedBy(@NotNull Level world, @NotNull BlockPos pos, @NotNull BlockState state, @Nullable LivingEntity placer, @NotNull ItemStack stack) {
        super.setPlacedBy(world, pos, state, placer, stack);
        AttrHasMCFBounding hasBounding = Attribute.get(state, AttrHasMCFBounding.class);
        if (hasBounding != null) {
            hasBounding.placeBoundingBlocks(world, pos, state);
        }
        TileEntityUpdateable tile = WorldUtils.getTileEntity(TileEntityUpdateable.class, world, pos);
        if (tile != null) {
            tile.onAdded();
            if (tile instanceof ISecurityTile securityTile && securityTile.getOwnerUUID() == null && placer != null) {
                securityTile.setOwnerUUID(placer.getUUID());
                if (!world.isClientSide) {
                    PacketDistributor.sendToAllPlayers(new PacketSyncSecurity(placer.getUUID()));
                }
            }
        }
    }
    
}

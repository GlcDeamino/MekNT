package mc.mod.meknt.tile.mcf;

import mekanism.api.SerializationConstants;
import mekanism.api.Upgrade;
import mekanism.common.Mekanism;
import mekanism.common.tile.base.TileEntityMekanism;
import mekanism.common.tile.component.TileComponentUpgrade;
import mekanism.common.tile.interfaces.IBoundingBlock;
import mekanism.common.tile.interfaces.IUpgradeTile;
import mekanism.common.util.NBTUtils;
import mekanism.common.util.WorldUtils;
import mc.mod.meknt.reg.MekNTBlock;
import mc.mod.meknt.reg.MekNTTile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.NbtUtils;
import net.minecraft.network.chat.Component;
import net.minecraft.world.Nameable;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.redstone.Redstone;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

@SuppressWarnings("unused")
public class MCFBounding extends MCFCasing implements IUpgradeTile, Nameable {
    @Nullable
    private BlockPos mainPos;
    private int currentRedstoneLevel;

    public MCFBounding(BlockPos pos, BlockState state) {
        super(MekNTBlock.MCF_BOUNDING, pos, state);
    }

    public void setMainLocation(@Nullable BlockPos pos, boolean sync) {
        mainPos = pos;
        if (sync && !isRemote()) {
            sendUpdatePacket();
        }
    }

    public boolean canRedirectFrom(BlockPos boundingPos) {
        return mainPos != null && !mainPos.equals(boundingPos);
    }

    public BlockPos getMainPos() {
        return mainPos == null ? worldPosition : mainPos;
    }

    @Nullable
    public BlockEntity getMainTile(BlockPos boundingPos) {
        return canRedirectFrom(boundingPos) ? WorldUtils.getTileEntity(level, getMainPos()) : null;
    }

    @Nullable
    private IBoundingBlock getMain() {
        BlockEntity tile = getMainTile(worldPosition);
        if (tile != null && !(tile instanceof IBoundingBlock)) {
            Mekanism.logger.error("MCFBounding: main tile {} is not IBoundingBlock at {} in {}",
                    tile, getMainPos(), level == null ? "null" : level.dimension().location());
            return null;
        }
        return (IBoundingBlock) tile;
    }

    @SuppressWarnings("null")
    @Override
    public boolean triggerEvent(int id, int param) {
        boolean handled = super.triggerEvent(id, param);
        IBoundingBlock main = getMain();
        return main != null && main.triggerBoundingEvent(worldPosition.subtract(getMainPos()), id, param) || handled;
    }

    public void onNeighborChange(Level level, Block block, BlockPos neighborPos) {
        if (!isRemote()) {
            @SuppressWarnings("null")
            int power = level.getBestNeighborSignal(getBlockPos());
            if (currentRedstoneLevel != power) {
                IBoundingBlock main = getMain();
                if (main != null) {
                    main.onBoundingBlockPowerChange(worldPosition, currentRedstoneLevel, power);
                }
                currentRedstoneLevel = power;
            }
        }
    }

    @SuppressWarnings("null")
    public int getComparatorSignal() {
        IBoundingBlock main = getMain();
        if (main != null && main.supportsComparator()) {
            return main.getBoundingComparatorSignal(worldPosition.subtract(getMainPos()));
        }
        return Redstone.SIGNAL_NONE;
    }

    @Override
    public TileComponentUpgrade getComponent() {
        IBoundingBlock main = getMain();
        if (main != null && main.supportsUpgrades()) {
            return main.getComponent();
        }
        return null;
    }

    @Override
    public void recalculateUpgrades(Upgrade upgradeType) {
        IBoundingBlock main = getMain();
        if (main != null && main.supportsUpgrades()) {
            main.recalculateUpgrades(upgradeType);
        }
    }

    @Override
    public void loadAdditional(@NotNull CompoundTag nbt, @NotNull HolderLookup.Provider provider) {
        super.loadAdditional(nbt, provider);
        NBTUtils.setBlockPosIfPresent(nbt, SerializationConstants.MAIN, pos -> mainPos = pos);
        currentRedstoneLevel = nbt.getInt(SerializationConstants.REDSTONE);
    }

    @SuppressWarnings("null")
    @Override
    public void saveAdditional(@NotNull CompoundTag nbtTags, @NotNull HolderLookup.Provider provider) {
        super.saveAdditional(nbtTags, provider);
        if (mainPos != null) {
            nbtTags.put(SerializationConstants.MAIN, NbtUtils.writeBlockPos(mainPos));
        }
        nbtTags.putInt(SerializationConstants.REDSTONE, currentRedstoneLevel);
    }

    @SuppressWarnings("null")
    @NotNull
    @Override
    public CompoundTag getReducedUpdateTag(@NotNull HolderLookup.Provider provider) {
        CompoundTag updateTag = super.getReducedUpdateTag(provider);
        if (mainPos != null) {
            updateTag.put(SerializationConstants.MAIN, NbtUtils.writeBlockPos(mainPos));
        }
        updateTag.putInt(SerializationConstants.REDSTONE, currentRedstoneLevel);
        return updateTag;
    }

    @Override
    public void handleUpdateTag(@NotNull CompoundTag tag, @NotNull HolderLookup.Provider provider) {
        super.handleUpdateTag(tag, provider);
        NBTUtils.setBlockPosIfPresent(tag, SerializationConstants.MAIN, pos -> mainPos = pos);
        currentRedstoneLevel = tag.getInt(SerializationConstants.REDSTONE);
    }

    @Override
    public boolean hasCustomName() {
        return getMainTile(worldPosition) instanceof Nameable mainTile && mainTile.hasCustomName();
    }

    @NotNull
    @Override
    public Component getName() {
        if (getMainTile(worldPosition) instanceof Nameable mainTile && mainTile.hasCustomName()) {
            return mainTile.getCustomName();
        }
        return MekNTBlock.MCF_BOUNDING.get().getName();
    }

    @NotNull
    @Override
    public Component getDisplayName() {
        return getMainTile(worldPosition) instanceof Nameable mainTile ? mainTile.getDisplayName() : super.getDisplayName();
    }

    @Nullable
    @Override
    public Component getCustomName() {
        return getMainTile(worldPosition) instanceof Nameable mainTile ? mainTile.getCustomName() : null;
    }

    @SuppressWarnings("null")
    public static <CAP> void proxyCapability(RegisterCapabilitiesEvent event, BlockCapability<CAP, @Nullable Direction> capability) {
        event.registerBlock(capability, (level, pos, state, blockEntity, context) -> {
            if (blockEntity instanceof MCFBounding bounding) {
                IBoundingBlock main = bounding.getMain();
                if (main != null) {
                    return main.getOffsetCapability(capability, context, pos.subtract(bounding.getMainPos()));
                }
            }
            return null;
        }, MekNTBlock.MCF_BOUNDING.value());
    }
}

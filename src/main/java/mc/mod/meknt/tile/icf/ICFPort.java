package mc.mod.meknt.tile.icf;

import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.function.Predicate;

import mc.mod.meknt.MekNT;
import mc.mod.meknt.mb.icf.ICFData;
import mc.mod.meknt.reg.MekNTBlock;
import mc.mod.meknt.tile.abc.FusionCasing;
import mc.mod.meknt.tile.attr.AttrFusionPortMode;
import mc.mod.meknt.tile.attr.AttrFusionPortMode.FusionPortMode;
import mekanism.api.Action;
import mekanism.api.IContentsListener;
import mekanism.api.chemical.IChemicalHandler;
import mekanism.api.text.EnumColor;
import mekanism.common.MekanismLang;
import mekanism.common.attachments.containers.ContainerType;
import mekanism.common.capabilities.Capabilities;
import mekanism.common.capabilities.holder.chemical.IChemicalTankHolder;
import mekanism.common.capabilities.holder.fluid.IFluidTankHolder;
import mekanism.common.capabilities.holder.slot.IInventorySlotHolder;
import mekanism.common.integration.computer.annotation.ComputerMethod;
import mekanism.common.lib.multiblock.MultiblockData.AdvancedCapabilityOutputTarget;
import mekanism.common.lib.multiblock.MultiblockManager;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.state.BlockState;
import net.neoforged.neoforge.capabilities.BlockCapability;
import net.neoforged.neoforge.capabilities.BlockCapabilityCache;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.items.IItemHandler;

import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

public class ICFPort extends FusionCasing<ICFData> {

    public ICFPort(BlockPos pos, BlockState state) {
        super(MekNTBlock.ICF_PORT, pos, state);
    }

    private final Map<Direction, BlockCapabilityCache<IChemicalHandler, @Nullable Direction>> chemicalCapabilityCaches = new EnumMap<>(Direction.class);
    private final Map<Direction, BlockCapabilityCache<IItemHandler, @Nullable Direction>> itemCapabilityCaches = new EnumMap<>(Direction.class);

    private final List<BlockCapability<?, @Nullable Direction>> portCapabilities = List.of(
            Capabilities.CHEMICAL.block(),
            Capabilities.FLUID.block(),
            Capabilities.ITEM.block()
    );
    private final Predicate<FusionPortMode> MODE_MATCHES = mode -> mode == mode();

    @SuppressWarnings("null")
    @ComputerMethod
    FusionPortMode mode() {
        return getBlockState().getValue(AttrFusionPortMode.prop);
    }

    @SuppressWarnings("null")
    @ComputerMethod
    void setMode(FusionPortMode mode) {
        if (mode != mode()) {
            level.setBlockAndUpdate(worldPosition, getBlockState().setValue(AttrFusionPortMode.prop, mode));
            invalidateCapabilitiesAll(portCapabilities);
        }
    }

    @NotNull
    @Override
    public IChemicalTankHolder getInitialChemicalTanks(IContentsListener listener) {
        return side -> getMultiblock().getChemicalTanks(mode());
    }

    @NotNull
    @Override
    protected IFluidTankHolder getInitialFluidTanks(IContentsListener listener) {
        return side -> mode() == FusionPortMode.INPUT ? getMultiblock().getFluidTanks(side) : Collections.emptyList();
    }

    @NotNull
    @Override
    protected IInventorySlotHolder getInitialInventory(IContentsListener listener) {
        return side -> mode() == FusionPortMode.INPUT ? getMultiblock().getInventorySlots(side) : Collections.emptyList();
    }

    @Override
    public boolean persists(ContainerType<?, ?, ?> type) {
        if (type == ContainerType.CHEMICAL || type == ContainerType.FLUID || type == ContainerType.ITEM) {
            return false;
        }
        return super.persists(type);
    }

    @SuppressWarnings("null")
    @Override
    public InteractionResult onSneakRightClick(Player player) {
        if (!isRemote()) {
            FusionPortMode next = mode().getNext();
            setMode(next);
            player.displayClientMessage(MekanismLang.BOILER_VALVE_MODE_CHANGE.translateColored(EnumColor.GRAY, next), true);
        }
        return InteractionResult.SUCCESS;
    }

    @NotNull
    @Override
    public FluidStack insertFluid(int tank, @NotNull FluidStack stack, Direction side, @NotNull Action action) {
        return handleValves(stack, action, super.insertFluid(tank, stack, side, action));
    }

    @NotNull
    @Override
    public FluidStack insertFluid(@NotNull FluidStack stack, Direction side, @NotNull Action action) {
        return handleValves(stack, action, super.insertFluid(stack, side, action));
    }

    private FluidStack handleValves(@NotNull FluidStack stack, @NotNull Action action, @NotNull FluidStack remainder) {
        if (action.execute() && remainder.getAmount() < stack.getAmount()) {
            getMultiblock().triggerValveTransfer(this);
        }
        return remainder;
    }

    @SuppressWarnings("null")
    public void addChemicalTargetCapability(List<AdvancedCapabilityOutputTarget<IChemicalHandler, FusionPortMode>> outputTargets, Direction side) {
        BlockCapabilityCache<IChemicalHandler, @Nullable Direction> cache = chemicalCapabilityCaches.get(side);
        if (cache == null) {
            cache = Capabilities.CHEMICAL.createCache((ServerLevel) level, worldPosition.relative(side), side.getOpposite());
            chemicalCapabilityCaches.put(side, cache);
        }
        outputTargets.add(new AdvancedCapabilityOutputTarget<>(cache, MODE_MATCHES));
    }

    @SuppressWarnings("null")
    public void addItemTargetCapability(List<AdvancedCapabilityOutputTarget<IItemHandler, FusionPortMode>> outputTargets, Direction side) {
        BlockCapabilityCache<IItemHandler, @Nullable Direction> cache = itemCapabilityCaches.get(side);
        if (cache == null) {
            cache = Capabilities.ITEM.createCache((ServerLevel) level, worldPosition.relative(side), side.getOpposite());
            itemCapabilityCaches.put(side, cache);
        }
        outputTargets.add(new AdvancedCapabilityOutputTarget<>(cache, MODE_MATCHES));
    }

    @ComputerMethod
    void incrementMode() {
        setMode(mode().getNext());
    }

    @ComputerMethod
    void decrementMode() {
        setMode(mode().getPrevious());
    }

    @Override
    public int getRedstoneLevel() {
        return getMultiblock().getCurrentRedstoneLevel();
    }

    @Override
    public boolean exposesMultiblockToComputer() {
        return false;
    }

    @Override
    public ICFData createMultiblock() {
        return new ICFData(this);
    }

    @Override
    public MultiblockManager<ICFData> getManager() {
        return MekNT.ICF_MGR;
    }
}

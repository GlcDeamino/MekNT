package mc.mod.meknt.tile.abc;

import mekanism.api.text.EnumColor;
import mekanism.common.MekanismLang;
import mekanism.common.lib.multiblock.MultiblockManager;
import mekanism.common.tile.prefab.TileEntityMultiblock;
import mekanism.common.util.NBTUtils;
import mekanism.generators.common.content.fission.FissionReactorMultiblockData;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.NotNull;

import mc.mod.meknt.mb.abc.FissionData;

public abstract class FissionCasing<Data extends FissionData<?>> extends TileEntityMultiblock<Data> {
   private boolean handleSound;
   private boolean prevBurning;

   public FissionCasing(Holder<Block> blockProvider, BlockPos pos, BlockState bs) {
      super(blockProvider, pos, bs);
   }

   protected boolean onUpdateServer(Data mb) {
      boolean needsPacket = super.onUpdateServer(mb);
      boolean burning = mb.isFormed() && mb.handlesSound(this) && mb.isBurning();
      if (burning != this.prevBurning) {
         this.prevBurning = burning;
         needsPacket = true;
      }

      return needsPacket;
   }

   public double getBoilEfficiency() {
      return (double) Math.round(((Data) this.getMultiblock()).getBoilEfficiency() * (double) 1000.0F)
            / (double) 1000.0F;
   }

   public void setReactorActive(boolean active) {
      ((Data) this.getMultiblock()).setActive(active);
   }

   public EnumColor getTempColor() {
      double temp = ((Data) this.getMultiblock()).heatCapacitor.getTemperature();
      return temp < (double) 600.0F ? EnumColor.BRIGHT_GREEN
            : (temp < (double) 1000.0F ? EnumColor.YELLOW
                  : (temp < (double) 1200.0F ? EnumColor.ORANGE
                        : (temp < (double) 1600.0F ? EnumColor.RED : EnumColor.DARK_RED)));
   }

   public void setRateLimitFromPacket(double rate) {
      ((Data) this.getMultiblock()).setRateLimit(rate);
   }

   public abstract Data createMultiblock();

   public abstract MultiblockManager<Data> getManager();

   protected boolean canPlaySound() {
      Data multiblock = (Data) this.getMultiblock();
      return multiblock.isFormed() && multiblock.isBurning() && this.handleSound;
   }

   public @NotNull CompoundTag getReducedUpdateTag(HolderLookup.@NotNull Provider provider) {
      CompoundTag updateTag = super.getReducedUpdateTag(provider);
      Data multiblock = (Data) this.getMultiblock();
      updateTag.putBoolean("handle_sound", multiblock.isFormed() && multiblock.handlesSound(this));
      if (multiblock.isFormed()) {
         updateTag.putDouble("burning", multiblock.lastBurnRate);
      }

      return updateTag;
   }

   public void handleUpdateTag(@NotNull CompoundTag tag, HolderLookup.@NotNull Provider provider) {
      Data mb = (Data) this.getMultiblock();
      super.handleUpdateTag(tag, provider);
      NBTUtils.setBooleanIfPresent(tag, "handle_sound", (value) -> this.handleSound = value);
      if (mb.isFormed()) {
         NBTUtils.setDoubleIfPresent(tag, "burning", (value) -> mb.lastBurnRate = value);
      }

   }

   public Component getDamageString() {
      return MekanismLang.GENERIC_PERCENT.translate(getMultiblock().getDamagePercent());
   }

   public EnumColor getDamageColor() {
      double damage = getMultiblock().reactorDamage / FissionReactorMultiblockData.MAX_DAMAGE;
      return damage < 0.25 ? EnumColor.BRIGHT_GREEN
            : (damage < 0.5 ? EnumColor.YELLOW : (damage < 0.75 ? EnumColor.ORANGE : EnumColor.DARK_RED));
   }
}

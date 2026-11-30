package mc.mod.meknt.item;

import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import mekanism.api.text.EnumColor;
import mekanism.common.MekanismLang;
import mekanism.common.attachments.component.AttachedEjector;
import mekanism.common.attachments.component.AttachedSideConfig;
import mekanism.common.attachments.component.AttachedSideConfig.LightConfigInfo;
import mekanism.common.block.attribute.Attribute;
import mekanism.common.block.prefab.BlockTile;
import mekanism.common.content.blocktype.Machine;
import mekanism.common.item.block.ItemBlockTooltip;
import mekanism.common.lib.transmitter.TransmissionType;
import mekanism.common.registries.MekanismDataComponents;
import mekanism.common.tile.TileEntityChemicalTank.GasMode;
import mekanism.common.util.ChemicalUtil;
import mekanism.common.util.StorageUtils;
import mekanism.common.util.text.TextUtils;
import net.minecraft.Util;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import org.jetbrains.annotations.NotNull;

import mc.mod.meknt.base.RadioactiveTankTier;
import mc.mod.meknt.tile.RadioactiveTank;

public class RadioactiveTankItem extends ItemBlockTooltip<BlockTile.BlockTileModel<RadioactiveTank, Machine<RadioactiveTank>>> {
   private static final AttachedSideConfig SIDE_CONFIG = (AttachedSideConfig)Util.make(() -> {
      @SuppressWarnings({ "rawtypes", "unchecked" })
      Map<TransmissionType, AttachedSideConfig.LightConfigInfo> configInfo = new EnumMap(TransmissionType.class);
      configInfo.put(TransmissionType.ITEM, LightConfigInfo.FRONT_OUT_NO_EJECT);
      configInfo.put(TransmissionType.CHEMICAL, LightConfigInfo.FRONT_OUT_EJECT);
      return new AttachedSideConfig(configInfo);
   });

   @SuppressWarnings("null")
   public RadioactiveTankItem(BlockTile.BlockTileModel<RadioactiveTank, Machine<RadioactiveTank>> block, Item.Properties properties) {
      super(block, true, properties.component(MekanismDataComponents.DUMP_MODE, GasMode.IDLE).component(MekanismDataComponents.EJECTOR, AttachedEjector.DEFAULT).component(MekanismDataComponents.SIDE_CONFIG, SIDE_CONFIG));
   }

   public RadioactiveTankTier getTier() {
      return (RadioactiveTankTier)Attribute.getTier(this.getBlock(), RadioactiveTankTier.class);
   }

   public void appendHoverText(@NotNull ItemStack stack, Item.@NotNull TooltipContext context, @NotNull List<Component> tooltip, @NotNull TooltipFlag flag) {
      RadioactiveTankTier tier = this.getTier();
      StorageUtils.addStoredSubstance(stack, tooltip, tier == RadioactiveTankTier.CREATIVE);
      if (tier == RadioactiveTankTier.CREATIVE) {
         tooltip.add(MekanismLang.CAPACITY.translateColored(EnumColor.INDIGO, new Object[]{EnumColor.GRAY, MekanismLang.INFINITE}));
      } else {
         tooltip.add(MekanismLang.CAPACITY_MB.translateColored(EnumColor.INDIGO, new Object[]{EnumColor.GRAY, TextUtils.format(tier.getStorage())}));
      }

      super.appendHoverText(stack, context, tooltip, flag);
   }

   public boolean isBarVisible(@SuppressWarnings("null") @NotNull ItemStack stack) {
      return stack.getCount() > 1 ? false : ChemicalUtil.hasAnyChemical(stack);
   }

   public int getBarWidth(@SuppressWarnings("null") @NotNull ItemStack stack) {
      return StorageUtils.getBarWidth(stack);
   }

   public int getBarColor(@SuppressWarnings("null") @NotNull ItemStack stack) {
      return ChemicalUtil.getRGBDurabilityForDisplay(stack);
   }
}

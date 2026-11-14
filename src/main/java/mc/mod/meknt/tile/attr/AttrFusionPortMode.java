package mc.mod.meknt.tile.attr;

import io.netty.buffer.ByteBuf;
import mc.mod.meknt.MekNTLang;

import java.util.List;
import java.util.function.IntFunction;
import mekanism.api.IIncrementalEnum;
import mekanism.api.annotations.NothingNullByDefault;
import mekanism.api.text.EnumColor;
import mekanism.api.text.IHasTextComponent;
import mekanism.api.text.ILangEntry;
import mekanism.common.block.attribute.Attribute;
import mekanism.common.block.attribute.AttributeState;
import net.minecraft.network.chat.Component;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;
import net.minecraft.util.ByIdMap.OutOfBoundsStrategy;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;
import org.jetbrains.annotations.NotNull;

public class AttrFusionPortMode implements AttributeState {
   public static final EnumProperty<FusionPortMode> prop = EnumProperty.create("mode", FusionPortMode.class);

   public AttrFusionPortMode() {
   }

   @SuppressWarnings("null")
   public BlockState copyStateData(BlockState oldState, BlockState newState) {
      if (Attribute.has(newState, AttrFusionPortMode.class)) {
         newState = (BlockState)newState.setValue(prop, (FusionPortMode)oldState.getValue(prop));
      }

      return newState;
   }

   @SuppressWarnings("null")
   public BlockState getDefaultState(@NotNull BlockState state) {
      return (BlockState)state.setValue(prop, AttrFusionPortMode.FusionPortMode.INPUT);
   }

   public void fillBlockStateContainer(Block block, List<Property<?>> properties) {
      properties.add(prop);
   }

   @NothingNullByDefault
   public static enum FusionPortMode implements StringRepresentable, IHasTextComponent.IHasEnumNameTextComponent, IIncrementalEnum<FusionPortMode> {
      INPUT("input", MekNTLang.FUSION_PORT_MODE_INPUT, EnumColor.BRIGHT_GREEN),
      OUTPUT_PRODUCT("output_product", MekNTLang.FUSION_PORT_MODE_PRODUCT, EnumColor.BRIGHT_PINK),
      OUTPUT_COOLANT("output_coolant", MekNTLang.FUSION_PORT_MODE_COOLANT, EnumColor.DARK_AQUA);

      @SuppressWarnings("null")
      public static final IntFunction<FusionPortMode> BY_ID = ByIdMap.continuous(Enum::ordinal, values(), OutOfBoundsStrategy.WRAP);
      @SuppressWarnings("null")
      public static final StreamCodec<ByteBuf, FusionPortMode> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, Enum::ordinal);
      private final String name;
      private final ILangEntry langEntry;
      private final EnumColor color;

      private FusionPortMode(String name, ILangEntry langEntry, EnumColor color) {
         this.name = name;
         this.langEntry = langEntry;
         this.color = color;
      }

      public String getSerializedName() {
         return this.name;
      }

      public Component getTextComponent() {
         return this.langEntry.translateColored(this.color);
      }

      public FusionPortMode byIndex(int index) {
         return (FusionPortMode)BY_ID.apply(index);
      }
   }
}

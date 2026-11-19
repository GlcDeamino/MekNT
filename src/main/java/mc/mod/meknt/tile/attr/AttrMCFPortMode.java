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

public class AttrMCFPortMode implements AttributeState {
   public static final EnumProperty<MCFPortMode> prop = EnumProperty.create("mode", MCFPortMode.class);

   public AttrMCFPortMode() {
   }

   @SuppressWarnings("null")
   public BlockState copyStateData(BlockState oldState, BlockState newState) {
      if (Attribute.has(newState, AttrMCFPortMode.class)) {
         newState = (BlockState)newState.setValue(prop, (MCFPortMode)oldState.getValue(prop));
      }

      return newState;
   }

   @SuppressWarnings("null")
   public BlockState getDefaultState(@NotNull BlockState state) {
      return (BlockState)state.setValue(prop, AttrMCFPortMode.MCFPortMode.INPUT);
   }

   public void fillBlockStateContainer(Block block, List<Property<?>> properties) {
      properties.add(prop);
   }

   @NothingNullByDefault
   public static enum MCFPortMode implements StringRepresentable, IHasTextComponent.IHasEnumNameTextComponent, IIncrementalEnum<MCFPortMode> {
      INPUT("input", MekNTLang.FUSION_PORT_MODE_INPUT, EnumColor.BRIGHT_GREEN),
      OUTPUT_PRODUCT("output_product", MekNTLang.FUSION_PORT_MODE_PRODUCT, EnumColor.BRIGHT_PINK),
      OUTPUT_ENERGY("output_energy", MekNTLang.FUSION_PORT_MODE_ENERGY, EnumColor.WHITE),
      OUTPUT_COOLANT("output_coolant", MekNTLang.FUSION_PORT_MODE_COOLANT, EnumColor.DARK_AQUA),
      OUTPUT_ACTIVATION("output_activation", MekNTLang.FUSION_PORT_MODE_ACTIVATION, EnumColor.YELLOW);
      

      @SuppressWarnings("null")
      public static final IntFunction<MCFPortMode> BY_ID = ByIdMap.continuous(Enum::ordinal, values(), OutOfBoundsStrategy.WRAP);
      @SuppressWarnings("null")
      public static final StreamCodec<ByteBuf, MCFPortMode> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, Enum::ordinal);
      private final String name;
      private final ILangEntry langEntry;
      private final EnumColor color;

      private MCFPortMode(String name, ILangEntry langEntry, EnumColor color) {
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

      public MCFPortMode byIndex(int index) {
         return (MCFPortMode)BY_ID.apply(index);
      }
   }
}

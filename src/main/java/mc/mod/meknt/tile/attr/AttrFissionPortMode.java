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
import mekanism.generators.common.GeneratorsLang;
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

public class AttrFissionPortMode implements AttributeState {
   public static final EnumProperty<FissionPortMode> modeProperty = EnumProperty.create("mode", FissionPortMode.class);

   public AttrFissionPortMode() {
   }

   @SuppressWarnings("null")
   public BlockState copyStateData(BlockState oldState, BlockState newState) {
      if (Attribute.has(newState, AttrFissionPortMode.class)) {
         newState = (BlockState)newState.setValue(modeProperty, (FissionPortMode)oldState.getValue(modeProperty));
      }

      return newState;
   }

   @SuppressWarnings("null")
   public BlockState getDefaultState(@NotNull BlockState state) {
      return (BlockState)state.setValue(modeProperty, AttrFissionPortMode.FissionPortMode.INPUT);
   }

   public void fillBlockStateContainer(Block block, List<Property<?>> properties) {
      properties.add(modeProperty);
   }

   @NothingNullByDefault
   public static enum FissionPortMode implements StringRepresentable, IHasTextComponent.IHasEnumNameTextComponent, IIncrementalEnum<FissionPortMode> {
      INPUT("input", GeneratorsLang.FISSION_PORT_MODE_INPUT, EnumColor.BRIGHT_GREEN),
      OUTPUT_WASTE("output_waste", GeneratorsLang.FISSION_PORT_MODE_OUTPUT_WASTE, EnumColor.BROWN),
      OUTPUT_COOLANT("output_coolant", GeneratorsLang.FISSION_PORT_MODE_OUTPUT_COOLANT, EnumColor.DARK_AQUA),
      OUTPUT_ACTIVATION("output_activation", MekNTLang.FISSION_PORT_MODE_OUTPUT_ACTIVATION, EnumColor.AQUA);

      @SuppressWarnings("null")
      public static final IntFunction<FissionPortMode> BY_ID = ByIdMap.continuous(Enum::ordinal, values(), OutOfBoundsStrategy.WRAP);
      @SuppressWarnings("null")
      public static final StreamCodec<ByteBuf, FissionPortMode> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, Enum::ordinal);
      private final String name;
      private final ILangEntry langEntry;
      private final EnumColor color;

      private FissionPortMode(String name, ILangEntry langEntry, EnumColor color) {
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

      public FissionPortMode byIndex(int index) {
         return (FissionPortMode)BY_ID.apply(index);
      }
   }
}

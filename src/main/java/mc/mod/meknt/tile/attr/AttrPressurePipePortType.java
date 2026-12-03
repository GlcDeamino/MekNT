package mc.mod.meknt.tile.attr;

import java.util.List;

import mekanism.common.block.attribute.Attribute;
import mekanism.common.block.attribute.AttributeState;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.state.properties.EnumProperty;
import net.minecraft.world.level.block.state.properties.Property;

public class AttrPressurePipePortType implements AttributeState {
    public static final EnumProperty<PressurePipePortType> prop = EnumProperty.create("type",
            PressurePipePortType.class);

    public static enum PressurePipePortType implements StringRepresentable {
        FUEL("fuel"),
        COOLANT("coolant"),
        IRRADIATION("irradiation");

        PressurePipePortType(String name) {
            this.name = name;
        }

        String name;

        @Override
        public String getSerializedName() {
            return name;
        }

    }

    @Override
    public BlockState copyStateData(BlockState oldState, BlockState newState) {
        if (Attribute.has(newState, AttrICFPortMode.class)) {
            newState = (BlockState) newState.setValue(prop, (PressurePipePortType) oldState.getValue(prop));
        }

        return newState;
    }

    @Override
    public void fillBlockStateContainer(Block block, List<Property<?>> properties) {
        properties.add(prop);
    }
}

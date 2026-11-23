package mc.mod.meknt.consts;

import mekanism.common.block.attribute.AttributeHasBounding;
import mekanism.common.block.attribute.AttributeHasBounding.HandleBoundingBlock;
import mekanism.common.block.attribute.AttributeHasBounding.TriBooleanFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class NTBoundingDef {
    public static final AttributeHasBounding B121 = new AttributeHasBounding(new HandleBoundingBlock() {
                                @Override
                                public <DATA> boolean handle(Level level, BlockPos pos, BlockState state, DATA data,
                                                TriBooleanFunction<Level, BlockPos, DATA> predicate) {
                                        return predicate.accept(level, pos.above(), data);
                                }
                        });
}

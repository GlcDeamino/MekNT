package mc.mod.meknt.consts;

import mekanism.common.block.attribute.AttributeHasBounding;
import mekanism.common.block.attribute.AttributeHasBounding.HandleBoundingBlock;
import mekanism.common.block.attribute.AttributeHasBounding.TriBooleanFunction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

public class MekNTBounding {
    public static final AttributeHasBounding B121 = new AttributeHasBounding(new HandleBoundingBlock() {
                                @Override
                                public <DATA> boolean handle(Level level, BlockPos pos, BlockState state, DATA data,
                                                TriBooleanFunction<Level, BlockPos, DATA> predicate) {
                                        return predicate.accept(level, pos.above(), data);
                                }
                        });

    public static final AttributeHasBounding B323 = new AttributeHasBounding(new HandleBoundingBlock() {
                                @Override
                                public <DATA> boolean handle(Level level, BlockPos pos, BlockState state, DATA data,
                                                TriBooleanFunction<Level, BlockPos, DATA> predicate) {
                                        boolean accept = false;
                                        for (int dx = -1; dx <= 1; ++dx){
                                            for (int dy = 0; dy <= 1; ++dy) {
                                                for (int dz = -1; dz <= 1; ++dz) {
                                                        if (dx == 0 && dy == 0 && dz == 0) continue;
                                                        accept |= predicate.accept(level, pos.offset(dx, dy, dz), data);
                                                }
                                            }
                                        }
                                        return accept;
                                }
                        });
}

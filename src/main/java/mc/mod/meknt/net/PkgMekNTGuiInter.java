package mc.mod.meknt.net;

import io.netty.buffer.ByteBuf;
import mc.mod.meknt.MekNT;
import mc.mod.meknt.tile.abc.FissionLogicAdapter;
import mc.mod.meknt.tile.abc.FissionLogicAdapter.FissionLogic;
import mc.mod.meknt.tile.msr.MSRCasing;
import mc.mod.meknt.tile.pwr.PWRCasing;
import mc.mod.meknt.tile.rbmk.RBMKCasing;

import java.util.function.IntFunction;
import mekanism.api.functions.TriConsumer;
import mekanism.common.network.IMekanismPacket;
import mekanism.common.tile.base.TileEntityMekanism;
import mekanism.common.util.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.util.ByIdMap;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.NotNull;

public record PkgMekNTGuiInter(MekNTGuiInter interaction, BlockPos tilePosition, double extra) implements IMekanismPacket {

    public static final CustomPacketPayload.Type<PkgMekNTGuiInter> TYPE = new CustomPacketPayload.Type<>(MekNT.res("gui_interact"));

    @SuppressWarnings("null")
    public static final StreamCodec<ByteBuf, PkgMekNTGuiInter> STREAM_CODEC = StreamCodec.composite(
          MekNTGuiInter.STREAM_CODEC, PkgMekNTGuiInter::interaction,
          BlockPos.STREAM_CODEC, PkgMekNTGuiInter::tilePosition,
          ByteBufCodecs.DOUBLE, PkgMekNTGuiInter::extra,
          PkgMekNTGuiInter::new
    );

    public PkgMekNTGuiInter(MekNTGuiInter interaction, BlockEntity tile) {
        this(interaction, tile.getBlockPos());
    }

    public PkgMekNTGuiInter(MekNTGuiInter interaction, BlockEntity tile, double extra) {
        this(interaction, tile.getBlockPos(), extra);
    }

    public PkgMekNTGuiInter(MekNTGuiInter interaction, BlockPos tilePosition) {
        this(interaction, tilePosition, 0);
    }

    @NotNull
    @Override
    public CustomPacketPayload.Type<PkgMekNTGuiInter> type() {
        return TYPE;
    }

    @Override
    public void handle(IPayloadContext context) {
        context.enqueueWork(() -> {
            Player player = context.player();
            TileEntityMekanism tile = WorldUtils.getTileEntity(TileEntityMekanism.class, player.level(), tilePosition);
            if (tile != null) {
                interaction.consume(tile, player, extra);
            }
        });
    }

    public enum MekNTGuiInter {
        MSR_ACTIVE((tile, player, extra) -> {
            if (tile instanceof MSRCasing msrCasing) {
                msrCasing.setReactorActive(Math.round(extra) == 1);
            }
        }),
        MSR_SET_RATE((tile, player, extra) -> {
            if (tile instanceof MSRCasing msrCasing) {
                msrCasing.setRateLimitFromPacket(extra);
            }
        }),
        PWR_ACTIVE((tile, player, extra) -> {
            if (tile instanceof PWRCasing pwrCasing) {
                pwrCasing.setReactorActive(Math.round(extra) == 1);
            }
        }),
        PWR_SET_RATE((tile, player, extra) -> {
            if (tile instanceof PWRCasing pwrCasing) {
                pwrCasing.setRateLimitFromPacket(extra);
            }
        }),
        RBMK_ACTIVE((tile, player, extra) -> {
            if (tile instanceof RBMKCasing rbmkCasing) {
                rbmkCasing.setReactorActive(Math.round(extra) == 1);
            }
        }),
        RBMK_SET_RATE((tile, player, extra) -> {
            if (tile instanceof RBMKCasing rbmkCasing) {
                rbmkCasing.setRateLimitFromPacket(extra);
            }
        }),
        LOGIC_TYPE((tile, player, extra) -> {
            if (tile instanceof FissionLogicAdapter logicAdapter) {
                logicAdapter.setLogicTypeFromPacket(FissionLogic.BY_ID.apply((int) Math.round(extra)));
            }
        });
        

        @SuppressWarnings("null")
        public static final IntFunction<MekNTGuiInter> BY_ID = ByIdMap.continuous(MekNTGuiInter::ordinal, values(), ByIdMap.OutOfBoundsStrategy.WRAP);

        @SuppressWarnings("null")
        public static final StreamCodec<ByteBuf, MekNTGuiInter> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, MekNTGuiInter::ordinal);

        private final TriConsumer<TileEntityMekanism, Player, Double> consumerForTile;

        MekNTGuiInter(TriConsumer<TileEntityMekanism, Player, Double> consumerForTile) {
            this.consumerForTile = consumerForTile;
        }

        public void consume(TileEntityMekanism tile, Player player, double extra) {
            consumerForTile.accept(tile, player, extra);
        }
    }
}
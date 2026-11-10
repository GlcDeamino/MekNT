package mc.mod.meknt.net;

import io.netty.buffer.ByteBuf;
import mc.mod.meknt.MekNT;
import mc.mod.meknt.MekNTLang;
import mc.mod.meknt.reg.MekNTContainer;
import mc.mod.meknt.tile.msr.MSRCasing;
import mc.mod.meknt.tile.pwr.PWRCasing;
import mc.mod.meknt.tile.rbmk.RBMKCasing;

import java.util.function.BiConsumer;
import java.util.function.Function;
import java.util.function.IntFunction;
import mekanism.common.network.IMekanismPacket;
import mekanism.common.tile.base.TileEntityMekanism;
import mekanism.common.util.WorldUtils;
import net.minecraft.core.BlockPos;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.util.ByIdMap;
import net.minecraft.world.MenuProvider;
import net.minecraft.world.entity.player.Player;
import net.neoforged.neoforge.network.handling.IPayloadContext;
import org.jetbrains.annotations.Contract;
import org.jetbrains.annotations.NotNull;
import org.jetbrains.annotations.Nullable;

/**
 * Used for informing the server that a click happened in a GUI and the gui window needs to change
 */
public record PkgMekNTTBtnPush(CliMekNTTBtn buttonClicked, BlockPos pos) implements IMekanismPacket {

    public static final CustomPacketPayload.Type<PkgMekNTTBtnPush> TYPE = new CustomPacketPayload.Type<>(MekNT.res("tile_button"));
    @SuppressWarnings("null")
    public static final StreamCodec<ByteBuf, PkgMekNTTBtnPush> STREAM_CODEC = StreamCodec.composite(
          CliMekNTTBtn.STREAM_CODEC, PkgMekNTTBtnPush::buttonClicked,
          BlockPos.STREAM_CODEC, PkgMekNTTBtnPush::pos,
          PkgMekNTTBtnPush::new
    );

    @NotNull
    @Override
    public CustomPacketPayload.Type<PkgMekNTTBtnPush> type() {
        return TYPE;
    }

    @SuppressWarnings("null")
    @Override
    public void handle(IPayloadContext context) {
        Player player = context.player();
        //If we are on the server (the only time we should be receiving this packet), let forge handle switching the Gui
        TileEntityMekanism tile = WorldUtils.getTileEntity(TileEntityMekanism.class, player.level(), pos);
        MenuProvider provider = buttonClicked.getProvider(tile);
        if (provider != null) {
            player.openMenu(provider, buf -> {
                buf.writeBlockPos(pos);
                buttonClicked.encodeExtraData(buf, tile);
            });
        }
    }

    public enum CliMekNTTBtn {
        TAB_MAIN(tile -> {
            if (tile instanceof MSRCasing) {
                return MekNTContainer.MSR.getProvider(MekNTLang.MSR, tile);
            } else if (tile instanceof PWRCasing) {
                return MekNTContainer.PWR.getProvider(MekNTLang.PWR, tile);
            } else if (tile instanceof RBMKCasing) {
                return MekNTContainer.RBMK.getProvider(MekNTLang.PWR, tile);
            }
            return null;
        }, (buffer, tile) -> {
            tile.encodeExtraContainerData(buffer);
        }),
        TAB_STATS(tile -> {
            if (tile instanceof MSRCasing) {
                return MekNTContainer.MSR_STATS.getProvider(MekNTLang.MSR_STATS, tile);
            } else if (tile instanceof PWRCasing) {
                return MekNTContainer.PWR_STATS.getProvider(MekNTLang.PWR_STATS, tile);
            } else if (tile instanceof RBMKCasing) {
                return MekNTContainer.RBMK_STATS.getProvider(MekNTLang.PWR_STATS, tile);
            }
            return null;
        });

        @SuppressWarnings("null")
        public static final IntFunction<CliMekNTTBtn> BY_ID = ByIdMap.continuous(CliMekNTTBtn::ordinal, values(), ByIdMap.OutOfBoundsStrategy.WRAP);
        @SuppressWarnings("null")
        public static final StreamCodec<ByteBuf, CliMekNTTBtn> STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, CliMekNTTBtn::ordinal);

        private final Function<TileEntityMekanism, @Nullable MenuProvider> providerFromTile;
        @Nullable
        private final BiConsumer<RegistryFriendlyByteBuf, TileEntityMekanism> extraEncodingData;

        CliMekNTTBtn(Function<TileEntityMekanism, @Nullable MenuProvider> providerFromTile) {
            this(providerFromTile, null);
        }

        CliMekNTTBtn(Function<TileEntityMekanism, @Nullable MenuProvider> providerFromTile,
              @Nullable BiConsumer<RegistryFriendlyByteBuf, TileEntityMekanism> extraEncodingData) {
            this.providerFromTile = providerFromTile;
            this.extraEncodingData = extraEncodingData;
        }

        @Nullable
        @Contract("null -> null")
        public MenuProvider getProvider(@Nullable TileEntityMekanism tile) {
            return tile == null ? null : providerFromTile.apply(tile);
        }

        private void encodeExtraData(RegistryFriendlyByteBuf buffer, TileEntityMekanism tile) {
            if (extraEncodingData != null) {
                extraEncodingData.accept(buffer, tile);
            }
        }
    }
}
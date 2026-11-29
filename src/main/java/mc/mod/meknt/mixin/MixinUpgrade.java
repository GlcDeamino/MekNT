package mc.mod.meknt.mixin;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.function.Function;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.gen.Invoker;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.mojang.serialization.Codec;

import io.netty.buffer.ByteBuf;
import mekanism.api.Upgrade;
import mekanism.api.text.EnumColor;
import mekanism.api.text.ILangEntry;
import mc.mod.meknt.MekNTLang;
import mc.mod.meknt.consts.MekNTUpgrade;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.util.ByIdMap;
import net.minecraft.util.StringRepresentable;

@Mixin(value = Upgrade.class, remap = false)
public class MixinUpgrade {

    @Shadow
    @Final
    @Mutable
    private static Upgrade[] $VALUES;

    @Mutable
    @Shadow
    @Final
    public static Codec<Upgrade> CODEC;

    @Mutable
    @Shadow
    @Final
    public static StreamCodec<ByteBuf, Upgrade> STREAM_CODEC;

    @Mutable
    @Shadow
    @Final
    public static java.util.function.IntFunction<Upgrade> BY_ID;

    @Unique
    private static boolean mekNT$reinitDone;

    @Invoker("<init>")
    public static Upgrade mekNT$initInvoker(String internalName, int internalId, String name,
            ILangEntry langKey, ILangEntry descLangKey, int maxStack, EnumColor color) {
        throw new AssertionError();
    }

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void mekNT$addUpgrades(CallbackInfo ci) {
        if (mekNT$reinitDone) {
            return;
        }

        MekNTUpgrade.OVERLOAD = mekNT$addVariant(
            "MEKNT_OVERLOAD", 
            "overload",
            MekNTLang.UPGRADE_OVERLOAD,
            MekNTLang.DESC_UPGRADE_OVERLOAD,
            MekNTUpgrade.OVERLOAD_MAX, 
            EnumColor.DARK_RED
        );

        mekNT$reinitialize();
        mekNT$reinitDone = true;
    }

    @Unique
    private static Upgrade mekNT$addVariant(String internalName, String name,
            ILangEntry langKey, ILangEntry descLangKey, int maxStack, EnumColor color) {
        ArrayList<Upgrade> variants = new ArrayList<>(Arrays.asList($VALUES));
        Upgrade upgrade = mekNT$initInvoker(internalName,
                variants.getLast().ordinal() + 1,
                name,
                langKey,
                descLangKey,
                maxStack,
                color);
        variants.add(upgrade);
        $VALUES = variants.toArray(new Upgrade[0]);
        return upgrade;
    }

    @SuppressWarnings({ "deprecation", "null" })
    @Unique
    private static void mekNT$reinitialize() {
        Upgrade[] values = $VALUES;

        Function<String, Upgrade> nameLookup = StringRepresentable.createNameLookup(values, Function.identity());
        Function<String, Upgrade> remapper = it -> "gas".equals(it) ? Upgrade.CHEMICAL : nameLookup.apply(it);
        CODEC = new StringRepresentable.EnumCodec<>(values, remapper);

        BY_ID = ByIdMap.continuous(Upgrade::ordinal, values, ByIdMap.OutOfBoundsStrategy.CLAMP);
        STREAM_CODEC = ByteBufCodecs.idMapper(BY_ID, Upgrade::ordinal);

        try {
            Class<?> enumUtils = Class.forName("mekanism.common.util.EnumUtils");
            java.lang.reflect.Field f = enumUtils.getDeclaredField("UPGRADES");
            f.setAccessible(true);
            f.set(null, values);
        } catch (Exception ignored) {
        }
    }
}
package mc.mod.meknt.mixin;

import java.util.ArrayList;
import java.util.Arrays;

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

import mc.mod.meknt.consts.MekNTOre;
import mc.mod.meknt.consts.MekNTRes;
import mekanism.common.resource.IResource;
import mekanism.common.resource.ore.BaseOreConfig;
import mekanism.common.resource.ore.OreAnchor;
import mekanism.common.resource.ore.OreType;
import mekanism.common.world.height.HeightShape;
import net.minecraft.util.StringRepresentable;

@Mixin(value = OreType.class, remap = false)
public class MixinOreType {

    @Shadow
    @Final
    @Mutable
    private static OreType[] $VALUES;

    @Shadow
    @Mutable
    public static Codec<OreType> CODEC;

    @Invoker("<init>")
    public static OreType mekNT$initInvoker(String internalName, int internalId, IResource resource,
            BaseOreConfig... configs) {
        throw new AssertionError();
    }

    @Inject(method = "<clinit>", at = @At("TAIL"))
    private static void mekNT$addOreTypes(CallbackInfo ci) {
        OreType th = mekNT$addVariant("MEKNT_THORIUM", MekNTRes.THORIUM,
                new BaseOreConfig("small", 5, 0.0f, 3, HeightShape.TRAPEZOID,
                        OreAnchor.aboveBottom(0), OreAnchor.absolute(8)),
                new BaseOreConfig("buried", 8, 0.75f, 8, HeightShape.TRAPEZOID,
                        OreAnchor.aboveBottom(-24), OreAnchor.aboveBottom(56), 16));
        OreType ag = mekNT$addVariant("MEKNT_SILVER", MekNTRes.SILVER,
                new BaseOreConfig("small", 5, 0.0f, 3, HeightShape.TRAPEZOID,
                        OreAnchor.aboveBottom(0), OreAnchor.absolute(8)),
                new BaseOreConfig("buried", 8, 0.75f, 8, HeightShape.TRAPEZOID,
                        OreAnchor.aboveBottom(-24), OreAnchor.aboveBottom(56), 16));
        MekNTOre.THORIUM = th;
        MekNTOre.SILVER = ag;
        CODEC = StringRepresentable.fromEnum(OreType::values);
    }

    @Unique
    private static OreType mekNT$addVariant(String internalName, IResource resource, BaseOreConfig... configs) {
        ArrayList<OreType> variants = new ArrayList<>(Arrays.asList($VALUES));
        int nextId = 0;
        for (OreType t : variants) {
            if (t.ordinal() >= nextId) nextId = t.ordinal() + 1;
        }
        OreType ore = mekNT$initInvoker(internalName, nextId, resource, configs);
        variants.add(ore);
        $VALUES = variants.toArray(new OreType[0]);
        return ore;
    }
}
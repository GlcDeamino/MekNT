package mc.mod.meknt;

import javax.annotation.Nonnull;

import com.mojang.brigadier.arguments.FloatArgumentType;
import com.mojang.brigadier.context.CommandContext;

import mc.mod.meknt.event.NuclearExplosion;
import net.minecraft.commands.CommandSourceStack;
import net.minecraft.commands.Commands;
import net.minecraft.commands.arguments.coordinates.Vec3Argument;
import net.minecraft.network.chat.Component;
import net.minecraft.world.phys.Vec3;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.event.RegisterCommandsEvent;

@EventBusSubscriber(modid = MekNT.MODID)
public class MekNTCmd {

    @SuppressWarnings("null")
    @SubscribeEvent
    public static void onRegisterCommands(RegisterCommandsEvent event) {
        event.getDispatcher().register(
            Commands.literal("meknt")
                .requires(source -> source.hasPermission(4))
                .then(
                    Commands.literal("info")
                        .executes(MekNTCmd::info)
                )
                .then(
                    Commands.literal("nuke")
                        .then(
                            Commands.argument("pos", Vec3Argument.vec3())
                                .then(
                                    Commands.argument("power", FloatArgumentType.floatArg())
                                        .executes(MekNTCmd::nuke)
                                )
                        )
                )
        );
    }

    private static int info(CommandContext<CommandSourceStack> ctx) {
        ctx.getSource().sendSuccess(
            () -> Component.literal("MekNT 调试信息：模组已加载"),
            false
        );
        return 0;
    }

    private static int nuke(@Nonnull CommandContext<CommandSourceStack> ctx) {
        Vec3 pos = Vec3Argument.getVec3(ctx, "pos");
        float power = FloatArgumentType.getFloat(ctx, "power");

        NuclearExplosion ne = new NuclearExplosion(ctx.getSource().getLevel(), pos.x, pos.y, pos.z, power);

        ne.detonate();

        ctx.getSource().sendSuccess(
            () -> Component.literal("MekNT 调试信息：已在 (" + pos.x + ", " + pos.y + ", " + pos.z + ") 处生成大小为 " + power + " 的核爆"),
            false
        );
        return 0;
    }
}
package mc.mod.meknt.client;

import mc.mod.meknt.MekNT;
import mc.mod.meknt.holiday.HolidayManager;

import net.minecraft.client.Minecraft;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.neoforge.client.event.ClientTickEvent;


@EventBusSubscriber(modid = MekNT.MODID)
public class ClientTickHandler {
    private static final Minecraft minecraft = Minecraft.getInstance();
    
    @SubscribeEvent
    public static void onTick(ClientTickEvent.Pre event) {
        if (minecraft.level == null || minecraft.player == null) {
            return;
        }
        HolidayManager.notify(minecraft.player);
    }
}
package mc.mod.meknt.holiday;

import mc.mod.meknt.MekNT;
import mc.mod.meknt.MekNTLang;
import mekanism.api.text.EnumColor;
import net.minecraft.world.entity.player.Player;

public class indev extends Holiday {

    public static final indev INST = new indev();

    public static class dateprov implements KnownDate {
        @Override
        public boolean isToday(YearlyDate today) {
            return MekNT.INDEV;
        }
    }

    private indev() {
        super(new dateprov());
    }

    @Override 
    public HolidayMessage getMessage(Player player) {
        return new HolidayMessage(
            getThemedLines(15, EnumColor.YELLOW, EnumColor.BLACK),
            MekNTLang.INDEV_L1.translateColored(EnumColor.YELLOW, MekNTLang.MEKNT.translate(), MekNT.VERSION),
            MekNTLang.INDEV_L2.translateColored(EnumColor.YELLOW),
            MekNTLang.INDEV_L3.translateColored(EnumColor.YELLOW),
            MekNTLang.HOLIDAY_SIGNATURE.translateColored(EnumColor.DARK_GRAY)
        );
    }
    
}

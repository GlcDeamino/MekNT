package mc.mod.meknt.holiday;

import mc.mod.meknt.MekNTLang;
import mekanism.api.text.EnumColor;
import net.minecraft.world.entity.player.Player;

public class SpringFesitval extends Holiday {

    public static final SpringFesitval INST = new SpringFesitval();

    SpringFesitval() {
        super(new LunarHoliday(1, 1));
    }

    @Override 
    public HolidayMessage getMessage(Player player) {
        return new HolidayMessage(
            getThemedLines(15, EnumColor.RED),
            MekNTLang.SPRING_FESTIVAL_L1.translateColored(EnumColor.YELLOW),
            MekNTLang.SPRING_FESTIVAL_L2.translateColored(EnumColor.YELLOW),
            MekNTLang.SPRING_FESTIVAL_L3.translateColored(EnumColor.YELLOW),
            MekNTLang.HOLIDAY_SIGNATURE.translateColored(EnumColor.YELLOW)
        );
    }
    
}

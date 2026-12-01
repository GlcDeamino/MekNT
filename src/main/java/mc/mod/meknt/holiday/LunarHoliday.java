package mc.mod.meknt.holiday;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.Map;

public class LunarHoliday implements KnownDate {
    public record LunarSpec(int lunarMonth, int lunarDay, boolean leap) {
    }

    private final LunarSpec spec;
    private final Map<Integer, YearlyDate> cache = new HashMap<>();

    public LunarHoliday(int lunarMonth, int lunarDay) {
        this(lunarMonth, lunarDay, false);
    }

    public LunarHoliday(int lunarMonth, int lunarDay, boolean leap) {
        this.spec = new LunarSpec(lunarMonth, lunarDay, leap);
    }

    public YearlyDate getSolarDateForYear(int solarYear) {
        if (cache.containsKey(solarYear)) {
            return cache.get(solarYear);
        }
        LocalDate start = LocalDate.of(solarYear, 1, 1);
        LocalDate end = LocalDate.of(solarYear, 12, 31);
        LocalDate cursor = start;
        while (!cursor.isAfter(end)) {
            LunarInfo info = LunarSolarConverter.solarToLunar(
                    cursor.getYear(), cursor.getMonthValue(), cursor.getDayOfMonth());
            if (info != null
                    && info.lunarMonth == spec.lunarMonth()
                    && info.lunarDay == spec.lunarDay()
                    && info.isLeapMonth == spec.leap()) {
                YearlyDate result = new YearlyDate(cursor.getMonth(), cursor.getDayOfMonth());
                cache.put(solarYear, result);
                return result;
            }
            cursor = cursor.plusDays(1);
        }
        return null;
    }

    public boolean matches(LocalDate fullDate) {
        YearlyDate target = getSolarDateForYear(fullDate.getYear());
        if (target == null)
            return false;
        return target.equals(new YearlyDate(fullDate.getMonth(), fullDate.getDayOfMonth()));
    }

    @Override
    public boolean isToday(YearlyDate today) {
        LocalDate now = LocalDate.now(ZoneId.of("Asia/Shanghai"));
        int year = now.getYear();

        YearlyDate festivalSolar = getSolarDateForYear(year);
        if (festivalSolar == null) {
            return false;
        }

        return today.month() == festivalSolar.month()
                && today.day() == festivalSolar.day();
    }
}

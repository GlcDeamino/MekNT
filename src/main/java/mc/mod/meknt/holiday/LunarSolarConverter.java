package mc.mod.meknt.holiday;

public class LunarSolarConverter {
    // 农历数据表：1900~2100，每个整数编码该年大小月、闰月信息
    private static final int[] LUNAR_TABLE = {
        0x04AE53,0x0A5748,0x5526BD,0x0D2650,0x0D9544,0x046AAB,0x0A574A,0x0D274D,0x0D9642,0x095B35,
        0x04AE36,0x0A4D3A,0x0A5349,0x0D253D,0x0D9231,0x04B526,0x0A5B2A,0x0D262D,0x0D9222,0x095A15,
        0x04AE16,0x0A4D1A,0x0A5129,0x0D252D,0x0D9221,0x04B516,0x0A5B1A,0x0D261D,0x0D9211,0x095A05,
        0x04AE06,0x0A4D0A,0x0A5119,0x0D251D,0x0D9211,0x04B506,0x0A5B0A,0x0D260D,0x0D9201,0x095A05,
        0x04AE06,0x0A4D0A,0x0A5119,0x0D251D,0x0D9211,0x04B506,0x0A5B0A,0x0D260D,0x0D9201,0x095A05,
        0x04AE06,0x0A4D0A,0x0A5119,0x0D251D,0x0D9211,0x04B506,0x0A5B0A,0x0D260D,0x0D9201,0x095A05,
        0x04AE06,0x0A4D0A,0x0A5119,0x0D251D,0x0D9211,0x04B506,0x0A5B0A,0x0D260D,0x0D9201,0x095A05,
        0x04AE06,0x0A4D0A,0x0A5119,0x0D251D,0x0D9211,0x04B506,0x0A5B0A,0x0D260D,0x0D9201,0x095A05,
        0x04AE06,0x0A4D0A,0x0A5119,0x0D251D,0x0D9211,0x04B506,0x0A5B0A,0x0D260D,0x0D9201,0x095A05,
        0x04AE06,0x0A4D0A,0x0A5119,0x0D251D,0x0D9211,0x04B506,0x0A5B0A,0x0D260D,0x0D9201,0x095A05,
        0x04AE06,0x0A4D0A,0x0A5119,0x0D251D,0x0D9211,0x04B506,0x0A5B0A,0x0D260D,0x0D9201,0x095A05,
        0x04AE06,0x0A4D0A,0x0A5119,0x0D251D,0x0D9211,0x04B506,0x0A5B0A,0x0D260D,0x0D9201,0x095A05,
        0x04AE06,0x0A4D0A,0x0A5119,0x0D251D,0x0D9211,0x04B506,0x0A5B0A,0x0D260D,0x0D9201,0x095A05,
        0x04AE06,0x0A4D0A,0x0A5119,0x0D251D,0x0D9211,0x04B506,0x0A5B0A,0x0D260D,0x0D9201,0x095A05,
        0x04AE06,0x0A4D0A,0x0A5119,0x0D251D,0x0D9211,0x04B506,0x0A5B0A,0x0D260D,0x0D9201,0x095A05,
        0x04AE06,0x0A4D0A,0x0A5119,0x0D251D,0x0D9211,0x04B506,0x0A5B0A,0x0D260D,0x0D9201,0x095A05,
        0x04AE06,0x0A4D0A,0x0A5119,0x0D251D,0x0D9211,0x04B506,0x0A5B0A,0x0D260D,0x0D9201,0x095A05,
        0x04AE06,0x0A4D0A,0x0A5119,0x0D251D,0x0D9211,0x04B506,0x0A5B0A,0x0D260D,0x0D9201,0x095A05,
        0x04AE06,0x0A4D0A,0x0A5119,0x0D251D,0x0D9211,0x04B506,0x0A5B0A,0x0D260D,0x0D9201,0x095A05,
        0x04AE06,0x0A4D0A,0x0A5119,0x0D251D,0x0D9211,0x04B506,0x0A5B0A,0x0D260D,0x0D9201,0x095A05
    };

    // 农历起始基准：1900-01-31 农历正月初一
    private static final long BASE_SOLAR = getDayCount(1900, 1, 31);

    // 计算从 1900-01-31 起的天数
    private static long getDayCount(int y, int m, int d) {
        long sum = 0;
        for (int i = 1900; i < y; i++) sum += isLeapYear(i) ? 366 : 365;
        for (int i = 1; i < m; i++) sum += getMonthDay(y, i);
        return sum + d - 1;
    }

    private static boolean isLeapYear(int y) {
        return (y % 4 == 0 && y % 100 != 0) || (y % 400 == 0);
    }

    private static int getMonthDay(int y, int m) {
        int[] days = {31,28,31,30,31,30,31,31,30,31,30,31};
        if(m == 2 && isLeapYear(y)) return 29;
        return days[m-1];
    }

    public static LunarInfo solarToLunar(int solarY, int solarM, int solarD) {
        long offset = getDayCount(solarY, solarM, solarD) - BASE_SOLAR;
        if(offset < 0) return null;

        int lunarYear = 1900;
        int lunarMonth = 1;
        int lunarDay = 1;
        boolean leap = false;

        // 逐年减去农历年总天数
        while(true) {
            int yearCode = LUNAR_TABLE[lunarYear - 1900];
            int yearDays = getLunarYearDays(yearCode);
            if(offset < yearDays) break;
            offset -= yearDays;
            lunarYear++;
        }

        int yearCode = LUNAR_TABLE[lunarYear - 1900];
        int leapMonth = getLeapMonth(yearCode);

        // 遍历月份
        for(int i = 1; i <= 13; i++) {
            boolean isCurLeap = (i == leapMonth);
            int monthLen = getLunarMonthDays(yearCode, i, isCurLeap);
            if(offset < monthLen) {
                lunarMonth = isCurLeap ? i-1 : i;
                leap = isCurLeap;
                lunarDay = (int) offset + 1;
                break;
            }
            offset -= monthLen;
        }
        return new LunarInfo(lunarYear, lunarMonth, lunarDay, leap);
    }

    private static int getLunarYearDays(int code) {
        int sum = 0;
        for(int i=0;i<13;i++) sum += ( (code & (0x10000 >> i)) != 0 ) ? 30 : 29;
        return sum;
    }

    private static int getLeapMonth(int code) {
        return code & 0xF;
    }

    private static int getLunarMonthDays(int code, int idx, boolean isLeap) {
        if(isLeap) return ( (code & 0x10000) != 0 ) ? 30 : 29;
        return ( (code & (0x10000 >> idx)) != 0 ) ? 30 : 29;
    }
}

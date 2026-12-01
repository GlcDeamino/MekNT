package mc.mod.meknt.holiday;

public class LunarInfo {
    public final int lunarYear;
    public final int lunarMonth;
    public final int lunarDay;
    public final boolean isLeapMonth;

    public LunarInfo(int lunarYear, int lunarMonth, int lunarDay, boolean isLeapMonth) {
        this.lunarYear = lunarYear;
        this.lunarMonth = lunarMonth;
        this.lunarDay = lunarDay;
        this.isLeapMonth = isLeapMonth;
    }
}

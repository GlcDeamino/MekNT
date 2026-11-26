package mc.mod.meknt.holiday;

import java.time.LocalTime;
import java.time.temporal.ChronoUnit;
import java.util.HashMap;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Supplier;
import mekanism.common.config.MekanismConfig;
import mekanism.common.registration.impl.SoundEventRegistryObject;
import net.minecraft.core.Holder;
import net.minecraft.sounds.SoundEvent;
import net.minecraft.world.entity.player.Player;
import org.jetbrains.annotations.Nullable;

import mc.mod.meknt.MekNT;


// 我不清楚为什么这玩意关于日期的东西都是私有的，只能复制一个，除了复用已有设施提醒开发版本外也可以拿来做一些类似春节的节日
public final class HolidayManager {

    private HolidayManager() {
    }

    private static final ScheduledExecutorService timer = Executors.newSingleThreadScheduledExecutor(r -> {
        Thread t = new Thread(r, "HolidayManager Day Checker");
        t.setDaemon(true);
        return t;
    });

    private static final Set<Holiday> holidays = Set.of(
          indev.INST
    );
    private static final Map<Holder<SoundEvent>, Supplier<SoundEvent>> filterableSounds = new HashMap<>();

    private static boolean holidaysNotified = false;
    @Nullable
    private static IFilterableSoundHoliday soundHoliday;

    public static boolean areHolidaysEnabled() {
        return MekanismConfig.common.holidays.get();
    }

    public static void init() {
        timer.scheduleAtFixedRate(HolidayManager::updateToday,
              LocalTime.now().until(LocalTime.MIDNIGHT, ChronoUnit.MILLIS),
              TimeUnit.DAYS.toMillis(1),
              TimeUnit.MILLISECONDS);
        updateToday();
        //Figure out what sounds we need to wrap because they might be filterable
        for (Holiday holiday : holidays) {
            if (holiday instanceof IFilterableSoundHoliday filterableSoundHoliday) {
                for (Holder<SoundEvent> soundEvent : filterableSoundHoliday.getFilterableSounds().keySet()) {
                    filterableSounds.computeIfAbsent(soundEvent, sound -> () -> {
                        if (areHolidaysEnabled() && soundHoliday != null) {
                            return soundHoliday.getFilterableSounds().getOrDefault(sound, sound).value();
                        }
                        return sound.value();
                    });
                }
            }
        }
        MekNT.LOGGER.info("Initialized HolidayManager.");
    }

    private static void updateToday() {
        holidaysNotified = false;
        soundHoliday = null;
        YearlyDate date = YearlyDate.now();
        for (Holiday holiday : holidays) {
            if (holiday.updateIsToday(date)) {
                if (soundHoliday == null && holiday instanceof IFilterableSoundHoliday filterableSoundHoliday) {
                    soundHoliday = filterableSoundHoliday;
                }
            }
        }
    }

    /**
     * @apiNote Only call on the client side
     */
    public static void notify(Player player) {
        if (!holidaysNotified) {
            //Mark as notified even if messages are configured to off, so that we don't have to try notifying for the rest of the day
            holidaysNotified = true;
            for (Holiday holiday : holidays) {
                if (holiday.isToday() && !holiday.hasNotified()) {
                    if (areHolidaysEnabled() || holiday instanceof indev)
                        holiday.notify(player);
                }
            }
        }
    }

    public static Supplier<SoundEvent> filterSound(SoundEventRegistryObject<SoundEvent> sound) {
        return filterableSounds.getOrDefault(sound, sound);
    }

    interface IFilterableSoundHoliday {

        Map<Holder<SoundEvent>, Holder<SoundEvent>> getFilterableSounds();
    }
}
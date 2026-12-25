package net.occasions.occasion;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.occasions.platform.Services;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

@SuppressWarnings("UnusedReturnValue")
public class OccasionManager {
    private OccasionManager() {
    }

    private static OccasionsData getData(ServerLevel level) {
        return Services.PLATFORM.getOccasions(level.getServer().overworld());
    }

    private static void setData(ServerLevel level, OccasionsData data) {
        Services.PLATFORM.setOccasions(level.getServer().overworld(), data);
    }

    public static Optional<OccasionEntry> getPreviousEntry(Level level) {
        return Services.PLATFORM.getOccasions(level).previous();
    }

    private static Optional<OccasionEntry> getActiveEntry(ServerLevel level, OccasionsData data) {
        for (OccasionEntry entry : data.entries()) {
            if (entry.isActive(level.getGameTime())) {
                return Optional.of(entry);
            }
        }
        return Optional.empty();
    }

    public static boolean add(ServerLevel level, OccasionEntry entry) {
        OccasionsData data = getData(level);
        if (entry.duration() <= 0) return false;

        for (OccasionEntry listedEntry : data.entries()) {
            if (listedEntry.intersectsWith(entry)) return false;
        }
        List<OccasionEntry> entries = new ArrayList<>(data.entries());
        entries.add(entry);
        setData(level, new OccasionsData(List.copyOf(entries), data.previous()));
        return true;
    }

    public static boolean removeIf(ServerLevel level, Predicate<OccasionEntry> filter) {
        OccasionsData data = getData(level);
        List<OccasionEntry> entries = new ArrayList<>(data.entries());
        if (!entries.removeIf(filter)) return false;
        setData(level, new OccasionsData(List.copyOf(entries), data.previous()));
        return true;
    }

    public void clear(ServerLevel level) {
        setData(level, OccasionsData.EMPTY);
    }

    public static void tick(ServerLevel level) {
        OccasionsData data = getData(level);
        long time = level.getGameTime();
        Optional<OccasionEntry> activeEntry = getActiveEntry(level, data);
        Optional<OccasionEntry> previousEntry = data.previous();

        List<OccasionEntry> remainingEntries = new ArrayList<>();
        for (OccasionEntry entry : data.entries()) {
            if (time < entry.getEndTime()) {
                remainingEntries.add(entry);
            }
        }

        OccasionsData newData = new OccasionsData(remainingEntries, activeEntry);
        if (!data.equals(newData)) {
            setData(level, newData);
        }

        if (!previousEntry.equals(activeEntry)) {
            previousEntry.ifPresent(entry -> entry.onFinish(level));
            activeEntry.ifPresent(entry -> entry.onStart(level));
        }
        activeEntry.ifPresent(entry -> entry.onActiveTick(level));
    }
}

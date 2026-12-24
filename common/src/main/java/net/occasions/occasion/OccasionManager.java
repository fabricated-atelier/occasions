package net.occasions.occasion;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.datafix.DataFixTypes;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.SavedData;
import net.minecraft.world.level.saveddata.SavedDataType;
import net.occasions.OccasionsMain;
import org.jetbrains.annotations.Nullable;

import java.util.*;
import java.util.function.Predicate;

@SuppressWarnings("UnusedReturnValue")
public class OccasionManager extends SavedData {
    @Nullable
    private static OccasionManager instance = null;
    private final List<OccasionEntry> entries;
    @Nullable
    private OccasionEntry previousEntry;

    public static final Codec<OccasionManager> CODEC = RecordCodecBuilder.create(builder -> builder.group(
                    Codec.list(OccasionEntry.CODEC).fieldOf("entries").forGetter(o -> o.entries)
            ).apply(builder, OccasionManager::new)
    );
    public static final StreamCodec<RegistryFriendlyByteBuf, OccasionManager> STREAM_CODEC = StreamCodec.composite(
            OccasionEntry.STREAM_CODEC.apply(ByteBufCodecs.list()),
            occasionManager -> occasionManager.entries,
            OccasionManager::new
    );

    private static final SavedDataType<OccasionManager> SAVE_DATA_TYPE = new SavedDataType<>(
            OccasionsMain.identifierOf("occasions_manager"), OccasionManager::new, CODEC, DataFixTypes.LEVEL);

    private OccasionManager() {
        this.entries = new ArrayList<>();
        this.previousEntry = null;
    }

    private OccasionManager(Collection<OccasionEntry> entries) {
        this();
        this.entries.addAll(entries);
    }

    public static OccasionManager getOrCreate() {
        if (instance != null) return instance;
        instance = new OccasionManager();
        return instance;
    }

    public static OccasionManager readPersistentData(ServerLevel level) {
        return level.getDataStorage().computeIfAbsent(SAVE_DATA_TYPE);
    }

    public void setEntries(OccasionManager other) {
        if (this.entries.equals(other.entries)) return;
        this.entries.clear();
        this.entries.addAll(other.entries);
    }

    public Optional<OccasionEntry> getActiveEntry(Level level) {
        return this.getActiveEntry(level.getGameTime());
    }

    private Optional<OccasionEntry> getActiveEntry(long time) {
        for (OccasionEntry entry : this.entries) {
            if (entry.isActive(time)) return Optional.of(entry);
        }
        return Optional.empty();
    }

    public boolean add(OccasionEntry entry) {
        if (this.entries.contains(entry)) return false;
        for (OccasionEntry listedEntry : this.entries) {
            if (listedEntry.intersectsWith(entry)) return false;
        }
        this.entries.add(entry);
        this.setDirty();
        return true;
    }

    public boolean remove(OccasionEntry entry) {
        boolean removed = this.entries.remove(entry);
        if (removed) this.setDirty();
        return removed;
    }

    public boolean removeIf(Predicate<OccasionEntry> filter) {
        boolean removedAny = this.entries.removeIf(filter);
        if (removedAny) this.setDirty();
        return removedAny;
    }

    public void clear() {
        if (this.entries.isEmpty()) return;
        this.entries.clear();
        this.setDirty();
    }

    private void cleanUpPastOccasions(long time) {
        int oldSize = this.entries.size();
        this.removeIf(occasionEntry -> time > occasionEntry.getEndTime());
        if (oldSize != this.entries.size()) {
            this.setDirty();
        }
    }

    public void tick(Level level) {
        OccasionEntry currentEntry = getActiveEntry(level.getGameTime()).orElse(null);
        if (!Objects.equals(currentEntry, this.previousEntry)) {
            if (currentEntry == null) {
                this.previousEntry.onFinish(level);
            } else {
                currentEntry.onStart(level);
                if (this.previousEntry != null) {
                    this.previousEntry.onFinish(level);
                }
            }
            this.cleanUpPastOccasions(level.getGameTime());
        }
        if (currentEntry != null) {
            currentEntry.onActiveTick(level);
        }

        this.previousEntry = currentEntry;
    }
}

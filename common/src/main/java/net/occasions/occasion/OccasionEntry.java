package net.occasions.occasion;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.Level;

public class OccasionEntry {
    public static final Codec<OccasionEntry> CODEC = RecordCodecBuilder.create(builder -> builder.group(
                    OccasionType.CODEC.fieldOf("type").forGetter(occasionEntry -> Holder.direct(occasionEntry.getType())),
                    ExtraCodecs.POSITIVE_LONG.fieldOf("startTime").forGetter(o -> o.startTime),
                    Codec.LONG.fieldOf("duration").forGetter(o -> o.duration)
            ).apply(builder, OccasionEntry::new)
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, OccasionEntry> STREAM_CODEC = StreamCodec.composite(
            OccasionType.STREAM_CODEC, occasionEntry -> Holder.direct(occasionEntry.getType()),
            ByteBufCodecs.LONG, occasionEntry -> occasionEntry.startTime,
            ByteBufCodecs.LONG, occasionEntry -> occasionEntry.duration,
            OccasionEntry::new
    );

    private final OccasionType type;
    private long startTime;
    private long duration;
    private boolean previouslyActive;

    public OccasionEntry(OccasionType type) {
        this.type = type;
        this.startTime = 0;
        this.duration = -1;
        this.previouslyActive = false;
    }

    public OccasionEntry(Holder<OccasionType> typeHolder, long startTime, long duration) {
        this(typeHolder.value());
        this.startTime = startTime;
        this.duration = duration;
    }

    public OccasionEntry setStartTime(long time) {
        this.startTime = Math.max(time, 0);
        return this;
    }

    public OccasionEntry setDuration(long duration) {
        this.startTime = Math.max(duration, -1);
        return this;
    }

    public OccasionType getType() {
        return type;
    }

    public boolean isActive(long time) {
        return time >= this.startTime && time <= this.startTime + this.duration;
    }

    public void disable() {
        this.duration = -1;
    }

    public boolean isDisabled() {
        return this.duration <= -1;
    }

    public boolean intersectsWith(OccasionEntry other) {
        if (this.isDisabled() || other.isDisabled()) return false;
        long endTimeSelf = this.startTime + this.duration;
        long endTimeOther = other.startTime + other.duration;

        return this.startTime < endTimeOther && other.startTime < endTimeSelf;
    }

    public double getNormalizedProgress(long currentTime) {
        if (currentTime < this.startTime || currentTime > this.startTime + this.duration) return -1;
        long elapsedTime = Math.clamp(currentTime - this.startTime, 0, this.duration);
        return (double) elapsedTime / this.duration;
    }

    public void onStart(Level level) {
        this.getType().onStart(level, this);
    }

    public void onActiveTick(Level level) {
        this.getType().onActiveTick(level, this);
    }

    public void onFinish(Level level) {
        this.getType().onFinish(level, this);
    }

    public void onPlayerJoinedWhileActive(ServerPlayer player) {
        this.getType().onPlayerJoinedWorldWhileActive(player, this);
    }

    public void onPlayerLeftWhileActive(ServerPlayer player) {
        this.getType().onPlayerLeftWorldWhileActive(player, this);
    }

    public void tick(Level level) {
        boolean active = this.isActive(level.getGameTime());
        if (active != this.previouslyActive) {
            if (this.previouslyActive) this.onFinish(level);
            else this.onStart(level);
        }
        if (active) {
            this.onActiveTick(level);
        }
        this.previouslyActive = active;
    }

    //TODO: persistency
}

package net.occasions.occasion;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.Level;
import net.occasions.OccasionsMain;

public record OccasionEntry(Holder<OccasionType> type, long startTime, long duration) {
    public static final Codec<OccasionEntry> CODEC = RecordCodecBuilder.create(builder -> builder.group(
                    OccasionType.CODEC.fieldOf("type").forGetter(OccasionEntry::type),
                    Codec.LONG.fieldOf("startTime").forGetter(OccasionEntry::startTime),
                    Codec.LONG.fieldOf("duration").forGetter(OccasionEntry::duration)
            ).apply(builder, OccasionEntry::new)
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, OccasionEntry> STREAM_CODEC = StreamCodec.composite(
            OccasionType.STREAM_CODEC, OccasionEntry::type,
            ByteBufCodecs.LONG, OccasionEntry::startTime,
            ByteBufCodecs.LONG, OccasionEntry::duration,
            OccasionEntry::new
    );

    public static OccasionEntry of(Level level, OccasionType type, long startTime, long duration) {
        Holder<OccasionType> holder = level.registryAccess()
                .lookupOrThrow(OccasionsMain.OCCASIONS_REGISTRY_KEY)
                .wrapAsHolder(type);
        return new OccasionEntry(holder, startTime, duration);
    }

    public static OccasionEntry of(Level level, OccasionType type, long duration) {
        return of(level, type, level.getGameTime(), duration);
    }

    public OccasionType getType() {
        return type.value();
    }

    public long getEndTime() {
        return this.startTime + this.duration;
    }

    public boolean isActive(long time) {
        return time >= this.startTime && time <= this.startTime + this.duration;
    }

    public boolean intersectsWith(OccasionEntry other) {
        long endTimeSelf = this.startTime + this.duration;
        long endTimeOther = other.startTime + other.duration;

        return this.startTime < endTimeOther && other.startTime < endTimeSelf;
    }

    public double getNormalizedProgress(long currentTime) {
        if (this.duration == 0) return 0;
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

}

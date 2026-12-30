package net.occasions.occasion;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.Level;
import net.occasions.OccasionsMain;
import net.occasions.occasion.data.*;
import org.jetbrains.annotations.Nullable;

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

    public OccasionType getType() {
        return type.value();
    }

    public long getEndTime() {
        return this.startTime + this.duration;
    }

    public boolean isActive(long time) {
        return time >= this.startTime && time < this.getEndTime();
    }

    public boolean isActive(double time) {
        return time >= this.startTime && time < this.getEndTime();
    }

    public boolean intersectsWith(OccasionEntry other) {
        return this.startTime < other.getEndTime() && other.startTime < this.getEndTime();
    }

    @SuppressWarnings("unused")
    public double getNormalizedProgress(long time) {
        if (this.duration <= 1) return 1;
        return Math.clamp((time - this.startTime) / (this.duration - 1.0), 0, 1);
    }

    public double getNormalizedProgress(double time) {
        if (this.duration <= 1) return 1;
        return Math.clamp((time - this.startTime) / (this.duration - 1.0), 0, 1);
    }

    public void onStart(Level level) {
        this.getType().onStart(level, this);
    }

    public void onActiveTick(Level level) {
        this.getType().onActiveServerTick(level, this);
    }

    public void onFinish(Level level) {
        this.getType().onFinish(level, this);
    }

    @Nullable
    public FogSettings adjustFogSettings(Level level, FogSettings original, float partialTicks) {
        return this.getType().adjustFogSettings(level, this, original, partialTicks);
    }

    @Nullable
    public SkySettings adjustSkySettings(Level level, SkySettings original, float partialTicks) {
        return this.getType().adjustSkySettings(level, this, original, partialTicks);
    }

    @Nullable
    public CloudSettings adjustCloudSettings(Level level, CloudSettings original, float partialTicks) {
        return this.getType().adjustCloudSettings(level, this, original, partialTicks);
    }

    @Nullable
    public CloudHorizontalMovementSettings adjustCloudHorizontalMovementSettings(Level level, CloudHorizontalMovementSettings original, float partialTicks) {
        return this.getType().adjustCloudHorizontalMovementSettings(level, this, original, partialTicks);
    }

    @Nullable
    public CloudHorizontalMovementSettings adjustMoonRenderingSettings(Level level, MoonRenderingSettings original, float partialTicks) {
        return this.getType().adjustMoonRenderingSettings(level, this, original, partialTicks);
    }
}

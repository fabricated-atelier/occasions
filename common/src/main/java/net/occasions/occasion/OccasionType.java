package net.occasions.occasion;

import com.mojang.serialization.Codec;
import net.minecraft.core.Holder;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.Level;
import net.occasions.OccasionsMain;
import net.occasions.occasion.data.*;
import org.jetbrains.annotations.Nullable;

public abstract class OccasionType {
    public static final Codec<Holder<OccasionType>> CODEC =
            RegistryCodecs.holder(OccasionsMain.OCCASIONS_REGISTRY_KEY);
    public static final StreamCodec<RegistryFriendlyByteBuf, Holder<OccasionType>> STREAM_CODEC =
            ByteBufCodecs.holderRegistry(OccasionsMain.OCCASIONS_REGISTRY_KEY);

    public boolean is(Level level, TagKey<OccasionType> tag) {
        Registry<OccasionType> registry = level.registryAccess().lookupOrThrow(OccasionsMain.OCCASIONS_REGISTRY_KEY);
        return registry.getResourceKey(this)
                .flatMap(registry::get)
                .map(holder -> holder.is(tag))
                .orElse(false);
    }

    public abstract OccasionGrade getGrade();

    public boolean isAllowedIn(ServerLevel level) {
        return level.dimension().equals(ServerLevel.OVERWORLD);
    }

    public abstract int getDefaultDuration();

    public abstract int getArgbColor();

    protected static double getNormalizedIntensity(Level level, OccasionEntry entry, float partialTicks) {
        return getNormalizedIntensity(entry, level.getGameTime(), partialTicks);
    }

    protected static double getNormalizedIntensity(OccasionEntry entry, long gameTime, float partialTicks) {
        float fadeInTicks = 300;
        float fadeOutTicks = 120;
        double progress = entry.getNormalizedProgress(gameTime + partialTicks);
        double elapsed = progress * entry.duration();
        double remaining = entry.duration() - elapsed;

        float intensity = (float) Math.min(elapsed / fadeInTicks, remaining / fadeOutTicks);
        return Math.clamp(intensity, 0, 1);
    }

    public abstract void onStart(Level level, OccasionEntry entry);

    public abstract void onActiveServerTick(Level level, OccasionEntry entry);

    public abstract void onFinish(Level level, OccasionEntry entry);

    @Nullable
    public FogSettings adjustFogSettings(Level level, OccasionEntry entry, FogSettings original, float partialTicks) {
        return null;
    }

    @Nullable
    public SkySettings adjustSkySettings(Level level, OccasionEntry entry, SkySettings original, float partialTicks) {
        return null;
    }

    @Nullable
    public CloudSettings adjustCloudSettings(Level level, OccasionEntry entry, CloudSettings original, float partialTicks) {
        return null;
    }

    @Nullable
    public CloudHorizontalMovementSettings adjustCloudHorizontalMovementSettings(Level level, OccasionEntry entry, CloudHorizontalMovementSettings original, float partialTicks) {
        return null;
    }

    @Nullable
    public CloudHorizontalMovementSettings adjustMoonRenderingSettings(Level level, OccasionEntry entry, MoonRenderingSettings original, float partialTicks) {
        return null;
    }
}

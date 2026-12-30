package net.occasions.occasion.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.occasions.util.OccasionsCodecUtil;
import org.joml.Vector4f;
import org.joml.Vector4fc;

public record FogSettings(float environmentalStart, float renderDistanceStart, float environmentalEnd,
                          float renderDistanceEnd, Vector4fc color) {
    public static final Codec<FogSettings> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.FLOAT.fieldOf("environmentalStart").forGetter(FogSettings::environmentalStart),
            Codec.FLOAT.fieldOf("renderDistanceStart").forGetter(FogSettings::renderDistanceStart),
            Codec.FLOAT.fieldOf("environmentalEnd").forGetter(FogSettings::environmentalEnd),
            Codec.FLOAT.fieldOf("renderDistanceEnd").forGetter(FogSettings::renderDistanceEnd),
            OccasionsCodecUtil.CODEC_VECTOR4FC.fieldOf("color").forGetter(FogSettings::color)
    ).apply(instance, FogSettings::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, FogSettings> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.FLOAT, FogSettings::environmentalStart,
            ByteBufCodecs.FLOAT, FogSettings::renderDistanceStart,
            ByteBufCodecs.FLOAT, FogSettings::environmentalEnd,
            ByteBufCodecs.FLOAT, FogSettings::renderDistanceEnd,
            OccasionsCodecUtil.STREAM_CODEC_VECTOR4FC, FogSettings::color,
            FogSettings::new
    );

    public static FogSettings environmental(float start, float end, Vector4f color, FogSettings original) {
        return new FogSettings(start, original.renderDistanceStart, end, original.renderDistanceEnd(), color);
    }
}

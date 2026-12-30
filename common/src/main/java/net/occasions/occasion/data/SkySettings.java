package net.occasions.occasion.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.level.dimension.DimensionType;
import net.occasions.util.OccasionsCodecUtil;
import org.joml.Vector3fc;
import org.joml.Vector4fc;

public record SkySettings(DimensionType.Skybox skybox, float sunAngle, float moonAngle, float starAngle,
                          float rainBrightness, float starBrightness,
                          Vector4fc sunriseAndSunsetColor, Vector3fc skyColor, boolean renderDarkDisc) {
    public static final Codec<SkySettings> CODEC = RecordCodecBuilder.create(instance -> instance.group(
                    DimensionType.Skybox.CODEC.fieldOf("skybox").forGetter(SkySettings::skybox),
                    Codec.FLOAT.fieldOf("sunAngle").forGetter(SkySettings::sunAngle),
                    Codec.FLOAT.fieldOf("moonAngle").forGetter(SkySettings::moonAngle),
                    Codec.FLOAT.fieldOf("starAngle").forGetter(SkySettings::starAngle),
                    Codec.FLOAT.fieldOf("rainBrightness").forGetter(SkySettings::rainBrightness),
                    Codec.FLOAT.fieldOf("starBrightness").forGetter(SkySettings::starBrightness),
                    OccasionsCodecUtil.CODEC_VECTOR4FC.fieldOf("sunriseAndSunsetColor").forGetter(SkySettings::sunriseAndSunsetColor),
                    OccasionsCodecUtil.CODEC_VECTOR3FC.fieldOf("skyColor").forGetter(SkySettings::skyColor),
                    Codec.BOOL.fieldOf("renderDarkDisk").forGetter(SkySettings::renderDarkDisc)
            ).apply(instance, SkySettings::new)
    );

    public static final StreamCodec<RegistryFriendlyByteBuf, SkySettings> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.idMapper(value -> DimensionType.Skybox.values()[value], DimensionType.Skybox::ordinal), SkySettings::skybox,
            ByteBufCodecs.FLOAT, SkySettings::sunAngle,
            ByteBufCodecs.FLOAT, SkySettings::moonAngle,
            ByteBufCodecs.FLOAT, SkySettings::starAngle,
            ByteBufCodecs.FLOAT, SkySettings::rainBrightness,
            ByteBufCodecs.FLOAT, SkySettings::starBrightness,
            OccasionsCodecUtil.STREAM_CODEC_VECTOR4FC, SkySettings::sunriseAndSunsetColor,
            OccasionsCodecUtil.STREAM_CODEC_VECTOR3FC, SkySettings::skyColor,
            ByteBufCodecs.BOOL, SkySettings::renderDarkDisc,
            SkySettings::new
    );
}

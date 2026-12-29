package net.occasions.occasion.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record CloudSettings(int cloudColor, float cloudHeight) {
    public static final Codec<CloudSettings> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.INT.fieldOf("cloudColor").forGetter(CloudSettings::cloudColor),
            Codec.FLOAT.fieldOf("cloudHeight").forGetter(CloudSettings::cloudHeight)
    ).apply(instance, CloudSettings::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, CloudSettings> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.VAR_INT, CloudSettings::cloudColor,
            ByteBufCodecs.FLOAT, CloudSettings::cloudHeight,
            CloudSettings::new
    );
}

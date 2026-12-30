package net.occasions.occasion.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;

public record CloudHorizontalMovementSettings(double x, double z) {
    public static final Codec<CloudHorizontalMovementSettings> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.DOUBLE.fieldOf("x").forGetter(CloudHorizontalMovementSettings::x),
            Codec.DOUBLE.fieldOf("z").forGetter(CloudHorizontalMovementSettings::z)
    ).apply(instance, CloudHorizontalMovementSettings::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, CloudHorizontalMovementSettings> STREAM_CODEC = StreamCodec.composite(
            ByteBufCodecs.DOUBLE, CloudHorizontalMovementSettings::x,
            ByteBufCodecs.DOUBLE, CloudHorizontalMovementSettings::z,
            CloudHorizontalMovementSettings::new
    );
}

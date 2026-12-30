package net.occasions.occasion.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;

public record MoonRenderingSettings(Identifier path) {
    public static final Codec<MoonRenderingSettings> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Identifier.CODEC.fieldOf("path").forGetter(MoonRenderingSettings::path)
    ).apply(instance, MoonRenderingSettings::new));

    public static final StreamCodec<RegistryFriendlyByteBuf, MoonRenderingSettings> STREAM_CODEC = StreamCodec.composite(
            Identifier.STREAM_CODEC, MoonRenderingSettings::path,
            MoonRenderingSettings::new
    );
}

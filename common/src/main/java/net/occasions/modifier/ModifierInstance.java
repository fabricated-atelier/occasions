package net.occasions.modifier;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import io.netty.buffer.ByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs;

public record ModifierInstance(Identifier id, int level) {

    public static final Codec<ModifierInstance> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Identifier.CODEC.fieldOf("id").forGetter(ModifierInstance::id),
            ExtraCodecs.POSITIVE_INT.fieldOf("level").forGetter(ModifierInstance::level)
    ).apply(instance, ModifierInstance::new));

    public static final StreamCodec<ByteBuf, ModifierInstance> STREAM_CODEC = StreamCodec.composite(
            Identifier.STREAM_CODEC, ModifierInstance::id,
            ByteBufCodecs.VAR_INT, ModifierInstance::level,
            ModifierInstance::new
    );
}

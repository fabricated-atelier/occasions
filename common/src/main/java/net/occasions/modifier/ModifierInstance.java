package net.occasions.modifier;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ExtraCodecs;

public record ModifierInstance(Identifier id, int level) {

    public static final Codec<ModifierInstance> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Identifier.CODEC.fieldOf("id").forGetter(ModifierInstance::id),
            ExtraCodecs.POSITIVE_INT.fieldOf("level").forGetter(ModifierInstance::level)
    ).apply(instance, ModifierInstance::new));
}

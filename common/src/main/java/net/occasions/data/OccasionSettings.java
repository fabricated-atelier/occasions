package net.occasions.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.Optional;

public record OccasionSettings(Optional<Float> modifierChance) {

    public static final Codec<OccasionSettings> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.floatRange(0.0F, 1.0F).optionalFieldOf("modifier_chance").forGetter(OccasionSettings::modifierChance)
    ).apply(instance, OccasionSettings::new));
}

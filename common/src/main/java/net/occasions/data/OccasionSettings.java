package net.occasions.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;

import java.util.Optional;

public record OccasionSettings(Optional<Float> modifierChance, Optional<Float> cropGrowth, Optional<Float> experience, Optional<Float> maxBiomeTemperature, Optional<Float> lightning) {

    public static final Codec<OccasionSettings> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            Codec.floatRange(0.0F, 1.0F).optionalFieldOf("modifier_chance").forGetter(OccasionSettings::modifierChance),
            Codec.floatRange(0.0F, 64.0F).optionalFieldOf("crop_growth").forGetter(OccasionSettings::cropGrowth),
            Codec.floatRange(0.0F, 64.0F).optionalFieldOf("experience").forGetter(OccasionSettings::experience),
            Codec.FLOAT.optionalFieldOf("max_biome_temperature").forGetter(OccasionSettings::maxBiomeTemperature),
            Codec.floatRange(0.0F, 1000.0F).optionalFieldOf("lightning").forGetter(OccasionSettings::lightning)
    ).apply(instance, OccasionSettings::new));
}

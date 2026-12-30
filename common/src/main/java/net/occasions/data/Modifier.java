package net.occasions.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.storage.loot.LootTable;
import net.occasions.OccasionsMain;
import net.occasions.occasion.OccasionType;

import java.util.List;
import java.util.Optional;

public record Modifier(HolderSet<EntityType<?>> entities, int maxLevel, LevelBasedValue levelWeight, int weight, Optional<HolderSet<OccasionType>> occasions, List<ResourceKey<Level>> dimensions, int color, List<ModifierAttribute> attributes,
                       ModifierEffects effects, LevelBasedValue experience, Optional<ResourceKey<LootTable>> lootTable) {

    public static final Codec<Modifier> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            RegistryCodecs.holderSet(Registries.ENTITY_TYPE).fieldOf("entities").forGetter(Modifier::entities),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("max_level", 1).forGetter(Modifier::maxLevel),
            LevelBasedValue.CODEC.optionalFieldOf("level_weight", LevelBasedValue.constant(1.0F)).forGetter(Modifier::levelWeight),
            ExtraCodecs.NON_NEGATIVE_INT.fieldOf("weight").forGetter(Modifier::weight),
            RegistryCodecs.holderSet(OccasionsMain.OCCASIONS_REGISTRY_KEY).optionalFieldOf("occasions").forGetter(Modifier::occasions),
            ExtraCodecs.compactListCodec(Level.RESOURCE_KEY_CODEC).optionalFieldOf("dimensions", List.of()).forGetter(Modifier::dimensions),
            ExtraCodecs.STRING_RGB_COLOR.optionalFieldOf("color", 0xFFFFFF).forGetter(Modifier::color),
            ModifierAttribute.CODEC.listOf().optionalFieldOf("attributes", List.of()).forGetter(Modifier::attributes),
            ModifierEffects.CODEC.optionalFieldOf("effects", ModifierEffects.EMPTY).forGetter(Modifier::effects),
            LevelBasedValue.CODEC.optionalFieldOf("experience", LevelBasedValue.constant(0.0F)).forGetter(Modifier::experience),
            LootTable.KEY_CODEC.optionalFieldOf("loot_table").forGetter(Modifier::lootTable)).apply(instance, Modifier::new));

    public boolean canApplyTo(EntityType<?> type, ResourceKey<Level> dimension, Optional<Holder<OccasionType>> occasion) {
        return this.weight > 0 && this.supports(type) && this.canAppear(dimension, occasion);
    }

    public boolean canAppear(ResourceKey<Level> dimension, Optional<Holder<OccasionType>> occasion) {
        return this.canAppearIn(dimension) && this.canAppearDuring(occasion);
    }

    public boolean canAppearIn(ResourceKey<Level> dimension) {
        return this.dimensions.isEmpty() || this.dimensions.contains(dimension);
    }

    public boolean canAppearDuring(Optional<Holder<OccasionType>> occasion) {
        return this.occasions.isEmpty() || occasion.filter(this.occasions.get()::contains).isPresent();
    }

    public boolean supports(EntityType<?> type) {
        return this.entities.contains(BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(type));
    }

    // Start at lvl 1
    public int rollLevel(RandomSource random) {
        float totalWeight = 0.0F;
        for (int level = 1; level <= this.maxLevel; level++) {
            totalWeight += this.weightOfLevel(level);
        }
        if (totalWeight <= 0.0F) {
            return 1;
        }
        float roll = random.nextFloat() * totalWeight;
        int highestLevel = 1;
        for (int level = 1; level <= this.maxLevel; level++) {
            float levelWeight = this.weightOfLevel(level);
            if (levelWeight <= 0.0F) {
                continue;
            }
            highestLevel = level;
            roll -= levelWeight;
            if (roll < 0.0F) {
                return level;
            }
        }
        return highestLevel;
    }

    private float weightOfLevel(int level) {
        float value = this.levelWeight.calculate(level);
        return Float.isFinite(value) ? Math.max(value, 0.0F) : 0.0F;
    }
}

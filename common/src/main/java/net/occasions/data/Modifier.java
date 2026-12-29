package net.occasions.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.resources.ResourceKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.storage.loot.LootTable;

import java.util.List;
import java.util.Optional;

public record Modifier(HolderSet<EntityType<?>> entities, int maxLevel, int weight, int color, List<ModifierAttribute> attributes, ModifierEffects effects,
                       Optional<ResourceKey<LootTable>> lootTable) {

    public static final Codec<Modifier> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            RegistryCodecs.holderSet(Registries.ENTITY_TYPE).fieldOf("entities").forGetter(Modifier::entities),
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("max_level", 1).forGetter(Modifier::maxLevel),
            ExtraCodecs.NON_NEGATIVE_INT.fieldOf("weight").forGetter(Modifier::weight),
            ExtraCodecs.STRING_RGB_COLOR.optionalFieldOf("color", 0xFFFFFF).forGetter(Modifier::color),
            ModifierAttribute.CODEC.listOf().optionalFieldOf("attributes", List.of()).forGetter(Modifier::attributes),
            ModifierEffects.CODEC.optionalFieldOf("effects", ModifierEffects.EMPTY).forGetter(Modifier::effects),
            LootTable.KEY_CODEC.optionalFieldOf("loot_table").forGetter(Modifier::lootTable)).apply(instance, Modifier::new));

    public boolean canApplyTo(EntityType<?> type) {
        return this.weight > 0 && this.supports(type);
    }

    public boolean supports(EntityType<?> type) {
        return this.entities.contains(BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(type));
    }

    // Start at lvl 1
    public int rollLevel(RandomSource random) {
        return 1 + random.nextInt(this.maxLevel);
    }
}

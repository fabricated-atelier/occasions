package net.occasions.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.Optional;

public record TickEffect(int interval, EnchantmentEntityEffect effect, Optional<Holder<LootItemCondition>> requirements) {

    public static final Codec<TickEffect> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ExtraCodecs.POSITIVE_INT.optionalFieldOf("interval", 20).forGetter(TickEffect::interval),
            EnchantmentEntityEffect.CODEC.fieldOf("effect").forGetter(TickEffect::effect),
            LootItemCondition.CODEC.optionalFieldOf("requirements").forGetter(TickEffect::requirements)).apply(instance, TickEffect::new));
}

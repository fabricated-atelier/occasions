package net.occasions.data;

import com.mojang.serialization.Codec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.level.storage.loot.predicates.LootItemCondition;

import java.util.Optional;

public record ModifierEffect(ModifierTarget affected, EnchantmentEntityEffect effect, Optional<Holder<LootItemCondition>> requirements) {

    public static final Codec<ModifierEffect> CODEC = RecordCodecBuilder.create(instance -> instance.group(
            ModifierTarget.CODEC.optionalFieldOf("affected", ModifierTarget.SELF).forGetter(ModifierEffect::affected),
            EnchantmentEntityEffect.CODEC.fieldOf("effect").forGetter(ModifierEffect::effect),
            LootItemCondition.CODEC.optionalFieldOf("requirements").forGetter(ModifierEffect::requirements)).apply(instance, ModifierEffect::new));
}

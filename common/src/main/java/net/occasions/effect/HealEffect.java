package net.occasions.effect;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;

public record HealEffect(LevelBasedValue amount) implements EnchantmentEntityEffect {

    public static final MapCodec<HealEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            LevelBasedValue.CODEC.fieldOf("amount").forGetter(HealEffect::amount)).apply(instance, HealEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        float amount = this.amount.calculate(enchantmentLevel);
        if (amount > 0.0F && entity instanceof LivingEntity living && living.isAlive()) {
            living.heal(amount);
        }
    }

    @Override
    public MapCodec<HealEffect> codec() {
        return CODEC;
    }
}

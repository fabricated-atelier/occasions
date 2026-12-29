package net.occasions.effect;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.effects.ApplyMobEffect;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;

public record ApplyStatusEffect(ApplyMobEffect values, boolean showParticles) implements EnchantmentEntityEffect {

    public static final MapCodec<ApplyStatusEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            ApplyMobEffect.CODEC.forGetter(ApplyStatusEffect::values),
            Codec.BOOL.optionalFieldOf("show_particles", true).forGetter(ApplyStatusEffect::showParticles)).apply(instance, ApplyStatusEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        if (!(entity instanceof LivingEntity living)) {
            return;
        }
        RandomSource random = living.getRandom();
        this.values.toApply().getRandomElement(random).ifPresent(effect -> {
            float seconds = Mth.randomBetween(random, this.values.minDuration().calculate(enchantmentLevel), this.values.maxDuration().calculate(enchantmentLevel));
            float amplifier = Mth.randomBetween(random, this.values.minAmplifier().calculate(enchantmentLevel), this.values.maxAmplifier().calculate(enchantmentLevel));
            living.addEffect(new MobEffectInstance(effect, Math.round(seconds * 20.0F), Math.max(0, Math.round(amplifier)), false, this.showParticles, true));
        });
    }

    @Override
    public MapCodec<ApplyStatusEffect> codec() {
        return CODEC;
    }
}

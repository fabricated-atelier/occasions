package net.occasions.effect;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

public record AuraEffect(LevelBasedValue radius, AuraTargets targets, EnchantmentEntityEffect effect) implements EnchantmentEntityEffect {

    public static final MapCodec<AuraEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            LevelBasedValue.CODEC.fieldOf("radius").forGetter(AuraEffect::radius),
            AuraTargets.CODEC.optionalFieldOf("targets", AuraTargets.PLAYERS).forGetter(AuraEffect::targets),
            EnchantmentEntityEffect.CODEC.fieldOf("effect").forGetter(AuraEffect::effect)).apply(instance, AuraEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        double radius = this.radius.calculate(enchantmentLevel);
        if (radius <= 0.0) {
            return;
        }
        AABB area = AABB.ofSize(origin, radius * 2.0, radius * 2.0, radius * 2.0);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area, target -> target != entity && target.isAlive() && this.targets.test(target) && target.distanceToSqr(origin) <= (radius * radius))) {
            this.effect.apply(level, enchantmentLevel, item, target, target.position());
        }
    }

    @Override
    public MapCodec<AuraEffect> codec() {
        return CODEC;
    }
}

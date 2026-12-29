package net.occasions.effect;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.HolderSet;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.registries.codec.RegistryCodecs;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

public record AuraEffect(LevelBasedValue radius, Optional<AuraTargets> targets, Optional<HolderSet<EntityType<?>>> entities, boolean includeSelf, boolean lineOfSight, EnchantmentEntityEffect effect) implements EnchantmentEntityEffect {

    public static final MapCodec<AuraEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            LevelBasedValue.CODEC.fieldOf("radius").forGetter(AuraEffect::radius),
            AuraTargets.CODEC.optionalFieldOf("targets").forGetter(AuraEffect::targets),
            RegistryCodecs.holderSet(Registries.ENTITY_TYPE).optionalFieldOf("entities").forGetter(AuraEffect::entities),
            Codec.BOOL.optionalFieldOf("include_self", false).forGetter(AuraEffect::includeSelf),
            Codec.BOOL.optionalFieldOf("line_of_sight", false).forGetter(AuraEffect::lineOfSight),
            EnchantmentEntityEffect.CODEC.fieldOf("effect").forGetter(AuraEffect::effect)).apply(instance, AuraEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        double radius = this.radius.calculate(enchantmentLevel);
        if (radius <= 0.0) {
            return;
        }
        AABB area = AABB.ofSize(origin, radius * 2.0, radius * 2.0, radius * 2.0);
        for (LivingEntity target : level.getEntitiesOfClass(LivingEntity.class, area, target -> target.isAlive() && target.distanceToSqr(origin) <= (radius * radius) && this.canAffect(target, entity, item.owner()))) {
            this.effect.apply(level, enchantmentLevel, item, target, target.position());
        }
    }

    private boolean canAffect(LivingEntity target, Entity center, LivingEntity owner) {
        if (target == owner) {
            return this.includeSelf;
        }
        if (target == center) {
            return false;
        }
        if (this.entities.isPresent() && !this.entities.get().contains(BuiltInRegistries.ENTITY_TYPE.wrapAsHolder(target.getType()))) {
            return false;
        }
        if (!this.targets.orElse(this.entities.isPresent() ? AuraTargets.LIVING : AuraTargets.PLAYERS).test(target)) {
            return false;
        }
        return !this.lineOfSight || target.hasLineOfSight(center);
    }

    @Override
    public MapCodec<AuraEffect> codec() {
        return CODEC;
    }
}

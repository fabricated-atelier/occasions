package net.occasions.effect;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;

public record DrainExperienceEffect(LevelBasedValue amount) implements EnchantmentEntityEffect {

    public static final MapCodec<DrainExperienceEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            LevelBasedValue.CODEC.fieldOf("amount").forGetter(DrainExperienceEffect::amount)).apply(instance, DrainExperienceEffect::new));

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        int amount = Math.round(this.amount.calculate(enchantmentLevel));
        if (amount > 0 && entity instanceof Player player) {
            player.giveExperiencePoints(-amount);
        }
    }

    @Override
    public MapCodec<DrainExperienceEffect> codec() {
        return CODEC;
    }
}

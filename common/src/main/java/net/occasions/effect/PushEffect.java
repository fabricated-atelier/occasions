package net.occasions.effect;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.network.protocol.game.ClientboundSetEntityMotionPacket;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.phys.Vec3;

public record PushEffect(LevelBasedValue horizontal, LevelBasedValue vertical) implements EnchantmentEntityEffect {

    public static final MapCodec<PushEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            LevelBasedValue.CODEC.optionalFieldOf("horizontal", LevelBasedValue.constant(0.0F)).forGetter(PushEffect::horizontal),
            LevelBasedValue.CODEC.optionalFieldOf("vertical", LevelBasedValue.constant(0.0F)).forGetter(PushEffect::vertical)).apply(instance, PushEffect::new));

    private static final int GRACE_TICKS = 10;
    private static final double PULL_LIMIT = 0.25;

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        if (entity.isSpectator() || entity instanceof Player player && player.getAbilities().flying) {
            return;
        }
        Vec3 push = new Vec3(0.0, this.vertical.calculate(enchantmentLevel), 0.0);
        LivingEntity owner = item.owner();
        if (owner != null && owner != entity) {
            Vec3 offset = entity.position().subtract(owner.position()).horizontal();
            double strength = Math.max(this.horizontal.calculate(enchantmentLevel), -offset.length() * PULL_LIMIT);
            push = push.add(offset.normalize().scale(strength));
        }
        entity.addDeltaMovement(push);
        if (entity instanceof ServerPlayer player) {
            player.connection.send(new ClientboundSetEntityMotionPacket(player));
            player.syncVelocity = false;
        } else {
            entity.syncVelocity = true;
        }
        if (entity instanceof LivingEntity living) {
            living.applyPostImpulseGraceTime(GRACE_TICKS);
        }
    }

    @Override
    public MapCodec<PushEffect> codec() {
        return CODEC;
    }
}

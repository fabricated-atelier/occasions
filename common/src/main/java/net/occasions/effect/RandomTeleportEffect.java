package net.occasions.effect;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.tags.BlockTags;
import net.minecraft.util.Mth;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.LevelBasedValue;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.level.gameevent.GameEvent;
import net.minecraft.world.phys.Vec3;

public record RandomTeleportEffect(LevelBasedValue radius) implements EnchantmentEntityEffect {

    public static final MapCodec<RandomTeleportEffect> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
            LevelBasedValue.CODEC.fieldOf("radius").forGetter(RandomTeleportEffect::radius)).apply(instance, RandomTeleportEffect::new));

    private static final int ATTEMPTS = 16;

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        double range = this.radius.calculate(enchantmentLevel);
        if (range <= 0.0 || !(entity instanceof LivingEntity living) || !living.isAlive() || living.isPassenger()) {
            return;
        }
        RandomSource random = living.getRandom();
        Vec3 start = living.position();
        for (int attempt = 0; attempt < ATTEMPTS; attempt++) {
            double x = start.x + Mth.nextDouble(random, -range, range);
            double y = Mth.clamp(Math.floor(start.y + Mth.nextDouble(random, -range, range)), level.getMinY(), level.getMinY() + level.getLogicalHeight() - 1);
            double z = start.z + Mth.nextDouble(random, -range, range);
            if (hasGround(level, BlockPos.containing(x, y, z), Mth.floor(start.y - range)) && living.randomTeleport(x, y, z, true, BlockTags.CONSUMABLE_DOES_NOT_TELEPORT_TO)) {
                living.resetFallDistance();
                level.gameEvent(GameEvent.TELEPORT, start, GameEvent.Context.of(living));
                level.playSound(null, living.getX(), living.getY(), living.getZ(), SoundEvents.ENDERMAN_TELEPORT, living.getSoundSource(), 1.0F, 1.0F);
                return;
            }
        }
    }

    private static boolean hasGround(ServerLevel level, BlockPos start, int minY) {
        BlockPos.MutableBlockPos pos = start.mutable();
        while (pos.getY() > minY) {
            pos.move(Direction.DOWN);
            if (level.getBlockState(pos).is(BlockTags.ENTITIES_CAN_TELEPORT_TO)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public MapCodec<RandomTeleportEffect> codec() {
        return CODEC;
    }
}

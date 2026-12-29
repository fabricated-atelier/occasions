package net.occasions.effect;

import com.mojang.serialization.MapCodec;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.item.enchantment.EnchantedItemInUse;
import net.minecraft.world.item.enchantment.effects.EnchantmentEntityEffect;
import net.minecraft.world.level.pathfinder.PathType;
import net.minecraft.world.level.pathfinder.WalkNodeEvaluator;
import net.minecraft.world.phys.Vec3;

import java.util.Optional;

public record SwapEffect() implements EnchantmentEntityEffect {

    public static final MapCodec<SwapEffect> CODEC = MapCodec.unit(SwapEffect::new);

    private static final int MAX_DROP = 4;

    @Override
    public void apply(ServerLevel level, int enchantmentLevel, EnchantedItemInUse item, Entity entity, Vec3 origin) {
        if (!(item.owner() instanceof Mob owner) || owner == entity || !canMove(owner) || !canMove(entity)) {
            return;
        }
        Vec3 ownerTarget = entity.position();
        Optional<Vec3> entityTarget = findSafeGround(owner);
        if (entityTarget.isEmpty() || !fits(level, entity, entityTarget.get()) || !fits(level, owner, ownerTarget)) {
            return;
        }
        move(level, owner, ownerTarget);
        move(level, entity, entityTarget.get());
    }

    private static boolean canMove(Entity entity) {
        return entity.isAlive() && !entity.isPassenger() && !entity.isVehicle();
    }

    private static Optional<Vec3> findSafeGround(Mob owner) {
        BlockPos start = BlockPos.containing(owner.getX(), owner.getY() + 0.5, owner.getZ());
        for (int drop = 0; drop <= MAX_DROP; drop++) {
            BlockPos pos = start.below(drop);
            PathType type = WalkNodeEvaluator.getPathTypeStatic(owner, pos);
            if (type == PathType.WALKABLE) {
                return Optional.of(drop == 0 ? owner.position() : new Vec3(owner.getX(), pos.getY(), owner.getZ()));
            }
            if (type != PathType.OPEN) {
                return Optional.empty();
            }
        }
        return Optional.empty();
    }

    private static boolean fits(ServerLevel level, Entity entity, Vec3 position) {
        return level.noCollision(entity, entity.getBoundingBox().move(position.subtract(entity.position())));
    }

    private static void move(ServerLevel level, Entity entity, Vec3 position) {
        entity.teleportTo(position.x, position.y, position.z);
        entity.setDeltaMovement(Vec3.ZERO);
        entity.syncVelocity = true;
        entity.resetFallDistance();
        level.playSound(null, position.x, position.y, position.z, SoundEvents.ENDERMAN_TELEPORT, entity.getSoundSource(), 1.0F, 1.0F);
    }

    @Override
    public MapCodec<SwapEffect> codec() {
        return CODEC;
    }
}

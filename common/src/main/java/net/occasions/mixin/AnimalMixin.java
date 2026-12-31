package net.occasions.mixin;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.animal.Animal;
import net.minecraft.world.level.Level;
import net.occasions.init.TagKeyInit;
import net.occasions.occasion.OccasionEntry;
import net.occasions.occasion.OccasionManager;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.LocalCapture;

import java.util.Optional;

@Mixin(Animal.class)
public abstract class AnimalMixin extends AgeableMob {

    @Unique
    private static final float EXTRA_BREEDING_VIRIDIAN_CHANCE = 0.2f;

    public AnimalMixin(EntityType<? extends AgeableMob> type, Level level) {
        super(type, level);
    }

    @Inject(method = "spawnChildFromBreeding", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/animal/Animal;finalizeSpawnChildFromBreeding(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/entity/animal/Animal;Lnet/minecraft/world/entity/AgeableMob;)V"), locals = LocalCapture.CAPTURE_FAILSOFT)
    private void occasions$spawnChildFromBreeding(ServerLevel level, Animal partner, CallbackInfo info, AgeableMob offspring) {
        if (level.getRandom().nextFloat() < EXTRA_BREEDING_VIRIDIAN_CHANCE) {
            Optional<OccasionEntry> optional = OccasionManager.getActiveEntry(level, OccasionManager.getData(level));
            if (optional.isPresent()) {
                OccasionEntry entry = optional.get();
                if (entry.getType().is(level, TagKeyInit.OccasionTags.BENEFICIAL_FOR_ANIMALS.entry())) {
                    AgeableMob otherOffspring = this.getBreedOffspring(level, partner);
                    if (otherOffspring != null) {
                        otherOffspring.setBaby(true);
                        otherOffspring.snapTo(this.getX(), this.getY(), this.getZ(), 0.0F, 0.0F);
                        this.finalizeSpawnChildFromBreeding(level, partner, otherOffspring);
                        level.addFreshEntityWithPassengers(otherOffspring);
                    }
                }
            }
        }
    }

    @Shadow
    public abstract void finalizeSpawnChildFromBreeding(ServerLevel level, Animal partner, @Nullable AgeableMob offspring);

}

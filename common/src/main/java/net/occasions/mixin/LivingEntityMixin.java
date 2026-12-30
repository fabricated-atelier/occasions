package net.occasions.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.level.Level;
import net.occasions.modifier.ModifierEvents;
import net.occasions.occasion.OccasionEntry;
import net.occasions.occasion.OccasionGrade;
import net.occasions.occasion.OccasionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin extends Entity {

    public LivingEntityMixin(EntityType<?> type, Level level) {
        super(type, level);
    }

    @Inject(method = "hurtServer", at = @At("RETURN"))
    private void occasions$hurtServer(ServerLevel level, DamageSource source, float damage, CallbackInfoReturnable<Boolean> info) {
        if (info.getReturnValueZ()) {
            ModifierEvents.onHurt(level, (LivingEntity) (Object) this, source);
        }
    }

    @Inject(method = "die", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;getKillCredit()Lnet/minecraft/world/entity/LivingEntity;"))
    private void occasions$die(DamageSource source, CallbackInfo info) {
        ModifierEvents.onDeath((LivingEntity) (Object) this, source);
    }

    @Inject(method = "dropFromLootTable(Lnet/minecraft/server/level/ServerLevel;Lnet/minecraft/world/damagesource/DamageSource;Z)V", at = @At("TAIL"))
    private void occasions$dropFromLootTable(ServerLevel level, DamageSource source, boolean playerKill, CallbackInfo info) {
        ModifierEvents.onDropLoot(level, (LivingEntity) (Object) this, source, playerKill);
    }

    @ModifyReturnValue(method = "getExperienceReward", at = @At("RETURN"))
    private int occasions$getExperienceReward(int original) {
        return ModifierEvents.modifyExperience((LivingEntity) (Object) this, original);
    }

    @Inject(method = "startSleeping", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/LivingEntity;setPosToBed(DLnet/minecraft/core/BlockPos;)V"), cancellable = true)
    private void occasions$startSleeping(BlockPos bedPosition, CallbackInfoReturnable<Boolean> info) {
        Optional<OccasionEntry> optional = OccasionManager.getActiveEntry(this.level(), OccasionManager.getData(this.level()));
        if (optional.isPresent()) {
            OccasionEntry entry = optional.get();
            if (entry.getType().getGrade().equals(OccasionGrade.DANGEROUS)) {
                info.setReturnValue(false);
            }
        }
    }
}

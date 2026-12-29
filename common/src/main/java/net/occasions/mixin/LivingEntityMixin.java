package net.occasions.mixin;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.LivingEntity;
import net.occasions.modifier.ModifierEvents;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntity.class)
public abstract class LivingEntityMixin {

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
}

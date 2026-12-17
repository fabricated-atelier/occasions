package net.occasions.mixin;

import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.entity.Entity;
import net.occasions.modifier.ModifierEvents;
import net.occasions.modifier.Modifiers;
import net.occasions.network.ModifierSync;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Entity.class)
public abstract class EntityMixin {

    @Inject(method = "getTypeName", at = @At("RETURN"), cancellable = true)
    private void occasions$getTypeName(CallbackInfoReturnable<Component> info) {
        Modifiers.get((Entity) (Object) this).ifPresent(instance -> info.setReturnValue(Modifiers.displayName(instance, info.getReturnValue())));
    }

    @Inject(method = "awardKillScore", at = @At("HEAD"))
    private void occasions$awardKillScore(Entity victim, DamageSource source, CallbackInfo info) {
        ModifierEvents.onKill((Entity) (Object) this, victim, source);
    }

    @Inject(method = "startSeenByPlayer", at = @At("TAIL"))
    private void occasions$startSeenByPlayer(ServerPlayer player, CallbackInfo info) {
        ModifierSync.onStartSeen((Entity) (Object) this, player);
    }
}

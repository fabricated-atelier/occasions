package net.occasions.mixin.client;

import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.LivingEntity;
import net.occasions.client.ModifierRenderState;
import net.occasions.client.ModifierVisuals;
import net.occasions.modifier.ModifiedMob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(LivingEntityRenderer.class)
public abstract class LivingEntityRendererMixin {

    @Inject(method = "extractRenderState(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/client/renderer/entity/state/LivingEntityRenderState;F)V", at = @At("TAIL"))
    private void occasions$extractRenderState(LivingEntity entity, LivingEntityRenderState state, float partialTick, CallbackInfo info) {
        if (entity instanceof ModifiedMob mob && mob.occasions$getModifier() != null) {
            ((ModifierRenderState) state).occasions$setModifier(true, mob.occasions$getColor());
        } else {
            ((ModifierRenderState) state).occasions$setModifier(false, 0);
        }
    }

    @Inject(method = "getModelTint", at = @At("RETURN"), cancellable = true)
    private void occasions$getModelTint(LivingEntityRenderState state, CallbackInfoReturnable<Integer> info) {
        ModifierRenderState modifierState = (ModifierRenderState) state;
        if (modifierState.occasions$isModified()) {
            info.setReturnValue(ModifierVisuals.tint(info.getReturnValue(), modifierState.occasions$getColor()));
        }
    }
}

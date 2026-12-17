package net.occasions.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.world.entity.Mob;
import net.occasions.modifier.Modifiers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(MobRenderer.class)
public abstract class MobRendererMixin {

    @ModifyExpressionValue(method = "shouldShowName(Lnet/minecraft/world/entity/Mob;D)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;hasCustomName()Z"))
    private boolean occasions$shouldShowName(boolean original, @Local(argsOnly = true) Mob mob) {
        return original || Modifiers.get(mob).isPresent();
    }
}

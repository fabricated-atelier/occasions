package net.occasions.mixin.client;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.model.EntityModel;
import net.minecraft.client.renderer.entity.EntityRendererProvider;
import net.minecraft.client.renderer.entity.LivingEntityRenderer;
import net.minecraft.client.renderer.entity.MobRenderer;
import net.minecraft.client.renderer.entity.state.LivingEntityRenderState;
import net.minecraft.world.entity.Mob;
import net.occasions.client.ModifierLayer;
import net.occasions.init.ConfigInit;
import net.occasions.modifier.Modifiers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(MobRenderer.class)
public abstract class MobRendererMixin<T extends Mob, S extends LivingEntityRenderState, M extends EntityModel<? super S>> extends LivingEntityRenderer<T, S, M> {

    public MobRendererMixin(EntityRendererProvider.Context context, M model, float shadow) {
        super(context, model, shadow);
    }

    @Inject(method = "<init>", at = @At("TAIL"))
    private void occasions$init(EntityRendererProvider.Context context, EntityModel model, float shadow, CallbackInfo info) {
        this.addLayer(new ModifierLayer<>((MobRenderer) (Object) this));
    }

    @ModifyExpressionValue(method = "shouldShowName(Lnet/minecraft/world/entity/Mob;D)Z", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/entity/Mob;hasCustomName()Z"))
    private boolean occasions$shouldShowName(boolean original, @Local(argsOnly = true) Mob mob) {
        return original || (ConfigInit.CONFIG.nametag && Modifiers.get(mob).isPresent());
    }
}

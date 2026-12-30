package net.occasions.mixin.client;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.renderpearl.api.commands.RenderPass;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.SkyRenderer;
import net.minecraft.client.renderer.state.level.SkyRenderState;
import net.occasions.occasion.OccasionEntry;
import net.occasions.occasion.OccasionManager;
import net.occasions.occasion.OccasionsData;
import net.occasions.occasion.data.SkySettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

@Mixin(SkyRenderer.class)
public abstract class SkyRendererMixin implements AutoCloseable {
    @Inject(method = "extractRenderState", at = @At("RETURN"))
    private void adjustSkySettings(ClientLevel level, float partialTicks, Camera camera, SkyRenderState state, CallbackInfo ci) {
        OccasionsData data = OccasionManager.getData(level);
        Optional<OccasionEntry> activeEntry = OccasionManager.getActiveEntry(level, data);
        if (activeEntry.isEmpty()) {
            return;
        }
        SkySettings skySettings = activeEntry.get().adjustSkySettings(level,
                new SkySettings(state.skybox, state.sunAngle, state.moonAngle, state.starAngle, state.rainBrightness,
                        state.starBrightness, state.sunriseAndSunsetColor, state.skyColor, state.shouldRenderDarkDisc), partialTicks);
        if (skySettings == null) return;
        state.skybox = skySettings.skybox();
        state.sunAngle = skySettings.sunAngle();
        state.moonAngle = skySettings.moonAngle();
        state.starAngle = skySettings.starAngle();
        state.rainBrightness = skySettings.rainBrightness();
        state.starBrightness = skySettings.starBrightness();
        state.sunriseAndSunsetColor = skySettings.sunriseAndSunsetColor();
        state.skyColor = skySettings.skyColor();
        state.shouldRenderDarkDisc = skySettings.renderDarkDisc();
    }

    @WrapOperation(method = "renderSunMoonAndStars", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/renderer/SkyRenderer;renderSun(Lcom/mojang/renderpearl/api/commands/RenderPass;FLcom/mojang/blaze3d/vertex/PoseStack;)V"))
    private void adjustMoonRendering(SkyRenderer instance, RenderPass renderPass, float rainBrightness, PoseStack poseStack, Operation<Void> original) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) {
            original.call(instance, renderPass, rainBrightness, poseStack);
            return;
        }
        OccasionsData data = OccasionManager.getData(level);
        Optional<OccasionEntry> activeEntry = OccasionManager.getActiveEntry(level, data);
        if (activeEntry.isEmpty()) {
            original.call(instance, renderPass, rainBrightness, poseStack);
            return;
        }

        // original.call(instance, renderPass, rainBrightness, poseStack);
    }
}

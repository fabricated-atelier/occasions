package net.occasions.mixin.client;

import net.minecraft.client.Camera;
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
}

package net.occasions.mixin.client;

import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.fog.FogData;
import net.minecraft.client.renderer.fog.FogRenderer;
import net.occasions.occasion.OccasionEntry;
import net.occasions.occasion.OccasionManager;
import net.occasions.occasion.OccasionsData;
import net.occasions.occasion.data.FogSettings;
import org.joml.Vector4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import java.util.Optional;

@Mixin(FogRenderer.class)
public class FogRendererMixin {
    @Inject(method = "setupFog", at = @At("RETURN"))
    private void adjustFogDistances(Camera camera, int renderDistanceInChunks, DeltaTracker deltaTracker,
                                    float darkenWorldAmount, ClientLevel level, CallbackInfoReturnable<FogData> cir,
                                    @Local(name = "fog") FogData fogData) {
        OccasionsData data = OccasionManager.getData(level);
        Optional<OccasionEntry> activeEntry = OccasionManager.getActiveEntry(level, data);
        if (activeEntry.isEmpty()) {
            return;
        }
        FogSettings adjustedFogSettings = activeEntry.get().adjustFogSettings(
                level,
                new FogSettings(
                        fogData.environmentalStart, fogData.renderDistanceStart,
                        fogData.environmentalEnd, fogData.renderDistanceEnd,
                        fogData.color
                ),
                deltaTracker.getGameTimeDeltaPartialTick(false)
        );
        if (adjustedFogSettings == null) return;

        fogData.environmentalStart = adjustedFogSettings.environmentalStart();
        fogData.renderDistanceStart = adjustedFogSettings.renderDistanceStart();
        fogData.environmentalEnd = adjustedFogSettings.environmentalEnd();
        fogData.renderDistanceEnd = adjustedFogSettings.renderDistanceEnd();
        fogData.color = new Vector4f(adjustedFogSettings.color());
    }
}

package net.occasions.mixin.client;

import net.minecraft.client.Camera;
import net.minecraft.client.DeltaTracker;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.extract.LevelExtractor;
import net.minecraft.client.renderer.state.level.LevelRenderState;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.occasions.occasion.OccasionEntry;
import net.occasions.occasion.OccasionManager;
import net.occasions.occasion.OccasionsData;
import net.occasions.occasion.data.CloudSettings;
import org.jspecify.annotations.Nullable;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

@Mixin(LevelExtractor.class)
public abstract class LevelExtractorMixin implements ResourceManagerReloadListener {
    @Shadow
    private @Nullable ClientLevel level;

    @Shadow
    @Final
    private LevelRenderState levelRenderState;

    @Inject(method = "extract", at = @At("RETURN"))
    private void adjustCloudSettings(DeltaTracker deltaTracker, Camera camera, float worldPartialTicks, CallbackInfo ci) {
        if (level == null) return;
        OccasionsData data = OccasionManager.getData(level);
        Optional<OccasionEntry> activeEntry = OccasionManager.getActiveEntry(level, data);
        if (activeEntry.isEmpty()) {
            return;
        }
        CloudSettings newCloudSettings = activeEntry.get().adjustCloudSettings(
                level,
                new CloudSettings(levelRenderState.cloudColor, levelRenderState.cloudHeight),
                deltaTracker.getGameTimeDeltaPartialTick(false)
        );
        if (newCloudSettings == null) return;
        levelRenderState.cloudColor = newCloudSettings.cloudColor();
        levelRenderState.cloudHeight = newCloudSettings.cloudHeight();
    }
}

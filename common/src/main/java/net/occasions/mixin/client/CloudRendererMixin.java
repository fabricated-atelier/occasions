package net.occasions.mixin.client;

import com.llamalad7.mixinextras.expression.Definition;
import com.llamalad7.mixinextras.expression.Expression;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import com.llamalad7.mixinextras.sugar.ref.LocalDoubleRef;
import net.minecraft.client.Minecraft;
import net.minecraft.client.multiplayer.ClientLevel;
import net.minecraft.client.renderer.CloudRenderer;
import net.minecraft.server.packs.resources.SimplePreparableReloadListener;
import net.occasions.occasion.OccasionEntry;
import net.occasions.occasion.OccasionManager;
import net.occasions.occasion.OccasionsData;
import net.occasions.occasion.data.CloudHorizontalMovementSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

import java.util.Optional;

@Mixin(CloudRenderer.class)
public abstract class CloudRendererMixin extends SimplePreparableReloadListener<Optional<CloudRenderer.TextureData>> implements AutoCloseable {
    @Definition(id = "cloudZ", local = @Local(type = double.class, name = "cloudZ"))
    @Expression("cloudZ = @(?)")
    @ModifyExpressionValue(method = "prepare(ILnet/minecraft/client/CloudStatus;FILnet/minecraft/world/phys/Vec3;JF)V", at = @At("MIXINEXTRAS:EXPRESSION:FIRST"))
    private double adjustCloudPosNew(double original, @Local(argsOnly = true, name = "partialTicks") float partialTicks, @Local(name = "cloudX") LocalDoubleRef cloudX) {
        ClientLevel level = Minecraft.getInstance().level;
        if (level == null) return original;
        OccasionsData data = OccasionManager.getData(level);
        Optional<OccasionEntry> activeEntry = OccasionManager.getActiveEntry(level, data);
        if (activeEntry.isEmpty()) {
            return original;
        }
        CloudHorizontalMovementSettings newCloudSetting = activeEntry.get().adjustCloudHorizontalMovementSettings(
                level,
                new CloudHorizontalMovementSettings(cloudX.get(), original),
                partialTicks
        );
        if (newCloudSetting == null) return original;
        cloudX.set(newCloudSetting.x());
        return newCloudSetting.z();
    }
}

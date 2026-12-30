package net.occasions.mixin.compat;

import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import com.llamalad7.mixinextras.sugar.Local;
import net.minecraft.server.level.ServerPlayer;
import net.occasions.occasion.data.BiomeClimateSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "net.environmentz.temperature.TemperatureAspects")
public abstract class EnvironmentZTemperatureMixin {

    @ModifyExpressionValue(method = "tickPlayerEnvironment", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/biome/Biome;getBaseTemperature()F"), require = 0)
    private static float occasions$getBaseTemperature(float original, @Local(argsOnly = true) ServerPlayer player) {
        return BiomeClimateSettings.modifyTemperature(player.level(), original);
    }
}

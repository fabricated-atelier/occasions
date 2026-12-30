package net.occasions.mixin.compat;

import com.llamalad7.mixinextras.injector.ModifyReturnValue;
import net.minecraft.core.BlockPos;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;
import net.occasions.occasion.data.CropGrowthSettings;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "net.farmz.util.CropGrowthUtil")
public abstract class FarmZCropGrowthMixin {

    @ModifyReturnValue(method = "getGrowthMultiplier", at = @At("RETURN"), require = 0)
    private static float occasions$getGrowthMultiplier(float original, ServerLevel level, BlockPos pos, BlockState state) {
        return original * CropGrowthSettings.getMultiplier(level, state);
    }
}

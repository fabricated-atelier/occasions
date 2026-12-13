package net.occasions.mixin;

import net.minecraft.server.level.WorldGenRegion;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.Mob;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(WorldGenRegion.class)
public class WorldGenRegionMixin {

    @Inject(method = "addFreshEntity", at = @At("HEAD"))
    private void addFreshEntityMixin(Entity entity, CallbackInfoReturnable<Boolean> info) {
        if (entity instanceof Mob mob) {
            System.out.println(mob);
        }
    }
}

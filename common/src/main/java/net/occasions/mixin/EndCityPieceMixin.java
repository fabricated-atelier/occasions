package net.occasions.mixin;

import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ServerLevelAccessor;
import net.occasions.modifier.ModifierSpawner;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin(targets = "net.minecraft.world.level.levelgen.structure.structures.EndCityPieces$EndCityPiece")
public class EndCityPieceMixin {

    @WrapOperation(method = "handleDataMarker", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/level/ServerLevelAccessor;addFreshEntity(Lnet/minecraft/world/entity/Entity;)Z"))
    private boolean occasions$addFreshEntity(ServerLevelAccessor level, Entity entity, Operation<Boolean> original) {
        if (entity instanceof Mob mob) {
            ModifierSpawner.onFinalizeSpawn(mob, level, EntitySpawnReason.STRUCTURE);
        }
        return original.call(level, entity);
    }
}

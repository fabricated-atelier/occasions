package net.occasions.mixin;

import net.minecraft.world.DifficultyInstance;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.SpawnGroupData;
import net.minecraft.world.level.ServerLevelAccessor;
import net.minecraft.world.level.storage.ValueInput;
import net.minecraft.world.level.storage.ValueOutput;
import net.occasions.modifier.ModifiedMob;
import net.occasions.modifier.ModifierEvents;
import net.occasions.modifier.ModifierInstance;
import net.occasions.modifier.ModifierSpawner;
import net.occasions.modifier.Modifiers;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(Mob.class)
public abstract class MobMixin implements ModifiedMob {

    @Unique
    private ModifierInstance occasions$modifier;

    @Unique
    private int occasions$color = 0xFFFFFF;

    @Unique
    private boolean occasions$spawnPending;

    @Override
    public ModifierInstance occasions$getModifier() {
        return this.occasions$modifier;
    }

    @Override
    public void occasions$setModifier(ModifierInstance modifier) {
        this.occasions$modifier = modifier;
    }

    @Override
    public int occasions$getColor() {
        return this.occasions$color;
    }

    @Override
    public void occasions$setColor(int color) {
        this.occasions$color = color;
    }

    @Override
    public boolean occasions$isSpawnPending() {
        return this.occasions$spawnPending;
    }

    @Override
    public void occasions$setSpawnPending(boolean pending) {
        this.occasions$spawnPending = pending;
    }

    @Inject(method = "finalizeSpawn", at = @At("RETURN"))
    private void occasions$finalizeSpawn(ServerLevelAccessor level, DifficultyInstance difficulty, EntitySpawnReason reason, SpawnGroupData groupData, CallbackInfoReturnable<SpawnGroupData> info) {
        ModifierSpawner.onFinalizeSpawn((Mob) (Object) this, level, reason);
    }

    @Inject(method = "addAdditionalSaveData", at = @At("TAIL"))
    private void occasions$addAdditionalSaveData(ValueOutput output, CallbackInfo info) {
        if (this.occasions$modifier != null) {
            output.store(Modifiers.MODIFIER, ModifierInstance.CODEC, this.occasions$modifier);
            if (this.occasions$spawnPending) {
                output.putBoolean(Modifiers.SPAWN_PENDING, true);
            }
        }
    }

    @Inject(method = "readAdditionalSaveData", at = @At("TAIL"))
    private void occasions$readAdditionalSaveData(ValueInput input, CallbackInfo info) {
        this.occasions$modifier = input.read(Modifiers.MODIFIER, ModifierInstance.CODEC).orElse(null);
        this.occasions$spawnPending = this.occasions$modifier != null && input.getBooleanOr(Modifiers.SPAWN_PENDING, false);
    }

    @Inject(method = "serverAiStep", at = @At("HEAD"))
    private void occasions$serverAiStep(CallbackInfo info) {
        ModifierEvents.onServerAiStep((Mob) (Object) this);
    }
}

package net.occasions.mixin;

import net.minecraft.world.entity.AgeableMob;
import net.minecraft.world.entity.Avatar;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.level.Level;
import net.occasions.init.OccasionInit;
import net.occasions.occasion.OccasionEntry;
import net.occasions.occasion.OccasionManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import java.util.Optional;

@Mixin(Player.class)
public abstract class PlayerMixin extends Avatar {

    @Unique
    private static final float EXHAUSTION_REDUCTION_AURUM_CHANCE = 0.2f;

    public PlayerMixin(EntityType<? extends LivingEntity> type, Level level) {
        super(type, level);
    }

    @Inject(method = "causeFoodExhaustion", at = @At(value = "INVOKE", target = "Lnet/minecraft/world/food/FoodData;addExhaustion(F)V"), cancellable = true)
    private void occasions$causeFoodExhaustion(float amount, CallbackInfo info) {
        if (this.getRandom().nextFloat() < EXHAUSTION_REDUCTION_AURUM_CHANCE) {
            Optional<OccasionEntry> optional = OccasionManager.getActiveEntry(this.level(), OccasionManager.getData(this.level()));
            if (optional.isPresent()) {
                OccasionEntry entry = optional.get();
                if (entry.getType().equals(OccasionInit.AURUM.entry())) {
                    info.cancel();
                }
            }
        }
    }
}

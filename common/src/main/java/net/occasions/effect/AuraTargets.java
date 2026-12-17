package net.occasions.effect;

import com.mojang.serialization.Codec;
import net.minecraft.util.StringRepresentable;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.player.Player;

public enum AuraTargets implements StringRepresentable {
    PLAYERS("players"),
    MONSTERS("monsters"),
    MOBS("mobs"),
    LIVING("living");

    public static final Codec<AuraTargets> CODEC = StringRepresentable.fromEnum(AuraTargets::values);

    private final String name;

    AuraTargets(String name) {
        this.name = name;
    }

    public boolean test(LivingEntity entity) {
        return switch (this) {
            case PLAYERS -> entity instanceof Player player && !player.isSpectator() && !player.isCreative();
            case MONSTERS -> entity instanceof Enemy;
            case MOBS -> entity instanceof Mob;
            case LIVING -> !(entity instanceof Player player) || !player.isSpectator();
        };
    }

    @Override
    public String getSerializedName() {
        return this.name;
    }
}

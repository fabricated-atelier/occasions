package net.occasions.occasion.types;

import net.minecraft.core.Holder;
import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.zombie.Drowned;
import net.minecraft.world.level.Level;
import net.occasions.OccasionsMain;
import net.occasions.occasion.OccasionEntry;
import net.occasions.occasion.OccasionGrade;
import net.occasions.occasion.OccasionManager;
import net.occasions.occasion.OccasionType;

public class AzurePhase extends OccasionType {

    private static final Identifier MODIFIER_ID = OccasionsMain.identifierOf("azure_phase");
    private static final double LUCK = 3.0;
    private static final double OXYGEN_BONUS = 3.0;
    private static final double WATER_MOVEMENT_EFFICIENCY = 1.0;
    private static final double SUBMERGED_MINING_SPEED = 1.0;

    @Override
    public OccasionGrade getGrade() {
        return OccasionGrade.BENEFICIAL;
    }

    @Override
    public int getDefaultDuration() {
        return 36000;
    }

    @Override
    public int getArgbColor() {
        return 0xFF007FFF;
    }

    @Override
    public void onStart(Level level, OccasionEntry entry) {
        if (level instanceof ServerLevel serverLevel) {
            for (Entity entity : serverLevel.getAllEntities()) {
                if (entity instanceof Drowned drowned && drowned.getTarget() != null && drowned.getTarget() != drowned.getLastHurtByMob()) {
                    drowned.setTarget(null);
                }
            }
        }
    }

    @Override
    public void onActiveServerTick(Level level, OccasionEntry entry) {
        if (level instanceof ServerLevel serverLevel) {
            for (ServerPlayer serverPlayer : serverLevel.getServer().getPlayerList().getPlayers()) {
                if (serverPlayer.level() == serverLevel) {
                    addModifiers(serverPlayer);
                } else {
                    removeModifiers(serverPlayer);
                }
            }
        }
    }

    @Override
    public void onFinish(Level level, OccasionEntry entry) {
        if (level instanceof ServerLevel serverLevel) {
            for (ServerPlayer serverPlayer : serverLevel.getServer().getPlayerList().getPlayers()) {
                removeModifiers(serverPlayer);
            }
        }
    }

    public static boolean isActive(Level level) {
        return OccasionManager.getActiveEntry(level, OccasionManager.getData(level)).filter(entry -> entry.getType() instanceof AzurePhase).isPresent();
    }

    private static void addModifiers(ServerPlayer player) {
        addModifier(player, Attributes.LUCK, LUCK);
        addModifier(player, Attributes.OXYGEN_BONUS, OXYGEN_BONUS);
        addModifier(player, Attributes.WATER_MOVEMENT_EFFICIENCY, WATER_MOVEMENT_EFFICIENCY);
        updateMiningSpeed(player);
    }

    private static void removeModifiers(ServerPlayer player) {
        removeModifier(player, Attributes.LUCK);
        removeModifier(player, Attributes.OXYGEN_BONUS);
        removeModifier(player, Attributes.WATER_MOVEMENT_EFFICIENCY);
        removeModifier(player, Attributes.SUBMERGED_MINING_SPEED);
    }

    private static void addModifier(ServerPlayer player, Holder<Attribute> attribute, double amount) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance != null && !instance.hasModifier(MODIFIER_ID)) {
            instance.addTransientModifier(new AttributeModifier(MODIFIER_ID, amount, AttributeModifier.Operation.ADD_VALUE));
        }
    }

    private static void removeModifier(ServerPlayer player, Holder<Attribute> attribute) {
        AttributeInstance instance = player.getAttribute(attribute);
        if (instance != null) {
            instance.removeModifier(MODIFIER_ID);
        }
    }

    private static void updateMiningSpeed(ServerPlayer player) {
        AttributeInstance instance = player.getAttribute(Attributes.SUBMERGED_MINING_SPEED);
        if (instance == null) {
            return;
        }
        AttributeModifier modifier = instance.getModifier(MODIFIER_ID);
        double speed = modifier == null ? instance.getValue() : instance.getValue() / (1.0 + modifier.amount());
        if (speed <= 0.0 || speed >= SUBMERGED_MINING_SPEED) {
            instance.removeModifier(MODIFIER_ID);
            return;
        }
        double amount = SUBMERGED_MINING_SPEED / speed - 1.0;
        if (modifier == null || Math.abs(modifier.amount() - amount) > 0.001) {
            instance.addOrUpdateTransientModifier(new AttributeModifier(MODIFIER_ID, amount, AttributeModifier.Operation.ADD_MULTIPLIED_TOTAL));
        }
    }
}

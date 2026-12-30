package net.occasions.occasion.types;

import net.minecraft.resources.Identifier;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.entity.ai.attributes.AttributeInstance;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.level.Level;
import net.occasions.OccasionsMain;
import net.occasions.occasion.OccasionEntry;
import net.occasions.occasion.OccasionGrade;
import net.occasions.occasion.OccasionManager;
import net.occasions.occasion.OccasionType;

public class AurumPhase extends OccasionType {

    private static final Identifier ABSORPTION_ID = OccasionsMain.identifierOf("aurum_phase_absorption");
    private static final float ABSORPTION = 8.0F;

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
        return 0xFFDB4C;
    }

    @Override
    public void onStart(Level level, OccasionEntry entry) {
        if (level instanceof ServerLevel serverLevel) {
            for (ServerPlayer serverPlayer : serverLevel.players()) {
                addAbsorption(serverPlayer);
            }
        }
    }

    @Override
    public void onActiveServerTick(Level level, OccasionEntry entry) {
    }

    @Override
    public void onFinish(Level level, OccasionEntry entry) {
        if (level instanceof ServerLevel serverLevel) {
            for (ServerPlayer serverPlayer : serverLevel.getServer().getPlayerList().getPlayers()) {
                removeAbsorption(serverPlayer);
            }
        }
    }

    public static void onPlayerJoin(ServerPlayer player) {
        ServerLevel level = player.level().getServer().overworld();
        if (OccasionManager.getActiveEntry(level, OccasionManager.getData(level)).filter(entry -> entry.getType() instanceof AurumPhase).isEmpty()) {
            removeAbsorption(player);
        }
    }

    private static void addAbsorption(ServerPlayer player) {
        AttributeInstance attribute = player.getAttribute(Attributes.MAX_ABSORPTION);
        if (attribute != null) {
            attribute.addOrReplacePermanentModifier(new AttributeModifier(ABSORPTION_ID, ABSORPTION, AttributeModifier.Operation.ADD_VALUE));
            player.setAbsorptionAmount(player.getAbsorptionAmount() + ABSORPTION);
        }
    }

    private static void removeAbsorption(ServerPlayer player) {
        AttributeInstance attribute = player.getAttribute(Attributes.MAX_ABSORPTION);
        if (attribute != null) {
            attribute.removeModifier(ABSORPTION_ID);
        }
    }

}

package net.occasions.occasion.types;

import net.minecraft.server.level.ServerPlayer;
import net.minecraft.world.level.Level;
import net.occasions.occasion.OccasionEntry;
import net.occasions.occasion.OccasionGrade;
import net.occasions.occasion.OccasionType;

public class MaroonPhase extends OccasionType {
    @Override
    public OccasionGrade getGrade() {
        return OccasionGrade.BENEFICIAL;
    }

    @Override
    public int getDefaultDuration() {
        return 36000;
    }

    @Override
    public void onStart(Level level, OccasionEntry entry) {

    }

    @Override
    public void onActiveTick(Level level, OccasionEntry entry) {

    }

    @Override
    public void onFinish(Level level, OccasionEntry entry) {

    }

    @Override
    public void onPlayerJoinedWorldWhileActive(ServerPlayer player, OccasionEntry entry) {

    }

    @Override
    public void onPlayerLeftWorldWhileActive(ServerPlayer player, OccasionEntry entry) {

    }
}

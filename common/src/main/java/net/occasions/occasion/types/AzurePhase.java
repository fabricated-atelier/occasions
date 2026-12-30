package net.occasions.occasion.types;

import net.minecraft.world.level.Level;
import net.occasions.occasion.OccasionEntry;
import net.occasions.occasion.OccasionGrade;
import net.occasions.occasion.OccasionType;

public class AzurePhase extends OccasionType {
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

    }

    @Override
    public void onActiveServerTick(Level level, OccasionEntry entry) {

    }

    @Override
    public void onFinish(Level level, OccasionEntry entry) {

    }
}

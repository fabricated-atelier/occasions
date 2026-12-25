package net.occasions.occasion.types;

import net.minecraft.world.level.Level;
import net.occasions.OccasionsMain;
import net.occasions.occasion.OccasionEntry;
import net.occasions.occasion.OccasionGrade;
import net.occasions.occasion.OccasionType;

public class CrimsonPhase extends OccasionType {
    // work in progress

    @Override
    public OccasionGrade getGrade() {
        return OccasionGrade.DANGEROUS;
    }

    @Override
    public int getDefaultDuration() {
        return 36000;
    }

    @Override
    public void onStart(Level level, OccasionEntry entry) {

    }

    @Override
    public void onActiveServerTick(Level level, OccasionEntry entry) {
        OccasionsMain.LOGGER.info("Tick");
    }

    @Override
    public void onFinish(Level level, OccasionEntry entry) {

    }
}

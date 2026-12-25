package net.occasions.occasion.types;

import net.minecraft.world.level.Level;
import net.occasions.occasion.OccasionEntry;
import net.occasions.occasion.OccasionGrade;
import net.occasions.occasion.OccasionType;
import org.joml.Vector4f;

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
        // OccasionsMain.LOGGER.info("Tick");
    }

    @Override
    public void onFinish(Level level, OccasionEntry entry) {

    }

    @Override
    public void adjustFogColor(Level level, OccasionEntry entry, Vector4f color, float partialTicks) {
        double progress = entry.getNormalizedProgress(level.getGameTime() + partialTicks);
        float rampUpDuration = 0.25f;
        float rampDownDuration = 0.1f;
        float intensity;
        if (progress <= rampUpDuration) {
            intensity = (float) (progress / rampUpDuration);
        } else if (progress >= 1f - rampDownDuration) {
            intensity = (float) ((1f - progress) / rampDownDuration);
        } else {
            intensity = 1f;
        }
        color.set(color.smoothStep(new Vector4f(0.0f, 0.0f, 0.0f, 1.0f), intensity, new Vector4f()));
    }
}

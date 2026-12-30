package net.occasions.occasion;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.occasions.data.OccasionSettings;
import net.occasions.data.OccasionSettingsLoader;

public class ExperienceGain {

    private ExperienceGain() {
    }

    public static float getMultiplier(ServerLevel level) {
        return OccasionManager.getActiveEntry(level, OccasionManager.getData(level)).map(OccasionEntry::type).flatMap(OccasionSettingsLoader::getSettings)
                .flatMap(OccasionSettings::experience).orElse(1.0F);
    }

    public static int modifyExperience(ServerLevel level, int experience, RandomSource random) {
        float multiplier = getMultiplier(level);
        if (multiplier == 1.0F) {
            return experience;
        }
        float modified = experience * multiplier;
        int result = (int) modified;
        if (random.nextFloat() < modified - result) {
            result++;
        }
        return result;
    }
}

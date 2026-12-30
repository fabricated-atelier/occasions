package net.occasions.occasion.data;

import net.minecraft.server.level.ServerLevel;
import net.occasions.data.OccasionSettings;
import net.occasions.data.OccasionSettingsLoader;
import net.occasions.occasion.OccasionEntry;
import net.occasions.occasion.OccasionManager;

public class LightningFrequencySettings {

    private LightningFrequencySettings() {
    }

    public static float getMultiplier(ServerLevel level) {
        return OccasionManager.getActiveEntry(level, OccasionManager.getData(level)).map(OccasionEntry::type).flatMap(OccasionSettingsLoader::getSettings)
                .flatMap(OccasionSettings::lightning).orElse(1.0F);
    }

    public static int modifyBound(ServerLevel level, int bound) {
        float multiplier = getMultiplier(level);
        return multiplier == 1.0F ? bound : Math.max((int) (bound / multiplier), 1);
    }
}

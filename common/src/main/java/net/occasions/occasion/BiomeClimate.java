package net.occasions.occasion;

import net.minecraft.server.level.ServerLevel;
import net.occasions.data.OccasionSettings;
import net.occasions.data.OccasionSettingsLoader;

public class BiomeClimate {

    private BiomeClimate() {
    }

    public static float modifyTemperature(ServerLevel level, float temperature) {
        return OccasionManager.getActiveEntry(level, OccasionManager.getData(level)).map(OccasionEntry::type).flatMap(OccasionSettingsLoader::getSettings)
                .flatMap(OccasionSettings::maxBiomeTemperature).map(maxTemperature -> Math.min(temperature, maxTemperature)).orElse(temperature);
    }
}

package net.occasions.occasion.types;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.saveddata.WeatherData;
import net.occasions.occasion.OccasionEntry;
import net.occasions.occasion.OccasionGrade;
import net.occasions.occasion.OccasionType;

public class IonPhase extends OccasionType {

    @Override
    public OccasionGrade getGrade() {
        return OccasionGrade.DANGEROUS;
    }

    @Override
    public int getDefaultDuration() {
        return 36000;
    }

    @Override
    public int getArgbColor() {
        return 0xD3F1FF;
    }

    @Override
    public void onStart(Level level, OccasionEntry entry) {
    }

    @Override
    public void onActiveServerTick(Level level, OccasionEntry entry) {
        if (level instanceof ServerLevel serverLevel) {
            WeatherData weather = serverLevel.getWeatherData();
            if (!weather.isRaining() || !weather.isThundering()) {
                int duration = (int) Math.clamp(entry.getEndTime() - level.getGameTime(), 1L, Integer.MAX_VALUE);
                serverLevel.getServer().setWeatherParameters(0, duration, true, true);
            }
        }
    }

    @Override
    public void onFinish(Level level, OccasionEntry entry) {
        if (level instanceof ServerLevel serverLevel) {
            serverLevel.getServer().setWeatherParameters(0, 0, false, false);
        }
    }

}

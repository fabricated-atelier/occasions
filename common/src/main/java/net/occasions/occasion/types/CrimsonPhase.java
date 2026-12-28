package net.occasions.occasion.types;

import net.minecraft.world.level.Level;
import net.occasions.occasion.OccasionEntry;
import net.occasions.occasion.OccasionGrade;
import net.occasions.occasion.OccasionType;
import net.occasions.occasion.data.FogSettings;
import net.occasions.occasion.data.SkySettings;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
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

    }

    @Override
    public void onFinish(Level level, OccasionEntry entry) {

    }

    @Override
    public @Nullable FogSettings adjustFogSettings(Level level, OccasionEntry entry, FogSettings original, float partialTicks) {
        double progress = entry.getNormalizedProgress(level.getGameTime() + partialTicks);
        float rampUpDuration = 0.25f;   //FIXME: dont let interpolation scale as well, it takes too long for long occasion durations
        float rampDownDuration = 0.1f;
        float intensity;
        if (progress <= rampUpDuration) {
            intensity = (float) (progress / rampUpDuration);
        } else if (progress >= 1f - rampDownDuration) {
            intensity = (float) ((1f - progress) / rampDownDuration);
        } else {
            intensity = 1f;
        }
        Vector4f color = new Vector4f(original.color());
        color.set(color.smoothStep(new Vector4f(0.05f, 0.0f, 0.0f, 1.0f), intensity, new Vector4f()));
        //TODO: interpolate distances as well
        return FogSettings.environmental(-15, 20, color, original);
    }

    @Override
    public @Nullable SkySettings adjustSkySettings(Level level, OccasionEntry entry, SkySettings original, float partialTicks) {
        Vector3f newSkyColor = new Vector3f(0.9f, 0.1f, 0.3f);

        SkySettings newSettings = new SkySettings(
                original.skybox(), original.sunAngle(), original.moonAngle(), original.starAngle(),
                original.rainBrightness(), 0.1f, original.sunriseAndSunsetColor(),
                newSkyColor, original.renderDarkDisc()
        );
        return newSettings;
    }
}

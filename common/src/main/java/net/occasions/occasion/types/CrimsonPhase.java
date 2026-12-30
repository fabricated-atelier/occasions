package net.occasions.occasion.types;

import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.level.Level;
import net.occasions.occasion.OccasionEntry;
import net.occasions.occasion.OccasionGrade;
import net.occasions.occasion.OccasionType;
import net.occasions.occasion.data.*;
import net.occasions.util.OccasionsMath;
import org.jetbrains.annotations.Nullable;
import org.joml.Vector3f;
import org.joml.Vector4f;

public class CrimsonPhase extends OccasionType {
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
        return 0xFF800000;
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
        float eased = OccasionsMath.cubicSmoothstep((float) getNormalizedIntensity(level, entry, partialTicks));
        Vector4f color = new Vector4f(original.color());
        color.set(color.smoothStep(new Vector4f(0.05f, 0.0f, 0.0f, 1.0f), eased, new Vector4f()));
        float fogStart = Mth.lerp(OccasionsMath.cubicSmoothstep(eased), original.environmentalStart(), -15);
        float fogEnd = Mth.lerp(OccasionsMath.cubicSmoothstep(eased), original.environmentalEnd(), 20);
        return FogSettings.environmental(fogStart, fogEnd, color, original);
    }

    @Override
    public @Nullable SkySettings adjustSkySettings(Level level, OccasionEntry entry, SkySettings original, float partialTicks) {
        float eased = OccasionsMath.cubicSmoothstep((float) getNormalizedIntensity(level, entry, partialTicks));

        Vector3f newSkyColor = new Vector3f(0.9f, 0.1f, 0.3f);
        Vector3f skyColor = new Vector3f(original.skyColor()).smoothStep(newSkyColor, eased, new Vector3f());

        return new SkySettings(
                original.skybox(), original.sunAngle(), original.moonAngle(), original.starAngle(),
                original.rainBrightness(), Mth.lerp(eased, original.starBrightness(), 0.1f),
                new Vector4f(skyColor, Mth.lerp(eased, 0.8f, 0.5f)),
                skyColor, original.renderDarkDisc()
        );
    }

    @Override
    public @Nullable CloudSettings adjustCloudSettings(Level level, OccasionEntry entry, CloudSettings original, float partialTicks) {
        float eased = OccasionsMath.cubicSmoothstep((float) getNormalizedIntensity(level, entry, partialTicks));

        float heightDifference = 5f;
        float speedMultiplier = 0.01125f;
        float newHeight = (Mth.sin((level.getGameTime() + partialTicks) * speedMultiplier) * heightDifference) + 100;
        float height = Mth.lerp(eased, original.cloudHeight(), newHeight);
        Vector4f originalColor = ARGB.vector4fFromARGB32(original.cloudColor());
        Vector4f newColorVec = originalColor.lerp(new Vector4f(0f, 0f, 0f, 0.4f), eased);
        int newColor = ARGB.colorFromVector4f(newColorVec);
        return new CloudSettings(newColor, height);
    }

    @Override
    public @Nullable CloudHorizontalMovementSettings adjustCloudHorizontalMovementSettings(Level level, OccasionEntry entry, CloudHorizontalMovementSettings original, float partialTicks) {
        float eased = OccasionsMath.cubicSmoothstep((float) getNormalizedIntensity(level, entry, partialTicks));
        return new CloudHorizontalMovementSettings(
                Mth.lerp(eased, original.x(), original.x() * 20.05),
                Mth.lerp(eased, original.z(), original.z() * 20.05)
        );
    }

    @Override
    public @Nullable CloudHorizontalMovementSettings adjustMoonRenderingSettings(Level level, OccasionEntry entry, MoonRenderingSettings original, float partialTicks) {
        return super.adjustMoonRenderingSettings(level, entry, original, partialTicks);
    }
}

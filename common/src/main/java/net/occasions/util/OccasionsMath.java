package net.occasions.util;

public class OccasionsMath {
    public static float cubicSmoothstep(float delta) {
        return delta * delta * (3.0F - 2.0F * delta);
    }
}

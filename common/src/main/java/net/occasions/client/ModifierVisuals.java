package net.occasions.client;

import net.minecraft.util.ARGB;
import net.occasions.init.ConfigInit;

public class ModifierVisuals {

    public static int tint(int baseTint, int color) {
        float strength = ConfigInit.CONFIG.tintStrength;
        if (strength <= 0.0F) {
            return baseTint;
        }
        return ARGB.multiply(baseTint, ARGB.srgbLerp(strength, 0xFFFFFFFF, ARGB.opaque(color)));
    }

    public static int overlayColor(int color) {
        return ARGB.color(ConfigInit.CONFIG.overlayStrength, color);
    }
}

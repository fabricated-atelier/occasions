package net.occasions.client;

import net.minecraft.client.DeltaTracker;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.RenderPipelines;
import net.minecraft.resources.Identifier;
import net.minecraft.util.ARGB;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.player.Player;
import net.occasions.OccasionsMain;
import net.occasions.init.ConfigInit;
import net.occasions.modifier.ModifiedMob;
import net.occasions.modifier.Modifiers;

public class ModifierBorderOverlay {

    public static final Identifier ID = OccasionsMain.identifierOf("modifier_border");

    private static final Identifier TEXTURE = OccasionsMain.identifierOf("textures/misc/modifier_outline.png");
    private static final float FADE_SPEED = 0.15F;

    private static float intensity;
    private static float previousIntensity;
    private static int color = 0xFFFFFF;

    public static void tick(Minecraft minecraft) {
        previousIntensity = intensity;
        float target = 0.0F;
        int distance = ConfigInit.CONFIG.borderDistance;
        Player player = minecraft.player;
        if (player != null && minecraft.level != null && distance > 0) {
            Mob nearest = null;
            double nearestDistance = (double) distance * distance;
            for (Mob mob : minecraft.level.getEntitiesOfClass(Mob.class, player.getBoundingBox().inflate(distance), mob -> mob.isAlive() && Modifiers.get(mob).isPresent())) {
                double mobDistance = mob.distanceToSqr(player);
                if (mobDistance < nearestDistance) {
                    nearestDistance = mobDistance;
                    nearest = mob;
                }
            }
            if (nearest != null) {
                target = 1.0F - (float) (Math.sqrt(nearestDistance) / distance);
                color = ((ModifiedMob) nearest).occasions$getColor();
            }
        }
        intensity += (target - intensity) * FADE_SPEED;
        if (intensity < 0.001F) {
            intensity = 0.0F;
        }
    }

    public static void render(GuiGraphicsExtractor graphics, DeltaTracker deltaTracker) {
        float alpha = Mth.lerp(deltaTracker.getGameTimeDeltaPartialTick(false), previousIntensity, intensity);
        if (alpha <= 0.01F) {
            return;
        }
        int width = graphics.guiWidth();
        int height = graphics.guiHeight();
        graphics.blit(RenderPipelines.GUI_TEXTURED, TEXTURE, 0, 0, 0.0F, 0.0F, width, height, width, height, ARGB.color(alpha, color));
    }
}

package net.occasions.config;

import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;
import me.shedaniel.autoconfig.annotation.ConfigEntry;

import java.util.ArrayList;
import java.util.List;

@Config(name = "occasions")
@Config.Gui.Background("minecraft:textures/block/stone.png")
public class OccasionsConfig implements ConfigData {

    @ConfigEntry.Gui.Tooltip
    public float modifierChance = 0.05F;

    @ConfigEntry.Gui.Tooltip
    public boolean nightOnly = true;

    @ConfigEntry.Gui.Tooltip
    public int minimumDay = 0;

    @ConfigEntry.Gui.Tooltip
    public List<String> spawnReasons = new ArrayList<>(List.of("natural", "chunk_generation", "structure", "jockey", "patrol"));

    @ConfigEntry.Gui.Tooltip
    public List<String> dimensions = new ArrayList<>(List.of("minecraft:overworld", "minecraft:the_nether", "minecraft:the_end"));

    @ConfigEntry.Gui.Tooltip
    public boolean nametag = false;

    @ConfigEntry.Gui.Tooltip
    public int borderDistance = 12;

    @ConfigEntry.Gui.Tooltip
    public float tintStrength = 0.15F;

    @ConfigEntry.Gui.Tooltip
    public float overlayStrength = 0.4F;

    @ConfigEntry.Gui.Tooltip
    public float overlaySpeed = 0.15F;

    @Override
    public void validatePostLoad() {
        this.modifierChance = Math.clamp(this.modifierChance, 0.0F, 1.0F);
        this.minimumDay = Math.max(this.minimumDay, 0);
        this.borderDistance = Math.clamp(this.borderDistance, 0, 64);
        this.tintStrength = Math.clamp(this.tintStrength, 0.0F, 1.0F);
        this.overlayStrength = Math.clamp(this.overlayStrength, 0.0F, 1.0F);
        this.overlaySpeed = Math.clamp(this.overlaySpeed, 0.0F, 10.0F);
        if (this.spawnReasons == null) {
            this.spawnReasons = new ArrayList<>();
        }
        if (this.dimensions == null) {
            this.dimensions = new ArrayList<>();
        }
    }
}

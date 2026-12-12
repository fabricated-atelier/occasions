package net.occasions.config;

import me.shedaniel.autoconfig.ConfigData;
import me.shedaniel.autoconfig.annotation.Config;

@Config(name = "occasions")
@Config.Gui.Background("minecraft:textures/block/stone.png")
public class OccasionsConfig implements ConfigData {

    public int test = 0;
}

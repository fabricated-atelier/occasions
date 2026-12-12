package net.occasions.init;

import me.shedaniel.autoconfig.AutoConfig;
import me.shedaniel.autoconfig.serializer.GsonConfigSerializer;
import net.occasions.config.OccasionsConfig;

public class ConfigInit {

    public static OccasionsConfig CONFIG = new OccasionsConfig();

    public static void init() {
        AutoConfig.register(OccasionsConfig.class, GsonConfigSerializer::new);
        CONFIG = AutoConfig.getConfigHolder(OccasionsConfig.class).getConfig();
    }
}

package net.occasions;

import net.minecraft.resources.Identifier;
import net.occasions.init.ConfigInit;
import net.occasions.init.EntityEffectInit;
import net.occasions.init.MobEffectInit;
import net.occasions.init.SoundEventInit;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class OccasionsMain {

    public static final String MOD_ID = "occasions";

    public static final Logger LOGGER = LogManager.getLogger("Occasions");

    public static void init() {
        ConfigInit.init();
        SoundEventInit.init();
        EntityEffectInit.init();
        MobEffectInit.init();
    }

    public static Identifier identifierOf(String name) {
        return Identifier.fromNamespaceAndPath(MOD_ID, name);
    }

}

package net.occasions;

import net.occasions.init.ConfigInit;
import net.minecraft.resources.Identifier;
import net.occasions.init.SoundInit;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class OccasionsMain {

    public static final String MOD_ID = "occasions";

    public static final Logger LOGGER = LogManager.getLogger("Occasions");

    public static void init() {
        ConfigInit.init();
        SoundInit.init();
    }

    public static Identifier identifierOf(String name) {
        return Identifier.fromNamespaceAndPath(MOD_ID, name);
    }

}

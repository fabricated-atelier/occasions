package net.occasions;

import net.minecraft.core.Registry;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.ResourceKey;
import net.occasions.init.*;
import net.occasions.occasion.OccasionType;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

public class OccasionsMain {

    public static final String MOD_ID = "occasions";
    public static final Logger LOGGER = LogManager.getLogger("Occasions");

    public static final ResourceKey<Registry<OccasionType>> OCCASIONS_REGISTRY_KEY =
            ResourceKey.createRegistryKey(OccasionsMain.identifierOf("occasion"));

    public static void init() {
        ConfigInit.init();
        SoundEventInit.init();
        EntityEffectInit.init();
        ProviderInit.init();
        MobEffectInit.init();
        OccasionInit.init();
        CommandInit.init();
        TagKeyInit.initialize();
    }

    public static Identifier identifierOf(String name) {
        return Identifier.fromNamespaceAndPath(MOD_ID, name);
    }

}

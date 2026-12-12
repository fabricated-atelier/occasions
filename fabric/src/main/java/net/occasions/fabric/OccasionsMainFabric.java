package net.occasions.fabric;

import net.fabricmc.api.ModInitializer;
import net.occasions.OccasionsMain;

public class OccasionsMainFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        OccasionsMain.init();
    }

}

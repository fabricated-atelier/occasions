package net.occasions.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.server.packs.PackType;
import net.occasions.OccasionsMain;
import net.occasions.data.ModifierLoader;

public class OccasionsMainFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        OccasionsMain.init();
        ResourceLoader.get(PackType.SERVER_DATA).registerReloadListener(ModifierLoader.ID, new ModifierLoader());
    }

}

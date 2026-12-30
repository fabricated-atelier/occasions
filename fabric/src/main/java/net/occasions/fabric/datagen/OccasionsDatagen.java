package net.occasions.fabric.datagen;

import net.fabricmc.fabric.api.datagen.v1.DataGeneratorEntrypoint;
import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.occasions.fabric.datagen.provider.OccasionsSoundsProvider;
import net.occasions.fabric.datagen.provider.OccasionsTagKeyProvider;

public class OccasionsDatagen implements DataGeneratorEntrypoint {
    @Override
    public void onInitializeDataGenerator(FabricDataGenerator generator) {
        FabricDataGenerator.Pack pack = generator.createPack();
        pack.addProvider(OccasionsSoundsProvider::new);
        OccasionsTagKeyProvider.registerAll(pack);
    }
}

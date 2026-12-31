package net.occasions.fabric.datagen.provider;

import net.fabricmc.fabric.api.datagen.v1.FabricDataGenerator;
import net.fabricmc.fabric.api.datagen.v1.FabricPackOutput;
import net.fabricmc.fabric.api.datagen.v1.provider.FabricTagsProvider;
import net.minecraft.core.HolderLookup;
import net.occasions.OccasionsMain;
import net.occasions.init.OccasionInit;
import net.occasions.init.TagKeyInit;
import net.occasions.occasion.OccasionType;

import java.util.concurrent.CompletableFuture;

public class OccasionsTagKeyProvider {
    public static void registerAll(FabricDataGenerator.Pack pack) {
        pack.addProvider(ItemTagsProvider::new);
        pack.addProvider(OccasionTagsProvider::new);
    }

    public static class ItemTagsProvider extends FabricTagsProvider.ItemTagsProvider {
        public ItemTagsProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registryLookupFuture) {
            super(output, registryLookupFuture);
        }

        @Override
        protected void addTags(HolderLookup.Provider registries) {

        }
    }

    public static class OccasionTagsProvider extends FabricTagsProvider<OccasionType> {
        public OccasionTagsProvider(FabricPackOutput output, CompletableFuture<HolderLookup.Provider> registryLookupFuture) {
            super(output, OccasionsMain.OCCASIONS_REGISTRY_KEY, registryLookupFuture);
        }

        @Override
        protected void addTags(HolderLookup.Provider registries) {
            builder(TagKeyInit.OccasionTags.BENEFICIAL_FOR_ANIMALS.entry())
                    .add(OccasionInit.VIRIDIAN.key());
        }
    }
}

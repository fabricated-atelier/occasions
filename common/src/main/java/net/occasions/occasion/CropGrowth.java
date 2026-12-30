package net.occasions.occasion;

import net.minecraft.core.registries.Registries;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.occasions.OccasionsMain;
import net.occasions.data.OccasionSettings;
import net.occasions.data.OccasionSettingsLoader;

public class CropGrowth {

    public static final TagKey<Block> BOOSTED_CROPS = TagKey.create(Registries.BLOCK, OccasionsMain.identifierOf("boosted_crops"));

    private CropGrowth() {
    }

    public static float getMultiplier(ServerLevel level, BlockState state) {
        if (!state.is(BOOSTED_CROPS)) {
            return 1.0F;
        }
        return OccasionManager.getActiveEntry(level, OccasionManager.getData(level)).map(OccasionEntry::type).flatMap(OccasionSettingsLoader::getSettings)
                .flatMap(OccasionSettings::cropGrowth).orElse(1.0F);
    }

    public static int getRandomTicks(ServerLevel level, BlockState state, RandomSource random) {
        float multiplier = getMultiplier(level, state);
        int ticks = (int) multiplier;
        if (multiplier > ticks && random.nextFloat() < multiplier - ticks) {
            ticks++;
        }
        return ticks;
    }
}

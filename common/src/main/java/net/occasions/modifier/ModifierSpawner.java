package net.occasions.modifier;

import net.minecraft.server.level.ServerLevel;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntitySpawnReason;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.level.ServerLevelAccessor;
import net.occasions.config.OccasionsConfig;
import net.occasions.data.ModifierLoader;
import net.occasions.init.ConfigInit;

import java.util.Locale;

public class ModifierSpawner {

    public static void onFinalizeSpawn(Mob mob, ServerLevelAccessor accessor, EntitySpawnReason reason) {
        if (Modifiers.get(mob).isPresent()) {
            return;
        }
        OccasionsConfig config = ConfigInit.CONFIG;
        ServerLevel level = accessor.getLevel();
        if (!canModify(config, level, reason)) {
            return;
        }
        RandomSource random = accessor.getRandom();
        if (random.nextFloat() >= config.modifierChance) {
            return;
        }
        ModifierLoader.pickModifier(mob.getType(), random).ifPresent(id -> ModifierLoader.getModifier(id).ifPresent(modifier -> {
            int modifierLevel = modifier.rollLevel(random);
            Modifiers.apply(mob, id, modifier, modifierLevel);
            // OccasionsMain.LOGGER.debug("Rolled modifier {} level {} for {} ({})", id, modifierLevel, BuiltInRegistries.ENTITY_TYPE.getKey(mob.getType()), reason);
        }));
    }

    private static boolean canModify(OccasionsConfig config, ServerLevel level, EntitySpawnReason reason) {
        if (!config.spawnReasons.contains(reason.name().toLowerCase(Locale.ROOT))) {
            return false;
        }
        if (!config.dimensions.contains(level.dimension().identifier().toString())) {
            return false;
        }
        if (config.nightOnly && !level.isDarkOutside()) {
            return false;
        }
        return level.getOverworldClockTime() / 24000L >= config.minimumDay;
    }
}

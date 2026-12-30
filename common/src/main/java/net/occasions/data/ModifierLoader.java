package net.occasions.data;

import com.google.gson.JsonElement;
import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.Holder;
import net.minecraft.core.HolderLookup;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.resources.RegistryOps;
import net.minecraft.resources.ResourceKey;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.util.RandomSource;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.level.Level;
import net.occasions.OccasionsMain;
import net.occasions.occasion.OccasionType;

import java.io.Reader;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.Function;

public class ModifierLoader implements PreparableReloadListener {

    public static final Identifier ID = OccasionsMain.identifierOf("modifier_loader");

    private static final FileToIdConverter LISTER = FileToIdConverter.json("occasions/modifier");

    private static Map<Identifier, Modifier> modifiers = Map.of();

    private final Function<SharedState, HolderLookup.Provider> registries;

    public ModifierLoader(Function<SharedState, HolderLookup.Provider> registries) {
        this.registries = registries;
    }

    @Override
    public CompletableFuture<Void> reload(SharedState state, Executor backgroundExecutor, PreparationBarrier barrier, Executor gameExecutor) {
        HolderLookup.Provider provider = this.registries.apply(state);
        return CompletableFuture.supplyAsync(() -> load(state.resourceManager(), provider), backgroundExecutor)
                .thenCompose(barrier::wait)
                .thenAcceptAsync(loaded -> {
                    modifiers = loaded;
                    OccasionsMain.LOGGER.info("Loaded {} modifiers", loaded.size());
                }, gameExecutor);
    }

    private static Map<Identifier, Modifier> load(ResourceManager resourceManager, HolderLookup.Provider provider) {
        RegistryOps<JsonElement> ops = provider.createSerializationContext(JsonOps.INSTANCE);
        Map<Identifier, Modifier> loaded = new HashMap<>();
        LISTER.listMatchingResources(resourceManager).forEach((file, resource) -> {
            Identifier id = LISTER.fileToId(file);
            try (Reader reader = resource.openAsReader()) {
                Modifier.CODEC.parse(ops, JsonParser.parseReader(reader))
                        .ifSuccess(modifier -> loaded.put(id, modifier))
                        .ifError(error -> OccasionsMain.LOGGER.error("Failed to parse modifier {} from {}: {}", id, file, error.message()));
            } catch (Exception e) {
                OccasionsMain.LOGGER.error("Failed to read modifier {} from {}", id, file, e);
            }
        });
        return Map.copyOf(loaded);
    }

    public static Optional<Modifier> getModifier(Identifier id) {
        return Optional.ofNullable(modifiers.get(id));
    }

    public static Map<Identifier, Modifier> allModifiers() {
        return modifiers;
    }

    public static Optional<Identifier> pickModifier(EntityType<?> type, ResourceKey<Level> dimension, Optional<Holder<OccasionType>> occasion, RandomSource random) {
        List<Map.Entry<Identifier, Modifier>> candidates = new ArrayList<>();
        int totalWeight = 0;
        for (Map.Entry<Identifier, Modifier> entry : modifiers.entrySet()) {
            if (entry.getValue().canApplyTo(type, dimension, occasion)) {
                candidates.add(entry);
                totalWeight += entry.getValue().weight();
            }
        }
        if (totalWeight <= 0) {
            return Optional.empty();
        }
        int roll = random.nextInt(totalWeight);
        for (Map.Entry<Identifier, Modifier> entry : candidates) {
            roll -= entry.getValue().weight();
            if (roll < 0) {
                return Optional.of(entry.getKey());
            }
        }
        return Optional.empty();
    }
}

package net.occasions.data;

import com.google.gson.JsonParser;
import com.mojang.serialization.JsonOps;
import net.minecraft.core.Holder;
import net.minecraft.resources.FileToIdConverter;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.PreparableReloadListener;
import net.minecraft.server.packs.resources.ResourceManager;
import net.occasions.OccasionsMain;
import net.occasions.occasion.OccasionType;

import java.io.Reader;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;

public class OccasionSettingsLoader implements PreparableReloadListener {

    public static final Identifier ID = OccasionsMain.identifierOf("occasion_settings_loader");

    private static final FileToIdConverter LISTER = FileToIdConverter.json("occasions/occasion");

    private static Map<Identifier, OccasionSettings> settings = Map.of();

    @Override
    public CompletableFuture<Void> reload(SharedState state, Executor backgroundExecutor, PreparationBarrier barrier, Executor gameExecutor) {
        return CompletableFuture.supplyAsync(() -> load(state.resourceManager()), backgroundExecutor)
                .thenCompose(barrier::wait)
                .thenAcceptAsync(loaded -> {
                    settings = loaded;
                    OccasionsMain.LOGGER.info("Loaded {} occasion settings", loaded.size());
                }, gameExecutor);
    }

    private static Map<Identifier, OccasionSettings> load(ResourceManager resourceManager) {
        Map<Identifier, OccasionSettings> loaded = new HashMap<>();
        LISTER.listMatchingResources(resourceManager).forEach((file, resource) -> {
            Identifier id = LISTER.fileToId(file);
            try (Reader reader = resource.openAsReader()) {
                OccasionSettings.CODEC.parse(JsonOps.INSTANCE, JsonParser.parseReader(reader))
                        .ifSuccess(parsed -> loaded.put(id, parsed))
                        .ifError(error -> OccasionsMain.LOGGER.error("Failed to parse occasion settings {} from {}: {}", id, file, error.message()));
            } catch (Exception e) {
                OccasionsMain.LOGGER.error("Failed to read occasion settings {} from {}", id, file, e);
            }
        });
        return Map.copyOf(loaded);
    }

    public static Optional<OccasionSettings> getSettings(Holder<OccasionType> occasion) {
        return occasion.unwrapKey().map(key -> settings.get(key.identifier()));
    }
}

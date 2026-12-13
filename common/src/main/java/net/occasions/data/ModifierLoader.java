package net.occasions.data;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import net.minecraft.resources.Identifier;
import net.minecraft.server.packs.resources.ResourceManager;
import net.minecraft.server.packs.resources.ResourceManagerReloadListener;
import net.occasions.OccasionsMain;

import java.io.InputStream;
import java.io.InputStreamReader;

public class ModifierLoader implements ResourceManagerReloadListener {

    public static final Identifier ID = OccasionsMain.identifierOf("modifier_loader");

    @Override
    public void onResourceManagerReload(ResourceManager resourceManager) {

        resourceManager.listResources("modifier", id -> id.getPath().endsWith(".json")).forEach((id, resourceRef) -> {
            try (InputStream stream = resourceRef.open()) {
                JsonObject data = JsonParser.parseReader(new InputStreamReader(stream)).getAsJsonObject();

            } catch (Exception e) {
                OccasionsMain.LOGGER.error("Error occurred while loading resource {}. {}", id.toString(), e.toString());
            }
        });
    }
}

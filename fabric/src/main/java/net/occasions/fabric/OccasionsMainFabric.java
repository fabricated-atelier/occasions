package net.occasions.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.packs.PackType;
import net.occasions.OccasionsMain;
import net.occasions.data.ModifierLoader;
import net.occasions.init.EffectInit;
import net.occasions.network.packet.ModifierSyncPayload;

public class OccasionsMainFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        OccasionsMain.init();
        EffectInit.register((id, codec) -> Registry.register(BuiltInRegistries.ENCHANTMENT_ENTITY_EFFECT_TYPE, id, codec));
        PayloadTypeRegistry.clientboundPlay().register(ModifierSyncPayload.TYPE, ModifierSyncPayload.STREAM_CODEC);
        ResourceLoader.get(PackType.SERVER_DATA).registerReloadListener(ModifierLoader.ID, new ModifierLoader(state -> state.get(ResourceLoader.REGISTRY_LOOKUP_KEY)));
    }

}

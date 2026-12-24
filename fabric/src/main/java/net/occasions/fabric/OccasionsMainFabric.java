package net.occasions.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.registry.FabricRegistryBuilder;
import net.fabricmc.fabric.api.event.registry.RegistryAttribute;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.packs.PackType;
import net.occasions.OccasionsMain;
import net.occasions.command.util.CommandProvider;
import net.occasions.data.ModifierLoader;
import net.occasions.init.*;
import net.occasions.network.packet.ModifierSyncPayload;
import net.occasions.network.packet.SyncOccasionS2CPayload;
import net.occasions.occasion.OccasionType;

public class OccasionsMainFabric implements ModInitializer {

    @Override
    public void onInitialize() {
        OccasionsMain.init();

        PayloadTypeRegistry.clientboundPlay().register(ModifierSyncPayload.TYPE, ModifierSyncPayload.STREAM_CODEC);
        PayloadTypeRegistry.clientboundPlay().register(SyncOccasionS2CPayload.TYPE, SyncOccasionS2CPayload.STREAM_CODEC);

        ResourceLoader.get(PackType.SERVER_DATA).registerReloadListener(
                ModifierLoader.ID,
                new ModifierLoader(state -> state.get(ResourceLoader.REGISTRY_LOOKUP_KEY))
        );
        MappedRegistry<OccasionType> occasionRegistry = FabricRegistryBuilder.create(OccasionsMain.OCCASIONS_REGISTRY_KEY)
                .attribute(RegistryAttribute.MODDED)
                .attribute(RegistryAttribute.SYNCED)
                .attribute(RegistryAttribute.SAVE_DATA_VALIDATED)
                .buildAndRegister();


        EntityEffectInit.ALL.forEach(holder ->
                Registry.register(BuiltInRegistries.ENCHANTMENT_ENTITY_EFFECT_TYPE, holder.id(), holder.entry())
        );

        MobEffectInit.ALL.forEach(holder ->
                Registry.register(BuiltInRegistries.MOB_EFFECT, holder.id(), holder.entry())
        );

        SoundEventInit.ALL.forEach(holder ->
                Registry.register(BuiltInRegistries.SOUND_EVENT, holder.id(), holder.entry())
        );

        OccasionInit.ALL.forEach(holder ->
                Registry.register(occasionRegistry, holder.id(), holder.entry())
        );
        CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, selection) -> {
                    CommandProvider.getOrCreateBaseNode(dispatcher);
                    CommandInit.ALL.forEach(holder ->
                            holder.entry().register(dispatcher, buildContext, selection)
                    );
                }
        );
    }
}

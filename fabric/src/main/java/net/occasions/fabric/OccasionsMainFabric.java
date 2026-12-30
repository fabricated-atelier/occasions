package net.occasions.fabric;

import net.fabricmc.api.ModInitializer;
import net.fabricmc.fabric.api.attachment.v1.AttachmentRegistry;
import net.fabricmc.fabric.api.attachment.v1.AttachmentSyncPredicate;
import net.fabricmc.fabric.api.attachment.v1.AttachmentType;
import net.fabricmc.fabric.api.command.v2.CommandRegistrationCallback;
import net.fabricmc.fabric.api.event.registry.FabricRegistryBuilder;
import net.fabricmc.fabric.api.event.registry.RegistryAttribute;
import net.fabricmc.fabric.api.networking.v1.PayloadTypeRegistry;
import net.fabricmc.fabric.api.networking.v1.ServerPlayConnectionEvents;
import net.fabricmc.fabric.api.resource.v1.ResourceLoader;
import net.minecraft.core.MappedRegistry;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.server.packs.PackType;
import net.occasions.OccasionsMain;
import net.occasions.command.util.CommandProvider;
import net.occasions.data.ModifierLoader;
import net.occasions.data.OccasionSettingsLoader;
import net.occasions.init.*;
import net.occasions.network.packet.ModifierSyncPayload;
import net.occasions.occasion.OccasionType;
import net.occasions.occasion.OccasionsData;
import net.occasions.occasion.types.AurumPhase;

public class OccasionsMainFabric implements ModInitializer {
    public static AttachmentType<OccasionsData> OCCASIONS_DATA;

    @Override
    public void onInitialize() {
        OccasionsMain.init();

        PayloadTypeRegistry.clientboundPlay().register(ModifierSyncPayload.TYPE, ModifierSyncPayload.STREAM_CODEC);

        ResourceLoader.get(PackType.SERVER_DATA).registerReloadListener(
                ModifierLoader.ID,
                new ModifierLoader(state -> state.get(ResourceLoader.REGISTRY_LOOKUP_KEY))
        );
        ResourceLoader.get(PackType.SERVER_DATA).registerReloadListener(OccasionSettingsLoader.ID, new OccasionSettingsLoader());
        MappedRegistry<OccasionType> occasionRegistry = FabricRegistryBuilder.create(OccasionsMain.OCCASIONS_REGISTRY_KEY)
                .attribute(RegistryAttribute.MODDED)
                .attribute(RegistryAttribute.SYNCED)
                .attribute(RegistryAttribute.SAVE_DATA_VALIDATED)
                .buildAndRegister();


        EntityEffectInit.ALL.forEach(holder ->
                Registry.register(BuiltInRegistries.ENCHANTMENT_ENTITY_EFFECT_TYPE, holder.id(), holder.entry())
        );

        ProviderInit.ALL.forEach(holder ->
                Registry.register(BuiltInRegistries.CONTEXT_FLOAT_PROVIDER_TYPE, holder.id(), holder.entry())
        );

        MobEffectInit.ALL.forEach(holder ->
                Registry.register(BuiltInRegistries.MOB_EFFECT, holder.id(), holder.entry())
        );

        SoundEventInit.ALL.forEach(holder ->
                Registry.register(BuiltInRegistries.SOUND_EVENT, holder.id(), holder.entry())
        );

        OccasionInit.ALL.forEach(holder ->
                Registry.register(occasionRegistry, holder.getId(), holder.entry())
        );
        CommandRegistrationCallback.EVENT.register((dispatcher, buildContext, selection) -> {
                    CommandProvider.getOrCreateBaseNode(dispatcher);
                    CommandInit.ALL.forEach(holder ->
                            holder.entry().register(dispatcher, buildContext, selection)
                    );
                }
        );

        ServerPlayConnectionEvents.JOIN.register((listener, sender, server) -> AurumPhase.onPlayerJoin(listener.getPlayer()));

        OCCASIONS_DATA = AttachmentRegistry.create(OccasionsMain.identifierOf("occasions"), builder -> builder
                .initializer(() -> OccasionsData.EMPTY)
                .persistent(OccasionsData.CODEC.codec())
                .syncWith(OccasionsData.STREAM_CODEC, AttachmentSyncPredicate.all())
        );
    }
}
